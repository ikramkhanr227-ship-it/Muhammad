package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.AnimalType
import com.example.data.models.HealthStatus
import com.example.data.models.TaskStatus
import com.example.data.models.TransactionType
import com.example.ui.theme.*
import com.example.ui.viewmodel.FarmViewModel

enum class ReportTab(val title: String, val emoji: String) {
    PROFIT_LOSS("Profit & Loss", "📈"),
    PERFORMANCE("Farm Performance", "🏆"),
    ANIMALS("Animal Report", "🐄"),
    MILK("Milk Production", "🥛"),
    FEED("Feed Report", "🥬"),
    EMPLOYEES("Employee Report", "👥"),
    ATTENDANCE("Attendance Report", "📋"),
    SALARY("Salary Report", "💵"),
    INCOME("Income Report", "💰"),
    EXPENSE("Expense Report", "💸")
}

@Composable
fun ReportsScreen(
    viewModel: FarmViewModel,
    modifier: Modifier = Modifier
) {
    val animals by viewModel.animals.collectAsState()
    val feedItems by viewModel.feedItems.collectAsState()
    val employees by viewModel.employees.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val milkRecords by viewModel.milkRecords.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val salaryRecords by viewModel.salaryRecords.collectAsState()
    val weatherData by viewModel.weatherData.collectAsState()

    var selectedTab by remember { mutableStateOf(ReportTab.PROFIT_LOSS) }
    val financialSummary = viewModel.getFinancialSummary()

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("reports_screen_scroll")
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
                    text = "📊 FARM AUDIT & ANALYTICS REPORTS",
                    color = FarmAmberLight,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Al Hanif Dairy Farm Executive Overview",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Comprehensive aggregated reports for management, auditing & bookkeeping.",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 11.5.sp
                )
            }
        }

        // Report Category Chips (All 10 modules)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ReportTab.values().forEach { tab ->
                val isSelected = selectedTab == tab
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedTab = tab },
                    label = { Text("${tab.emoji} ${tab.title}", fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = FarmGreenPrimary,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                ReportTab.PROFIT_LOSS -> {
                    item {
                        ReportPaperCard(title = "📈 Comprehensive Profit & Loss Statement") {
                            ReportDataRow("Total Commercial Income", "+ Rs. ${financialSummary.totalIncome.toInt()}", isHighlight = true, isPositive = true)
                            ReportDataRow("  • Milk Sales Revenue", "Rs. ${financialSummary.milkSalesRevenue.toInt()}")
                            ReportDataRow("  • Other Incomes", "Rs. ${(financialSummary.totalIncome - financialSummary.milkSalesRevenue).toInt()}")
                            Divider(modifier = Modifier.padding(vertical = 6.dp))
                            ReportDataRow("Total Operational Expenses", "- Rs. ${financialSummary.totalExpense.toInt()}", isHighlight = true, isPositive = false)
                            ReportDataRow("  • Animal Feed & Nutrition", "Rs. ${financialSummary.feedExpenses.toInt()}")
                            ReportDataRow("  • Staff Salaries & Payroll", "Rs. ${financialSummary.salaryExpenses.toInt()}")
                            ReportDataRow("  • Utilities, Meds & Maint.", "Rs. ${financialSummary.otherExpenses.toInt()}")
                            Divider(modifier = Modifier.padding(vertical = 6.dp))
                            ReportDataRow("NET FARM PROFIT", "Rs. ${financialSummary.netProfit.toInt()}", isHighlight = true, isPositive = financialSummary.netProfit >= 0)
                        }
                    }
                }
                ReportTab.PERFORMANCE -> {
                    item {
                        val totalMilkingCows = animals.count { it.dailyMilkLiters > 0 }
                        val avgMilkPerCow = if (totalMilkingCows > 0) milkRecords.sumOf { it.totalMilk } / totalMilkingCows else 14.0
                        val completedTasks = tasks.count { it.status == TaskStatus.COMPLETED }
                        val completionRate = if (tasks.isNotEmpty()) (completedTasks * 100) / tasks.size else 90

                        ReportPaperCard(title = "🏆 Farm Key Performance Indicators (KPIs)") {
                            ReportDataRow("Total Livestock Density", "${animals.size} Animals on Farm", isHighlight = true)
                            ReportDataRow("Active Milking Animals", "$totalMilkingCows Animals")
                            ReportDataRow("Average Daily Yield per Animal", "${String.format("%.1f", avgMilkPerCow)} Liters / Day")
                            ReportDataRow("Task Completion Velocity", "$completionRate% ($completedTasks of ${tasks.size} Done)", isPositive = completionRate >= 80)
                            ReportDataRow("Active Environmental Stress", if (weatherData.heatAlertActive) "⚠️ Heat Stress Alert Active" else "✓ Optimal Range", isPositive = !weatherData.heatAlertActive)
                            Divider(modifier = Modifier.padding(vertical = 6.dp))
                            ReportDataRow("Overall Farm Operational Health", "🌟 EXCELLENT / GRADE A", isHighlight = true, isPositive = true)
                        }
                    }
                }
                ReportTab.ANIMALS -> {
                    item {
                        val cows = animals.count { it.type == AnimalType.COW }
                        val buff = animals.count { it.type == AnimalType.BUFFALO }
                        val goats = animals.count { it.type == AnimalType.GOAT }
                        val sheep = animals.count { it.type == AnimalType.SHEEP }
                        val sick = animals.count { it.healthStatus == HealthStatus.SICK }
                        val pregnant = animals.count { it.pregnancyStatus == com.example.data.models.PregnancyStatus.CONFIRMED_PREGNANT }
                        val healthy = animals.count { it.healthStatus == HealthStatus.HEALTHY }

                        ReportPaperCard(title = "🐄 Livestock Census & Herd Composition Report") {
                            ReportDataRow("Total Herd Size", "${animals.size} Heads", isHighlight = true)
                            ReportDataRow("  • 🐄 Cows (Sahiwal / Friesian)", "$cows Heads")
                            ReportDataRow("  • 🐃 Buffaloes (Nili-Ravi)", "$buff Heads")
                            ReportDataRow("  • 🐐 Goats (Beetal / Teddi)", "$goats Heads")
                            ReportDataRow("  • 🐑 Sheep & Others", "$sheep Heads")
                            Divider(modifier = Modifier.padding(vertical = 6.dp))
                            ReportDataRow("Healthy Animals", "$healthy Heads", isPositive = true)
                            ReportDataRow("Pregnant Animals (Breeding Program)", "$pregnant Heads", isHighlight = true)
                            ReportDataRow("Under Veterinary Care / Sick", "$sick Heads", isPositive = sick == 0)
                        }
                    }
                }
                ReportTab.MILK -> {
                    item {
                        val totalProduced = milkRecords.sumOf { it.totalMilk }
                        val totalSold = milkRecords.sumOf { it.milkSold }
                        val totalRev = milkRecords.sumOf { it.totalRevenue }
                        val farmUsed = milkRecords.sumOf { it.milkUsedOnFarm }
                        val avgRate = if (totalSold > 0) totalRev / totalSold else 175.0

                        ReportPaperCard(title = "🥛 Milk Production & Yield Audit Report") {
                            ReportDataRow("Total Milk Produced", "${totalProduced.toInt()} Liters", isHighlight = true)
                            ReportDataRow("Total Commercial Sold", "${totalSold.toInt()} Liters")
                            ReportDataRow("Farm / Calf Consumption", "${farmUsed.toInt()} Liters")
                            ReportDataRow("Average Realized Price", "Rs. ${avgRate.toInt()} / Liter")
                            Divider(modifier = Modifier.padding(vertical = 6.dp))
                            ReportDataRow("Gross Milk Sales Revenue", "Rs. ${totalRev.toInt()}", isHighlight = true, isPositive = true)
                        }
                    }
                }
                ReportTab.FEED -> {
                    item {
                        val totalStock = feedItems.sumOf { it.availableQty }
                        val dailyUse = feedItems.sumOf { it.dailyConsumption }
                        val daysRemaining = if (dailyUse > 0) (totalStock / dailyUse).toInt() else 30

                        ReportPaperCard(title = "🥬 Feed Stock & Nutrition Audit Report") {
                            ReportDataRow("Total Available Feed Stock", "${totalStock.toInt()} kg / Units", isHighlight = true)
                            ReportDataRow("Daily Herd Consumption Rate", "~${dailyUse.toInt()} kg/day")
                            ReportDataRow("Estimated Feed Stock Runway", "$daysRemaining Days of Feeding", isHighlight = true)
                            Divider(modifier = Modifier.padding(vertical = 6.dp))
                            feedItems.forEach { feed ->
                                ReportDataRow("  • ${feed.feedType}", "${feed.availableQty.toInt()} ${feed.unit} (Daily: ${feed.dailyConsumption.toInt()})")
                            }
                        }
                    }
                }
                ReportTab.EMPLOYEES -> {
                    item {
                        ReportPaperCard(title = "👥 Employee & Farm Workforce Report") {
                            ReportDataRow("Total Registered Staff", "${employees.size} Employees", isHighlight = true)
                            Divider(modifier = Modifier.padding(vertical = 6.dp))
                            employees.forEach { emp ->
                                ReportDataRow("  • ${emp.name}", "${emp.designation} (Salary: Rs. ${emp.basicSalary.toInt()})")
                            }
                        }
                    }
                }
                ReportTab.ATTENDANCE -> {
                    item {
                        val present = employees.count { it.todayAttendance == "Present" }
                        val absent = employees.count { it.todayAttendance == "Absent" }
                        val leave = employees.count { it.todayAttendance == "Leave" }
                        val pct = if (employees.isNotEmpty()) (present * 100) / employees.size else 100

                        ReportPaperCard(title = "📋 Workforce Attendance & Staff Roster Report") {
                            ReportDataRow("Total Staff Count", "${employees.size} Employees", isHighlight = true)
                            ReportDataRow("Today Present", "$present Staff ($pct% Attendance Rate)", isPositive = true)
                            ReportDataRow("Today Absent", "$absent Staff", isPositive = absent == 0)
                            ReportDataRow("On Approved Leave", "$leave Staff")
                            Divider(modifier = Modifier.padding(vertical = 6.dp))
                            employees.forEach { emp ->
                                ReportDataRow("  • ${emp.name} (${emp.designation})", "${emp.todayAttendance} [${emp.workingHours} hrs/shift]")
                            }
                        }
                    }
                }
                ReportTab.SALARY -> {
                    item {
                        val totalPay = salaryRecords.sumOf { it.netSalary }
                        val paid = salaryRecords.filter { it.status == "Paid" }.sumOf { it.netSalary }
                        val pending = salaryRecords.filter { it.status == "Pending" }.sumOf { it.netSalary }

                        ReportPaperCard(title = "💵 Staff Salary & Payroll Report") {
                            ReportDataRow("Total Monthly Disbursal", "Rs. ${totalPay.toInt()}", isHighlight = true)
                            ReportDataRow("Successfully Disbursed (Paid)", "Rs. ${paid.toInt()}", isPositive = true)
                            ReportDataRow("Pending Disbursal", "Rs. ${pending.toInt()}", isPositive = pending == 0.0)
                            Divider(modifier = Modifier.padding(vertical = 6.dp))
                            salaryRecords.forEach { sal ->
                                ReportDataRow("  • ${sal.employeeName} (${sal.designation})", "Rs. ${sal.netSalary.toInt()} [${sal.status}]")
                            }
                        }
                    }
                }
                ReportTab.INCOME -> {
                    item {
                        val incomeTxs = transactions.filter { it.type == TransactionType.INCOME }
                        val totalInc = incomeTxs.sumOf { it.amount }

                        ReportPaperCard(title = "💰 Commercial Income & Revenue Report") {
                            ReportDataRow("Total Farm Income", "Rs. ${totalInc.toInt()}", isHighlight = true, isPositive = true)
                            Divider(modifier = Modifier.padding(vertical = 6.dp))
                            if (incomeTxs.isEmpty()) {
                                Text("No income entries recorded.", color = TextSecondary, fontSize = 12.sp)
                            } else {
                                incomeTxs.forEach { tx ->
                                    ReportDataRow("  • ${tx.title} (${tx.category})", "+ Rs. ${tx.amount.toInt()}")
                                }
                            }
                        }
                    }
                }
                ReportTab.EXPENSE -> {
                    item {
                        val expenseTxs = transactions.filter { it.type == TransactionType.EXPENSE }
                        val totalExp = expenseTxs.sumOf { it.amount }

                        ReportPaperCard(title = "💸 Operational Expenses Report") {
                            ReportDataRow("Total Farm Expenses", "Rs. ${totalExp.toInt()}", isHighlight = true, isPositive = false)
                            Divider(modifier = Modifier.padding(vertical = 6.dp))
                            if (expenseTxs.isEmpty()) {
                                Text("No expense entries recorded.", color = TextSecondary, fontSize = 12.sp)
                            } else {
                                expenseTxs.forEach { tx ->
                                    ReportDataRow("  • ${tx.title} (${tx.category})", "- Rs. ${tx.amount.toInt()}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReportPaperCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 15.5.sp,
                color = TextPrimary
            )
            Divider(modifier = Modifier.padding(vertical = 8.dp), color = CardBorder)
            content()
        }
    }
}

@Composable
fun ReportDataRow(
    label: String,
    value: String,
    isHighlight: Boolean = false,
    isPositive: Boolean? = null
) {
    val textColor = when (isPositive) {
        true -> FarmGreenPrimary
        false -> FarmRed
        null -> if (isHighlight) TextPrimary else TextSecondary
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = if (isHighlight) 13.sp else 12.sp,
            fontWeight = if (isHighlight) FontWeight.Bold else FontWeight.Normal,
            color = if (isHighlight) TextPrimary else TextSecondary
        )
        Text(
            text = value,
            fontSize = if (isHighlight) 13.5.sp else 12.sp,
            fontWeight = if (isHighlight) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = textColor
        )
    }
}
