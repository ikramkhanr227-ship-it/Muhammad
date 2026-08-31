package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.data.models.FarmSettingsEntity
import com.example.data.models.UserRole
import com.example.ui.theme.*
import com.example.ui.viewmodel.FarmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FarmSettingsScreen(
    viewModel: FarmViewModel,
    modifier: Modifier = Modifier
) {
    val currentRole by viewModel.currentRole.collectAsState()
    val settings by viewModel.farmSettings.collectAsState()

    var farmName by remember(settings) { mutableStateOf(settings.farmName) }
    var ownerName by remember(settings) { mutableStateOf(settings.ownerName) }
    var contactPhone by remember(settings) { mutableStateOf(settings.phone) }
    var contactEmail by remember(settings) { mutableStateOf(settings.email) }
    var address by remember(settings) { mutableStateOf(settings.address) }
    var currency by remember(settings) { mutableStateOf(settings.currency) }
    var defaultMilkPrice by remember(settings) { mutableStateOf(settings.defaultMilkPrice.toString()) }
    var lowFeedThresholdKg by remember(settings) { mutableStateOf(settings.lowFeedThresholdKg.toString()) }
    var enableHeatAlerts by remember(settings) { mutableStateOf(settings.enableHeatAlerts) }
    var enableLowFeedAlerts by remember(settings) { mutableStateOf(settings.enableLowFeedAlerts) }

    var snackbarMessage by remember { mutableStateOf<String?>(null) }
    val isCeoOrOwner = currentRole == UserRole.ADMIN

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp)
    ) {
        // Header
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("farm_settings_header_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = FarmGreenDark)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "⚙️", fontSize = 28.sp)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Farm Configuration & Settings",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Enterprise identity, currency, & technology infrastructure",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Farm Identity Section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "🏢 Farm Identity & Metadata",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = FarmGreenDark
                    )

                    OutlinedTextField(
                        value = farmName,
                        onValueChange = { farmName = it },
                        label = { Text("Official Farm Name") },
                        enabled = isCeoOrOwner,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = ownerName,
                        onValueChange = { ownerName = it },
                        label = { Text("CEO / Owner Name") },
                        enabled = isCeoOrOwner,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Farm Physical Location") },
                        enabled = isCeoOrOwner,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = contactPhone,
                            onValueChange = { contactPhone = it },
                            label = { Text("Contact Phone") },
                            enabled = isCeoOrOwner,
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = currency,
                            onValueChange = { currency = it },
                            label = { Text("Currency") },
                            enabled = isCeoOrOwner,
                            singleLine = true,
                            modifier = Modifier.weight(0.7f)
                        )
                    }

                    OutlinedTextField(
                        value = contactEmail,
                        onValueChange = { contactEmail = it },
                        label = { Text("Official Email") },
                        enabled = isCeoOrOwner,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = defaultMilkPrice,
                            onValueChange = { defaultMilkPrice = it },
                            label = { Text("Milk Rate (Rs/L)") },
                            enabled = isCeoOrOwner,
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = lowFeedThresholdKg,
                            onValueChange = { lowFeedThresholdKg = it },
                            label = { Text("Low Feed Alert (Kg)") },
                            enabled = isCeoOrOwner,
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (isCeoOrOwner) {
                        Button(
                            onClick = {
                                val updated = settings.copy(
                                    farmName = farmName,
                                    ownerName = ownerName,
                                    phone = contactPhone,
                                    email = contactEmail,
                                    address = address,
                                    currency = currency,
                                    defaultMilkPrice = defaultMilkPrice.toDoubleOrNull() ?: 185.0,
                                    lowFeedThresholdKg = lowFeedThresholdKg.toDoubleOrNull() ?: 200.0,
                                    enableHeatAlerts = enableHeatAlerts,
                                    enableLowFeedAlerts = enableLowFeedAlerts
                                )
                                viewModel.updateFarmSettings(updated)
                                snackbarMessage = "Farm settings saved successfully!"
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(text = "Save Farm Settings", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Operational Alerts Configuration
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "🔔 Automated Farm Alerts & Sensors",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = FarmGreenDark
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Extreme Heat Stress Alerts (>40°C)", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(text = "Trigger cooling sprinkler protocols and livestock water warnings", fontSize = 11.sp, color = TextSecondary)
                        }
                        Switch(
                            checked = enableHeatAlerts,
                            onCheckedChange = {
                                enableHeatAlerts = it
                                val updated = settings.copy(enableHeatAlerts = it)
                                viewModel.updateFarmSettings(updated)
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = FarmGreenPrimary)
                        )
                    }

                    Divider(color = CardBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Low Feed Inventory Alert", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(text = "Alert manager when stock drops below threshold", fontSize = 11.sp, color = TextSecondary)
                        }
                        Switch(
                            checked = enableLowFeedAlerts,
                            onCheckedChange = {
                                enableLowFeedAlerts = it
                                val updated = settings.copy(enableLowFeedAlerts = it)
                                viewModel.updateFarmSettings(updated)
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = FarmGreenPrimary)
                        )
                    }
                }
            }
        }

        // Cloud Infrastructure & Multi-User Synchronization Status
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "☁️ Cloud Synchronization & Multi-User Architecture",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = FarmGreenDark
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = FarmGreenLight,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "⚡", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Real-Time Cloud Multi-User Engine Active",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = FarmGreenDark
                                )
                                Text(
                                    text = "Firebase Auth + Encrypted Multi-User Storage & Room Cache",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // FARIKRAM LLC Technology Partner Information Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceVariantLight),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "🌐", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "FARIKRAM LLC — Technology Partner",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = FarmGreenDark
                        )
                    }

                    Text(
                        text = "Al Hanif Dairy Farm management software is engineered and supported by FARIKRAM LLC. Providing agricultural enterprise platforms, cloud database solutions, and automated farm IoT monitoring.",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        lineHeight = 16.sp
                    )

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Software Version", fontSize = 12.sp, color = TextSecondary)
                            Text(text = "v3.2.0 (Enterprise Multi-User)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = FarmGreenDark)
                        }
                    }
                }
            }
        }
    }

    snackbarMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { snackbarMessage = null },
            title = { Text("Settings Updated", fontWeight = FontWeight.Bold) },
            text = { Text(msg) },
            confirmButton = {
                Button(
                    onClick = { snackbarMessage = null },
                    colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary)
                ) {
                    Text("OK")
                }
            }
        )
    }
}
