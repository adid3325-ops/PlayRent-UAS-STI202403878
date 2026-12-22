package com.example.playrent.fragment;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.playrent.MainActivity;
import com.example.playrent.R;
import com.example.playrent.database.DatabaseHelper;
import com.example.playrent.util.FormatUtils;

import java.util.List;

public class RentFragment extends Fragment {

    private DatabaseHelper dbHelper;
    private RadioGroup rgServiceType;
    private Spinner spinnerPsType, spinnerUnitNumber;
    private EditText etCustomerName, etDurationHours;
    private TextView tvPreviewTime, tvPreviewRate, tvPreviewTotalCost;
    private Button btnStartRental;

    private final String[] psTypes = {"PS3", "PS4", "PS5"};
    private List<String> availableUnits;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_rent, container, false);

        dbHelper = new DatabaseHelper(requireContext());
        rgServiceType = view.findViewById(R.id.rg_service_type);
        spinnerPsType = view.findViewById(R.id.spinner_ps_type);
        spinnerUnitNumber = view.findViewById(R.id.spinner_unit_number);
        etCustomerName = view.findViewById(R.id.et_customer_name);
        etDurationHours = view.findViewById(R.id.et_duration_hours);
        tvPreviewTime = view.findViewById(R.id.tv_preview_time);
        tvPreviewRate = view.findViewById(R.id.tv_preview_rate);
        tvPreviewTotalCost = view.findViewById(R.id.tv_preview_total_cost);
        btnStartRental = view.findViewById(R.id.btn_start_rental);

        setupPsTypeSpinner();
        setupListeners();

        return view;
    }

    private void setupPsTypeSpinner() {
        ArrayAdapter<String> psAdapter = new ArrayAdapter<>(
                requireContext(),
                R.layout.spinner_item_dark,
                psTypes
        );
        psAdapter.setDropDownViewResource(R.layout.spinner_dropdown_dark);
        spinnerPsType.setAdapter(psAdapter);

        spinnerPsType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadAvailableUnits(psTypes[position]);
                updateCalculationPreview();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void loadAvailableUnits(String psType) {
        availableUnits = dbHelper.getAvailableUnitCodesByType(psType);
        if (availableUnits.isEmpty()) {
            availableUnits.add("Semua unit " + psType + " sedang digunakan");
        }
        ArrayAdapter<String> unitAdapter = new ArrayAdapter<>(
                requireContext(),
                R.layout.spinner_item_dark,
                availableUnits
        );
        unitAdapter.setDropDownViewResource(R.layout.spinner_dropdown_dark);
        spinnerUnitNumber.setAdapter(unitAdapter);
    }

    private void setupListeners() {
        etDurationHours.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateCalculationPreview();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnStartRental.setOnClickListener(v -> processStartRental());
    }

    private void updateCalculationPreview() {
        String selectedPs = psTypes[spinnerPsType.getSelectedItemPosition()];
        int hourlyRate = dbHelper.getHourlyRate(selectedPs);
        tvPreviewRate.setText("Tarif per Jam: " + FormatUtils.formatRupiah(hourlyRate));

        String durationStr = etDurationHours.getText().toString().trim();
        if (durationStr.isEmpty()) {
            tvPreviewTime.setText("Waktu: - s/d -");
            tvPreviewTotalCost.setText("Total Biaya: Rp 0");
            return;
        }

        int hours;
        try {
            hours = Integer.parseInt(durationStr);
        } catch (NumberFormatException e) {
            hours = 0;
        }

        if (hours <= 0) {
            tvPreviewTime.setText("Waktu: - s/d -");
            tvPreviewTotalCost.setText("Total Biaya: Rp 0");
            return;
        }

        long now = System.currentTimeMillis();
        long end = now + (hours * 3600L * 1000L);
        int totalCost = hourlyRate * hours;

        tvPreviewTime.setText("Waktu: " + FormatUtils.formatTimeOnly(now) + " s/d " + FormatUtils.formatTimeOnly(end));
        tvPreviewTotalCost.setText("Total Biaya: " + FormatUtils.formatRupiah(totalCost));
    }

    private void processStartRental() {
        String customerName = etCustomerName.getText().toString().trim();
        String durationStr = etDurationHours.getText().toString().trim();
        String selectedPs = psTypes[spinnerPsType.getSelectedItemPosition()];
        String selectedUnit = spinnerUnitNumber.getSelectedItem().toString();

        if (selectedUnit.startsWith("Semua unit")) {
            Toast.makeText(requireContext(), "Tidak ada unit " + selectedPs + " yang tersedia!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (customerName.isEmpty()) {
            etCustomerName.setError("Nama pelanggan wajib diisi");
            etCustomerName.requestFocus();
            return;
        }

        if (durationStr.isEmpty()) {
            etDurationHours.setError("Durasi sewa wajib diisi");
            etDurationHours.requestFocus();
            return;
        }

        int hours;
        try {
            hours = Integer.parseInt(durationStr);
        } catch (NumberFormatException e) {
            hours = 0;
        }

        if (hours <= 0) {
            etDurationHours.setError("Durasi minimal 1 jam");
            etDurationHours.requestFocus();
            return;
        }

        int checkedId = rgServiceType.getCheckedRadioButtonId();
        RadioButton rbSelected = requireView().findViewById(checkedId);
        String serviceType = rbSelected.getText().toString();

        int hourlyRate = dbHelper.getHourlyRate(selectedPs);
        int totalCost = hourlyRate * hours;
        long startTime = System.currentTimeMillis();
        long endTime = startTime + (hours * 3600L * 1000L);

        boolean success = dbHelper.startRental(
                customerName, selectedUnit, selectedPs, serviceType,
                hours, startTime, endTime, totalCost
        );

        if (success) {
            Toast.makeText(requireContext(), "Penyewaan " + selectedUnit + " dimulai!", Toast.LENGTH_SHORT).show();
            etCustomerName.setText("");
            etDurationHours.setText("");
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToDashboard();
            }
        } else {
            Toast.makeText(requireContext(), "Gagal memulai penyewaan.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (spinnerPsType != null) {
            String currentPs = psTypes[spinnerPsType.getSelectedItemPosition()];
            loadAvailableUnits(currentPs);
            updateCalculationPreview();
        }
    }
}
