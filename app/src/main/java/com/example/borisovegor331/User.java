package com.example.borisovegor331;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class User implements Serializable {
    private String id;  // Firebase UID (String!)
    private String email;
    private String password;
    private String username;
    private String phone;
    private List<Property> myProperties;
    private List<Property> favorites;

    public User() {
        this.myProperties = new ArrayList<>();
        this.favorites = new ArrayList<>();
    }

    public User(String email, String password, String username, String phone) {
        this.email = email;
        this.password = password;
        this.username = username;
        this.phone = phone;
        this.myProperties = new ArrayList<>();
        this.favorites = new ArrayList<>();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public List<Property> getMyProperties() { return myProperties; }
    public void setMyProperties(List<Property> myProperties) { this.myProperties = myProperties; }

    public List<Property> getFavorites() { return favorites; }
    public void setFavorites(List<Property> favorites) { this.favorites = favorites; }
}