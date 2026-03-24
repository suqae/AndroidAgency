package com.example.borisovegor331;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class PropertyAdapter extends RecyclerView.Adapter<PropertyAdapter.PropertyViewHolder> {

    private List<Property> propertyList;
    private OnItemClickListener listener;
    private boolean showFavoriteButton = false;

    public interface OnItemClickListener {
        void onItemClick(Property property);
    }

    public PropertyAdapter(List<Property> propertyList, OnItemClickListener listener) {
        this.propertyList = propertyList;
        this.listener = listener;
    }

    public PropertyAdapter(List<Property> propertyList, OnItemClickListener listener, boolean showFavoriteButton) {
        this.propertyList = propertyList;
        this.listener = listener;
        this.showFavoriteButton = showFavoriteButton;
    }

    @NonNull
    @Override
    public PropertyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_property, parent, false);
        return new PropertyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PropertyViewHolder holder, int position) {
        Property property = propertyList.get(position);

        if (property.getImageUri() != null && !property.getImageUri().isEmpty()) {
            try {
                Uri imageUri = Uri.parse(property.getImageUri());
                holder.imageView.setImageURI(imageUri);
            } catch (Exception e) {
                holder.imageView.setImageResource(property.getImageResource());
            }
        } else {
            holder.imageView.setImageResource(property.getImageResource());
        }

        holder.titleView.setText(property.getTitle());
        holder.addressView.setText(property.getAddress());
        holder.priceView.setText(property.getPrice());

        if (showFavoriteButton) {
            holder.favoriteButton.setVisibility(View.VISIBLE);
            holder.favoriteButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(property);
                }
            });
        } else {
            holder.favoriteButton.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> listener.onItemClick(property));
    }

    @Override
    public int getItemCount() {
        return propertyList.size();
    }

    public static class PropertyViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView titleView;
        TextView addressView;
        TextView priceView;
        ImageView favoriteButton;

        public PropertyViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.propertyImage);
            titleView = itemView.findViewById(R.id.propertyTitle);
            addressView = itemView.findViewById(R.id.propertyAddress);
            priceView = itemView.findViewById(R.id.propertyPrice);
            favoriteButton = itemView.findViewById(R.id.favoriteButton);
        }
    }
}