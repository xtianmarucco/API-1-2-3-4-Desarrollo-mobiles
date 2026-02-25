package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        TextView tvBienvenida = findViewById(R.id.tvBienvenida);
        Button btnPronosticoActual = findViewById(R.id.btnPronosticoActual);
        Button btnListadoCiudades = findViewById(R.id.btnListadoCiudades);

        tvBienvenida.setText(R.string.bienvenida_a_la_aplicacion_del_clima);
        btnPronosticoActual.setText(R.string.pronostico_actual);
        btnListadoCiudades.setText(R.string.listado_de_ciudades);

        // Navegación a la lista de ciudades
        btnListadoCiudades.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ListActivity.class);
            startActivity(intent);
        });

        // Navegación al detalle del pronóstico actual
        btnPronosticoActual.setOnClickListener(v -> {
            // Usamos el método estático para crear el Intent, pasando una ciudad de ejemplo.
            Intent intent = DetailActivity.newIntent(MainActivity.this, "Resistencia");
            startActivity(intent);
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
