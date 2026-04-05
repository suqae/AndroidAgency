package com.example.borisovegor331;

import java.io.Serializable;

public class Property implements Serializable {
    private String id;
    private String title;
    private String address;
    private String price;
    private String description;
    private String imagePath;
    private String ownerEmail;
    private String ownerName;
    private String ownerPhone; // Новое поле
    private String type;

    public Property() {}

    public Property(String title, String address, String price, String description, String imagePath) {
        this.title = title;
        this.address = address;
        this.price = price;
        this.description = description;
        this.imagePath = imagePath;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getPrice() { return price; }
    public void setPrice(String price) { this.price = price; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public String getOwnerEmail() { return ownerEmail; }
    public void setOwnerEmail(String ownerEmail) { this.ownerEmail = ownerEmail; }
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    public String getOwnerPhone() { return ownerPhone; }
    public void setOwnerPhone(String ownerPhone) { this.ownerPhone = ownerPhone; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}