package com.grocery.models;

import java.io.Serializable;
import java.util.Date;

public class DeliveryNote implements Serializable {
   private int deliveryId;
   private int orderId;
   private String address;
   private Date deliveryDate;
   private String status;

   public DeliveryNote(int deliveryId, int orderId, String address) {
      this.deliveryId = deliveryId;
      this.orderId = orderId;
      this.address = address;
      this.deliveryDate = new Date();
      this.status = "Pending";
   }

   public int getDeliveryId() {
      return deliveryId;
   }

   public int getOrderId() {
      return orderId;
   }

   public String getAddress() {
      return address;
   }

   public Date getDeliveryDate() {
      return deliveryDate;
   }

   public String getStatus() {
      return status;
   }

   public void setStatus(String status) {
      this.status = status;
   }
}