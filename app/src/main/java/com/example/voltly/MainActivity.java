package com.example.voltly;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.graphics.Color;
import android.view.View;
import android.widget.AdapterView;

import androidx.appcompat.app.AppCompatActivity;

import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import java.util.Locale;
import android.content.Intent;


public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    SeekBar seekBarRebate;
    TextView textRebateValue;

    EditText editTextKwh;
    Button btnCalculate, btnSave;
    TextView textTotalCharges, textFinalCost;
    View layoutResults;

    DatabaseHelper databaseHelper;
    boolean hasValidCalculation = false;
    String calculatedMonth = "";
    int calculatedUnits = 0;


    double totalCharges = 0;
    double finalCost = 0;
    int rebatePercentage = 0;


    String[] months = {
            "January", "February", "March",
            "April", "May", "June",
            "July", "August", "September",
            "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        databaseHelper = new DatabaseHelper(this);


        // Connect XML components
        spinnerMonth = findViewById(R.id.spinnerMonth);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        textRebateValue = findViewById(R.id.textRebateValue);

        editTextKwh = findViewById(R.id.editTextKwh);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);

        textTotalCharges = findViewById(R.id.textTotalCharges);
        textFinalCost = findViewById(R.id.textFinalCost);
        layoutResults = findViewById(R.id.layoutResults);


        // Populate month dropdown
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        months
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(adapter);
        spinnerMonth.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(AdapterView<?> parent,
                                               View view,
                                               int position,
                                               long id) {

                        if (view instanceof TextView) {
                            ((TextView) view).setTextColor(Color.BLACK);
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                });

        // Update rebate percentage
        seekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        textRebateValue.setText(progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(
                            SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(
                            SeekBar seekBar) {
                    }
                }
        );

        btnCalculate.setOnClickListener(v -> {
            calculateBill();
        });

        btnSave.setOnClickListener(v -> saveBill());

        Button btnHistory = findViewById(R.id.btnHistory);

        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    HistoryActivity.class
            );
            startActivity(intent);
        });


        Button btnAbout = findViewById(R.id.btnAbout);

        btnAbout.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    AboutActivity.class
            );
            startActivity(intent);
        });

        Button btnTips = findViewById(R.id.btnTips);

        btnTips.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    TipsActivity.class
            );
            startActivity(intent);
        });



        Button btnWeather = findViewById(R.id.btnWeather);

        btnWeather.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    WeatherActivity.class
            );
            startActivity(intent);
        });





    }

    private void calculateBill() {
        hasValidCalculation = false;
        layoutResults.setVisibility(View.GONE);

        String input = editTextKwh.getText().toString().trim();

        // Validate empty input
        if (input.isEmpty()) {
            editTextKwh.setError("Please enter electricity usage");
            layoutResults.setVisibility(View.GONE);
            editTextKwh.requestFocus();
            return;
        }

        int units;

        try {
            units = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            editTextKwh.setError("Please enter a valid number");
            layoutResults.setVisibility(View.GONE);
            return;
        }

        // Validate allowed range
        if (units < 1 || units > 1000) {
            editTextKwh.setError("Units must be between 1 and 1000");
            layoutResults.setVisibility(View.GONE);
            editTextKwh.requestFocus();
            return;
        }

        // Calculate electricity charges by block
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

        // Get rebate percentage
        rebatePercentage = seekBarRebate.getProgress();

        // Calculate final cost
        finalCost = totalCharges
                - (totalCharges * rebatePercentage / 100.0);

        calculatedMonth = spinnerMonth.getSelectedItem().toString();
        calculatedUnits = units;
        hasValidCalculation = true;


        // Display formatted results
        textTotalCharges.setText(
                String.format(Locale.US, "RM %.2f", totalCharges)
        );

        textFinalCost.setText(
                String.format(Locale.US, "RM %.2f", finalCost)
        );

        // Show results card
        layoutResults.setVisibility(View.VISIBLE);

        Toast.makeText(
                this,
                "Bill calculated successfully!",
                Toast.LENGTH_SHORT
        ).show();
    }

    private void saveBill() {

        if (!hasValidCalculation ||
                !editTextKwh.getText().toString().trim()
                        .equals(String.valueOf(calculatedUnits)) ||
                !spinnerMonth.getSelectedItem().toString()
                        .equals(calculatedMonth) ||
                seekBarRebate.getProgress() != rebatePercentage) {

            Toast.makeText(
                    this,
                    "Please calculate the bill again before saving",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        long result = databaseHelper.insertBill(
                calculatedMonth,
                calculatedUnits,
                totalCharges,
                rebatePercentage,
                finalCost
        );

        if (result != -1) {
            Toast.makeText(
                    this,
                    "Bill saved successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            hasValidCalculation = false;
            layoutResults.setVisibility(View.GONE);

        } else {
            Toast.makeText(
                    this,
                    "Failed to save bill",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }


}
