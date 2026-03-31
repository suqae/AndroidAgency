package com.example.borisovegor331;

import java.io.Serializable;

public class Property implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String title;
    private String address;
    private String price;
    private String description;
    private int imageResource;
    private String imagePath;  // Путь к сохраненному изображению
    private String imageUri;   // Оставляем для обратной совместимости
    private String ownerEmail;
    private String ownerName;

    public Property(String title, String address, String price, String description, int imageResource) {
        this.id = java.util.UUID.randomUUID().toString();
        this.title = title;
        this.address = address;
        this.price = price;
        this.description = description;
        this.imageResource = imageResource;
        this.imagePath = null;
        this.imageUri = null;
    }

    public Property(String title, String address, String price, String description, String imagePath) {
        this.id = java.util.UUID.randomUUID().toString();
        this.title = title;
        this.address = address;
        this.price = price;
        this.description = description;
        this.imagePath = imagePath;
        this.imageUri = null;
        this.imageResource = R.drawable.ic_apartment;
    }

    // Геттеры и сеттеры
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

    public int getImageResource() { return imageResource; }
    public void setImageResource(int imageResource) { this.imageResource = imageResource; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public String getImageUri() { return imageUri; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }

    public String getOwnerEmail() { return ownerEmail; }
    public void setOwnerEmail(String ownerEmail) { this.ownerEmail = ownerEmail; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
}