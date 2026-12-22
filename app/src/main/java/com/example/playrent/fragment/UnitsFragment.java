package com.example.playrent.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.playrent.R;
import com.example.playrent.adapter.UnitAdapter;
import com.example.playrent.database.DatabaseHelper;

public class UnitsFragment extends Fragment {

    private DatabaseHelper dbHelper;
    private UnitAdapter adapter;
    private Button btnAll, btnPs3, btnPs4, btnPs5;
    private String currentFilter = "ALL";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_units, container, false);

        dbHelper = new DatabaseHelper(requireContext());
        RecyclerView rvUnits = view.findViewById(R.id.rv_units);
        btnAll = view.findViewById(R.id.btn_filter_all);
        btnPs3 = view.findViewById(R.id.btn_filter_ps3);
        btnPs4 = view.findViewById(R.id.btn_filter_ps4);
        btnPs5 = view.findViewById(R.id.btn_filter_ps5);

        rvUnits.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        adapter = new UnitAdapter(requireContext(), dbHelper.getAllUnits("ALL"));
        rvUnits.setAdapter(adapter);

        btnAll.setOnClickListener(v -> applyFilter("ALL"));
        btnPs3.setOnClickListener(v -> applyFilter("PS3"));
        btnPs4.setOnClickListener(v -> applyFilter("PS4"));
        btnPs5.setOnClickListener(v -> applyFilter("PS5"));

        return view;
    }

    private void applyFilter(String filter) {
        currentFilter = filter;
        adapter.updateData(dbHelper.getAllUnits(filter));
        updateButtonStyles();
    }

    private void updateButtonStyles() {
        resetButton(btnAll);
        resetButton(btnPs3);
        resetButton(btnPs4);
        resetButton(btnPs5);

        Button activeBtn = btnAll;
        if ("PS3".equals(currentFilter)) activeBtn = btnPs3;
        else if ("PS4".equals(currentFilter)) activeBtn = btnPs4;
        else if ("PS5".equals(currentFilter)) activeBtn = btnPs5;

        activeBtn.setBackgroundResource(R.drawable.bg_button_purple);
        activeBtn.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_white));
    }

    private void resetButton(Button btn) {
        btn.setBackgroundResource(R.drawable.bg_card_navy);
        btn.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_gray_light));
    }

    @Override
    public void onResume() {
        super.onResume();
        if (adapter != null) {
            adapter.updateData(dbHelper.getAllUnits(currentFilter));
        }
    }
}
