package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.models.RewardHistoryModel;

import java.util.List;

public class RewardHistoryAdapter extends RecyclerView.Adapter<RewardHistoryAdapter.ViewHolder> {

    private List<RewardHistoryModel> historyList;

    public RewardHistoryAdapter(List<RewardHistoryModel> historyList) {
        this.historyList = historyList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Trỏ tới file layout từng item của bạn
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_reward_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RewardHistoryModel item = historyList.get(position);

        // Đổ dữ liệu từ Model lên Giao diện
        holder.tvName.setText(item.getName());
        holder.tvDate.setText(item.getDate());
        holder.tvPoints.setText(item.getPoints());
    }

    @Override
    public int getItemCount() {
        return historyList != null ? historyList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDate, tvPoints;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            // Ánh xạ ID chuẩn xác theo file XML bạn vừa cung cấp
            tvName = itemView.findViewById(R.id.tvRewardName);
            tvDate = itemView.findViewById(R.id.tvRewardDate);
            tvPoints = itemView.findViewById(R.id.tvRewardPoints);
        }
    }
}