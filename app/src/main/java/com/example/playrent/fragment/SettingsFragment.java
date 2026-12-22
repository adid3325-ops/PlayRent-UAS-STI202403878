package com.example.playrent.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.playrent.R;
import com.example.playrent.database.DatabaseHelper;

public class SettingsFragment extends Fragment {

    private DatabaseHelper dbHelper;
    private EditText etRatePs3, etRatePs4, etRatePs5;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        dbHelper = new DatabaseHelper(requireContext());
        etRatePs3 = view.findViewById(R.id.et_rate_ps3);
        etRatePs4 = view.findViewById(R.id.et_rate_ps4);
        etRatePs5 = view.findViewById(R.id.et_rate_ps5);
        Button btnSaveRates = view.findViewById(R.id.btn_save_rates);

        loadCurrentRates();

        btnSaveRates.setOnClickListener(v -> saveRates());

        return view;
    }

    private void loadCurrentRates() {
        etRatePs3.setText(String.valueOf(dbHelper.getHourlyRate("PS3")));
        etRatePs4.setText(String.valueOf(dbHelper.getHourlyRate("PS4")));
        etRatePs5.setText(String.valueOf(dbHelper.getHourlyRate("PS5")));
    }

    private void saveRates() {
        String r3Str = etRatePs3.getText().toString().trim();
        String r4Str = etRatePs4.getText().toString().trim();
        String r5Str = etRatePs5.getText().toString().trim();

        if (r3Str.isEmpty() || r4Str.isEmpty() || r5Str.isEmpty()) {
            Toast.makeText(requireContext(), "Semua tarif harus diisi!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int r3 = Integer.parseInt(r3Str);
            int r4 = Integer.parseInt(r4Str);
            int r5 = Integer.parseInt(r5Str);

            if (r3 <= 0 || r4 <= 0 || r5 <= 0) {
                Toast.makeText(requireContext(), "Tarif harus lebih dari 0!", Toast.LENGTH_SHORT).show();
                return;
            }

            dbHelper.updateHourlyRate("PS3", r3);
            dbHelper.updateHourlyRate("PS4", r4);
            dbHelper.updateHourlyRate("PS5", r5);

            Toast.makeText(requireContext(), "Tarif sewa berhasil diperbarui!", Toast.LENGTH_SHORT).show();
        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), "Format angka tidak valid!", Toast.LENGTH_SHORT).show();
        }
    }
}
