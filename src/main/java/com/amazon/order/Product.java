package com.amazon.order;

enum Condition {New, Used, Reconditioned}

public class Product {
    private String id;
    private String description;
    private double price; // Challenge: Encourage students to change this to BigDecimal
    private Condition condition; // Use the Enum from the main file
    private String imagePath;

    public String getSoldBy() {
        return soldBy;
    }

    public String getSuppliedBy() {
        return suppliedBy;
    }

    private String soldBy;
    private String suppliedBy;


    public Product(String id, String description, double price, Condition condition, String imagePath) {
        this.id = id;
        this.description = description;
        this.price = price;
        this.condition = condition;
        this.imagePath = imagePath;
    }

    public Product(String id, String description, double price, Condition condition, String imagePath, String soldBy,  String suppliedBy) {
        this.id = id;
        this.description = description;
        this.price = price;
        this.condition = condition;
        this.imagePath = imagePath;
        this.soldBy = soldBy;
        this.suppliedBy = suppliedBy;
    }

    public String getImagePath() {
        return imagePath;
    }

    public String getProductId() {
        return id;
    }

    public String getDescription() {
        return description;
    }



    public double getPrice() {
        return price;
    }

    public Condition getCondition() {
        return condition;
    }


}