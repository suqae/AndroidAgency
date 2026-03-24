package com.example.borisovegor331;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvUsername, tvEmail, tvPhone;
    private RecyclerView rvMyProperties, rvFavorites;
    private Button btnEditProfile, btnLogout;
    private UserSessionManager sessionManager;
    private User currentUser;
    private PropertyAdapter myPropertiesAdapter, favoritesAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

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

        // Заполнение информации о пользователе
        tvUsername.setText(currentUser.getUsername());
        tvEmail.setText(currentUser.getEmail());
        tvPhone.setText(currentUser.getPhone());

        // Настройка RecyclerView для моих объявлений
        rvMyProperties.setLayoutManager(new LinearLayoutManager(this));
        myPropertiesAdapter = new PropertyAdapter(currentUser.getMyProperties(), property -> {
            Intent intent = new Intent(ProfileActivity.this, PropertyDetailActivity.class);
            intent.putExtra("property", property);
            intent.putExtra("isMyProperty", true);
            startActivity(intent);
        });
        rvMyProperties.setAdapter(myPropertiesAdapter);

        // Настройка RecyclerView для избранного
        rvFavorites.setLayoutManager(new LinearLayoutManager(this));
        favoritesAdapter = new PropertyAdapter(currentUser.getFavorites(), property -> {
            Intent intent = new Intent(ProfileActivity.this, PropertyDetailActivity.class);
            intent.putExtra("property", property);
            startActivity(intent);
        });
        rvFavorites.setAdapter(favoritesAdapter);

        btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, EditProfileActivity.class);
            startActivityForResult(intent, 1);
        });

        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            Toast.makeText(this, "Вы вышли из аккаунта", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshData();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK) {
            refreshData();
        }
    }

    private void refreshData() {
        currentUser = sessionManager.getCurrentUser();
        if (currentUser != null) {
            tvUsername.setText(currentUser.getUsername());
            tvEmail.setText(currentUser.getEmail());
            tvPhone.setText(currentUser.getPhone());
            myPropertiesAdapter.notifyDataSetChanged();
            favoritesAdapter.notifyDataSetChanged();
        }
    }
}