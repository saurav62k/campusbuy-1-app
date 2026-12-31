package com.example.campusbuy.data;

import java.util.ArrayList;
import java.util.List;

public class Product {
    private String id = "";
    private String title = "";
    private String description = "";
    private double price = 0.0;
    private String category = "";
    private String condition = "";
    private String imageBase64 = null;
    private List<String> imagesList = new ArrayList<>();
    private User seller = new User();
    private String status = "AVAILABLE";
    private String address = "";
    private String createdAt = "";

    public Product() {}

    public Product(String id, String title, String description, double price, String category, String condition, String imageBase64, List<String> imagesList, User seller, String status, String address, String createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.price = price;
        this.category = category;
        this.condition = condition;
        this.imageBase64 = imageBase64;
        this.imagesList = imagesList != null ? imagesList : new ArrayList<>();
        this.seller = seller != null ? seller : new User();
        this.status = status;
        this.address = address;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public String getImageBase64() {
        return imageBase64;
    }

    public void setImageBase64(String imageBase64) {
        this.imageBase64 = imageBase64;
    }

    public List<String> getImagesList() {
        return imagesList;
    }

    public void setImagesList(List<String> imagesList) {
        this.imagesList = imagesList != null ? imagesList : new ArrayList<>();
    }

    public User getSeller() {
        return seller;
    }

    public void setSeller(User seller) {
        this.seller = seller != null ? seller : new User();
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
