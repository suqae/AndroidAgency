package com.example.borisovegor331;

import java.io.Serializable;

public class Property implements Serializable {
    private String title;
    private String address;
    private String price;
    private String description;
    private int imageResource;
    private String imageUri;

    // Конструктор с ресурсом изображения
    public Property(String title, String address, String price, String description, int imageResource) {
        this.title = title;
        this.address = address;
        this.price = price;
        this.description = description;
        this.imageResource = imageResource;
        this.imageUri = null;
    }

    // Конструктор с URI изображения
    public Property(String title, String address, String price, String description, String imageUri) {
        this.title = title;
        this.address = address;
        this.price = price;
        this.description = description;
        this.imageUri = imageUri;
        this.imageResource = R.drawable.ic_apartment;
    }

    public String getTitle() { return title; }
    public String getAddress() { return address; }
    public String getPrice() { return price; }
    public String getDescription() { return description; }
    public int getImageResource() { return imageResource; }
    public String getImageUri() { return imageUri; }
}