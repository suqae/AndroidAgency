package com.example.borisovegor331;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import com.bumptech.glide.Glide;

public class PropertyDetailActivity extends AppCompatActivity {

    private ImageView imageView;
    private TextView titleView, addressView, priceView, descriptionView;
    private Button btnContact, btnFavorite;
    private View btnBack; // Используем базовый View для универсальности
    private FirebaseManager firebaseManager;
    private Property property;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_property_detail);

        firebaseManager = FirebaseManager.getInstance();

        // Получаем объект недвижимости из интента
        property = (Property) getIntent().getSerializableExtra("property");

        // Инициализация UI
        imageView = findViewById(R.id.detailImage);
        titleView = findViewById(R.id.detailTitle);
        addressView = findViewById(R.id.detailAddress);
        priceView = findViewById(R.id.detailPrice);
        descriptionView = findViewById(R.id.detailDescription);
        btnContact = findViewById(R.id.btnContact);
        btnFavorite = findViewById(R.id.btnFavorite);
        btnBack = findViewById(R.id.btnBack);

        if (property != null) {
            // Загрузка фото
            if (property.getImagePath() != null && !property.getImagePath().isEmpty()) {
                Glide.with(this)
                        .load(property.getImagePath())
                        .placeholder(R.drawable.ic_apartment)
                        .into(imageView);
            }

            // Установка текстов
            titleView.setText(property.getTitle());
            addressView.setText(property.getAddress());
            descriptionView.setText(property.getDescription());

            // Форматирование цены (как в адаптере)
            formatAndSetPrice(property.getPrice());
        }

        updateFavoriteStatus();

        // Кнопка "Позвонить"
        if (btnContact != null) {
            btnContact.setOnClickListener(v -> {
                if (property != null && property.getOwnerPhone() != null && !property.getOwnerPhone().isEmpty()) {
                    String cleanPhone = property.getOwnerPhone().replaceAll("[^0-9+]", "");
                    Intent intent = new Intent(Intent.ACTION_DIAL);
                    intent.setData(Uri.parse("tel:" + cleanPhone));
                    startActivity(intent);
                } else {
                    Toast.makeText(this, "Номер владельца не указан", Toast.LENGTH_SHORT).show();
                }
            });
        }

        // Кнопка "В избранное"
        if (btnFavorite != null) {
            btnFavorite.setOnClickListener(v -> toggleFavorite());
        }

        // Кнопка "Назад"
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
    }

    private void formatAndSetPrice(String rawPrice) {
        try {
            String cleanPrice = rawPrice.replaceAll("[^0-9]", "");
            if (!cleanPrice.isEmpty()) {
                double priceValue = Double.parseDouble(cleanPrice);
                java.text.DecimalFormat formatter = new java.text.DecimalFormat("#,###");
                String formatted = formatter.format(priceValue).replace(",", " ") + " ₽";
                priceView.setText(formatted);
            } else {
                priceView.setText(rawPrice);
            }
        } catch (Exception e) {
            priceView.setText(rawPrice);
        }
    }

    private void updateFavoriteStatus() {
        if (property != null && firebaseManager.isLoggedIn()) {
            firebaseManager.isFavorite(property.getId(), new FirebaseManager.FirebaseCallback<Boolean>() {
                @Override
                public void onSuccess(Boolean isFav) {
                    btnFavorite.setText(isFav ? "★ В избранном" : "☆ В избранное");
                }
                @Override public void onError(String error) {}
            });
        }
    }

    private void toggleFavorite() {
        if (property == null || !firebaseManager.isLoggedIn()) {
            Toast.makeText(this, "Войдите в аккаунт", Toast.LENGTH_SHORT).show();
            return;
        }

        firebaseManager.isFavorite(property.getId(), new FirebaseManager.FirebaseCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean isFav) {
                if (isFav) {
                    firebaseManager.removeFromFavorites(property.getId(), new FirebaseManager.FirebaseCallback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean result) {
                            updateFavoriteStatus();
                        }
                        @Override public void onError(String error) {}
                    });
                } else {
                    firebaseManager.addToFavorites(property.getId(), new FirebaseManager.FirebaseCallback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean result) {
                            updateFavoriteStatus();
                        }
                        @Override public void onError(String error) {}
                    });
                }
            }
            @Override public void onError(String error) {}
        });
    }
}