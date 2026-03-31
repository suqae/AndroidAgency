package com.example.borisovegor331;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import android.content.ContentResolver;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.webkit.MimeTypeMap;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.UUID;

public class AddPropertyActivity extends AppCompatActivity {

    private EditText etTitle, etAddress, etPrice, etDescription;
    private ImageView ivPropertyImage;
    private Button btnSelectImage, btnSave, btnCancel;
    private Uri selectedImageUri;
    private DataManager dataManager;
    private UserSessionManager sessionManager;
    private User currentUser;
    private String savedImagePath;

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

        dataManager = DataManager.getInstance(this);
        sessionManager = new UserSessionManager(this);
        currentUser = sessionManager.getCurrentUser();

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

    private String saveImageToInternalStorage(Uri imageUri) {
        try {
            // Создаем уникальное имя файла
            String fileName = "property_img_" + System.currentTimeMillis() + ".jpg";
            File directory = getApplicationContext().getFilesDir();
            File imageFile = new File(directory, fileName);

            // Копируем изображение в внутреннее хранилище
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            OutputStream outputStream = new FileOutputStream(imageFile);

            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }

            inputStream.close();
            outputStream.close();

            return imageFile.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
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

        if (selectedImageUri != null) {
            // Сохраняем изображение во внутреннее хранилище
            String imagePath = saveImageToInternalStorage(selectedImageUri);
            newProperty = new Property(title, address, price, description, imagePath);
        } else {
            newProperty = new Property(title, address, price, description, R.drawable.ic_apartment);
        }

        // Устанавливаем владельца
        if (currentUser != null) {
            newProperty.setOwnerEmail(currentUser.getEmail());
            newProperty.setOwnerName(currentUser.getUsername());
        }

        // Сохраняем в общую базу
        dataManager.addProperty(newProperty);

        Toast.makeText(this, "Объявление добавлено в общий каталог!", Toast.LENGTH_SHORT).show();
        finish();
    }
}