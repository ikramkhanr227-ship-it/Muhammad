package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.MilkRecordEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.FarmViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MilkScreen(
    viewModel: FarmViewModel,
    modifier: Modifier = Modifier
) {
    val milkRecords by viewModel.milkRecords.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    val totalProductionAllTime = milkRecords.sumOf { it.totalMilk }
    val totalRevenueAllTime = milkRecords.sumOf { it.totalRevenue }
    val latestRecord = milkRecords.firstOrNull()

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = FarmGreenPrimary,
                contentColor = Color.White,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Log Daily Milk") },
                modifier = Modifier.testTag("add_milk_fab")
            )
        }
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Summary banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = FarmGreenDark)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🥛 MILK PRODUCTION & YIELD LOG",
                        color = FarmAmberLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (latestRecord != null) "${latestRecord.totalMilk.toInt()} Liters (${latestRecord.date})" else "1,100 Liters Today",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Morning: ${latestRecord?.morningMilk?.toInt() ?: 600} L • Evening: ${latestRecord?.eveningMilk?.toInt() ?: 500} L",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 11.5.sp
                        )
                        Text(
                            text = "Rev: Rs. ${latestRecord?.totalRevenue?.toInt() ?: 180000}",
                            color = FarmAmberLight,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Records list
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(milkRecords, key = { it.id }) { record ->
                    MilkLogCard(record = record, onDelete = { viewModel.deleteMilkRecord(record) })
                }
            }
        }
    }

    if (showAddDialog) {
        AddMilkRecordDialog(
            onSave = {
                viewModel.saveMilkRecord(it)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }
}

@Composable
fun MilkLogCard(
    record: MilkRecordEntity,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "📅 ${record.date}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = "Total Yield: ${record.totalMilk.toInt()} Liters",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = FarmBlue
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = FarmGreenLight
                ) {
                    Text(
                        text = "Rs. ${record.totalRevenue.toInt()} Sold",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = FarmGreenDark,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp), color = CardBorder.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "🌅 Morning", fontSize = 10.sp, color = TextSecondary)
                    Text(text = "${record.morningMilk.toInt()} L", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                }
                Column {
                    Text(text = "🌇 Evening", fontSize = 10.sp, color = TextSecondary)
                    Text(text = "${record.eveningMilk.toInt()} L", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                }
                Column {
                    Text(text = "🚚 Sold to Dairy", fontSize = 10.sp, color = TextSecondary)
                    Text(text = "${record.milkSold.toInt()} L (@Rs. ${record.milkPricePerLiter.toInt()})", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = FarmGreenPrimary)
                }
                Column {
                    Text(text = "🏡 Farm Used", fontSize = 10.sp, color = TextSecondary)
                    Text(text = "${record.milkUsedOnFarm.toInt()} L", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                }
            }
        }
    }
}

@Composable
fun AddMilkRecordDialog(
    onSave: (MilkRecordEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var date by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())) }
    var morningMilk by remember { mutableStateOf("620") }
    var eveningMilk by remember { mutableStateOf("510") }
    var farmUsed by remember { mutableStateOf("50") }
    var pricePerLiter by remember { mutableStateOf("175") }

    val morning = morningMilk.toDoubleOrNull() ?: 0.0
    val evening = eveningMilk.toDoubleOrNull() ?: 0.0
    val used = farmUsed.toDoubleOrNull() ?: 0.0
    val price = pricePerLiter.toDoubleOrNull() ?: 175.0

    val total = morning + evening
    val sold = (total - used).coerceAtLeast(0.0)
    val revenue = sold * price

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("🥛 Log Daily Milk Yield", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Record Date") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = morningMilk,
                        onValueChange = { morningMilk = it },
                        label = { Text("Morning (L)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = eveningMilk,
                        onValueChange = { eveningMilk = it },
                        label = { Text("Evening (L)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = farmUsed,
                        onValueChange = { farmUsed = it },
                        label = { Text("Farm Used (L)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = pricePerLiter,
                        onValueChange = { pricePerLiter = it },
                        label = { Text("Rate / Liter (Rs.)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = FarmGreenLight,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(text = "Total Yield: ${total.toInt()} Liters", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = FarmGreenDark)
                        Text(text = "Commercial Sold: ${sold.toInt()} Liters", fontSize = 11.5.sp, color = TextPrimary)
                        Text(text = "Total Revenue: Rs. ${revenue.toInt()}", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = FarmGreenPrimary)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        MilkRecordEntity(
                            date = date,
                            animalId = "Whole Herd",
                            morningMilk = morning,
                            eveningMilk = evening,
                            totalMilk = total,
                            milkSold = sold,
                            milkUsedOnFarm = used,
                            milkPricePerLiter = price,
                            totalRevenue = revenue
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary)
            ) {
                Text("Save Milk Log")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
