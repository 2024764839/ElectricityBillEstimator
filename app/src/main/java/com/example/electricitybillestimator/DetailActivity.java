package com.example.electricitybillestimator;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    EditText edtMonth;
    EditText edtUnit;
    EditText edtRebate;
    EditText edtTotal;
    EditText edtFinal;

    Button btnUpdate;
    Button btnDelete;

    DatabaseHelper dbHelper;

    String recordId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        edtMonth = findViewById(R.id.edtMonth);
        edtUnit = findViewById(R.id.edtUnit);
        edtRebate = findViewById(R.id.edtRebate);
        edtTotal = findViewById(R.id.edtTotal);
        edtFinal = findViewById(R.id.edtFinal);

        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);

        dbHelper = new DatabaseHelper(this);

        recordId = getIntent().getStringExtra("id");

        loadData();

        btnUpdate.setOnClickListener(v -> updateData());

        btnDelete.setOnClickListener(v -> deleteData());
    }

    private void loadData()
    {
        Cursor cursor =
                dbHelper.getOneData(recordId);

        if(cursor.moveToFirst())
        {
            edtMonth.setText(cursor.getString(1));
            edtUnit.setText(cursor.getString(2));
            edtRebate.setText(cursor.getString(3));
            edtTotal.setText(cursor.getString(4));
            edtFinal.setText(cursor.getString(5));
        }
    }

    private void updateData()
    {
        int unit =
                Integer.parseInt(
                        edtUnit.getText().toString());

        int rebate =
                Integer.parseInt(
                        edtRebate.getText().toString());

        double totalCharges =
                calculateCharges(unit);

        double finalCost =
                totalCharges -
                        (totalCharges * rebate / 100.0);

        edtTotal.setText(
                String.format("%.2f",
                        totalCharges));

        edtFinal.setText(
                String.format("%.2f",
                        finalCost));

        boolean result =
                dbHelper.updateData(
                        recordId,
                        edtMonth.getText().toString(),
                        unit,
                        rebate,
                        totalCharges,
                        finalCost
                );

        if(result)
        {
            Toast.makeText(
                    this,
                    "Updated Successfully",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void deleteData()
    {
        boolean result =
                dbHelper.deleteData(recordId);

        if(result)
        {
            Toast.makeText(
                    this,
                    "Deleted Successfully",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
        }
    }

    private double calculateCharges(int unit)
    {
        double total = 0;

        if(unit <= 200)
        {
            total = unit * 0.218;
        }
        else if(unit <= 300)
        {
            total =
                    (200 * 0.218)
                            + ((unit - 200) * 0.334);
        }
        else if(unit <= 600)
        {
            total =
                    (200 * 0.218)
                            + (100 * 0.334)
                            + ((unit - 300) * 0.516);
        }
        else
        {
            total =
                    (200 * 0.218)
                            + (100 * 0.334)
                            + (300 * 0.516)
                            + ((unit - 600) * 0.546);
        }

        return total;
    }
}