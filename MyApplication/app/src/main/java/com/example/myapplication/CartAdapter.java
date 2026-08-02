package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.models.CartItem;
import com.example.myapplication.models.OrderModel;

import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private List<CartItem> cartList;

    public CartAdapter(List<CartItem> cartList) {
        this.cartList = cartList;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem item = cartList.get(position);
        holder.tvItemName.setText(item.getName());
        holder.tvItemOptions.setText(item.getOptions());
        holder.tvItemPrice.setText(item.getPrice());
        holder.tvItemQty.setText("x " + item.getQuantity());
        holder.ivItemImage.setImageResource(item.getImageResId());
    }

    @Override
    public int getItemCount() {
        return cartList.size();
    }

    public static class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView ivItemImage;
        TextView tvItemName, tvItemOptions, tvItemQty, tvItemPrice;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            ivItemImage = itemView.findViewById(R.id.ivItemImage);
            tvItemName = itemView.findViewById(R.id.tvItemName);
            tvItemOptions = itemView.findViewById(R.id.tvItemOptions);
            tvItemQty = itemView.findViewById(R.id.tvItemQty);
            tvItemPrice = itemView.findViewById(R.id.tvItemPrice);
        }
    }

    public static class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

        private List<OrderModel> orderList;

        public OrderAdapter(List<OrderModel> orderList) {
            this.orderList = orderList;
        }

        public void updateData(List<OrderModel> newList) {
            this.orderList = newList;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false);
            return new OrderViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
            OrderModel order = orderList.get(position);
            holder.tvDate.setText(order.getDate());
            holder.tvPrice.setText(order.getPrice());
            holder.tvName.setText(order.getName());
            holder.tvAddress.setText(order.getAddress());
        }

        @Override
        public int getItemCount() {
            return orderList.size();
        }

        public static class OrderViewHolder extends RecyclerView.ViewHolder {
            TextView tvDate, tvPrice, tvName, tvAddress;

            public OrderViewHolder(@NonNull View itemView) {
                super(itemView);
                tvDate = itemView.findViewById(R.id.tvOrderDate);
                tvPrice = itemView.findViewById(R.id.tvOrderPrice);
                tvName = itemView.findViewById(R.id.tvOrderName);
                tvAddress = itemView.findViewById(R.id.tvOrderAddress);
            }
        }
    }
}