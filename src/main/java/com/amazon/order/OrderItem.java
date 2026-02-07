package com.amazon.order;

public class OrderItem {
    private Product product;
    private int quantity;

    public OrderItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    /**
     * Calculates the total cost for this specific line item.
     * Formula: price * quantity
     */
    public double calculateItemTotal() {
        // We reach into the product object to get its current price
        return this.product.getPrice() * this.quantity;
    }

    /**
     * Logic: Multiply the product's unit price by the quantity ordered.
     */
    public double getLineItemTotal() {
        return product.getPrice() * quantity;
    }

    // Getters
    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public String toString() {
        return String.format("%dx %s @ $%.2f each (Total: $%.2f)",
                quantity, product.getDescription(), product.getPrice(), getLineItemTotal());
    }
}