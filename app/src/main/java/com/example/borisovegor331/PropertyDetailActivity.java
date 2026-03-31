package com.example.borisovegor331;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;

public class PropertyDetailActivity extends AppCompatActivity {

    private ImageView imageView;
    private TextView titleView, addressView, priceView, descriptionView;
    private Button btnContact, btnBack, btnFavorite;
    private UserSessionManager sessionManager;
    private Property property;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_property_detail);

        sessionManager = new UserSessionManager(this);
        currentUser = sessionManager.getCurrentUser();
        property = (Property) getIntent().getSerializableExtra("property");

        imageView = findViewById(R.id.detailImage);
        titleView = findViewById(R.id.detailTitle);
        addressView = findViewById(R.id.detailAddress);
        priceView = findViewById(R.id.detailPrice);
        descriptionView = findViewById(R.id.detailDescription);
        btnContact = findViewById(R.id.btnContact);
        btnBack = findViewById(R.id.btnBack);
        btnFavorite = findViewById(R.id.btnFavorite);

        if (property != null) {
            // Загружаем изображение
            loadImage();

            titleView.setText(property.getTitle());
            addressView.setText(property.getAddress());
            priceView.setText(property.getPrice());
            descriptionView.setText(property.getDescription());
        }

        updateFavoriteButton();

        btnFavorite.setOnClickListener(v -> {
            if (sessionManager.isLoggedIn()) {
                // Проверяем, не свое ли объявление
                if (property.getOwnerEmail() != null && property.getOwnerEmail().equals(currentUser.getEmail())) {
                    Toast.makeText(this, "Вы не можете добавить в избранное свое объявление", Toast.LENGTH_SHORT).show();
                    return;
                }
                toggleFavorite();
            } else {
                Toast.makeText(this, "Войдите в аккаунт, чтобы добавить в избранное", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, LoginActivity.class));
            }
        });

        btnContact.setOnClickListener(v ->
                Toast.makeText(PropertyDetailActivity.this,
                        "Заявка отправлена! Менеджер свяжется с вами",
                        Toast.LENGTH_LONG).show()
        );

        btnBack.setOnClickListener(v -> finish());
    }

    private void loadImage() {
        // Пробуем загрузить из пути к файлу
        if (property.getImagePath() != null && !property.getImagePath().isEmpty()) {
            try {
                File imgFile = new File(property.getImagePath());
                if (imgFile.exists()) {
                    Bitmap bitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                    if (bitmap != null) {
                        imageView.setImageBitmap(bitmap);
                        return;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // Пробуем загрузить из URI
        if (property.getImageUri() != null && !property.getImageUri().isEmpty()) {
            try {
                Uri imageUri = Uri.parse(property.getImageUri());
                imageView.setImageURI(imageUri);
                return;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // Используем ресурс по умолчанию
        imageView.setImageResource(property.getImageResource());
    }

    private void updateFavoriteButton() {
        if (sessionManager.isLoggedIn() && currentUser != null) {
            // Проверяем, свое ли объявление
            if (property.getOwnerEmail() != null && property.getOwnerEmail().equals(currentUser.getEmail())) {
                btnFavorite.setText("Мое объявление");
                btnFavorite.setEnabled(false);
                btnFavorite.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.gray_medium));
                return;
            }

            if (currentUser.isFavorite(property)) {
                btnFavorite.setText("★ В избранном");
                btnFavorite.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.favorite_active));
            } else {
                btnFavorite.setText("☆ В избранное");
                btnFavorite.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.primary_red));
            }
            btnFavorite.setEnabled(true);
        } else {
            btnFavorite.setText("☆ В избранное");
            btnFavorite.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.primary_red));
            btnFavorite.setEnabled(true);
        }
    }

    private void toggleFavorite() {
        currentUser = sessionManager.getCurrentUser();
        if (currentUser.isFavorite(property)) {
            currentUser.removeFavorite(property);
            Toast.makeText(this, "Удалено из избранного", Toast.LENGTH_SHORT).show();
        } else {
            currentUser.addFavorite(property);
            Toast.makeText(this, "Добавлено в избранное", Toast.LENGTH_SHORT).show();
        }
        sessionManager.updateCurrentUser(currentUser);
        updateFavoriteButton();
    }
}