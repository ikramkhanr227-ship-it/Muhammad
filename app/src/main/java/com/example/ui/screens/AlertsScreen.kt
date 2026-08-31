package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.AlertSeverity
import com.example.data.repository.AlertType
import com.example.data.repository.FarmAlert
import com.example.ui.theme.*
import com.example.ui.viewmodel.FarmScreen
import com.example.ui.viewmodel.FarmViewModel

@Composable
fun AlertsScreen(
    viewModel: FarmViewModel,
    modifier: Modifier = Modifier
) {
    val alerts by viewModel.alerts.collectAsState()

    val criticalAlerts = alerts.filter { it.severity == AlertSeverity.CRITICAL }
    val warningAlerts = alerts.filter { it.severity == AlertSeverity.WARNING }
    val infoAlerts = alerts.filter { it.severity == AlertSeverity.INFO }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("alerts_screen_scroll")
    ) {
        // Header
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = FarmGreenDark)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "🔔 AUTOMATED FARM NOTIFICATIONS & ALERTS",
                    color = FarmAmberLight,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${alerts.size} Active System Alerts & Reminders",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Live monitoring of feed shortages, cattle medicals, employee absences & heat alerts.",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 11.5.sp
                )
            }
        }

        if (alerts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "🎉", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "All Farm Systems Optimal!", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
                    Text(text = "No pending health warnings, feed shortages or alerts.", fontSize = 12.sp, color = TextSecondary)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (criticalAlerts.isNotEmpty()) {
                    item {
                        Text(
                            text = "🚨 Critical Attention Required (${criticalAlerts.size})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = FarmRed
                        )
                    }
                    items(criticalAlerts, key = { it.id }) { alert ->
                        AlertCardItem(alert = alert, onActionClick = {
                            navigateToAlertTarget(alert.type, viewModel)
                        })
                    }
                }

                if (warningAlerts.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "⚠️ Farm Warnings & Reminders (${warningAlerts.size})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = FarmAmber
                        )
                    }
                    items(warningAlerts, key = { it.id }) { alert ->
                        AlertCardItem(alert = alert, onActionClick = {
                            navigateToAlertTarget(alert.type, viewModel)
                        })
                    }
                }

                if (infoAlerts.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "ℹ️ Informational Reminders (${infoAlerts.size})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = FarmBlue
                        )
                    }
                    items(infoAlerts, key = { it.id }) { alert ->
                        AlertCardItem(alert = alert, onActionClick = {
                            navigateToAlertTarget(alert.type, viewModel)
                        })
                    }
                }
            }
        }
    }
}

private fun navigateToAlertTarget(type: AlertType, viewModel: FarmViewModel) {
    when (type) {
        AlertType.FEED_LOW_STOCK -> viewModel.currentScreen.value = FarmScreen.FEED
        AlertType.EMPLOYEE_ABSENT -> viewModel.currentScreen.value = FarmScreen.ATTENDANCE
        AlertType.SALARY_DUE -> viewModel.currentScreen.value = FarmScreen.SALARIES
        AlertType.VACCINATION_DUE, AlertType.SICK_ANIMAL, AlertType.PREGNANCY_DELIVERY -> viewModel.currentScreen.value = FarmScreen.ANIMALS
        AlertType.TASK_DEADLINE -> viewModel.currentScreen.value = FarmScreen.TASKS
        AlertType.HEAT_WEATHER -> viewModel.currentScreen.value = FarmScreen.WEATHER
    }
}

@Composable
fun AlertCardItem(
    alert: FarmAlert,
    onActionClick: () -> Unit
) {
    val (bgColor, borderColor, emoji) = when (alert.severity) {
        AlertSeverity.CRITICAL -> Triple(FarmRedLight, FarmRed.copy(alpha = 0.5f), "🚨")
        AlertSeverity.WARNING -> Triple(FarmAmberLight, FarmAmber.copy(alpha = 0.5f), "⚠️")
        AlertSeverity.INFO -> Triple(FarmBlueLight, FarmBlue.copy(alpha = 0.5f), "ℹ️")
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onActionClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Text(text = emoji, fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = alert.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = TextPrimary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.White.copy(alpha = 0.8f)
                ) {
                    Text(
                        text = alert.date,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = alert.description,
                fontSize = 12.sp,
                color = TextPrimary,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "Take Action ➔",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = FarmGreenDark
                )
            }
        }
    }
}
