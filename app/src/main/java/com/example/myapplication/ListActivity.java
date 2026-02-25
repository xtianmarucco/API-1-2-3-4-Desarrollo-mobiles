package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Arrays;
import java.util.List;

public class ListActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        ListView listView = findViewById(R.id.listView);
        Button btnVolver = findViewById(R.id.btnVolver);

        List<String> cities = Arrays.asList("Buenos Aires", "Bogotá", "Lima", "Madrid", "México DF");

        MyAdapter myAdapter = new MyAdapter(this, cities);
        listView.setAdapter(myAdapter);

        // Navegación al detalle al hacer clic en un ítem de la lista
        listView.setOnItemClickListener((parent, view, position, id) -> {
            String selectedCity = cities.get(position);
            Intent intent = DetailActivity.newIntent(ListActivity.this, selectedCity);
            startActivity(intent);
        });

        btnVolver.setOnClickListener(v -> finish());
    }
}