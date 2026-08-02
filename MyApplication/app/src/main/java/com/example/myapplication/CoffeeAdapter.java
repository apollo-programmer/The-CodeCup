package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class CoffeeAdapter extends RecyclerView.Adapter<CoffeeAdapter.CoffeeViewHolder> {

    private List<Coffee> coffeeList;
    private OnCoffeeClickListener listener;

    public interface OnCoffeeClickListener {
        void onCoffeeClick(Coffee coffee);
    }

    public CoffeeAdapter(List<Coffee> coffeeList, OnCoffeeClickListener listener) {
        this.coffeeList = coffeeList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CoffeeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_coffee, parent, false);
        return new CoffeeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CoffeeViewHolder holder, int position) {
        Coffee coffee = coffeeList.get(position);
        holder.tvName.setText(coffee.getName());

        // Bạn có thể comment 2 dòng dưới lại nếu trong file item_coffee.xml của bạn không có tvCoffeeDesc và tvCoffeePrice
        // holder.tvDescription.setText(coffee.getDescription());
        // holder.tvPrice.setText(String.format("$%.2f", coffee.getPrice()));

        holder.ivImage.setImageResource(coffee.getImageResId());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onCoffeeClick(coffee);
        });
    }

    @Override
    public int getItemCount() { return coffeeList.size(); }

    public static class CoffeeViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvName, tvDescription, tvPrice;

        public CoffeeViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.ivCoffeeImage);
            tvName = itemView.findViewById(R.id.tvCoffeeName);
            // tvDescription = itemView.findViewById(R.id.tvCoffeeDesc);
            // tvPrice = itemView.findViewById(R.id.tvCoffeePrice);
        }
    }
}