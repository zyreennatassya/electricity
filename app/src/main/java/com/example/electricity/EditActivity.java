package com.example.electricity;

import android.database.Cursor;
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

public class EditActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText etUnits;
    SeekBar seekRebate;
    TextView tvRebateValue;
    Button btnUpdate, btnCancel;
    DataHelper dbHelper;
    int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DataHelper(this);
        billId = getIntent().getIntExtra("id", -1);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekRebate = findViewById(R.id.seekRebate);
        tvRebateValue = findViewById(R.id.tvRebateValue);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnCancel = findViewById(R.id.btnCancel);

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

        loadData();

        btnUpdate.setOnClickListener(v -> updateRecord());

        btnCancel.setOnClickListener(v -> finish());
    }

    private void loadData() {
        Cursor cursor = dbHelper.getBill(billId);
        if (cursor.moveToFirst()) {
            String month = cursor.getString(cursor.getColumnIndexOrThrow("month"));
            int units = cursor.getInt(cursor.getColumnIndexOrThrow("units"));
            double rebate = cursor.getDouble(cursor.getColumnIndexOrThrow("rebate"));

            String[] months = getResources().getStringArray(R.array.months);
            for (int i = 0; i < months.length; i++) {
                if (months[i].equals(month)) {
                    spinnerMonth.setSelection(i);
                    break;
                }
            }

            etUnits.setText(String.valueOf(units));
            seekRebate.setProgress((int) Math.round(rebate));
            tvRebateValue.setText("Rebate: " + (int) Math.round(rebate) + "%");
        } else {
            Toast.makeText(this, "Record not found", Toast.LENGTH_SHORT).show();
            finish();
        }
        cursor.close();
    }

    private void updateRecord() {
        String input = etUnits.getText().toString().trim();

        if (input.isEmpty()) {
            etUnits.setError("Please enter the number of units used");
            etUnits.requestFocus();
            return;
        }

        int units;
        try {
            units = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            etUnits.setError("Please enter a valid whole number");
            etUnits.requestFocus();
            return;
        }

        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 and 1000 kWh");
            etUnits.requestFocus();
            return;
        }

        String month = spinnerMonth.getSelectedItem().toString();
        int rebate = seekRebate.getProgress();
        double total = BillCalculator.calculateTotalCharges(units);
        double finalCost = BillCalculator.calculateFinalCost(total, rebate);

        dbHelper.updateBill(billId, month, units, total, rebate, finalCost);

        Toast.makeText(this, String.format(Locale.US,
                "Record updated. New final cost: RM %.2f", finalCost), Toast.LENGTH_LONG).show();
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}