package com.example.borisovegor331;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private String email;
    private String password;
    private String username;
    private String phone;
    private List<Property> myProperties;
    private List<Property> favorites;

    public User(String email, String password, String username, String phone) {
        this.email = email;
        this.password = password;
        this.username = username;
        this.phone = phone;
        this.myProperties = new ArrayList<>();
        this.favorites = new ArrayList<>();
    }

    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getUsername() { return username; }
    public String getPhone() { return phone; }
    public List<Property> getMyProperties() {
        if (myProperties == null) myProperties = new ArrayList<>();
        return myProperties;
    }
    public List<Property> getFavorites() {
        if (favorites == null) favorites = new ArrayList<>();
        return favorites;
    }

    public void setUsername(String username) { this.username = username; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setPassword(String password) { this.password = password; }

    public void addProperty(Property property) {
        if (myProperties == null) myProperties = new ArrayList<>();
        myProperties.add(property);
    }

    public void removeProperty(Property property) {
        if (myProperties != null) {
            myProperties.remove(property);
        }
    }

    public void addFavorite(Property property) {
        if (favorites == null) favorites = new ArrayList<>();
        if (!favorites.contains(property)) {
            favorites.add(property);
        }
    }

    public void removeFavorite(Property property) {
        if (favorites != null) {
            favorites.remove(property);
        }
    }

    public boolean isFavorite(Property property) {
        return favorites != null && favorites.contains(property);
    }
}