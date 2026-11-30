package com.example.electricity;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    TextView tvMonth, tvUnits, tvTotal, tvRebate, tvFinal;
    Button btnEdit, btnDelete, btnBack;
    DataHelper dbHelper;
    int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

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

        tvMonth = findViewById(R.id.tvMonth);
        tvUnits = findViewById(R.id.tvUnits);
        tvTotal = findViewById(R.id.tvTotal);
        tvRebate = findViewById(R.id.tvRebate);
        tvFinal = findViewById(R.id.tvFinal);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        btnBack = findViewById(R.id.btnBack);

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(DetailActivity.this, EditActivity.class);
            intent.putExtra("id", billId);
            startActivity(intent);
        });

        btnDelete.setOnClickListener(v -> confirmDelete());

        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        Cursor cursor = dbHelper.getBill(billId);
        if (cursor.moveToFirst()) {
            tvMonth.setText(cursor.getString(cursor.getColumnIndexOrThrow("month")));
            tvUnits.setText(cursor.getInt(cursor.getColumnIndexOrThrow("units")) + " kWh");
            tvTotal.setText(String.format(Locale.US, "RM %.2f",
                    cursor.getDouble(cursor.getColumnIndexOrThrow("total_charges"))));
            tvRebate.setText(String.format(Locale.US, "%.0f%%",
                    cursor.getDouble(cursor.getColumnIndexOrThrow("rebate"))));
            tvFinal.setText(String.format(Locale.US, "RM %.2f",
                    cursor.getDouble(cursor.getColumnIndexOrThrow("final_cost"))));
        } else {
            Toast.makeText(this, "Record not found", Toast.LENGTH_SHORT).show();
            finish();
        }
        cursor.close();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage("Are you sure you want to delete this record?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteBill(billId);
                    Toast.makeText(this, "Record deleted successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}