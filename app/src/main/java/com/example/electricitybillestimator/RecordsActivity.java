
package com.example.electricitybillestimator;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class RecordsActivity extends AppCompatActivity {

    ListView listViewRecords;
    DatabaseHelper dbHelper;

    ArrayList<BillRecord> recordsList = new ArrayList<>();
    BillAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_records);

        dbHelper = new DatabaseHelper(this);
        listViewRecords = findViewById(R.id.listViewRecords);

        adapter = new BillAdapter(this, recordsList);
        listViewRecords.setAdapter(adapter);

        loadRecords();

        // Open Bill Details Page when clicked
        listViewRecords.setOnItemClickListener((parent, view, position, id) -> {

            int recordId = recordsList.get(position).id;

            Intent intent = new Intent(
                    RecordsActivity.this,
                    BillDetailsActivity.class
            );

            intent.putExtra("BILL_ID", recordId);
            startActivity(intent);
        });

        // Delete record when long-pressed
        listViewRecords.setOnItemLongClickListener((parent, view, position, id) -> {

            int recordId = recordsList.get(position).id;

            new AlertDialog.Builder(RecordsActivity.this)
                    .setTitle("Delete Record")
                    .setMessage("Are you sure you want to delete this record?")
                    .setPositiveButton("Yes", (dialog, which) -> {

                        boolean deleted = dbHelper.deleteBill(recordId);

                        if (deleted) {
                            Toast.makeText(
                                    RecordsActivity.this,
                                    "Record deleted successfully!",
                                    Toast.LENGTH_SHORT
                            ).show();

                            loadRecords();

                        } else {
                            Toast.makeText(
                                    RecordsActivity.this,
                                    "Failed to delete record!",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    })
                    .setNegativeButton("No", null)
                    .show();

            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (dbHelper != null && adapter != null) {
            loadRecords();
        }
    }

    private void loadRecords() {

        recordsList.clear();

        Cursor cursor = dbHelper.getAllBills();

        if (cursor != null) {

            try {
                if (cursor.moveToFirst()) {

                    do {
                        int id = cursor.getInt(
                                cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID)
                        );

                        String month = cursor.getString(
                                cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MONTH)
                        );

                        int units = cursor.getInt(
                                cursor.getColumnIndexOrThrow(DatabaseHelper.COL_UNITS)
                        );

                        double total = cursor.getDouble(
                                cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TOTAL)
                        );

                        int rebate = cursor.getInt(
                                cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REBATE)
                        );

                        double finalCost = cursor.getDouble(
                                cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FINAL)
                        );

                        recordsList.add(new BillRecord(
                                id, month, units, total, rebate, finalCost
                        ));

                    } while (cursor.moveToNext());
                }

            } finally {
                cursor.close();
            }
        }

        adapter.notifyDataSetChanged();
    }

    // Bill Record Model
    private static class BillRecord {

        int id;
        String month;
        int units;
        double total;
        int rebate;
        double finalCost;

        BillRecord(int id, String month, int units,
                   double total, int rebate, double finalCost) {

            this.id = id;
            this.month = month;
            this.units = units;
            this.total = total;
            this.rebate = rebate;
            this.finalCost = finalCost;
        }
    }

    // Custom Adapter
    private static class BillAdapter extends BaseAdapter {

        private final Context context;
        private final ArrayList<BillRecord> records;

        BillAdapter(Context context, ArrayList<BillRecord> records) {
            this.context = context;
            this.records = records;
        }

        @Override
        public int getCount() {
            return records.size();
        }

        @Override
        public Object getItem(int position) {
            return records.get(position);
        }

        @Override
        public long getItemId(int position) {
            return records.get(position).id;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {

            View view = convertView;

            if (view == null) {
                view = LayoutInflater.from(context).inflate(
                        R.layout.item_bill_record,
                        parent,
                        false
                );
            }

            BillRecord record = records.get(position);

            TextView tvMonth = view.findViewById(R.id.tvRecordMonth);
            TextView tvId = view.findViewById(R.id.tvRecordId);
            TextView tvUnits = view.findViewById(R.id.tvRecordUnits);
            TextView tvTotal = view.findViewById(R.id.tvRecordTotal);
            TextView tvRebate = view.findViewById(R.id.tvRecordRebate);
            TextView tvFinal = view.findViewById(R.id.tvRecordFinal);

            tvMonth.setText(record.month);
            tvId.setText("ID: " + record.id);
            tvUnits.setText(record.units + " kWh");

            tvTotal.setText(String.format(
                    Locale.getDefault(),
                    "RM %.2f",
                    record.total
            ));

            tvRebate.setText(record.rebate + "%");

            tvFinal.setText(String.format(
                    Locale.getDefault(),
                    "RM %.2f",
                    record.finalCost
            ));

            return view;
        }
    }
}
