
package com.example.voltly;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EditBillActivity extends AppCompatActivity {

    DatabaseHelper databaseHelper;
    Spinner spinnerMonth;
    EditText editUnits;
    SeekBar seekBarRebate;
    TextView textRebateValue;
    Button btnUpdateBill;

    int billId;

    String[] months = {
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_bill);

        databaseHelper = new DatabaseHelper(this);

        spinnerMonth = findViewById(R.id.editSpinnerMonth);
        editUnits = findViewById(R.id.editUnits);
        seekBarRebate = findViewById(R.id.editSeekBarRebate);
        textRebateValue = findViewById(R.id.editRebateValue);
        btnUpdateBill = findViewById(R.id.btnUpdateBill);

        billId = getIntent().getIntExtra("bill_id", -1);

        if (billId == -1) {
            Toast.makeText(this, "Invalid bill", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(adapter);

        seekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress,
                            boolean fromUser) {
                        textRebateValue.setText(progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {}

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {}
                }
        );

        loadExistingBill();

        btnUpdateBill.setOnClickListener(v -> updateBill());
    }

    private void loadExistingBill() {

        try (Cursor cursor = databaseHelper.getBillById(billId)) {

            if (cursor.moveToFirst()) {

                String month = cursor.getString(
                        cursor.getColumnIndexOrThrow("month"));

                int units = cursor.getInt(
                        cursor.getColumnIndexOrThrow("units"));

                int rebate = cursor.getInt(
                        cursor.getColumnIndexOrThrow("rebate"));

                for (int i = 0; i < months.length; i++) {
                    if (months[i].equals(month)) {
                        spinnerMonth.setSelection(i);
                        break;
                    }
                }

                editUnits.setText(String.valueOf(units));
                seekBarRebate.setProgress(rebate);

            } else {
                Toast.makeText(this,
                        "Bill not found",
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    private void updateBill() {

        String input = editUnits.getText().toString().trim();

        if (input.isEmpty()) {
            editUnits.setError("Please enter electricity usage");
            return;
        }

        int units;

        try {
            units = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            editUnits.setError("Please enter a valid number");
            return;
        }

        if (units < 1 || units > 1000) {
            editUnits.setError("Units must be between 1 and 1000");
            return;
        }

        double totalCharges;

        if (units <= 200) {
            totalCharges = units * 0.218;

        } else if (units <= 300) {
            totalCharges = (200 * 0.218)
                    + ((units - 200) * 0.334);

        } else if (units <= 600) {
            totalCharges = (200 * 0.218)
                    + (100 * 0.334)
                    + ((units - 300) * 0.516);

        } else {
            totalCharges = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((units - 600) * 0.546);
        }

        int rebate = seekBarRebate.getProgress();

        double finalCost = totalCharges
                - (totalCharges * rebate / 100.0);

        String month = spinnerMonth.getSelectedItem().toString();

        int result = databaseHelper.updateBill(
                billId,
                month,
                units,
                totalCharges,
                rebate,
                finalCost
        );

        if (result > 0) {
            Toast.makeText(this,
                    "Bill updated successfully!",
                    Toast.LENGTH_SHORT).show();

            finish();

        } else {
            Toast.makeText(this,
                    "Failed to update bill",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
