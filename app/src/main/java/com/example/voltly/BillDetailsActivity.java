
package com.example.voltly;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;
import android.app.AlertDialog;
import android.widget.Button;
import android.content.Intent;

public class BillDetailsActivity extends AppCompatActivity {

    DatabaseHelper databaseHelper;
    int billId;

    TextView detailMonth, detailUnits, detailTotal;
    TextView detailRebate, detailFinal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_details);

        databaseHelper = new DatabaseHelper(this);

        detailMonth = findViewById(R.id.detailMonth);
        detailUnits = findViewById(R.id.detailUnits);
        detailTotal = findViewById(R.id.detailTotal);
        detailRebate = findViewById(R.id.detailRebate);
        detailFinal = findViewById(R.id.detailFinal);

        billId = getIntent().getIntExtra("bill_id", -1);

        if (billId == -1) {
            Toast.makeText(this,
                    "Invalid bill",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadBillDetails();
        Button btnDeleteBill = findViewById(R.id.btnDeleteBill);

        btnDeleteBill.setOnClickListener(v -> confirmDelete());

        Button btnEditBill = findViewById(R.id.btnEditBill);

        btnEditBill.setOnClickListener(v -> {
            Intent intent = new Intent(
                    BillDetailsActivity.this,
                    EditBillActivity.class
            );

            intent.putExtra("bill_id", billId);
            startActivity(intent);
        });

    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && billId != -1) {
            loadBillDetails();
        }
    }


    private void loadBillDetails() {

        try (Cursor cursor = databaseHelper.getBillById(billId)) {

            if (cursor.moveToFirst()) {

                String month = cursor.getString(
                        cursor.getColumnIndexOrThrow("month"));

                int units = cursor.getInt(
                        cursor.getColumnIndexOrThrow("units"));

                double total = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("total_charges"));

                int rebate = cursor.getInt(
                        cursor.getColumnIndexOrThrow("rebate"));

                double finalCost = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("final_cost"));

                detailMonth.setText("Month: " + month);
                detailUnits.setText(
                        "Electricity Usage: " + units + " kWh");

                detailTotal.setText(String.format(
                        Locale.US,
                        "Total Charges: RM %.2f", total));

                detailRebate.setText("Rebate: " + rebate + "%");

                detailFinal.setText(String.format(
                        Locale.US,
                        "Final Cost: RM %.2f", finalCost));

            } else {
                Toast.makeText(this,
                        "Bill not found",
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    private void confirmDelete() {

        new AlertDialog.Builder(this)
                .setTitle("Delete Bill")
                .setMessage("Are you sure you want to delete this bill? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {

                    int result = databaseHelper.deleteBill(billId);

                    if (result > 0) {
                        Toast.makeText(
                                this,
                                "Bill deleted successfully!",
                                Toast.LENGTH_SHORT
                        ).show();

                        finish();

                    } else {
                        Toast.makeText(
                                this,
                                "Failed to delete bill",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .setNegativeButton("Cancel", (dialog, which) -> {
                    dialog.dismiss();
                })
                .show();
    }

}
