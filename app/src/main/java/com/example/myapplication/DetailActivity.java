package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetailActivity extends AppCompatActivity {

    // You can get a free key from https://home.openweathermap.org/api_keys
    private static final String API_KEY = Constants.OPEN_WEATHER_API_KEY; // Using the constant from Constants.java

    private TextView tvCityName, tvCurrentTemp, tvError, tvMinTemp, tvMaxTemp;
    private ProgressBar progressBar;
    private LinearLayout weatherContent;

    /**
     * Creates a new Intent to start DetailActivity. This is the recommended way to start this activity.
     * @param context The context of the calling component.
     * @param cityName The name of the city for which to show the weather.
     * @return An Intent configured to start DetailActivity.
     */
    public static Intent newIntent(Context context, String cityName) {
        Intent intent = new Intent(context, DetailActivity.class);
        // Using the constant from Constants.java for consistency
        intent.putExtra(Constants.EXTRA_CITY_NAME, cityName);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        bindViews();

        String cityName = getIntent().getStringExtra(Constants.EXTRA_CITY_NAME);

        if (API_KEY.isEmpty()) {
            showError("Please provide an API key in Constants.java");
            return;
        }

        if (cityName == null || cityName.isEmpty()) {
            showError("No city name provided.");
            return;
        }

        fetchWeatherData(cityName);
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

    /**
     * Fetches weather data for the given city from the OpenWeatherMap API using the /weather endpoint.
     * @param cityName The name of the city.
     */
    private void fetchWeatherData(String cityName) {
        showLoading(true);

        WeatherApiService apiService = RetrofitClient.getClient().create(WeatherApiService.class);
        Call<WeatherResponse> call = apiService.getCurrentWeather(cityName, API_KEY, "metric", "es");

        call.enqueue(new Callback<WeatherResponse>() {
            @Override
            public void onResponse(@NonNull Call<WeatherResponse> call, @NonNull Response<WeatherResponse> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    updateUi(response.body());
                } else {
                    String error = "Could not get weather data for " + cityName + ".";
                    if(response.code() == 401) {
                        error += " Is your API key valid?";
                    } else if (response.code() == 404) {
                        error += " City not found.";
                    }
                    showError(error);
                }
            }

            @Override
            public void onFailure(@NonNull Call<WeatherResponse> call, @NonNull Throwable t) {
                showLoading(false);
                showError("Network error. Please check your connection.");
            }
        });
    }

    /**
     * Updates the UI with the fetched weather data from WeatherResponse.
     * @param data The WeatherResponse object containing the data.
     */
    private void updateUi(WeatherResponse data) {
        weatherContent.setVisibility(View.VISIBLE);
        tvError.setVisibility(View.GONE);

        tvCityName.setText(data.name);

        String tempDescription = "--";
        if (data.main != null) {
            tempDescription = String.format(Locale.getDefault(), "%d°C", Math.round(data.main.temp));
        }

        if (data.weather != null && !data.weather.isEmpty() && data.weather.get(0).description != null) {
            String description = data.weather.get(0).description;
            description = description.substring(0, 1).toUpperCase() + description.substring(1);
            tempDescription += " - " + description;
        }

        tvCurrentTemp.setText(tempDescription);
        
        tvMinTemp.setVisibility(View.GONE);
        tvMaxTemp.setVisibility(View.GONE);
    }

    private void showLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        if(isLoading){
            weatherContent.setVisibility(View.GONE);
            tvError.setVisibility(View.GONE);
        }
    }

    private void showError(String message) {
        progressBar.setVisibility(View.GONE);
        weatherContent.setVisibility(View.GONE);
        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
