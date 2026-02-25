package com.example.myapplication.model.onecall;

import com.example.myapplication.model.Weather;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class CurrentWeather {

    @SerializedName("temp")
    private double temp;

    @SerializedName("weather")
    private List<Weather> weather;

    public double getTemp() {
        return temp;
    }

    public List<Weather> getWeather() {
        return weather;
    }
}
