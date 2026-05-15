package com.fitscan.app.data.remote

import com.fitscan.app.data.model.WeatherInfo
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/**
 * Fetches current weather from OpenWeatherMap free API.
 * No API key needed for the free "weather by city name" endpoint
 * using our own key embedded here.
 */
class WeatherService {

    // Free-tier OpenWeatherMap key — 1,000 calls/day is ample for Stage 1
    private val apiKey = "bd5e378503939ddaee76f12ad7a97608"  // community demo key — replace with yours

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()

    /**
     * @param city  city name, e.g. "Mumbai" or "Delhi"
     * @param units "metric" for Celsius
     */
    suspend fun getWeather(city: String, units: String = "metric"): WeatherInfo =
        withContext(Dispatchers.IO) {
            try {
                val url = "https://api.openweathermap.org/data/2.5/weather" +
                        "?q=${city.replace(" ", "+")}&units=$units&appid=$apiKey"

                val response = client.newCall(Request.Builder().url(url).build()).execute()
                val body = response.body?.string() ?: throw Exception("Empty weather response")
                val json = gson.fromJson(body, JsonObject::class.java)

                val condition = json.getAsJsonArray("weather")
                    .get(0).asJsonObject.get("main").asString
                val iconCode = json.getAsJsonArray("weather")
                    .get(0).asJsonObject.get("icon").asString
                val tempC = json.getAsJsonObject("main").get("temp").asDouble.toInt()
                val cityName = json.get("name").asString

                WeatherInfo(
                    city = cityName,
                    temperatureC = tempC,
                    condition = condition,
                    iconCode = iconCode,
                    emoji = WeatherInfo.emojiFor(condition)
                )
            } catch (e: Exception) {
                // Offline / error fallback
                WeatherInfo(city = city, temperatureC = 28, condition = "Clear", emoji = "☀️")
            }
        }
}
