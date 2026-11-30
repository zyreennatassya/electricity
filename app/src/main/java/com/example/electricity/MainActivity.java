package com.example.electricity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText etUnits;
    SeekBar seekRebate;
    TextView tvRebateValue, tvTotalCharges, tvFinalCost;
    Button btnCalculate, btnSave, btnHistory, btnAbout;
    DataHelper dbHelper;

    int currentUnits;
    int currentRebate;
    double currentTotal;
    double currentFinal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DataHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekRebate = findViewById(R.id.seekRebate);
        tvRebateValue = findViewById(R.id.tvRebateValue);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);
        btnHistory = findViewById(R.id.btnHistory);
        btnAbout = findViewById(R.id.btnAbout);

        seekRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvRebateValue.setText("Rebate: " + progress + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        btnCalculate.setOnClickListener(v -> calculate());

        btnSave.setOnClickListener(v -> saveRecord());

        btnHistory.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, HistoryActivity.class)));

        btnAbout.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AboutActivity.class)));
    }

    private Integer getValidUnits() {
        String input = etUnits.getText().toString().trim();

        if (input.isEmpty()) {
            etUnits.setError("Please enter the number of units used");
            etUnits.requestFocus();
            return null;
        }

        int units;
        try {
            units = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            etUnits.setError("Please enter a valid whole number");
            etUnits.requestFocus();
            return null;
        }

        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 and 1000 kWh");
            etUnits.requestFocus();
            return null;
        }

        return units;
    }

    private boolean calculate() {
        Integer units = getValidUnits();
        if (units == null) {
            Toast.makeText(this, "Please correct the input first", Toast.LENGTH_SHORT).show();
            return false;
        }

        currentUnits = units;
        currentRebate = seekRebate.getProgress();
        currentTotal = BillCalculator.calculateTotalCharges(currentUnits);
        currentFinal = BillCalculator.calculateFinalCost(currentTotal, currentRebate);

        tvTotalCharges.setText(String.format(Locale.US, "Total Charges: RM %.2f", currentTotal));
        tvFinalCost.setText(String.format(Locale.US,
                "Final Cost (after %d%% rebate): RM %.2f", currentRebate, currentFinal));
        return true;
    }

    private void saveRecord() {
        if (!calculate()) {
            return;
        }

        String month = spinnerMonth.getSelectedItem().toString();
        long result = dbHelper.insertBill(month, currentUnits, currentTotal, currentRebate, currentFinal);

        if (result != -1) {
            Toast.makeText(this, "Record for " + month + " saved successfully", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to save record", Toast.LENGTH_SHORT).show();
        }
    }
}