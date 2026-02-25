package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.model.GeocodingResponse;
import com.example.myapplication.model.onecall.DailyForecast;
import com.example.myapplication.model.onecall.OneCallResponse;
import com.example.myapplication.network.Api;
import com.example.myapplication.network.RetrofitClient;

import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetailActivity extends AppCompatActivity {

    private TextView tvCityName, tvCurrentTemp, tvMinTemp, tvMaxTemp, tvError;
    private ProgressBar progressBar;
    private LinearLayout weatherContent;
    private String requestedCityName;

    public static Intent newIntent(Context context, String cityName) {
        Intent intent = new Intent(context, DetailActivity.class);
        intent.putExtra(Constants.EXTRA_CITY_NAME, cityName);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        bindViews();

        requestedCityName = getIntent().getStringExtra(Constants.EXTRA_CITY_NAME);

        if (TextUtils.isEmpty(requestedCityName)) {
            showError("Error: No se especificó una ciudad");
            return;
        }

        fetchCoordinates(requestedCityName);
    }

    private void bindViews() {
        tvCityName = findViewById(R.id.tvCityName);
        tvCurrentTemp = findViewById(R.id.tvCurrentTemp);
        tvMinTemp = findViewById(R.id.tvMinTemp);
        tvMaxTemp = findViewById(R.id.tvMaxTemp);
        progressBar = findViewById(R.id.progressBar);
        tvError = findViewById(R.id.tvError);
        weatherContent = findViewById(R.id.weatherContent);
    }

    private void fetchCoordinates(String cityName) {
        showLoading(true);
        Api api = RetrofitClient.getApi();
        Call<List<GeocodingResponse>> call = api.getCoordinates(cityName, 1, BuildConfig.OPEN_WEATHER_API_KEY);

        call.enqueue(new Callback<List<GeocodingResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<GeocodingResponse>> call, @NonNull Response<List<GeocodingResponse>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    GeocodingResponse geocodingResponse = response.body().get(0);
                    fetchWeatherData(geocodingResponse.getLat(), geocodingResponse.getLon());
                } else {
                    showError("No se encontraron coordenadas para la ciudad especificada.");
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<GeocodingResponse>> call, @NonNull Throwable t) {
                showError("Error de red al buscar coordenadas. Verifica tu conexión.");
            }
        });
    }

    private void fetchWeatherData(double lat, double lon) {
        Api api = RetrofitClient.getApi();
        // Excluimos minutely y hourly, pero incluimos daily para obtener min/max
        Call<OneCallResponse> call = api.getWeatherData(lat, lon, "minutely,hourly", BuildConfig.OPEN_WEATHER_API_KEY, "metric", "es");

        call.enqueue(new Callback<OneCallResponse>() {
            @Override
            public void onResponse(@NonNull Call<OneCallResponse> call, @NonNull Response<OneCallResponse> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    updateUi(response.body());
                } else {
                    showError("No se encontraron datos del clima.");
                }
            }

            @Override
            public void onFailure(@NonNull Call<OneCallResponse> call, @NonNull Throwable t) {
                showLoading(false);
                showError("Error de red al obtener el clima. Verifica tu conexión.");
            }
        });
    }

    private void updateUi(OneCallResponse oneCallResponse) {
        weatherContent.setVisibility(View.VISIBLE);

        tvCityName.setText(requestedCityName);

        String tempDesc = String.format(Locale.getDefault(), "%d°C - %s",
                Math.round(oneCallResponse.getCurrent().getTemp()),
                oneCallResponse.getCurrent().getWeather().get(0).getDescription());
        tvCurrentTemp.setText(tempDesc);

        // La temperatura min/max ahora viene del pronóstico diario
        if (oneCallResponse.getDaily() != null && !oneCallResponse.getDaily().isEmpty()) {
            DailyForecast todayForecast = oneCallResponse.getDaily().get(0);
            String minTemp = String.format(Locale.getDefault(), "Mín: %d°C", Math.round(todayForecast.getTemp().getMin()));
            tvMinTemp.setText(minTemp);

            String maxTemp = String.format(Locale.getDefault(), "Máx: %d°C", Math.round(todayForecast.getTemp().getMax()));
            tvMaxTemp.setText(maxTemp);
        } else {
            tvMinTemp.setText("Mín: --");
            tvMaxTemp.setText("Máx: --");
        }
    }

    private void showLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        weatherContent.setVisibility(isLoading ? View.GONE : View.VISIBLE);
        tvError.setVisibility(View.GONE);
    }

    private void showError(String message) {
        progressBar.setVisibility(View.GONE);
        weatherContent.setVisibility(View.GONE);
        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
    }
}
