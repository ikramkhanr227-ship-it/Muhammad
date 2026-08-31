package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import com.example.data.models.TransactionEntity
import com.example.data.models.TransactionType
import com.example.ui.theme.*
import com.example.ui.viewmodel.FarmViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceScreen(
    viewModel: FarmViewModel,
    modifier: Modifier = Modifier
) {
    val transactions by viewModel.transactions.collectAsState()
    var selectedTypeFilter by remember { mutableStateOf<TransactionType?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val financialSummary = viewModel.getFinancialSummary()

    val filteredTransactions = transactions.filter { tx ->
        selectedTypeFilter == null || tx.type == selectedTypeFilter
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = FarmGreenPrimary,
                contentColor = Color.White,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add Entry") },
                modifier = Modifier.testTag("add_transaction_fab")
            )
        }
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Profit & Loss Header Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = FarmGreenDark)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "💰 PROFIT & LOSS / FARM FINANCIALS",
                        color = FarmAmberLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Net Profit: Rs. ${financialSummary.netProfit.toInt()}",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "Total Income", fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                            Text(text = "+ Rs. ${financialSummary.totalIncome.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = FarmGreenContainer)
                        }
                        Column {
                            Text(text = "Total Expenses", fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                            Text(text = "- Rs. ${financialSummary.totalExpense.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = FarmRedLight)
                        }
                        Column {
                            Text(text = "Milk Share", fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                            Text(text = "Rs. ${financialSummary.milkSalesRevenue.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = FarmAmberLight)
                        }
                    }
                }
            }

            // Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedTypeFilter == null,
                    onClick = { selectedTypeFilter = null },
                    label = { Text("All (${transactions.size})") }
                )
                FilterChip(
                    selected = selectedTypeFilter == TransactionType.INCOME,
                    onClick = { selectedTypeFilter = if (selectedTypeFilter == TransactionType.INCOME) null else TransactionType.INCOME },
                    label = { Text("📈 Income (${transactions.count { it.type == TransactionType.INCOME }})") }
                )
                FilterChip(
                    selected = selectedTypeFilter == TransactionType.EXPENSE,
                    onClick = { selectedTypeFilter = if (selectedTypeFilter == TransactionType.EXPENSE) null else TransactionType.EXPENSE },
                    label = { Text("📉 Expenses (${transactions.count { it.type == TransactionType.EXPENSE }})") }
                )
            }

            // Transaction list
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredTransactions, key = { it.id }) { tx ->
                    TransactionRowCard(transaction = tx, onDelete = { viewModel.deleteTransaction(tx) })
                }
            }
        }
    }

    if (showAddDialog) {
        AddTransactionDialog(
            onSave = {
                viewModel.saveTransaction(it)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }
}

@Composable
fun TransactionRowCard(
    transaction: TransactionEntity,
    onDelete: () -> Unit
) {
    val isIncome = transaction.type == TransactionType.INCOME

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (isIncome) FarmGreenLight else FarmRedLight),
                contentAlignment = Alignment.Center
            ) {
                Text(text = if (isIncome) "📈" else "📉", fontSize = 18.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = TextPrimary
                )
                Text(
                    text = "${transaction.category} • ${transaction.date} (${transaction.paymentMethod})",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }

            Text(
                text = "${if (isIncome) "+" else "-"} Rs. ${transaction.amount.toInt()}",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.5.sp,
                color = if (isIncome) FarmGreenPrimary else FarmRed
            )
        }
    }
}

@Composable
fun AddTransactionDialog(
    onSave: (TransactionEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var category by remember { mutableStateOf("Animal Feed") }
    var paymentMethod by remember { mutableStateOf("Cash") }

    val expenseCategories = listOf("Animal Feed", "Employee Salaries", "Veterinary & Medicine", "Electricity & Fuel", "Water & Maintenance", "Transportation")
    val incomeCategories = listOf("Milk Sales", "Livestock Sales", "Manure / Byproducts", "Farm Services")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("➕ Record Financial Entry", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Type selector
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedType == TransactionType.INCOME,
                        onClick = {
                            selectedType = TransactionType.INCOME
                            category = "Milk Sales"
                        },
                        label = { Text("📈 Income") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = selectedType == TransactionType.EXPENSE,
                        onClick = {
                            selectedType = TransactionType.EXPENSE
                            category = "Animal Feed"
                        },
                        label = { Text("📉 Expense") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title / Description") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount (Rs.)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(text = "Category:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                val categories = if (selectedType == TransactionType.INCOME) incomeCategories else expenseCategories
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat, fontSize = 10.5.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amount.toDoubleOrNull() ?: 0.0
                    if (title.isNotBlank() && amt > 0) {
                        onSave(
                            TransactionEntity(
                                date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
                                type = selectedType,
                                category = category,
                                title = title,
                                amount = amt,
                                paymentMethod = paymentMethod
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary)
            ) {
                Text("Save Entry")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
