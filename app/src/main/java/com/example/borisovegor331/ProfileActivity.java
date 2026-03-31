package com.example.borisovegor331;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvUsername, tvEmail, tvPhone;
    private RecyclerView rvMyProperties, rvFavorites;
    private Button btnEditProfile, btnLogout;
    private UserSessionManager sessionManager;
    private DataManager dataManager;
    private User currentUser;
    private PropertyAdapter myPropertiesAdapter, favoritesAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        sessionManager = new UserSessionManager(this);
        dataManager = DataManager.getInstance(this);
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

        // Получаем объявления пользователя из общей базы
        refreshMyProperties();

        // Настройка RecyclerView для моих объявлений (с возможностью удаления)
        rvMyProperties.setLayoutManager(new LinearLayoutManager(this));
        myPropertiesAdapter = new PropertyAdapter(
                dataManager.getPropertiesByUser(currentUser.getEmail()),
                new PropertyAdapter.OnItemClickListener() {
                    @Override
                    public void onItemClick(Property property) {
                        Intent intent = new Intent(ProfileActivity.this, PropertyDetailActivity.class);
                        intent.putExtra("property", property);
                        startActivity(intent);
                    }

                    @Override
                    public void onFavoriteClick(Property property) {
                        // Удаление объявления
                        deleteProperty(property);
                    }
                },
                true // Показываем кнопку удаления (избранное = удаление в этом контексте)
        );
        rvMyProperties.setAdapter(myPropertiesAdapter);

        // Настройка RecyclerView для избранного
        rvFavorites.setLayoutManager(new LinearLayoutManager(this));
        favoritesAdapter = new PropertyAdapter(
                currentUser.getFavorites(),
                new PropertyAdapter.OnItemClickListener() {
                    @Override
                    public void onItemClick(Property property) {
                        Intent intent = new Intent(ProfileActivity.this, PropertyDetailActivity.class);
                        intent.putExtra("property", property);
                        startActivity(intent);
                    }

                    @Override
                    public void onFavoriteClick(Property property) {
                        currentUser.removeFavorite(property);
                        sessionManager.updateCurrentUser(currentUser);
                        favoritesAdapter.notifyDataSetChanged();
                        Toast.makeText(ProfileActivity.this, "Удалено из избранного", Toast.LENGTH_SHORT).show();
                    }
                },
                true
        );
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

        // Проверяем, нужно ли открыть вкладку избранного
        boolean openFavorites = getIntent().getBooleanExtra("openFavorites", false);
        if (openFavorites && currentUser.getFavorites().size() > 0) {
            rvFavorites.requestFocus();
            rvFavorites.smoothScrollToPosition(0);
        }
    }

    private void refreshMyProperties() {
        // Обновляем список моих объявлений из общей базы
        if (myPropertiesAdapter != null) {
            myPropertiesAdapter.updateProperties(dataManager.getPropertiesByUser(currentUser.getEmail()));
        }
    }

    private void deleteProperty(Property property) {
        // Проверяем, что пользователь - владелец
        if (property.getOwnerEmail() != null && property.getOwnerEmail().equals(currentUser.getEmail())) {
            // Удаляем из общей базы
            dataManager.removeProperty(property);

            // Удаляем из избранного у всех пользователей (в реальном приложении нужно обойти всех)
            // Для простоты просто обновляем текущего пользователя
            currentUser.removeFavorite(property);
            sessionManager.updateCurrentUser(currentUser);

            refreshMyProperties();
            favoritesAdapter.notifyDataSetChanged();

            Toast.makeText(this, "Объявление удалено", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Вы не можете удалить чужое объявление", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        currentUser = sessionManager.getCurrentUser();
        if (currentUser != null) {
            tvUsername.setText(currentUser.getUsername());
            tvEmail.setText(currentUser.getEmail());
            tvPhone.setText(currentUser.getPhone());
            refreshMyProperties();
            favoritesAdapter.notifyDataSetChanged();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK) {
            currentUser = sessionManager.getCurrentUser();
            tvUsername.setText(currentUser.getUsername());
            tvEmail.setText(currentUser.getEmail());
            tvPhone.setText(currentUser.getPhone());
        }
    }
}