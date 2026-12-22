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
import com.example.playrent.model.PlayStationUnit;

import java.util.List;

public class UnitAdapter extends RecyclerView.Adapter<UnitAdapter.UnitViewHolder> {

    private final Context context;
    private List<PlayStationUnit> unitList;

    public UnitAdapter(Context context, List<PlayStationUnit> unitList) {
        this.context = context;
        this.unitList = unitList;
    }

    public void updateData(List<PlayStationUnit> newList) {
        this.unitList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public UnitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_unit, parent, false);
        return new UnitViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UnitViewHolder holder, int position) {
        PlayStationUnit unit = unitList.get(position);
        holder.tvCode.setText(unit.getUnitCode());

        String fullName = "PlayStation 3";
        if ("PS4".equals(unit.getPsType())) fullName = "PlayStation 4";
        else if ("PS5".equals(unit.getPsType())) fullName = "PlayStation 5";
        holder.tvTypeLabel.setText(fullName);

        if ("Tersedia".equals(unit.getStatus())) {
            holder.tvStatus.setText("Tersedia");
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_available);
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_available));
        } else {
            holder.tvStatus.setText("Digunakan");
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_rented);
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_rented));
        }
    }

    @Override
    public int getItemCount() {
        return unitList.size();
    }

    static class UnitViewHolder extends RecyclerView.ViewHolder {
        TextView tvTypeLabel, tvCode, tvStatus;

        public UnitViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTypeLabel = itemView.findViewById(R.id.tv_unit_type_label);
            tvCode = itemView.findViewById(R.id.tv_unit_code);
            tvStatus = itemView.findViewById(R.id.tv_unit_status);
        }
    }
}
