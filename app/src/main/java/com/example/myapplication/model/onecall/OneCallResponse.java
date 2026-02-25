package com.example.myapplication.model.onecall;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class OneCallResponse {

    @SerializedName("current")
    private CurrentWeather current;

    @SerializedName("daily")
    private List<DailyForecast> daily;

    public CurrentWeather getCurrent() {
        return current;
    }

    public List<DailyForecast> getDaily() {
        return daily;
    }
}
