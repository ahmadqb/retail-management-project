CREATE TABLE users (
    user_id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (
        role IN ('MANAGER', 'CUSTOMER')
    )
);

CREATE TABLE customers (
    customer_id INT PRIMARY KEY REFERENCES users (user_id) ON DELETE CASCADE,
    address VARCHAR(255) NOT NULL
);

CREATE TABLE products (
    product_id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    price NUMERIC(10, 2) NOT NULL CHECK (price >= 0),
    category VARCHAR(50)
);

CREATE TABLE inventory (
    product_id INT PRIMARY KEY REFERENCES products (product_id) ON DELETE CASCADE,
    current_stock INT NOT NULL CHECK (current_stock >= 0),
    reorder_level INT NOT NULL DEFAULT 10
);

CREATE TABLE orders (
    order_id SERIAL PRIMARY KEY,
    customer_id INT NOT NULL REFERENCES customers (customer_id),
    order_date TIMESTAMP NOT NULL DEFAULT NOW(),
    status VARCHAR(20) NOT NULL CHECK (
        status IN ('Paid', 'Unpaid', 'Cancelled')
    )
);

CREATE TABLE order_items (
    order_id INT NOT NULL REFERENCES orders (order_id) ON DELETE CASCADE,
    product_id INT NOT NULL REFERENCES products (product_id),
    quantity INT NOT NULL CHECK (quantity > 0),
    unit_price NUMERIC(10, 2) NOT NULL CHECK (unit_price >= 0),
    PRIMARY KEY (order_id, product_id)
);

CREATE TABLE invoices (
    invoice_id SERIAL PRIMARY KEY,
    order_id INT NOT NULL UNIQUE REFERENCES orders (order_id),
    invoice_date TIMESTAMP NOT NULL DEFAULT NOW(),
    total_amount NUMERIC(12, 2) NOT NULL CHECK (total_amount >= 0)
);

CREATE TABLE receipts (
    receipt_id SERIAL PRIMARY KEY,
    order_id INT NOT NULL REFERENCES orders (order_id),
    receipt_date TIMESTAMP NOT NULL DEFAULT NOW(),
    payment_method VARCHAR(20) NOT NULL,
    total_amount NUMERIC(12, 2) NOT NULL CHECK (total_amount >= 0)
);

CREATE TABLE delivery_notes (
    delivery_id SERIAL PRIMARY KEY,
    order_id INT NOT NULL REFERENCES orders (order_id),
    address VARCHAR(255) NOT NULL,
    delivery_date TIMESTAMP NOT NULL DEFAULT NOW(),
    status VARCHAR(20) NOT NULL DEFAULT 'Pending'
);

CREATE TABLE accounts_receivable (
    ar_id SERIAL PRIMARY KEY,
    invoice_id INT NOT NULL UNIQUE REFERENCES invoices (invoice_id),
    amount_due NUMERIC(12, 2) NOT NULL CHECK (amount_due >= 0),
    due_date DATE NOT NULL,
    is_paid BOOLEAN NOT NULL DEFAULT FALSE
);

-- Speeds up sales reports and per-customer order lookups
CREATE INDEX idx_orders_customer ON orders (customer_id);

CREATE INDEX idx_orders_date ON orders (order_date);