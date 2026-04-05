package com.example.borisovegor331;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvUsername, tvEmail, tvPhone;
    private RecyclerView rvMyProperties, rvFavorites;
    private Button btnEditProfile, btnLogout;
    private UserSessionManager sessionManager;
    private FirebaseManager firebaseManager;
    private User currentUser;
    private PropertyAdapter myPropertiesAdapter, favoritesAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        firebaseManager = FirebaseManager.getInstance();
        sessionManager = new UserSessionManager(this);
        currentUser = sessionManager.getCurrentUser();

        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        tvUsername = findViewById(R.id.tvUsername);
        tvEmail = findViewById(R.id.tvEmail);
        tvPhone = findViewById(R.id.tvPhone);
        rvMyProperties = findViewById(R.id.rvMyProperties);
        rvFavorites = findViewById(R.id.rvFavorites);
        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnLogout = findViewById(R.id.btnLogout);

        tvUsername.setText(currentUser.getUsername());
        tvEmail.setText(currentUser.getEmail());
        tvPhone.setText(currentUser.getPhone());

        // --- Настройка списка "Мои объявления" ---
        rvMyProperties.setLayoutManager(new LinearLayoutManager(this));
        myPropertiesAdapter = new PropertyAdapter(new ArrayList<>(),
                new PropertyAdapter.OnItemClickListener() {
                    @Override
                    public void onItemClick(Property property) {
                        Intent intent = new Intent(ProfileActivity.this, PropertyDetailActivity.class);
                        intent.putExtra("property", property);
                        startActivity(intent);
                    }

                    @Override
                    public void onFavoriteClick(Property property) {
                        // В списке своих объявлений клик по сердечку не нужен,
                        // так как там отображается корзина
                    }

                    @Override
                    public void onDeleteClick(Property property) {
                        // Вызываем метод удаления своего объявления
                        deleteProperty(property);
                    }
                });
        rvMyProperties.setAdapter(myPropertiesAdapter);

        // --- Настройка списка "Избранное" ---
        rvFavorites.setLayoutManager(new LinearLayoutManager(this));
        favoritesAdapter = new PropertyAdapter(new ArrayList<>(),
                new PropertyAdapter.OnItemClickListener() {
                    @Override
                    public void onItemClick(Property property) {
                        Intent intent = new Intent(ProfileActivity.this, PropertyDetailActivity.class);
                        intent.putExtra("property", property);
                        startActivity(intent);
                    }

                    @Override
                    public void onFavoriteClick(Property property) {
                        // Удаление из избранного (клик по сердечку)
                        removeFromFavorites(property);
                    }

                    @Override
                    public void onDeleteClick(Property property) {
                        // В списке избранного корзина не отображается (только у владельцев)
                    }
                });
        rvFavorites.setAdapter(favoritesAdapter);

        loadMyProperties();
        loadFavorites();

        btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, EditProfileActivity.class);
            startActivityForResult(intent, 1);
        });

        btnLogout.setOnClickListener(v -> {
            firebaseManager.logout();
            sessionManager.logout();
            Toast.makeText(this, "Вы вышли из аккаунта", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
            finish();
        });

        boolean openFavorites = getIntent().getBooleanExtra("openFavorites", false);
        if (openFavorites) {
            rvFavorites.requestFocus();
        }
    }

    private void loadMyProperties() {
        firebaseManager.getUserProperties(new FirebaseManager.FirebaseCallback<List<Property>>() {
            @Override
            public void onSuccess(List<Property> properties) {
                myPropertiesAdapter.updateProperties(properties);
            }

            @Override
            public void onError(String error) {
                Toast.makeText(ProfileActivity.this, "Ошибка загрузки: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadFavorites() {
        firebaseManager.getUserFavorites(new FirebaseManager.FirebaseCallback<List<Property>>() {
            @Override
            public void onSuccess(List<Property> favorites) {
                favoritesAdapter.updateProperties(favorites);
            }

            @Override
            public void onError(String error) {
                Toast.makeText(ProfileActivity.this, "Ошибка загрузки избранного: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void deleteProperty(Property property) {
        firebaseManager.deleteProperty(property.getId(), new FirebaseManager.FirebaseCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean result) {
                loadMyProperties();
                loadFavorites(); // Обновляем оба списка на случай, если оно было в избранном
                Toast.makeText(ProfileActivity.this, "Объявление удалено", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(ProfileActivity.this, "Ошибка удаления: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void removeFromFavorites(Property property) {
        firebaseManager.removeFromFavorites(property.getId(), new FirebaseManager.FirebaseCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean result) {
                loadFavorites();
                Toast.makeText(ProfileActivity.this, "Удалено из избранного", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(ProfileActivity.this, "Ошибка: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        currentUser = sessionManager.getCurrentUser();
        if (currentUser != null) {
            tvUsername.setText(currentUser.getUsername());
            tvEmail.setText(currentUser.getEmail());
            tvPhone.setText(currentUser.getPhone());
            loadMyProperties();
            loadFavorites();
        }
    }
}