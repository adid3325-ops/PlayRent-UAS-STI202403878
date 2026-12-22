package com.example.playrent.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.playrent.R;
import com.example.playrent.adapter.HistoryAdapter;
import com.example.playrent.database.DatabaseHelper;
import com.example.playrent.model.RentalTransaction;

import java.util.List;

public class HistoryFragment extends Fragment {

    private DatabaseHelper dbHelper;
    private RecyclerView rvHistory;
    private TextView tvEmptyHistory;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);

        dbHelper = new DatabaseHelper(requireContext());
        rvHistory = view.findViewById(R.id.rv_history);
        tvEmptyHistory = view.findViewById(R.id.tv_empty_history);

        rvHistory.setLayoutManager(new LinearLayoutManager(requireContext()));
        loadHistory();

        return view;
    }

    private void loadHistory() {
        List<RentalTransaction> list = dbHelper.getAllTransactions();
        if (list.isEmpty()) {
            tvEmptyHistory.setVisibility(View.VISIBLE);
            rvHistory.setVisibility(View.GONE);
        } else {
            tvEmptyHistory.setVisibility(View.GONE);
            rvHistory.setVisibility(View.VISIBLE);
            rvHistory.setAdapter(new HistoryAdapter(requireContext(), list));
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadHistory();
    }
}
