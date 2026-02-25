package com.example.myapplication.network;

import com.example.myapplication.model.GeocodingResponse;
import com.example.myapplication.model.onecall.OneCallResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface Api {

    /**
     * Obtiene las coordenadas geográficas para un nombre de ciudad.
     */
    @GET("/geo/1.0/direct")
    Call<List<GeocodingResponse>> getCoordinates(
            @Query("q") String cityName,
            @Query("limit") int limit,
            @Query("appid") String apiKey
    );

    /**
     * Obtiene los datos del clima usando la One Call API v3.0.
     */
    @GET("/data/3.0/onecall")
    Call<OneCallResponse> getWeatherData(
            @Query("lat") double lat,
            @Query("lon") double lon,
            @Query("exclude") String exclude,
            @Query("appid") String apiKey,
            @Query("units") String units,
            @Query("lang") String lang
    );
}