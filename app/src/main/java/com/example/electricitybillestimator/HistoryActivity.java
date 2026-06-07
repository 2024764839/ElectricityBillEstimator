package com.example.electricitybillestimator;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    ListView listView;

    DatabaseHelper dbHelper;

    ArrayList<String> dataList;
    ArrayList<String> idList;
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listView = findViewById(R.id.listView);

        dbHelper = new DatabaseHelper(this);

        dataList = new ArrayList<>();
        idList = new ArrayList<>();

        adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_list_item_1,
                        dataList);

        listView.setAdapter(adapter);

        loadData();

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_list_item_1,
                        dataList);

        listView.setAdapter(adapter);
        listView.setOnItemClickListener(
                (parent, view, position, id) -> {

                    Intent intent =
                            new Intent(
                                    HistoryActivity.this,
                                    DetailActivity.class);

                    intent.putExtra(
                            "id",
                            idList.get(position));

                    startActivity(intent);
                });
    }

    private void loadData()
    {
        dataList.clear();
        idList.clear();

        Cursor cursor =
                dbHelper.getAllData();

        while(cursor.moveToNext())
        {
            idList.add(
                    cursor.getString(0));

            String month =
                    cursor.getString(1);

            double finalCost =
                    cursor.getDouble(5);

            dataList.add(
                    "Month : " + month +
                            "\nFinal Cost : RM " +
                            String.format("%.2f",
                                    finalCost));
        }

        adapter.notifyDataSetChanged();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }
}