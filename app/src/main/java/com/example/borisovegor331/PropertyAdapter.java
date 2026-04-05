package com.example.borisovegor331;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;

public class PropertyAdapter extends RecyclerView.Adapter<PropertyAdapter.PropertyViewHolder> {

    private List<Property> propertyList;
    private OnItemClickListener listener;
    private UserSessionManager sessionManager;
    private Context context;

    public interface OnItemClickListener {
        void onItemClick(Property property);
        void onFavoriteClick(Property property);
        void onDeleteClick(Property property);
    }

    public PropertyAdapter(List<Property> propertyList, OnItemClickListener listener) {
        this.propertyList = propertyList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PropertyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.item_property, parent, false);
        sessionManager = new UserSessionManager(context);
        return new PropertyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PropertyViewHolder holder, int position) {
        Property property = propertyList.get(position);

        // 1. Загрузка фото через Glide
        Glide.with(context)
                .load(property.getImagePath())
                .placeholder(R.drawable.ic_apartment)
                .error(R.drawable.ic_apartment)
                .into(holder.imageView);

        // 2. Установка иконок типов недвижимости
        String type = property.getType() != null ? property.getType() : "Apartment";
        switch (type) {
            case "House":
                holder.typeIcon.setImageResource(R.drawable.ic_home);
                break;
            case "Office":
                holder.typeIcon.setImageResource(R.drawable.ic_business);
                break;
            default:
                holder.typeIcon.setImageResource(R.drawable.ic_apartment);
                break;
        }

        // 3. Текстовые данные
        holder.titleView.setText(property.getTitle());
        holder.addressView.setText(property.getAddress());

        // 4. ФОРМАТИРОВАНИЕ ЦЕНЫ (НОВОЕ)
        String rawPrice = property.getPrice();
        try {
            // Оставляем только цифры
            String cleanPrice = rawPrice.replaceAll("[^0-9]", "");
            if (!cleanPrice.isEmpty()) {
                double priceValue = Double.parseDouble(cleanPrice);

                // Настраиваем формат: пробел как разделитель тысяч
                DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
                symbols.setGroupingSeparator(' ');
                DecimalFormat formatter = new DecimalFormat("#,###", symbols);

                String formattedPrice = formatter.format(priceValue) + " ₽";
                holder.priceView.setText(formattedPrice);
            } else {
                holder.priceView.setText(rawPrice);
            }
        } catch (Exception e) {
            holder.priceView.setText(rawPrice + " ₽");
        }

        // 5. Логика кнопок (Своё объявление - удаление, чужое - избранное)
        User currentUser = sessionManager.getCurrentUser();
        boolean isMine = currentUser != null && property.getOwnerEmail() != null &&
                property.getOwnerEmail().equals(currentUser.getEmail());

        if (isMine) {
            holder.deleteButton.setVisibility(View.VISIBLE);
            holder.favoriteButton.setVisibility(View.GONE);
        } else {
            holder.deleteButton.setVisibility(View.GONE);
            holder.favoriteButton.setVisibility(View.VISIBLE);
            checkIsFavorite(property, holder);
        }

        // Слушатели событий
        holder.favoriteButton.setOnClickListener(v -> {
            if (listener != null) listener.onFavoriteClick(property);
        });

        holder.deleteButton.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClick(property);
        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(property);
        });
    }

    private void checkIsFavorite(Property property, PropertyViewHolder holder) {
        FirebaseManager.getInstance().isFavorite(property.getId(), new FirebaseManager.FirebaseCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean isFav) {
                holder.favoriteButton.setImageResource(isFav ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite_border);
            }
            @Override public void onError(String error) {}
        });
    }

    @Override
    public int getItemCount() {
        return propertyList != null ? propertyList.size() : 0;
    }

    public void updateProperties(List<Property> newList) {
        this.propertyList = newList;
        notifyDataSetChanged();
    }

    public static class PropertyViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView, favoriteButton, deleteButton, typeIcon;
        TextView titleView, addressView, priceView;

        public PropertyViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.propertyImage);
            titleView = itemView.findViewById(R.id.propertyTitle);
            addressView = itemView.findViewById(R.id.propertyAddress);
            priceView = itemView.findViewById(R.id.propertyPrice);
            favoriteButton = itemView.findViewById(R.id.favoriteButton);
            deleteButton = itemView.findViewById(R.id.btnDeleteItem);
            typeIcon = itemView.findViewById(R.id.ivTypeIcon);
        }
    }
}