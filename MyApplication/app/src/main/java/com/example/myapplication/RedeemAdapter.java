package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.models.RedeemItem;
import com.google.android.material.button.MaterialButton;
import java.util.List;

public class RedeemAdapter extends RecyclerView.Adapter<RedeemAdapter.RedeemViewHolder> {

    private List<RedeemItem> itemList;
    private OnRedeemClickListener listener;

    public interface OnRedeemClickListener {
        void onRedeemClick(RedeemItem item);
    }

    public RedeemAdapter(List<RedeemItem> itemList, OnRedeemClickListener listener) {
        this.itemList = itemList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RedeemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_redeem, parent, false);
        return new RedeemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RedeemViewHolder holder, int position) {
        RedeemItem item = itemList.get(position);
        holder.tvName.setText(item.getName());
        holder.tvValidity.setText(item.getValidity());
        holder.btnRedeemPts.setText(item.getPointsRequired() + " pts");
        // holder.ivProduct.setImageResource(item.getImageRes());

        holder.btnRedeemPts.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRedeemClick(item);
            }
        });
    }

    @Override
    public int getItemCount() { return itemList.size(); }

    public static class RedeemViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProduct;
        TextView tvName, tvValidity;
        MaterialButton btnRedeemPts;

        public RedeemViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProduct = itemView.findViewById(R.id.ivProduct);
            tvName = itemView.findViewById(R.id.tvName);
            tvValidity = itemView.findViewById(R.id.tvValidity);
            btnRedeemPts = itemView.findViewById(R.id.btnRedeemPts);
        }
    }
}