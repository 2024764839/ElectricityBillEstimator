package com.example.electricitybillestimator;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.*;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    DatabaseHelper dbHelper;

    double totalCharges = 0;
    double finalCost = 0;

    Spinner spMonth;
    EditText edtUnit;

    SeekBar seekRebate;

    TextView txtRebate;
    TextView txtTotal;
    TextView txtFinal;

    Button btnCalculate;
    Button btnSave;
    Button btnHistory;
    Button btnAbout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        spMonth = findViewById(R.id.spMonth);
        edtUnit = findViewById(R.id.edtUnit);

        seekRebate = findViewById(R.id.seekRebate);

        txtRebate = findViewById(R.id.txtRebate);
        txtTotal = findViewById(R.id.txtTotal);
        txtFinal = findViewById(R.id.txtFinal);

        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);
        btnHistory = findViewById(R.id.btnHistory);
        btnAbout = findViewById(R.id.btnAbout);

        String[] months = {
                "Select Month",
                "January",
                "February",
                "March",
                "April",
                "May",
                "June",
                "July",
                "August",
                "September",
                "October",
                "November",
                "December"
        };

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        months);

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spMonth.setAdapter(adapter);

        seekRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        txtRebate.setText(
                                "Rebate : " + progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(
                            SeekBar seekBar) {}

                    @Override
                    public void onStopTrackingTouch(
                            SeekBar seekBar) {}
                });

        btnCalculate.setOnClickListener(v -> calculateBill());
        btnSave.setOnClickListener(v -> {

            if (totalCharges == 0) {
                Toast.makeText(
                        MainActivity.this,
                        "Please calculate first",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            String month =
                    spMonth.getSelectedItem().toString();

            int unit =
                    Integer.parseInt(
                            edtUnit.getText().toString());

            int rebate =
                    seekRebate.getProgress();

            boolean result =
                    dbHelper.insertData(
                            month,
                            unit,
                            rebate,
                            totalCharges,
                            finalCost);

            if (result) {
                Toast.makeText(
                        MainActivity.this,
                        "Saved Successfully",
                        Toast.LENGTH_SHORT
                ).show();
            } else {
                Toast.makeText(
                        MainActivity.this,
                        "Save Failed",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
        btnHistory.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            MainActivity.this,
                            HistoryActivity.class);

            startActivity(intent);

        });
        btnAbout.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            MainActivity.this,
                            AboutActivity.class);

            startActivity(intent);

        });
    }


    private void calculateBill() {

        String unitText =
                edtUnit.getText().toString();

        if (unitText.isEmpty()) {

            edtUnit.setError(
                    "Please enter unit used");

            return;
        }

        int unit =
                Integer.parseInt(unitText);

        if (unit < 1 || unit > 1000) {

            edtUnit.setError(
                    "Unit must be between 1 and 1000");

            return;
        }

        totalCharges =
                calculateCharges(unit);

        int rebate =
                seekRebate.getProgress();

        finalCost =
                totalCharges -
                        (totalCharges * rebate / 100.0);

        txtTotal.setText(
                "RM " +
                        String.format("%.2f",
                                totalCharges));

        txtFinal.setText(
                "RM " +
                        String.format("%.2f",
                                finalCost));
    }

    private double calculateCharges(int unit) {

        double total = 0;

        if (unit <= 200) {

            total = unit * 0.218;
        }

        else if (unit <= 300) {

            total =
                    (200 * 0.218)
                            +
                            ((unit - 200) * 0.334);
        }

        else if (unit <= 600) {

            total =
                    (200 * 0.218)
                            +
                            (100 * 0.334)
                            +
                            ((unit - 300) * 0.516);
        }

        else {

            total =
                    (200 * 0.218)
                            +
                            (100 * 0.334)
                            +
                            (300 * 0.516)
                            +
                            ((unit - 600) * 0.546);
        }

        return total;
    }
}