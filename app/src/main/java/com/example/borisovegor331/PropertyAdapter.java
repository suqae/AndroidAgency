package com.example.borisovegor331;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.io.File;
import java.util.List;

public class PropertyAdapter extends RecyclerView.Adapter<PropertyAdapter.PropertyViewHolder> {

    private List<Property> propertyList;
    private OnItemClickListener listener;
    private boolean showFavoriteButton;
    private UserSessionManager sessionManager;
    private Context context;

    public interface OnItemClickListener {
        void onItemClick(Property property);
        void onFavoriteClick(Property property);
    }

    public PropertyAdapter(List<Property> propertyList, OnItemClickListener listener, boolean showFavoriteButton) {
        this.propertyList = propertyList;
        this.listener = listener;
        this.showFavoriteButton = showFavoriteButton;
        this.sessionManager = null;
    }

    public void updateProperties(List<Property> newList) {
        this.propertyList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PropertyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_property, parent, false);
        if (sessionManager == null) {
            sessionManager = new UserSessionManager(context);
        }
        return new PropertyViewHolder(view);
    }

    private void loadImageIntoImageView(ImageView imageView, Property property) {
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

    @Override
    public void onBindViewHolder(@NonNull PropertyViewHolder holder, int position) {
        Property property = propertyList.get(position);

        // Загружаем изображение
        loadImageIntoImageView(holder.imageView, property);

        holder.titleView.setText(property.getTitle());
        holder.addressView.setText(property.getAddress());
        holder.priceView.setText(property.getPrice());

        // Настройка кнопки
        if (showFavoriteButton) {
            holder.favoriteButton.setVisibility(View.VISIBLE);

            // Определяем, какую иконку показывать
            User currentUser = sessionManager.getCurrentUser();
            if (currentUser != null && property.getOwnerEmail() != null &&
                    property.getOwnerEmail().equals(currentUser.getEmail())) {
                // Если это объявление пользователя - показываем корзину
                holder.favoriteButton.setImageResource(R.drawable.ic_delete);
            } else {
                // Иначе показываем сердечко избранного
                if (currentUser != null && currentUser.isFavorite(property)) {
                    holder.favoriteButton.setImageResource(R.drawable.ic_favorite_filled);
                } else {
                    holder.favoriteButton.setImageResource(R.drawable.ic_favorite_border);
                }
            }

            holder.favoriteButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onFavoriteClick(property);
                    // Обновляем иконку после клика
                    User updatedUser = sessionManager.getCurrentUser();
                    if (updatedUser != null && property.getOwnerEmail() != null &&
                            property.getOwnerEmail().equals(updatedUser.getEmail())) {
                        holder.favoriteButton.setImageResource(R.drawable.ic_delete);
                    } else if (updatedUser != null && updatedUser.isFavorite(property)) {
                        holder.favoriteButton.setImageResource(R.drawable.ic_favorite_filled);
                    } else {
                        holder.favoriteButton.setImageResource(R.drawable.ic_favorite_border);
                    }
                }
            });
        } else {
            holder.favoriteButton.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(property);
            }
        });
    }

    @Override
    public int getItemCount() {
        return propertyList != null ? propertyList.size() : 0;
    }

    public static class PropertyViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView titleView;
        TextView addressView;
        TextView priceView;
        ImageView favoriteButton;
        ImageView arrowIcon;

        public PropertyViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.propertyImage);
            titleView = itemView.findViewById(R.id.propertyTitle);
            addressView = itemView.findViewById(R.id.propertyAddress);
            priceView = itemView.findViewById(R.id.propertyPrice);
            favoriteButton = itemView.findViewById(R.id.favoriteButton);
            arrowIcon = itemView.findViewById(R.id.arrowIcon);
        }
    }
}