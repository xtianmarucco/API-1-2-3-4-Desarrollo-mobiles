package com.example.myapplication.model.onecall;

import com.google.gson.annotations.SerializedName;

public class DailyForecast {

    @SerializedName("temp")
    private Temp temp;

    public Temp getTemp() {
        return temp;
    }
}
