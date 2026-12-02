
package com.example.electricitybillestimator;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class BillDetailsActivity extends AppCompatActivity {

    private TextView tvDetailMonth, tvDetailUnits;
    private TextView tvDetailTotal, tvDetailRebate, tvDetailFinal;

    private Button btnEditBill, btnDeleteBill, btnBackToRecords;

    private DatabaseHelper databaseHelper;
    private int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_details);

        databaseHelper = new DatabaseHelper(this);

        tvDetailMonth = findViewById(R.id.tvDetailMonth);
        tvDetailUnits = findViewById(R.id.tvDetailUnits);
        tvDetailTotal = findViewById(R.id.tvDetailTotal);
        tvDetailRebate = findViewById(R.id.tvDetailRebate);
        tvDetailFinal = findViewById(R.id.tvDetailFinal);

        btnEditBill = findViewById(R.id.btnEditBill);
        btnDeleteBill = findViewById(R.id.btnDeleteBill);
        btnBackToRecords = findViewById(R.id.btnBackToRecords);

        billId = getIntent().getIntExtra("BILL_ID", -1);

        if (billId == -1) {
            Toast.makeText(this, "Bill record not found",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadBillDetails();

        btnBackToRecords.setOnClickListener(v -> finish());

        btnEditBill.setOnClickListener(v -> showEditDialog());

        btnDeleteBill.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Delete Bill")
                    .setMessage("Are you sure you want to delete this bill?")
                    .setPositiveButton("Delete", (dialog, which) -> {

                        boolean deleted = databaseHelper.deleteBill(billId);

                        if (deleted) {
                            Toast.makeText(this, "Bill deleted successfully",
                                    Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(this, "Unable to delete bill",
                                    Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void loadBillDetails() {

        Cursor cursor = databaseHelper.getAllBills();

        if (cursor != null) {
            try {
                while (cursor.moveToNext()) {

                    int id = cursor.getInt(
                            cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID));

                    if (id == billId) {

                        String month = cursor.getString(
                                cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MONTH));

                        int units = cursor.getInt(
                                cursor.getColumnIndexOrThrow(DatabaseHelper.COL_UNITS));

                        double total = cursor.getDouble(
                                cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TOTAL));

                        int rebate = cursor.getInt(
                                cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REBATE));

                        double finalCost = cursor.getDouble(
                                cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FINAL));

                        tvDetailMonth.setText(month);
                        tvDetailUnits.setText(units + " kWh");
                        tvDetailTotal.setText(String.format(Locale.US,
                                "RM %.2f", total));
                        tvDetailRebate.setText(rebate + "%");
                        tvDetailFinal.setText(String.format(Locale.US,
                                "RM %.2f", finalCost));

                        return;
                    }
                }

                Toast.makeText(this, "Bill record not found",
                        Toast.LENGTH_SHORT).show();
                finish();

            } finally {
                cursor.close();
            }
        }
    }

    private void showEditDialog() {

        Cursor cursor = databaseHelper.getAllBills();

        if (cursor == null) return;

        String month = "";
        int units = 0;
        int rebate = 0;

        try {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID));

                if (id == billId) {
                    month = cursor.getString(
                            cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MONTH));

                    units = cursor.getInt(
                            cursor.getColumnIndexOrThrow(DatabaseHelper.COL_UNITS));

                    rebate = cursor.getInt(
                            cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REBATE));
                    break;
                }
            }
        } finally {
            cursor.close();
        }

        EditText inputMonth = new EditText(this);
        inputMonth.setHint("Enter month");
        inputMonth.setText(month);

        EditText inputUnits = new EditText(this);
        inputUnits.setHint("Usage in kWh");
        inputUnits.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER);
        inputUnits.setText(String.valueOf(units));

        EditText inputRebate = new EditText(this);
        inputRebate.setHint("Rebate (0 - 5%)");
        inputRebate.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER);
        inputRebate.setText(String.valueOf(rebate));

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 10);

        layout.addView(inputMonth);
        layout.addView(inputUnits);
        layout.addView(inputRebate);

        new AlertDialog.Builder(this)
                .setTitle("Edit Electricity Bill")
                .setView(layout)
                .setPositiveButton("Update", (dialog, which) -> {

                    String updatedMonth =
                            inputMonth.getText().toString().trim();

                    try {
                        int updatedUnits = Integer.parseInt(
                                inputUnits.getText().toString().trim());

                        int updatedRebate = Integer.parseInt(
                                inputRebate.getText().toString().trim());

                        if (updatedMonth.isEmpty() ||
                                updatedUnits < 1 ||
                                updatedUnits > 1000 ||
                                updatedRebate < 0 ||
                                updatedRebate > 5) {

                            Toast.makeText(this,
                                    "Please enter valid details!",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        double totalCharges =
                                calculateTotalCharges(updatedUnits);

                        double finalCost = totalCharges -
                                (totalCharges * updatedRebate / 100.0);

                        boolean updated = databaseHelper.updateBill(
                                billId,
                                updatedMonth,
                                updatedUnits,
                                totalCharges,
                                updatedRebate,
                                finalCost
                        );

                        if (updated) {
                            Toast.makeText(this,
                                    "Bill updated successfully!",
                                    Toast.LENGTH_SHORT).show();

                            loadBillDetails();

                        } else {
                            Toast.makeText(this,
                                    "Failed to update bill!",
                                    Toast.LENGTH_SHORT).show();
                        }

                    } catch (NumberFormatException e) {
                        Toast.makeText(this,
                                "Please enter valid numbers!",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private double calculateTotalCharges(int units) {

        double total = 0;
        int remainingUnits = units;

        int block = Math.min(remainingUnits, 200);
        total += block * 0.218;
        remainingUnits -= block;

        block = Math.min(remainingUnits, 100);
        total += block * 0.334;
        remainingUnits -= block;

        block = Math.min(remainingUnits, 300);
        total += block * 0.516;
        remainingUnits -= block;

        if (remainingUnits > 0) {
            total += remainingUnits * 0.546;
        }

        return total;
    }
}
