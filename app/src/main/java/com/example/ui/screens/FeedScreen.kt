package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.FeedItemEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.FarmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    viewModel: FarmViewModel,
    modifier: Modifier = Modifier
) {
    val feedItems by viewModel.feedItems.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var restockTargetItem by remember { mutableStateOf<FeedItemEntity?>(null) }
    var consumeTargetItem by remember { mutableStateOf<FeedItemEntity?>(null) }

    val totalAvailableKg = feedItems.sumOf { it.availableQty }
    val totalDailyConsumptionKg = feedItems.sumOf { it.dailyConsumption }
    val lowStockCount = feedItems.count { it.availableQty <= it.lowStockThreshold }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = FarmGreenPrimary,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_feed_fab")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Feed Type")
            }
        }
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Header summary
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = FarmGreenDark)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🥬 FEED & NUTRITION INVENTORY",
                        color = FarmAmberLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Total Stock: ${totalAvailableKg.toInt()} kg / Units",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Daily Herd Consumption: ~${totalDailyConsumptionKg.toInt()} kg/day",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )

                    if (lowStockCount > 0) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = FarmRed
                        ) {
                            Text(
                                text = "⚠️ $lowStockCount Feed Types Running Low on Stock!",
                                color = Color.White,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Feed Items list
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(feedItems, key = { it.id }) { feed ->
                    FeedCardItem(
                        feed = feed,
                        onRestock = { restockTargetItem = feed },
                        onConsume = { consumeTargetItem = feed },
                        onDelete = { viewModel.deleteFeedItem(feed) }
                    )
                }
            }
        }
    }

    // Quick Restock Dialog
    if (restockTargetItem != null) {
        RestockFeedDialog(
            feedItem = restockTargetItem!!,
            onConfirm = { addedQty, cost ->
                viewModel.quickRestockFeed(restockTargetItem!!, addedQty, cost)
                restockTargetItem = null
            },
            onDismiss = { restockTargetItem = null }
        )
    }

    // Log Consumption Dialog
    if (consumeTargetItem != null) {
        ConsumeFeedDialog(
            feedItem = consumeTargetItem!!,
            onConfirm = { consumed ->
                viewModel.logFeedConsumption(consumeTargetItem!!, consumed)
                consumeTargetItem = null
            },
            onDismiss = { consumeTargetItem = null }
        )
    }

    // Add New Feed Dialog
    if (showAddDialog) {
        AddNewFeedDialog(
            onSave = {
                viewModel.saveFeedItem(it)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }
}

@Composable
fun FeedCardItem(
    feed: FeedItemEntity,
    onRestock: () -> Unit,
    onConsume: () -> Unit,
    onDelete: () -> Unit
) {
    val isLowStock = feed.availableQty <= feed.lowStockThreshold
    val stockPercent = ((feed.availableQty / feed.requiredQuantity).coerceIn(0.0, 1.0)).toFloat()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = androidx.compose.foundation.BorderStroke(
            if (isLowStock) 1.5.dp else 1.dp,
            if (isLowStock) FarmRed.copy(alpha = 0.6f) else CardBorder
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = feed.feedType,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = "Supplier: ${feed.supplier} • Bought on: ${feed.purchaseDate}",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isLowStock) FarmRedLight else FarmGreenLight
                ) {
                    Text(
                        text = if (isLowStock) "⚠️ Low Stock" else "✓ In Stock",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isLowStock) FarmRed else FarmGreenDark,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Stock progress bar
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Available: ${feed.availableQty.toInt()} ${feed.unit}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (isLowStock) FarmRed else FarmGreenDark
                    )
                    Text(
                        text = "Target: ${feed.requiredQuantity.toInt()} ${feed.unit}",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { stockPercent },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (isLowStock) FarmRed else FarmGreenPrimary,
                    trackColor = SurfaceVariantLight
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Daily: ~${feed.dailyConsumption.toInt()} ${feed.unit}/day",
                    fontSize = 11.sp,
                    color = TextSecondary
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onConsume,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text("Log Use", fontSize = 11.sp)
                    }

                    Button(
                        onClick = onRestock,
                        colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text("+ Restock", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun RestockFeedDialog(
    feedItem: FeedItemEntity,
    onConfirm: (Double, Double) -> Unit,
    onDismiss: () -> Unit
) {
    var addedAmount by remember { mutableStateOf("1000") }
    var cost by remember { mutableStateOf("25000") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "📥 Restock ${feedItem.feedType}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Current Stock: ${feedItem.availableQty} ${feedItem.unit}", fontSize = 12.sp, color = TextSecondary)
                OutlinedTextField(
                    value = addedAmount,
                    onValueChange = { addedAmount = it },
                    label = { Text("Quantity to Add (${feedItem.unit})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = cost,
                    onValueChange = { cost = it },
                    label = { Text("Total Purchase Cost (Rs.)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val q = addedAmount.toDoubleOrNull() ?: 0.0
                    val c = cost.toDoubleOrNull() ?: 0.0
                    onConfirm(q, c)
                },
                colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary)
            ) {
                Text("Confirm Purchase")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ConsumeFeedDialog(
    feedItem: FeedItemEntity,
    onConfirm: (Double) -> Unit,
    onDismiss: () -> Unit
) {
    var consumedQty by remember { mutableStateOf(feedItem.dailyConsumption.toInt().toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "🥣 Log Feed Usage: ${feedItem.feedType}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Available: ${feedItem.availableQty} ${feedItem.unit}", fontSize = 12.sp, color = TextSecondary)
                OutlinedTextField(
                    value = consumedQty,
                    onValueChange = { consumedQty = it },
                    label = { Text("Quantity Consumed (${feedItem.unit})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val q = consumedQty.toDoubleOrNull() ?: 0.0
                    onConfirm(q)
                },
                colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary)
            ) {
                Text("Deduct from Stock")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddNewFeedDialog(
    onSave: (FeedItemEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var feedType by remember { mutableStateOf("") }
    var availableQty by remember { mutableStateOf("1000") }
    var unit by remember { mutableStateOf("kg") }
    var dailyConsumption by remember { mutableStateOf("150") }
    var requiredQuantity by remember { mutableStateOf("3000") }
    var lowStockThreshold by remember { mutableStateOf("400") }
    var supplier by remember { mutableStateOf("Punjab Agro Feeds") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("➕ Add Feed Stock Category", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = feedType,
                    onValueChange = { feedType = it },
                    label = { Text("Feed Name (e.g. Silage, Wheat Straw)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = availableQty,
                        onValueChange = { availableQty = it },
                        label = { Text("Initial Qty") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Unit (kg/bags)") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dailyConsumption,
                        onValueChange = { dailyConsumption = it },
                        label = { Text("Daily Use") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = lowStockThreshold,
                        onValueChange = { lowStockThreshold = it },
                        label = { Text("Low Alert Qty") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = supplier,
                    onValueChange = { supplier = it },
                    label = { Text("Supplier Name") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (feedType.isNotBlank()) {
                        onSave(
                            FeedItemEntity(
                                feedType = feedType,
                                availableQty = availableQty.toDoubleOrNull() ?: 1000.0,
                                unit = unit,
                                dailyConsumption = dailyConsumption.toDoubleOrNull() ?: 100.0,
                                requiredQuantity = requiredQuantity.toDoubleOrNull() ?: 3000.0,
                                lowStockThreshold = lowStockThreshold.toDoubleOrNull() ?: 400.0,
                                supplier = supplier
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary)
            ) {
                Text("Add Feed Category")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
