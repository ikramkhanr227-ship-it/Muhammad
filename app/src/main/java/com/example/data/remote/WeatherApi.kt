package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class OpenMeteoResponse(
    val current: CurrentWeatherDto?,
    val daily: DailyForecastDto?
)

@JsonClass(generateAdapter = true)
data class CurrentWeatherDto(
    @Json(name = "temperature_2m") val temperature: Double?,
    @Json(name = "apparent_temperature") val apparentTemperature: Double?,
    @Json(name = "relative_humidity_2m") val relativeHumidity: Int?,
    @Json(name = "wind_speed_10m") val windSpeed: Double?,
    @Json(name = "precipitation") val precipitation: Double?,
    @Json(name = "weather_code") val weatherCode: Int?
)

@JsonClass(generateAdapter = true)
data class DailyForecastDto(
    val time: List<String>?,
    @Json(name = "weather_code") val weatherCode: List<Int>?,
    @Json(name = "temperature_2m_max") val temperatureMax: List<Double>?,
    @Json(name = "temperature_2m_min") val temperatureMin: List<Double>?,
    @Json(name = "precipitation_probability_max") val precipitationProbability: List<Int>?,
    val sunrise: List<String>?,
    val sunset: List<String>?
)

interface WeatherService {
    @GET("v1/forecast")
    suspend fun getFarmWeather(
        @Query("latitude") latitude: Double = 31.5204, // Default Lahore/Punjab dairy belt
        @Query("longitude") longitude: Double = 74.3587,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,apparent_temperature,precipitation,weather_code,wind_speed_10m",
        @Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,sunrise,sunset",
        @Query("timezone") timezone: String = "auto"
    ): OpenMeteoResponse
}

data class DailyForecastItem(
    val dayName: String,
    val date: String,
    val maxTemp: Double,
    val minTemp: Double,
    val rainProb: Int,
    val condition: String,
    val iconEmoji: String
)

data class FarmWeatherData(
    val temperature: Double = 32.0,
    val feelsLike: Double = 34.0,
    val humidity: Int = 45,
    val windSpeed: Double = 14.5,
    val rainProbability: Int = 10,
    val condition: String = "Sunny / Warm",
    val weatherEmoji: String = "☀️",
    val sunrise: String = "05:38 AM",
    val sunset: String = "06:42 PM",
    val heatAlertActive: Boolean = true,
    val heatAlertMessage: String = "Heat Warning: High temperature detected. Ensure fresh cool water, shaded sheds, and turn on misting fans for cows and buffaloes.",
    val forecast7Days: List<DailyForecastItem> = listOf(
        DailyForecastItem("Today", "Aug 30", 34.0, 26.0, 10, "Sunny", "☀️"),
        DailyForecastItem("Sun", "Aug 31", 35.0, 27.0, 15, "Hot & Sunny", "☀️"),
        DailyForecastItem("Mon", "Sep 01", 33.0, 26.0, 20, "Partly Cloudy", "⛅"),
        DailyForecastItem("Tue", "Sep 02", 32.0, 25.0, 40, "Scattered Showers", "🌦️"),
        DailyForecastItem("Wed", "Sep 03", 31.0, 24.0, 30, "Cloudy", "☁️"),
        DailyForecastItem("Thu", "Sep 04", 33.0, 25.0, 10, "Sunny", "☀️"),
        DailyForecastItem("Fri", "Sep 05", 34.0, 26.0, 5, "Clear", "☀️")
    )
)

object WeatherApiClient {
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val service: WeatherService = retrofit.create(WeatherService::class.java)

