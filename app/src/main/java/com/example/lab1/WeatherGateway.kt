package com.example.lab1

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

data class WeatherResponse(val current: CurrentWeather)
data class CurrentWeather(val temperature_2m: Double, val wind_speed_10m: Double)

interface WeatherApi {
    @GET("v1/forecast?latitude=55.75&longitude=37.62&current=temperature_2m,wind_speed_10m")
    suspend fun getCurrentWeather(): WeatherResponse
}

class WeatherGateway(private val dao: AppDao) {
    private val api = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(WeatherApi::class.java)

    suspend fun fetchAndSaveWeather(userId: Int) = withContext(Dispatchers.IO) {
        val response = api.getCurrentWeather()
        val record = WeatherRecord(
            userId = userId,
            temperature = response.current.temperature_2m,
            windSpeed = response.current.wind_speed_10m,
            timestamp = System.currentTimeMillis()
        )
        dao.insertWeatherRecord(record)
    }
}