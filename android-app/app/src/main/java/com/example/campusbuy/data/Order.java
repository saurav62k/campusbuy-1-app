package com.example.campusbuy.data;

public class Order {
    private String id = "";
    private Product product = new Product();
    private User buyer = new User();
    private User seller = new User();
    private double price = 0.0;
    private String paymentMethod = "";
    private String paymentStatus = "PENDING";
    private String orderStatus = "IN_PROGRESS";
    private String transactionId = null;
    private String createdAt = "";

    public Order() {}

    public Order(String id, Product product, User buyer, User seller, double price, String paymentMethod, String paymentStatus, String orderStatus, String transactionId, String createdAt) {
        this.id = id;
        this.product = product != null ? product : new Product();
        this.buyer = buyer != null ? buyer : new User();
        this.seller = seller != null ? seller : new User();
        this.price = price;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.orderStatus = orderStatus;
        this.transactionId = transactionId;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product != null ? product : new Product();
    }

    public User getBuyer() {
        return buyer;
    }

    public void setBuyer(User buyer) {
        this.buyer = buyer != null ? buyer : new User();
    }

    public User getSeller() {
        return seller;
    }

    public void setSeller(User seller) {
        this.seller = seller != null ? seller : new User();
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