    suspend fun fetchLiveFarmWeather(): FarmWeatherData {
        return withContext(Dispatchers.IO) {
            try {
                val response = service.getFarmWeather()
                val current = response.current
                val daily = response.daily

                val temp = current?.temperature ?: 32.0
                val feels = current?.apparentTemperature ?: (temp + 2.0)
                val hum = current?.relativeHumidity ?: 45
                val wind = current?.windSpeed ?: 12.0
                val rain = current?.precipitation?.toInt() ?: 0

                val code = current?.weatherCode ?: 0
                val (cond, emoji) = decodeWeatherCode(code)

                val sunriseTime = daily?.sunrise?.firstOrNull()?.let { formatTime(it) } ?: "05:38 AM"
                val sunsetTime = daily?.sunset?.firstOrNull()?.let { formatTime(it) } ?: "06:42 PM"

                val isHeatAlert = temp >= 32.0
                val alertMsg = when {
                    temp >= 38.0 -> "🚨 EXTREME HEAT HAZARD (${temp.toInt()}°C): High risk of cattle heat stroke! Keep misting fans and sprinklers on 24/7, add electrolyte supplements to drinking troughs, and feed during cooler evening hours."
                    temp >= 32.0 -> "⚠️ HEAT STRESS ADVISORY (${temp.toInt()}°C): Animals need active cooling. Ensure shaded housing, check automated water bowls, and avoid daytime herd movement."
                    else -> "✅ NORMAL TEMPERATURE: Optimal dairy herd comfort zone."
                }

                val forecastList = mutableListOf<DailyForecastItem>()
                val days = daily?.time ?: emptyList()
                val maxList = daily?.temperatureMax ?: emptyList()
                val minList = daily?.temperatureMin ?: emptyList()
                val rainList = daily?.precipitationProbability ?: emptyList()
                val codeList = daily?.weatherCode ?: emptyList()

                val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
                val inFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

                for (i in days.indices) {
                    val dateStr = days[i]
                    val dayTitle = try {
                        val parsed = inFormat.parse(dateStr)
                        if (i == 0) "Today" else parsed?.let { dayFormat.format(it) } ?: "Day $i"
                    } catch (e: Exception) {
                        "Day $i"
                    }

                    val cCode = codeList.getOrNull(i) ?: 0
                    val (dCond, dEmoji) = decodeWeatherCode(cCode)
                    forecastList.add(
                        DailyForecastItem(
                            dayName = dayTitle,
                            date = dateStr,
                            maxTemp = maxList.getOrNull(i) ?: (temp + 1),
                            minTemp = minList.getOrNull(i) ?: (temp - 6),
                            rainProb = rainList.getOrNull(i) ?: 10,
                            condition = dCond,
                            iconEmoji = dEmoji
                        )
                    )
                }

                FarmWeatherData(
                    temperature = temp,
                    feelsLike = feels,
                    humidity = hum,
                    windSpeed = wind,
                    rainProbability = rain,
                    condition = cond,
                    weatherEmoji = emoji,
                    sunrise = sunriseTime,
                    sunset = sunsetTime,
                    heatAlertActive = isHeatAlert,
                    heatAlertMessage = alertMsg,
                    forecast7Days = if (forecastList.isNotEmpty()) forecastList else FarmWeatherData().forecast7Days
                )
            } catch (e: Exception) {
                // Fallback to default farm weather data if offline or network unavailable
                FarmWeatherData()
            }
        }
    }

    private fun decodeWeatherCode(code: Int): Pair<String, String> {
        return when (code) {
            0 -> "Clear Sky" to "☀️"
            1, 2 -> "Mainly Clear" to "🌤️"
            3 -> "Overcast" to "☁️"
            45, 48 -> "Foggy" to "🌫️"
            51, 53, 55 -> "Drizzle" to "🌦️"
            61, 63, 65 -> "Rain Showers" to "🌧️"
            80, 81, 82 -> "Heavy Rain" to "⛈️"
            95, 96, 99 -> "Thunderstorm" to "🌩️"
            else -> "Sunny & Clear" to "☀️"
        }
    }

    private fun formatTime(isoStr: String): String {
        return try {
            val parts = isoStr.split("T")
            if (parts.size > 1) {
                parts[1]
            } else isoStr
        } catch (e: Exception) {
            isoStr
        }
    }
}
