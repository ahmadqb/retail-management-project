package com.grocery.api;

import com.fasterxml.jackson.databind.SerializationFeature;
import com.grocery.db.*;
import com.grocery.models.Customer;
import com.grocery.models.Product;
import com.grocery.models.User;
import io.javalin.Javalin;
import io.javalin.http.*;
import io.javalin.json.JavalinJackson;

import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class ApiServer {

    // Request bodies
    record LoginRequest(String email, String password) {
    }

    record RegisterRequest(String name, String email, String password, String address) {
    }

    record ProductRequest(String name, double price, int quantity, String category) {
    }

    record OrderLine(int productId, int quantity) {
    }

    record OrderRequest(List<OrderLine> items, String paymentMethod) {
    }

    record PayRequest(String paymentMethod) {
    }

    // Who is logged in behind a token
    record Session(int userId, String role) {
    }

    private static final Map<String, Session> sessions = new ConcurrentHashMap<>();

    private static final ProductDAO products = new ProductDAO();
    private static final CustomerDAO customers = new CustomerDAO();
    private static final UserDAO users = new UserDAO();
    private static final OrderDAO orders = new OrderDAO();
    private static final ReportDAO reports = new ReportDAO();

    public static void main(String[] args) {
        Javalin app = Javalin.create(config -> {
            config.jsonMapper(new JavalinJackson().updateMapper(
                    m -> m.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)));
            // Lets the React dev server (a different port) call this API
            config.bundledPlugins.enableCors(cors -> cors.addRule(rule -> rule.anyHost()));
        });

        registerErrorHandlers(app);
        registerAuthRoutes(app);
        registerProductRoutes(app);
        registerOrderRoutes(app);
        registerReportRoutes(app);

        app.get("/api/health", ctx -> ctx.json(Map.of("status", "ok")));
        app.start(7070);
    }

    // ---------- Auth ----------

    private static Session requireRole(Context ctx, String role) {
        String header = ctx.header("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new UnauthorizedResponse("Login required");
        }
        Session s = sessions.get(header.substring(7));
        if (s == null)
            throw new UnauthorizedResponse("Invalid or expired token");
        if (role != null && !s.role().equals(role))
            throw new ForbiddenResponse("Not allowed");
        return s;
    }

    private static void registerAuthRoutes(Javalin app) {
        app.post("/api/auth/login", ctx -> {
            LoginRequest r = ctx.bodyAsClass(LoginRequest.class);
            String role = null, name = null;
            int userId = 0;

            Customer c = customers.authenticate(r.email(), r.password());
            if (c != null) {
                role = "CUSTOMER";
                name = c.getName();
                userId = c.getCustomerId();
            } else {
                User m = users.authenticateManager(r.email(), r.password());
                if (m != null) {
                    role = "MANAGER";
                    name = m.getName();
                    userId = m.getUserId();
                }
            }
            if (role == null)
                throw new UnauthorizedResponse("Invalid email or password");

            String token = UUID.randomUUID().toString();
            sessions.put(token, new Session(userId, role));
            ctx.json(Map.of("token", token, "role", role, "name", name, "userId", userId));
        });

        app.post("/api/auth/register", ctx -> {
            RegisterRequest r = ctx.bodyAsClass(RegisterRequest.class);
            if (isBlank(r.name()) || isBlank(r.email()) || isBlank(r.password()) || isBlank(r.address())) {
                throw new IllegalArgumentException("Name, email, password and address are required");
            }
            if (r.password().length() < 6) {
                throw new IllegalArgumentException("Password must be at least 6 characters");
            }
            Customer c = customers.register(r.name(), r.email(), r.password(), r.address());
            ctx.status(201).json(Map.of("customerId", c.getCustomerId()));
        });

        app.post("/api/auth/logout", ctx -> {
            String header = ctx.header("Authorization");
            if (header != null && header.startsWith("Bearer "))
                sessions.remove(header.substring(7));
            ctx.status(204);
        });
    }

    // ---------- Products ----------

    private static void registerProductRoutes(Javalin app) {
        app.get("/api/products", ctx -> ctx.json(products.findAll()));

        app.get("/api/products/{id}", ctx -> {
            Product p = products.findById(ctx.pathParamAsClass("id", Integer.class).get());
            if (p == null)
                throw new NotFoundResponse("Product not found");
            ctx.json(p);
        });

        app.post("/api/products", ctx -> {
            requireRole(ctx, "MANAGER");
            ProductRequest r = validated(ctx.bodyAsClass(ProductRequest.class));
            int id = products.insert(new Product(0, r.name(), r.price(), r.quantity(), r.category()));
            ctx.status(201).json(Map.of("productId", id));
        });

        app.put("/api/products/{id}", ctx -> {
            requireRole(ctx, "MANAGER");
            int id = ctx.pathParamAsClass("id", Integer.class).get();
            ProductRequest r = validated(ctx.bodyAsClass(ProductRequest.class));
            if (!products.update(new Product(id, r.name(), r.price(), r.quantity(), r.category()))) {
                throw new NotFoundResponse("Product not found");
            }
            ctx.json(Map.of("updated", true));
        });

        app.delete("/api/products/{id}", ctx -> {
            requireRole(ctx, "MANAGER");
            if (!products.delete(ctx.pathParamAsClass("id", Integer.class).get())) {
                throw new NotFoundResponse("Product not found");
            }
            ctx.status(204);
        });
    }

    private static ProductRequest validated(ProductRequest r) {
        if (isBlank(r.name()))
            throw new IllegalArgumentException("Product name is required");
        if (r.price() < 0)
            throw new IllegalArgumentException("Price cannot be negative");
        if (r.quantity() < 0)
            throw new IllegalArgumentException("Quantity cannot be negative");
        return r;
    }

    // ---------- Orders & receivables ----------

    private static void registerOrderRoutes(Javalin app) {
        // A customer places an order. Prices always come from the database, never from
        // the client.
        app.post("/api/orders", ctx -> {
            Session s = requireRole(ctx, "CUSTOMER");
            OrderRequest r = ctx.bodyAsClass(OrderRequest.class);
            if (r.items() == null || r.items().isEmpty()) {
                throw new IllegalArgumentException("Order has no items");
            }
            // Merge duplicate product lines
            Map<Integer, Integer> items = r.items().stream()
                    .collect(Collectors.toMap(OrderLine::productId, OrderLine::quantity, Integer::sum));
            int orderId = orders.placeOrder(s.userId(), items, r.paymentMethod());
            ctx.status(201).json(Map.of("orderId", orderId));
        });

        app.get("/api/my/orders", ctx -> {
            Session s = requireRole(ctx, "CUSTOMER");
            ctx.json(orders.listOrders(s.userId()));
        });

        app.get("/api/orders", ctx -> {
            requireRole(ctx, "MANAGER");
            ctx.json(orders.listOrders(null));
        });

        app.get("/api/receivables", ctx -> {
            requireRole(ctx, "MANAGER");
            ctx.json(reports.outstandingReceivables());
        });

        app.post("/api/receivables/{id}/pay", ctx -> {
            requireRole(ctx, "MANAGER");
            PayRequest r = ctx.bodyAsClass(PayRequest.class);
            int id = ctx.pathParamAsClass("id", Integer.class).get();
            if (!orders.payReceivable(id, r.paymentMethod() == null ? "Cash" : r.paymentMethod())) {
                throw new NotFoundResponse("Receivable not found or already paid");
            }
            ctx.json(Map.of("paid", true));
        });
    }

    // ---------- Reports (manager only) ----------

    private static void registerReportRoutes(Javalin app) {
        app.get("/api/reports/summary", ctx -> {
            requireRole(ctx, "MANAGER");
            ctx.json(reports.summary());
        });
        app.get("/api/reports/sales-by-day", ctx -> {
            requireRole(ctx, "MANAGER");
            ctx.json(reports.salesByDay(ctx.queryParamAsClass("days", Integer.class).getOrDefault(30)));
        });
        app.get("/api/reports/top-products", ctx -> {
            requireRole(ctx, "MANAGER");
            ctx.json(reports.topProducts(ctx.queryParamAsClass("limit", Integer.class).getOrDefault(5)));
        });
        app.get("/api/reports/low-stock", ctx -> {
            requireRole(ctx, "MANAGER");
            ctx.json(reports.lowStock());
        });
    }

    // ---------- Errors ----------

    private static void registerErrorHandlers(Javalin app) {
        app.exception(IllegalArgumentException.class,
                (e, ctx) -> ctx.status(400).json(Map.of("error", e.getMessage())));
        app.exception(IllegalStateException.class,
                (e, ctx) -> ctx.status(409).json(Map.of("error", e.getMessage())));
        app.exception(SQLException.class, (e, ctx) -> {
            if ("23505".equals(e.getSQLState())) { // unique violation (e.g. duplicate email)
                ctx.status(409).json(Map.of("error", "That value already exists"));
            } else if ("23503".equals(e.getSQLState())) { // foreign key violation
                ctx.status(409).json(Map.of("error", "This record is referenced by other data"));
            } else {
                e.printStackTrace();
                ctx.status(500).json(Map.of("error", "Database error"));
            }
        });
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}