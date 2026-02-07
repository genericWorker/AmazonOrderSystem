package com.amazon.order;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;

/*
Step,Order Status,Payment Attached?,Shipment Attached?,Notification Sent
========================================================================
1. Placement,PENDING,No,No,Confirmation Email
2. Wait,PENDING,No,No,None (Backlog)
3. Processing,PROCESSING,No,No,Console Status Update
4. Shipping,SHIPPED,Yes (Charged),Yes (UPS),Shipping Notification
5. Arrival,DELIVERED,Yes,Yes (Delivered),Delivery Notification
 */

public class Order {
    public enum OrderStatus {
        PENDING,    // Just placed, waiting for authorization/stock
        PROCESSING, // Being picked and packed in the warehouse
        SHIPPED,    // Handed to carrier, payment charged
        DELIVERED,  // Arrived at destination
        CANCELLED   // Order killed before processing
    }


    ArrayList<Payment> payments = new ArrayList<>();

    private String orderNumber;
    private LocalDateTime orderDate;
    private List<OrderItem> orderItems;
    private Customer customer;
    private Payment payment;
    private Shipment shipment;
    private double shippingCost;

    public void setOrderStatus(OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    private OrderStatus orderStatus;

    // Static constant for business rules
    private static final double TAX_RATE = 0.06;

    public Order(String orderNumber, Customer customer, List<OrderItem> orderItems, double shippingCost) {
        this.orderNumber = orderNumber;
        this.customer = customer;
        this.orderItems = orderItems;
        this.shippingCost = shippingCost;
        this.orderStatus = OrderStatus.PENDING;
        this.orderDate =  LocalDateTime.now(); // Defaults to "now"
    }

    // --- Financial Logic ---

    /**
     * Calculates the sum of all line items (Price * Quantity)
     */
    public double calculateSubtotal() {
        double subtotal = 0;
        for (OrderItem item : orderItems) {
            subtotal += item.getLineItemTotal();
        }
        return subtotal;
    }

    public double calculateItemsSubtotal() {
        return orderItems.stream().mapToDouble(OrderItem::calculateItemTotal).sum();
    }

    /**
     * Calculates tax only on the subtotal (typically shipping isn't taxed)
     */
    public double calculateTax() {
        return calculateSubtotal() * TAX_RATE;
    }

    /**
     * The final amount the customer pays
     */
    public double calculateGrandTotal() {
       double discounts=0.0;
        for (Payment payment: getPayments()) {
            if (payment.getType() == Payment.PaymentType.REWARD_POINTS || payment.getType() == Payment.PaymentType.GIFT_CARD) {
                discounts += payment.getPaymentAmount();
            }
        }
        // Charge this amount to the credit card
        return calculateSubtotal() + shippingCost + calculateTax() - discounts;
    }

    // --- Setters for Workflow ---

    public void addPayment(Payment payment) {
        payments.add(payment);
    }

    public void setShipment(Shipment shipment) {
        this.shipment = shipment;
    }


    public void setPayments(ArrayList<Payment> payments) {
        this.payments = payments;
    }

    // --- Getters ---

    public String getOrderNumber() { return orderNumber; }
    public LocalDateTime getOrderDate() { return orderDate; }
    public List<OrderItem> getOrderItems() { return orderItems; }
    public Customer getCustomer() { return customer; }
    public Payment getPayment() { return payment; }
    public Shipment getShipment() { return shipment; }
    public double getShippingCost() { return shippingCost; }
    public ArrayList<Payment> getPayments() {return payments;  }
    public LocalDateTime getEstimatedDeliveryDate() {
        return orderDate.plusDays(2);
    }
    /**
     * Checks if the order has all necessary data to be processed.
     * @return true if valid, false otherwise.
     */
    public void cancelOrder(Order order) {
        if (order.getOrderStatus() == Order.OrderStatus.PENDING) {
            order.setOrderStatus(OrderStatus.CANCELLED);
            System.out.println("Order cancelled successfully.");
        } else if (order.getOrderStatus() == OrderStatus.PROCESSING) {
            System.out.println("Too late! Your order is already being packed and cannot be cancelled.");
        } else {
            System.out.println("Order cannot be cancelled in its current state.");
        }
    }

    public boolean validateOrder() {
        if (customer == null) {
            System.out.println("Validation Failed: No customer assigned to order.");
            return false;
        }
        if (customer.getShippingAddress() == null) {
            System.out.println("Validation Failed: Customer is missing a shipping address.");
            return false;
        }
        if (orderItems == null || orderItems.isEmpty()) {
            System.out.println("Validation Failed: Order must contain at least one item.");
            return false;
        }
        return true;
    }
}