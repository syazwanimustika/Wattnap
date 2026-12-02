
package com.example.electricitybillestimator;

import android.os.Bundle;
import android.content.Intent;
import android.widget.ArrayAdapter;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    SeekBar seekBarRebate;
    TextView tvRebate, tvTotalCharges, tvFinalCost;
    EditText etUnits;

    Button btnCalculate;
    Button btnClear;
    Button btnViewRecords;
    Button btnAbout;

    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // Apply saved Light Mode or Dark Mode
        ThemeHelper.applySavedTheme(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        // Connect XML components
        spinnerMonth = findViewById(R.id.spinnerMonth);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        tvRebate = findViewById(R.id.tvRebate);
        etUnits = findViewById(R.id.etUnits);

        btnCalculate = findViewById(R.id.btnCalculate);
        btnClear = findViewById(R.id.btnClear);
        btnViewRecords = findViewById(R.id.btnViewRecords);
        btnAbout = findViewById(R.id.btnAbout);

        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);

        // Month list
        String[] months = {
                "January", "February", "March",
                "April", "May", "June",
                "July", "August", "September",
                "October", "November", "December"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(adapter);

        // Rebate SeekBar
        seekBarRebate.setMax(5);

        seekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress, boolean fromUser) {

                        tvRebate.setText("Rebate: " + progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });

        // Calculate button
        btnCalculate.setOnClickListener(v -> {

            String unitsText = etUnits.getText().toString().trim();

            // Check empty input
            if (unitsText.isEmpty()) {

                etUnits.setError("Please enter electricity usage.");
                etUnits.requestFocus();

                Toast.makeText(this,
                        "Electricity usage is required!",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            int units;

            try {
                units = Integer.parseInt(unitsText);

            } catch (NumberFormatException e) {

                etUnits.setError("Please enter a valid number.");
                etUnits.requestFocus();
                return;
            }

            // Validate usage range
            if (units < 1 || units > 1000) {

                etUnits.setError(
                        "Usage must be between 1 and 1000 kWh."
                );

                etUnits.requestFocus();

                Toast.makeText(this,
                        "Please enter a value between 1 and 1000 kWh.",
                        Toast.LENGTH_LONG).show();
                return;
            }

            etUnits.setError(null);

            // Calculate total charges based on blocks
            double totalCharges = 0;
            int remainingUnits = units;

            if (remainingUnits > 0) {
                int block = Math.min(remainingUnits, 200);
                totalCharges += block * 0.218;
                remainingUnits -= block;
            }

            if (remainingUnits > 0) {
                int block = Math.min(remainingUnits, 100);
                totalCharges += block * 0.334;
                remainingUnits -= block;
            }

            if (remainingUnits > 0) {
                int block = Math.min(remainingUnits, 300);
                totalCharges += block * 0.516;
                remainingUnits -= block;
            }

            if (remainingUnits > 0) {
                totalCharges += remainingUnits * 0.546;
            }

            // Calculate rebate
            int rebate = seekBarRebate.getProgress();

            double finalCost = totalCharges -
                    (totalCharges * rebate / 100.0);

            // Display results
            tvTotalCharges.setText(
                    String.format(Locale.getDefault(),
                            "Total Charges: RM %.2f", totalCharges));

            tvFinalCost.setText(
                    String.format(Locale.getDefault(),
                            "Final Cost: RM %.2f", finalCost));

            // Save bill record into SQLite database
            String selectedMonth =
                    spinnerMonth.getSelectedItem().toString();

            boolean isSaved = dbHelper.insertBill(
                    selectedMonth,
                    units,
                    totalCharges,
                    rebate,
                    finalCost
            );

            if (isSaved) {

                Toast.makeText(this,
                        "Calculation completed! Bill saved successfully.",
                        Toast.LENGTH_LONG).show();

            } else {

                Toast.makeText(this,
                        "Calculation completed, but failed to save bill.",
                        Toast.LENGTH_LONG).show();
            }
        });

        // Clear button
        btnClear.setOnClickListener(v -> {

            // Clear electricity usage
            etUnits.setText("");
            etUnits.setError(null);

            // Reset month to January
            spinnerMonth.setSelection(0);

            // Reset rebate to 0%
            seekBarRebate.setProgress(0);
            tvRebate.setText("Rebate: 0%");

            // Reset bill summary
            tvTotalCharges.setText("Total Charges: RM 0.00");
            tvFinalCost.setText("Final Cost: RM 0.00");

            // Show notification
            Toast.makeText(this,
                    "Form cleared successfully.",
                    Toast.LENGTH_SHORT).show();
        });

        // Open Saved Records page
        btnViewRecords.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    RecordsActivity.class
            );

            startActivity(intent);
        });

        // Open About Page
        btnAbout.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    AboutActivity.class
            );

            startActivity(intent);
        });
    }
}
