package com.example.myapplication.model.onecall;

import com.google.gson.annotations.SerializedName;

public class Temp {

    @SerializedName("min")
    private double min;

    @SerializedName("max")
    private double max;

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }
}
