package com.example.playrent.fragment;

import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.playrent.R;
import com.example.playrent.adapter.ActiveRentalAdapter;
import com.example.playrent.database.DatabaseHelper;
import com.example.playrent.model.RentalTransaction;
import com.example.playrent.util.FormatUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class DashboardFragment extends Fragment {

    private DatabaseHelper dbHelper;
    private TextView tvTotalRevenue, tvTotalUnits, tvAvailableUnits,
            tvRentedUnits, tvActiveCount, tvEmptyActive, tvDashboardDate;

    private RecyclerView rvActiveRentals;
    private ActiveRentalAdapter adapter;

    private final Handler timerHandler = new Handler(Looper.getMainLooper());
    private final Set<Integer> notifiedFiveMin = new HashSet<>();
    private final Set<Integer> notifiedExpired = new HashSet<>();

    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isAdded()) return;

            updateDashboardDate();

            if (adapter != null) {
                adapter.notifyDataSetChanged();
                checkTimeWarnings();
            }

            timerHandler.postDelayed(this, 1000);
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);

        dbHelper = new DatabaseHelper(requireContext());

        tvTotalRevenue = view.findViewById(R.id.tv_total_revenue);
        tvTotalUnits = view.findViewById(R.id.tv_total_units);
        tvAvailableUnits = view.findViewById(R.id.tv_available_units);
        tvRentedUnits = view.findViewById(R.id.tv_rented_units);
        tvActiveCount = view.findViewById(R.id.tv_active_rentals_count);
        tvEmptyActive = view.findViewById(R.id.tv_empty_active);
        tvDashboardDate = view.findViewById(R.id.tv_dashboard_date);

        rvActiveRentals = view.findViewById(R.id.rv_active_rentals);

        rvActiveRentals.setLayoutManager(new LinearLayoutManager(requireContext()));

        updateDashboardDate();
        loadDashboardData();
        android.widget.Button btnAi = new android.widget.Button(requireContext());
        btnAi.setText("✨ Tanya Asisten AI");
        btnAi.setOnClickListener(v ->
                com.example.playrent.util.AiAssistant.show(requireContext(), dbHelper));
        ViewGroup parent = (ViewGroup) tvDashboardDate.getParent();
        parent.addView(btnAi, parent.indexOfChild(tvDashboardDate) + 1);

        return view;
    }

    private void updateDashboardDate() {
        if (tvDashboardDate == null) return;

        Locale indonesia = new Locale("id", "ID");

        SimpleDateFormat dateFormat =
                new SimpleDateFormat("EEEE, dd MMMM yyyy", indonesia);

        String currentDate = dateFormat.format(new Date());

        tvDashboardDate.setText(currentDate);
    }

    private void loadDashboardData() {
        int totalUnits = dbHelper.getUnitCountByStatus(null);
        int availableUnits = dbHelper.getUnitCountByStatus("Tersedia");
        int rentedUnits = dbHelper.getUnitCountByStatus("Digunakan");
        int totalRevenue = dbHelper.getTotalRevenue();

        List<RentalTransaction> activeRentals = dbHelper.getActiveRentals();

        tvTotalUnits.setText(String.valueOf(totalUnits));
        tvAvailableUnits.setText(String.valueOf(availableUnits));
        tvRentedUnits.setText(String.valueOf(rentedUnits));
        tvActiveCount.setText(String.valueOf(activeRentals.size()));
        tvTotalRevenue.setText(FormatUtils.formatRupiah(totalRevenue));

        if (activeRentals.isEmpty()) {
            tvEmptyActive.setVisibility(View.VISIBLE);
            rvActiveRentals.setVisibility(View.GONE);
        } else {
            tvEmptyActive.setVisibility(View.GONE);
            rvActiveRentals.setVisibility(View.VISIBLE);
        }

        if (adapter == null) {
            adapter = new ActiveRentalAdapter(
                    requireContext(),
                    activeRentals,
                    this::confirmReturnUnit
            );
            rvActiveRentals.setAdapter(adapter);
        } else {
            adapter.updateData(activeRentals);
        }
    }

    private void checkTimeWarnings() {
        List<RentalTransaction> activeList = dbHelper.getActiveRentals();
        long now = System.currentTimeMillis();

        for (RentalTransaction item : activeList) {
            long remaining = item.getEndTimeMillis() - now;

            if (remaining <= 0 && !notifiedExpired.contains(item.getId())) {
                notifiedExpired.add(item.getId());

                if (isAdded()) {
                    Toast.makeText(requireContext(),
                            "WAKTU HABIS: Unit " + item.getUnitCode()
                                    + " (" + item.getCustomerName()
                                    + ") telah selesai!",
                            Toast.LENGTH_LONG).show();
                }

            } else if (remaining > 0
                    && remaining <= 5 * 60 * 1000
                    && !notifiedFiveMin.contains(item.getId())) {

                notifiedFiveMin.add(item.getId());

                if (isAdded()) {
                    Toast.makeText(requireContext(),
                            "PERINGATAN: Unit " + item.getUnitCode()
                                    + " tersisa kurang dari 5 menit!",
                            Toast.LENGTH_LONG).show();
                }
            }
        }
    }

    private void confirmReturnUnit(RentalTransaction transaction) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Konfirmasi Pengembalian")
                .setMessage("Kembalikan unit " + transaction.getUnitCode()
                        + " atas nama " + transaction.getCustomerName() + "?")
                .setPositiveButton("Ya, Kembalikan", (dialog, which) -> {
                    dbHelper.returnUnit(transaction.getId(), transaction.getUnitCode());

                    Toast.makeText(requireContext(),
                            "Unit " + transaction.getUnitCode()
                                    + " berhasil dikembalikan & tersedia kembali.",
                            Toast.LENGTH_SHORT).show();

                    loadDashboardData();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadDashboardData();
        updateDashboardDate();
        timerHandler.removeCallbacks(timerRunnable);
        timerHandler.post(timerRunnable);
    }

    @Override
    public void onPause() {
        super.onPause();
        timerHandler.removeCallbacks(timerRunnable);
    }
}