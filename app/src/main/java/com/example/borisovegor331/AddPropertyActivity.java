package com.example.borisovegor331;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import android.content.ContentResolver;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.webkit.MimeTypeMap;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

public class AddPropertyActivity extends AppCompatActivity {

    private EditText etTitle, etAddress, etPrice, etDescription;
    private ImageView ivPropertyImage;
    private Button btnSelectImage, btnSave, btnCancel;
    private Uri selectedImageUri;

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    ivPropertyImage.setImageURI(selectedImageUri);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_property);

        etTitle = findViewById(R.id.etTitle);
        etAddress = findViewById(R.id.etAddress);
        etPrice = findViewById(R.id.etPrice);
        etDescription = findViewById(R.id.etDescription);
        ivPropertyImage = findViewById(R.id.ivPropertyImage);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        btnSelectImage.setOnClickListener(v -> openImageChooser());
        btnSave.setOnClickListener(v -> saveProperty());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void openImageChooser() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        imagePickerLauncher.launch(intent);
    }

    private void saveProperty() {
        String title = etTitle.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String price = etPrice.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (title.isEmpty()) {
            etTitle.setError("Введите название");
            return;
        }
        if (address.isEmpty()) {
            etAddress.setError("Введите адрес");
            return;
        }
        if (price.isEmpty()) {
            etPrice.setError("Введите цену");
            return;
        }
        if (description.isEmpty()) {
            etDescription.setError("Введите описание");
            return;
        }

        Property newProperty;

        // Если выбрано изображение, сохраняем URI как строку
        if (selectedImageUri != null) {
            String uriString = selectedImageUri.toString();
            newProperty = new Property(title, address, price, description, uriString);
        } else {
            // Используем изображение по умолчанию
            newProperty = new Property(title, address, price, description, R.drawable.ic_apartment);
        }

        Intent resultIntent = new Intent();
        resultIntent.putExtra("new_property", newProperty);
        setResult(RESULT_OK, resultIntent);

        Toast.makeText(this, "Объект добавлен!", Toast.LENGTH_SHORT).show();
        finish();
    }
}