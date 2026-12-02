
package com.example.voltly;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class Statistics_Activity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;

    private TextView statTotalSpending;
    private TextView statAverageBill;
    private TextView statHighestBill;
    private TextView statTotalUsage;
    private TextView statBillCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        databaseHelper = new DatabaseHelper(this);

        statTotalSpending = findViewById(R.id.statTotalSpending);
        statAverageBill = findViewById(R.id.statAverageBill);
        statHighestBill = findViewById(R.id.statHighestBill);
        statTotalUsage = findViewById(R.id.statTotalUsage);
        statBillCount = findViewById(R.id.statBillCount);

        loadStatistics();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null) {
            loadStatistics();
        }
    }

    private void loadStatistics() {

        int billCount = 0;
        int totalUsage = 0;

        double totalSpending = 0.0;
        double highestBill = 0.0;

        try (Cursor cursor = databaseHelper.getAllBills()) {

            while (cursor.moveToNext()) {

                int units = cursor.getInt(
                        cursor.getColumnIndexOrThrow("units")
                );

                double finalCost = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("final_cost")
                );

                billCount++;
                totalUsage += units;
                totalSpending += finalCost;

                if (finalCost > highestBill) {
                    highestBill = finalCost;
                }
            }
        }

        double averageBill = billCount > 0
                ? totalSpending / billCount
                : 0.0;

        statTotalSpending.setText(
                formatMoney(totalSpending)
        );

        statAverageBill.setText(
                formatMoney(averageBill)
        );

        statHighestBill.setText(
                formatMoney(highestBill)
        );

        statTotalUsage.setText(
                String.format(
                        Locale.US,
                        "%,d kWh",
                        totalUsage
                )
        );

        statBillCount.setText(
                String.valueOf(billCount)
        );
    }

    private String formatMoney(double amount) {
        return String.format(
                Locale.US,
                "RM %.2f",
                amount
        );
    }
}
