package com.example.campusbuy.data;

public class ChatMessage {
    private String id = "";
    private User sender = new User();
    private User receiver = new User();
    private Product product = new Product();
    private String content = "";
    private String timestamp = "";

    public ChatMessage() {}

    public ChatMessage(String id, User sender, User receiver, Product product, String content, String timestamp) {
        this.id = id;
        this.sender = sender != null ? sender : new User();
        this.receiver = receiver != null ? receiver : new User();
        this.product = product != null ? product : new Product();
        this.content = content;
        this.timestamp = timestamp;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public User getSender() {
        return sender;
    }

    public void setSender(User sender) {
        this.sender = sender != null ? sender : new User();
    }

    public User getReceiver() {
        return receiver;
    }

    public void setReceiver(User receiver) {
        this.receiver = receiver != null ? receiver : new User();
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product != null ? product : new Product();
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}
