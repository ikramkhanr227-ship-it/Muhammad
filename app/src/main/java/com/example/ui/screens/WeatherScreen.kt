package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.remote.FarmWeatherData
import com.example.ui.theme.*
import com.example.ui.viewmodel.FarmViewModel

@Composable
fun WeatherScreen(
    viewModel: FarmViewModel,
    modifier: Modifier = Modifier
) {
    val weatherData by viewModel.weatherData.collectAsState()
    val isWeatherLoading by viewModel.isWeatherLoading.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("weather_screen_scroll"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Main Weather Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = FarmGreenDark)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(FarmGreenDark, FarmGreenPrimary)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "LIVE FARM METEOROLOGY",
                                    color = FarmAmberLight,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.2.sp
                                )
                                Text(
                                    text = "Dairy Herd Environment",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            IconButton(
                                onClick = { viewModel.refreshWeather() }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Refresh Weather",
                                    tint = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${weatherData.temperature.toInt()}°C",
                                    color = Color.White,
                                    fontSize = 48.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Feels like ${weatherData.feelsLike.toInt()}°C • ${weatherData.condition}",
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Text(text = weatherData.weatherEmoji, fontSize = 54.sp)
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Divider(color = Color.White.copy(alpha = 0.2f))
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            WeatherMetricPill("💧 Humidity", "${weatherData.humidity}%")
                            WeatherMetricPill("💨 Wind", "${weatherData.windSpeed.toInt()} km/h")
                            WeatherMetricPill("🌧 Rain Prob", "${weatherData.rainProbability}%")
                            WeatherMetricPill("🌅 Sunrise", weatherData.sunrise)
                        }
                    }
                }
            }
        }

        // Dedicated Heat Stress & Cooling Advisory Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (weatherData.heatAlertActive) FarmRedLight else FarmGreenLight
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.5.dp,
                    if (weatherData.heatAlertActive) FarmRed.copy(alpha = 0.5f) else FarmGreenPrimary.copy(alpha = 0.5f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = if (weatherData.heatAlertActive) "🚨" else "✅", fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (weatherData.heatAlertActive) "Livestock Heat Stress Alert (${weatherData.temperature.toInt()}°C)" else "Optimal Cattle Climate",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = if (weatherData.heatAlertActive) FarmRed else FarmGreenDark
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = weatherData.heatAlertMessage,
                        fontSize = 12.5.sp,
                        color = TextPrimary,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "🐄 Recommended Dairy Barn Protocols:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "• Activate barn ceiling misting fans and water sprayers.", fontSize = 11.5.sp, color = TextSecondary)
                    Text(text = "• Keep fresh drinking troughs clean with 24/7 cool water access.", fontSize = 11.5.sp, color = TextSecondary)
                    Text(text = "• Shift heavy feed rations to early morning (05:00 AM) and late evening.", fontSize = 11.5.sp, color = TextSecondary)
                    Text(text = "• Provide additional electrolytes in mineral mix for lactating cows.", fontSize = 11.5.sp, color = TextSecondary)
                }
            }
        }

        // 7-Day Weather Forecast
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📅 7-Day Farm Forecast",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    weatherData.forecast7Days.forEach { day ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(0.35f)
                            ) {
                                Text(text = day.iconEmoji, fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(text = day.dayName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextPrimary)
                                    Text(text = day.date, fontSize = 10.sp, color = TextSecondary)
                                }
                            }

                            Text(
                                text = day.condition,
                                fontSize = 11.5.sp,
                                color = TextSecondary,
                                modifier = Modifier.weight(0.35f)
                            )

                            Row(
                                horizontalArrangement = Arrangement.End,
                                modifier = Modifier.weight(0.3f)
                            ) {
                                Text(
                                    text = "${day.maxTemp.toInt()}°C",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${day.minTemp.toInt()}°C",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                        if (day != weatherData.forecast7Days.last()) {
                            Divider(color = CardBorder.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeatherMetricPill(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text(text = label, color = Color.White.copy(alpha = 0.75f), fontSize = 10.sp)
    }
}
