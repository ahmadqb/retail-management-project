package com.grocery.models;

import java.io.Serializable;
import java.util.Date;

public class AccountsReceivable implements Serializable {
   private int arId;
   private int invoiceId;
   private double amountDue;
   private Date dueDate;
   private boolean isPaid;

   public AccountsReceivable(int arId, int invoiceId, double amountDue, Date dueDate) {
      this.arId = arId;
      this.invoiceId = invoiceId;
      this.amountDue = amountDue;
      this.dueDate = dueDate;
      this.isPaid = false;
   }

   public int getArId() {
      return arId;
   }

   public int getInvoiceId() {
      return invoiceId;
   }

   public double getAmountDue() {
      return amountDue;
   }

   public Date getDueDate() {
      return dueDate;
   }

   public boolean isPaid() {
      return isPaid;
   }

   public void markAsPaid() {
      this.isPaid = true;
   }
}