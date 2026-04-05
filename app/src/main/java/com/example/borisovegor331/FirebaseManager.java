package com.example.borisovegor331;

import android.net.Uri;
import android.util.Log;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.storage.FirebaseStorage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirebaseManager {
    private static FirebaseManager instance;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private FirebaseStorage storage;

    private FirebaseManager() {
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();
    }

    public static synchronized FirebaseManager getInstance() {
        if (instance == null) {
            instance = new FirebaseManager();
        }
        return instance;
    }

    // ============ АВТОРИЗАЦИЯ ============

    public void registerUser(String email, String password, String username, String phone,
                             FirebaseCallback<User> callback) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = auth.getCurrentUser();
                        String userId = firebaseUser.getUid();

                        Map<String, Object> userMap = new HashMap<>();
                        userMap.put("userId", userId);
                        userMap.put("email", email);
                        userMap.put("username", username);
                        userMap.put("phone", phone);

                        db.collection("users").document(userId)
                                .set(userMap)
                                .addOnSuccessListener(aVoid -> {
                                    User user = new User();
                                    user.setId(userId);
                                    user.setEmail(email);
                                    user.setUsername(username);
                                    user.setPhone(phone);
                                    callback.onSuccess(user);
                                })
                                .addOnFailureListener(e -> callback.onError(e.getMessage()));
                    } else {
                        callback.onError(task.getException().getMessage());
                    }
                });
    }

    public void loginUser(String email, String password, FirebaseCallback<User> callback) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String userId = auth.getCurrentUser().getUid();
                        db.collection("users").document(userId).get()
                                .addOnSuccessListener(documentSnapshot -> {
                                    if (documentSnapshot.exists()) {
                                        User user = new User();
                                        user.setId(documentSnapshot.getString("userId"));
                                        user.setEmail(documentSnapshot.getString("email"));
                                        user.setUsername(documentSnapshot.getString("username"));
                                        user.setPhone(documentSnapshot.getString("phone"));
                                        callback.onSuccess(user);
                                    } else {
                                        callback.onError("Пользователь не найден");
                                    }
                                })
                                .addOnFailureListener(e -> callback.onError(e.getMessage()));
                    } else {
                        callback.onError(task.getException().getMessage());
                    }
                });
    }

    public void logout() { auth.signOut(); }

    public boolean isLoggedIn() { return auth.getCurrentUser() != null; }

    public String getCurrentUserId() {
        return auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
    }

    // ============ ОБЪЯВЛЕНИЯ ============

    public void addProperty(Property property, Uri imageUri, FirebaseCallback<Property> callback) {
        String propertyId = db.collection("properties").document().getId();
        property.setId(propertyId);
        savePropertyToFirestore(property, callback);
    }

    private void savePropertyToFirestore(Property property, FirebaseCallback<Property> callback) {
        Map<String, Object> propertyMap = new HashMap<>();
        propertyMap.put("id", property.getId());
        propertyMap.put("title", property.getTitle());
        propertyMap.put("address", property.getAddress());
        propertyMap.put("price", property.getPrice());
        propertyMap.put("description", property.getDescription());
        propertyMap.put("imagePath", property.getImagePath());
        propertyMap.put("ownerEmail", property.getOwnerEmail());
        propertyMap.put("ownerName", property.getOwnerName());
        propertyMap.put("ownerPhone", property.getOwnerPhone()); // ВАЖНО: эта строка должна быть здесь
        propertyMap.put("ownerId", getCurrentUserId());
        propertyMap.put("type", property.getType());
        propertyMap.put("timestamp", System.currentTimeMillis());

        db.collection("properties").document(property.getId())
                .set(propertyMap)
                .addOnSuccessListener(aVoid -> callback.onSuccess(property))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void getAllProperties(FirebaseCallback<List<Property>> callback) {
        db.collection("properties")
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Property> properties = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Property property = new Property();
                        property.setId(doc.getString("id"));
                        property.setTitle(doc.getString("title"));
                        property.setAddress(doc.getString("address"));
                        property.setPrice(doc.getString("price"));
                        property.setDescription(doc.getString("description"));
                        property.setImagePath(doc.getString("imagePath"));
                        property.setOwnerEmail(doc.getString("ownerEmail"));
                        property.setOwnerName(doc.getString("ownerName"));
                        property.setType(doc.getString("type"));
                        property.setOwnerPhone(doc.getString("ownerPhone"));
                        properties.add(property);
                    }
                    callback.onSuccess(properties);
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void deleteProperty(String propertyId, FirebaseCallback<Boolean> callback) {
        db.collection("properties").document(propertyId)
                .delete()
                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    // ============ ИЗБРАННОЕ ============

    public void addToFavorites(String propertyId, FirebaseCallback<Boolean> callback) {
        String userId = getCurrentUserId();
        if (userId == null) {
            callback.onError("Пользователь не авторизован");
            return;
        }

        Map<String, Object> favorite = new HashMap<>();
        favorite.put("propertyId", propertyId);
        favorite.put("timestamp", System.currentTimeMillis());

        db.collection("users").document(userId)
                .collection("favorites").document(propertyId)
                .set(favorite)
                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void removeFromFavorites(String propertyId, FirebaseCallback<Boolean> callback) {
        String userId = getCurrentUserId();
        if (userId == null) return;

        db.collection("users").document(userId)
                .collection("favorites").document(propertyId)
                .delete()
                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void getUserFavorites(FirebaseCallback<List<Property>> callback) {
        String userId = getCurrentUserId();
        if (userId == null) return;

        db.collection("users").document(userId)
                .collection("favorites").get()
                .addOnSuccessListener(favoritesSnapshot -> {
                    List<Property> favoritesList = new ArrayList<>();
                    if (favoritesSnapshot.isEmpty()) {
                        callback.onSuccess(favoritesList);
                        return;
                    }

                    for (QueryDocumentSnapshot favDoc : favoritesSnapshot) {
                        String propertyId = favDoc.getString("propertyId");
                        db.collection("properties").document(propertyId).get()
                                .addOnSuccessListener(propDoc -> {
                                    if (propDoc.exists()) {
                                        Property property = new Property();
                                        property.setId(propDoc.getString("id"));
                                        property.setTitle(propDoc.getString("title"));
                                        property.setAddress(propDoc.getString("address"));
                                        property.setPrice(propDoc.getString("price"));
                                        property.setDescription(propDoc.getString("description"));
                                        property.setImagePath(propDoc.getString("imagePath"));
                                        property.setOwnerEmail(propDoc.getString("ownerEmail"));
                                        property.setOwnerName(propDoc.getString("ownerName"));
                                        property.setType(propDoc.getString("type"));
                                        favoritesList.add(property);
                                    }
                                    if (favoritesList.size() == favoritesSnapshot.size()) {
                                        callback.onSuccess(favoritesList);
                                    }
                                });
                    }
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void isFavorite(String propertyId, FirebaseCallback<Boolean> callback) {
        String userId = getCurrentUserId();
        if (userId == null) {
            callback.onSuccess(false);
            return;
        }
        db.collection("users").document(userId)
                .collection("favorites").document(propertyId)
                .get()
                .addOnSuccessListener(doc -> callback.onSuccess(doc.exists()))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    // ============ ПОЛЬЗОВАТЕЛИ ============

    public void getUserProperties(FirebaseCallback<List<Property>> callback) {
        String userId = getCurrentUserId();
        db.collection("properties")
                .whereEqualTo("ownerId", userId)
                .get()
                .addOnSuccessListener(snapshots -> {
                    List<Property> properties = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        Property property = new Property();
                        property.setId(doc.getString("id"));
                        property.setTitle(doc.getString("title"));
                        property.setAddress(doc.getString("address"));
                        property.setPrice(doc.getString("price"));
                        property.setDescription(doc.getString("description"));
                        property.setImagePath(doc.getString("imagePath"));
                        property.setOwnerEmail(doc.getString("ownerEmail"));
                        property.setOwnerName(doc.getString("ownerName"));
                        property.setType(doc.getString("type"));
                        properties.add(property);
                    }
                    callback.onSuccess(properties);
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void updateUser(String username, String phone, FirebaseCallback<Boolean> callback) {
        String userId = getCurrentUserId();
        Map<String, Object> updates = new HashMap<>();
        updates.put("username", username);
        updates.put("phone", phone);
        db.collection("users").document(userId).update(updates)
                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public interface FirebaseCallback<T> {
        void onSuccess(T result);
        void onError(String error);
    }
}