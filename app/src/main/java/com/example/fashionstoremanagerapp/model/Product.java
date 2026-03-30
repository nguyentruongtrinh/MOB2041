package com.example.fashionstoremanagerapp.model;

public class Product {
    private int productId;
    private String productName;
    private String categoryName;
    private double price;
    private int quantity;
    private String description;
    private String imageUri;

    public Product(int productId, String productName, String categoryName, double price, int quantity, String description, String imageUri) {
        this.productId = productId;
        this.productName = productName;
        this.categoryName = categoryName;
        this.price = price;
        this.quantity = quantity;
        this.description = description;
        this.imageUri = imageUri;
    }

    // Getters và Setters cho các thuộc tính
    public int getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getCategoryName() { return categoryName; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public String getDescription() { return description; }
    public String getImageUri() { return imageUri; }

    public void setProductId(int productId) { this.productId = productId; }
    public void setProductName(String productName) { this.productName = productName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public void setPrice(double price) { this.price = price; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setDescription(String description) { this.description = description; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }

}
