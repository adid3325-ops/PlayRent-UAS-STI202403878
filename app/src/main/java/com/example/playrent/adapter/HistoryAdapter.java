package com.example.playrent.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.playrent.R;
import com.example.playrent.model.RentalTransaction;
import com.example.playrent.util.FormatUtils;

import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    private final Context context;
    private List<RentalTransaction> historyList;

    public HistoryAdapter(Context context, List<RentalTransaction> historyList) {
        this.context = context;
        this.historyList = historyList;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_history, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        RentalTransaction item = historyList.get(position);
        holder.tvUnitService.setText(item.getUnitCode() + " • " + item.getServiceType());
        holder.tvCustomer.setText("Pelanggan: " + item.getCustomerName());

        String timeInfo = FormatUtils.formatDateTime(item.getStartTimeMillis()) +
                " - " + FormatUtils.formatTimeOnly(item.getEndTimeMillis()) +
                " (" + item.getDurationHours() + " Jam)";
        holder.tvTime.setText(timeInfo);
        holder.tvTotal.setText("Total: " + FormatUtils.formatRupiah(item.getTotalCost()));

        holder.tvStatus.setText(item.getStatus());
        if ("Selesai".equals(item.getStatus())) {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_available);
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_available));
        } else {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_rented);
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_rented));
        }
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    static class HistoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvUnitService, tvStatus, tvCustomer, tvTime, tvTotal;

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUnitService = itemView.findViewById(R.id.tv_hist_unit_service);
            tvStatus = itemView.findViewById(R.id.tv_hist_status);
            tvCustomer = itemView.findViewById(R.id.tv_hist_customer);
            tvTime = itemView.findViewById(R.id.tv_hist_time);
            tvTotal = itemView.findViewById(R.id.tv_hist_total);
        }
    }
}
