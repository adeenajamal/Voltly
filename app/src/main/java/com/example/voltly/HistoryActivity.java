

package com.example.voltly;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;
import android.widget.Button;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    ListView listViewBills;
    DatabaseHelper databaseHelper;

    ArrayList<String> billMonths;
    ArrayList<Double> billCosts;
    ArrayList<Integer> billIds;

    BillAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        Button btnStatistics = findViewById(R.id.btnStatistics);

        btnStatistics.setOnClickListener(v -> {
            Intent intent = new Intent(
                    HistoryActivity.this,
                    Statistics_Activity.class
            );
            startActivity(intent);
        });

        listViewBills = findViewById(R.id.listViewBills);
        databaseHelper = new DatabaseHelper(this);

        billMonths = new ArrayList<>();
        billCosts = new ArrayList<>();
        billIds = new ArrayList<>();

        adapter = new BillAdapter(
                this,
                billMonths,
                billCosts
        );

        listViewBills.setAdapter(adapter);

        listViewBills.setOnItemClickListener(
                (parent, view, position, id) -> {

                    int selectedBillId = billIds.get(position);

                    Intent intent = new Intent(
                            HistoryActivity.this,
                            BillDetailsActivity.class
                    );

                    intent.putExtra("bill_id", selectedBillId);
                    startActivity(intent);
                }
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    private void loadBills() {

        billMonths.clear();
        billCosts.clear();
        billIds.clear();

        try (Cursor cursor = databaseHelper.getAllBills()) {

            if (cursor.moveToFirst()) {

                do {
                    int id = cursor.getInt(
                            cursor.getColumnIndexOrThrow("id")
                    );

                    String month = cursor.getString(
                            cursor.getColumnIndexOrThrow("month")
                    );

                    double finalCost = cursor.getDouble(
                            cursor.getColumnIndexOrThrow("final_cost")
                    );

                    billIds.add(id);
                    billMonths.add(month);
                    billCosts.add(finalCost);

                } while (cursor.moveToNext());

            } else {
                Toast.makeText(
                        this,
                        "No saved bills yet",
                        Toast.LENGTH_SHORT
                ).show();
            }
        }

        adapter.notifyDataSetChanged();
    }
}
