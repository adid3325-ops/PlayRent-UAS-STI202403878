package com.example.playrent.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.playrent.R;
import com.example.playrent.model.RentalTransaction;
import com.example.playrent.util.FormatUtils;

import java.util.List;

public class ActiveRentalAdapter extends RecyclerView.Adapter<ActiveRentalAdapter.RentalViewHolder> {

    public interface OnReturnClickListener {
        void onReturnClick(RentalTransaction transaction);
    }

    private final Context context;
    private List<RentalTransaction> activeList;
    private final OnReturnClickListener listener;

    public ActiveRentalAdapter(Context context, List<RentalTransaction> activeList, OnReturnClickListener listener) {
        this.context = context;
        this.activeList = activeList;
        this.listener = listener;
    }

    public void updateData(List<RentalTransaction> newList) {
        this.activeList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RentalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_active_rental, parent, false);
        return new RentalViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RentalViewHolder holder, int position) {
        RentalTransaction item = activeList.get(position);
        holder.tvUnitCode.setText(item.getUnitCode() + " • " + item.getServiceType());
        holder.tvCustomerName.setText("Pelanggan: " + item.getCustomerName());

        String timeRange = "Mulai: " + FormatUtils.formatTimeOnly(item.getStartTimeMillis()) +
                " • Selesai: " + FormatUtils.formatTimeOnly(item.getEndTimeMillis()) +
                " (" + item.getDurationHours() + " Jam)";
        holder.tvTimeRange.setText(timeRange);
        holder.tvTotalCost.setText(FormatUtils.formatRupiah(item.getTotalCost()));

        long remaining = item.getEndTimeMillis() - System.currentTimeMillis();
        holder.tvTimer.setText(FormatUtils.formatCountdown(remaining));

        if (remaining <= 0) {
            holder.tvTimer.setBackgroundResource(R.drawable.bg_badge_warning);
            holder.tvTimer.setTextColor(ContextCompat.getColor(context, R.color.status_warning));
        } else if (remaining <= 5 * 60 * 1000) {
            holder.tvTimer.setBackgroundResource(R.drawable.bg_badge_warning);
            holder.tvTimer.setTextColor(ContextCompat.getColor(context, R.color.status_warning));
            holder.tvTimer.setText(FormatUtils.formatCountdown(remaining) + " (HAMPIR HABIS)");
        } else {
            holder.tvTimer.setBackgroundResource(R.drawable.bg_badge_rented);
            holder.tvTimer.setTextColor(ContextCompat.getColor(context, R.color.status_rented));
        }

        holder.btnReturn.setOnClickListener(v -> listener.onReturnClick(item));
    }

    @Override
    public int getItemCount() {
        return activeList.size();
    }

    static class RentalViewHolder extends RecyclerView.ViewHolder {
        TextView tvUnitCode, tvTimer, tvCustomerName, tvTimeRange, tvTotalCost;
        Button btnReturn;

        public RentalViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUnitCode = itemView.findViewById(R.id.tv_item_unit_code);
            tvTimer = itemView.findViewById(R.id.tv_item_timer);
            tvCustomerName = itemView.findViewById(R.id.tv_item_customer_name);
            tvTimeRange = itemView.findViewById(R.id.tv_item_time_range);
            tvTotalCost = itemView.findViewById(R.id.tv_item_total_cost);
            btnReturn = itemView.findViewById(R.id.btn_return_unit);
        }
    }
}
