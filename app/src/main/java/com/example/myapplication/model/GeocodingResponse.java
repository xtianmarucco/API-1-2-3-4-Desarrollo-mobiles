package com.example.myapplication.model;

import com.google.gson.annotations.SerializedName;

public class GeocodingResponse {

    @SerializedName("name")
    private String name;

    @SerializedName("lat")
    private double lat;

    @SerializedName("lon")
    private double lon;

    public String getName() {
        return name;
    }

    public double getLat() {
        return lat;
    }

    public double getLon() {
        return lon;
    }
}
