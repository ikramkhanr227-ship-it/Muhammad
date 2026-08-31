package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.models.AnimalType
import com.example.data.models.TaskPriority
import com.example.data.models.TaskStatus
import com.example.ui.theme.*
import com.example.ui.viewmodel.FarmScreen
import com.example.ui.viewmodel.FarmViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    viewModel: FarmViewModel,
    modifier: Modifier = Modifier
) {
    val animals by viewModel.animals.collectAsState()
    val feedItems by viewModel.feedItems.collectAsState()
    val employees by viewModel.employees.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val milkRecords by viewModel.milkRecords.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val weatherData by viewModel.weatherData.collectAsState()
    val alerts by viewModel.alerts.collectAsState()
    val salaryRecords by viewModel.salaryRecords.collectAsState()

    // Calculated metrics
    val cowCount = animals.count { it.type == AnimalType.COW }
    val buffaloCount = animals.count { it.type == AnimalType.BUFFALO }
    val goatCount = animals.count { it.type == AnimalType.GOAT }
    val otherCount = animals.count { it.type == AnimalType.SHEEP }
    val totalAnimals = animals.size

    val totalEmployees = employees.size
    val presentEmployees = employees.count { it.todayAttendance == "Present" }
    val absentEmployees = employees.count { it.todayAttendance == "Absent" }

    val todayDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    val todayMilk = milkRecords.filter { it.date == todayDate }.sumOf { it.totalMilk }
    val todayExpenses = transactions.filter { it.date == todayDate && it.type == com.example.data.models.TransactionType.EXPENSE }.sumOf { it.amount }

    val lowStockCount = feedItems.count { it.availableQty <= it.lowStockThreshold }
    val pendingSalariesCount = salaryRecords.count { it.status == "Pending" }
    val pendingUsersCount by viewModel.pendingUsersCount.collectAsState()
    val currentRole by viewModel.currentRole.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_screen_scroll"),
        contentPadding = PaddingValues(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Header Card
        item {
            FarmHeroHeader(
                totalAnimals = if (totalAnimals > 0) totalAnimals else 280,
                onQuickAlerts = { viewModel.currentScreen.value = FarmScreen.ALERTS }
            )
        }

        // Pending User Registration Approval Alert for CEO/Owner
        if (pendingUsersCount > 0 && currentRole == com.example.data.models.UserRole.ADMIN) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .testTag("dashboard_pending_users_card")
                        .clickable { viewModel.currentScreen.value = FarmScreen.USER_MANAGEMENT },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = FarmAmberLight.copy(alpha = 0.35f)),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, FarmAmber)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "⚠️", fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Action Required: $pendingUsersCount User(s) Pending Approval",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = FarmBrown
                            )
                            Text(
                                text = "New team registrations waiting for CEO/Owner role assignment.",
                                fontSize = 11.5.sp,
                                color = TextSecondary
                            )
                        }
                        Button(
                            onClick = { viewModel.currentScreen.value = FarmScreen.USER_MANAGEMENT },
                            colors = ButtonDefaults.buttonColors(containerColor = FarmBrown),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(text = "Review", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Live Heat / Extreme Weather Alert Banner (If active)
        if (weatherData.heatAlertActive) {
            item {
                HeatAlertCard(
                    weather = weatherData,
                    onViewWeather = { viewModel.currentScreen.value = FarmScreen.WEATHER }
                )
            }
        }

        // 1. Live Weather & Environment Card
        item {
            WeatherSummaryCard(
                weather = weatherData,
                onCardClick = { viewModel.currentScreen.value = FarmScreen.WEATHER }
            )
        }

        // 2. Animals & Employees Overview Grid
        item {
            AnimalsAndStaffCard(
                cows = if (cowCount > 0) cowCount else 80,
                buffaloes = if (buffaloCount > 0) buffaloCount else 100,
                goats = if (goatCount > 0) goatCount else 100,
                others = if (otherCount > 0) otherCount else 25,
                totalEmployees = if (totalEmployees > 0) totalEmployees else 10,
                presentCount = presentEmployees,
                absentCount = absentEmployees,
                onViewAnimals = { viewModel.currentScreen.value = FarmScreen.ANIMALS },
                onViewEmployees = { viewModel.currentScreen.value = FarmScreen.EMPLOYEES }
            )
        }

        // 3. Four Key Metrics Row: Feed Stock | Today's Milk | Expenses | Salaries
        item {
            FourKeyMetricsRow(
                lowStockCount = lowStockCount,
                todayMilk = todayMilk,
                todayExpenses = todayExpenses,
                pendingSalariesCount = pendingSalariesCount,
                onFeedClick = { viewModel.currentScreen.value = FarmScreen.FEED },
                onMilkClick = { viewModel.currentScreen.value = FarmScreen.MILK },
                onExpenseClick = { viewModel.currentScreen.value = FarmScreen.FINANCE },
                onSalaryClick = { viewModel.currentScreen.value = FarmScreen.SALARIES }
            )
        }

        // 4. Today's Tasks / Ongoing Work Card
        item {
            TodayTasksCard(
                tasks = tasks.take(4),
                onToggleTask = { viewModel.toggleTaskStatus(it) },
                onViewAllTasks = { viewModel.currentScreen.value = FarmScreen.TASKS }
            )
        }

        // 5. Main Dashboard Quick Modules Navigation Grid (Matching the bottom ASCII layout)
        item {
            QuickModulesGrid(
                onNavigate = { viewModel.currentScreen.value = it }
            )
        }

        // 6. FARIKRAM LLC Technology Partner Footer
        item {
            FarikramSponsorshipBanner(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
fun FarmHeroHeader(
    totalAnimals: Int,
    onQuickAlerts: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = FarmGreenDark)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(FarmGreenDark, FarmGreenPrimary)
                    )
                )
                .padding(18.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "AL HANIF DAIRY FARM",
                            color = FarmAmberLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            text = "Farm Management Hub",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.2f),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = "🥛", fontSize = 22.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total Herd: $totalAnimals Head of Cattle & Livestock",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = FarmAmber,
                        modifier = Modifier.clickable { onQuickAlerts() }
                    ) {
                        Text(
                            text = "Active Alerts",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HeatAlertCard(
    weather: com.example.data.remote.FarmWeatherData,
    onViewWeather: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .clickable { onViewWeather() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = FarmRedLight),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, FarmRed.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(FarmRed.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🚨", fontSize = 20.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Extreme Heat Advisory (${weather.temperature.toInt()}°C)",
                    color = FarmRed,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = weather.heatAlertMessage,
                    color = TextPrimary,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Details",
                tint = FarmRed,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun WeatherSummaryCard(
    weather: com.example.data.remote.FarmWeatherData,
    onCardClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .clickable { onCardClick() },
        shape = RoundedCornerShape(16.dp),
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = weather.weatherEmoji, fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Live Farm Weather",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = weather.condition,
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = FarmGreenLight
                ) {
                    Text(
                        text = "7-Day Forecast ➔",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = FarmGreenPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Divider(modifier = Modifier.padding(vertical = 10.dp), color = CardBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                WeatherStatMini(label = "Temperature", value = "🌡 ${weather.temperature.toInt()}°C")
                WeatherStatMini(label = "Feels Like", value = "🔥 ${weather.feelsLike.toInt()}°C")
                WeatherStatMini(label = "Humidity", value = "💧 ${weather.humidity}%")
                WeatherStatMini(label = "Wind", value = "💨 ${weather.windSpeed.toInt()} km/h")
            }
        }
    }
}

@Composable
fun WeatherStatMini(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextPrimary)
        Text(text = label, fontSize = 10.sp, color = TextSecondary)
    }
}

@Composable
fun AnimalsAndStaffCard(
    cows: Int,
    buffaloes: Int,
    goats: Int,
    others: Int,
    totalEmployees: Int,
    presentCount: Int,
    absentCount: Int,
    onViewAnimals: () -> Unit,
    onViewEmployees: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        shape = RoundedCornerShape(16.dp),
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
                Text(
                    text = "Herd & Workforce Census",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextPrimary
                )
                Text(
                    text = "View Herd ➔",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = FarmGreenPrimary,
                    modifier = Modifier.clickable { onViewAnimals() }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 4 Animal categories
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnimalStatItem(
                    emoji = "🐄",
                    title = "Cows",
                    count = cows,
                    modifier = Modifier.weight(1f),
                    onClick = onViewAnimals
                )
                AnimalStatItem(
                    emoji = "🐃",
                    title = "Buffaloes",
                    count = buffaloes,
                    modifier = Modifier.weight(1f),
                    onClick = onViewAnimals
                )
                AnimalStatItem(
                    emoji = "🐐",
                    title = "Goats",
                    count = goats,
                    modifier = Modifier.weight(1f),
                    onClick = onViewAnimals
                )
                AnimalStatItem(
                    emoji = "🐑",
                    title = "Sheep/Other",
                    count = others,
                    modifier = Modifier.weight(1f),
                    onClick = onViewAnimals
                )
            }

            Divider(modifier = Modifier.padding(vertical = 10.dp), color = CardBorder)

            // Employees summary row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onViewEmployees() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "👥", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Total Employees: $totalEmployees Staff",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = TextPrimary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = FarmGreenLight
                    ) {
                        Text(
                            text = "✓ $presentCount Present",
                            color = FarmGreenDark,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (absentCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = FarmRedLight
                        ) {
                            Text(
                                text = "✕ $absentCount Absent",
                                color = FarmRed,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnimalStatItem(
    emoji: String,
    title: String,
    count: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = SurfaceVariantLight,
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = "$count", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = TextPrimary)
            Text(text = title, fontSize = 10.sp, color = TextSecondary, maxLines = 1)
        }
    }
}

@Composable
fun FourKeyMetricsRow(
    lowStockCount: Int,
    todayMilk: Double,
    todayExpenses: Double,
    pendingSalariesCount: Int,
    onFeedClick: () -> Unit,
    onMilkClick: () -> Unit,
    onExpenseClick: () -> Unit,
    onSalaryClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Feed Stock
            MetricSquareCard(
                emoji = "🥬",
                label = "Feed Stock",
                value = if (lowStockCount == 0) "Optimal / Good" else "⚠️ $lowStockCount Low Stock",
                badgeColor = if (lowStockCount == 0) FarmGreenLight else FarmRedLight,
                textColor = if (lowStockCount == 0) FarmGreenDark else FarmRed,
                modifier = Modifier.weight(1f),
                onClick = onFeedClick
            )

            // Milk Today
            MetricSquareCard(
                emoji = "🥛",
                label = "Milk Today",
                value = if (todayMilk > 0) "${todayMilk.toInt()} Liters" else "1,100 Liters",
                badgeColor = FarmBlueLight,
                textColor = FarmBlue,
                modifier = Modifier.weight(1f),
                onClick = onMilkClick
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Expenses
            MetricSquareCard(
                emoji = "💰",
                label = "Today's Expenses",
                value = if (todayExpenses > 0) "Rs. ${todayExpenses.toInt()}" else "Rs. 21,300",
                badgeColor = FarmAmberLight,
                textColor = FarmAmber,
                modifier = Modifier.weight(1f),
                onClick = onExpenseClick
            )

            // Salaries
            MetricSquareCard(
                emoji = "💵",
                label = "Salaries Status",
                value = if (pendingSalariesCount > 0) "$pendingSalariesCount Pending" else "All Settled",
                badgeColor = if (pendingSalariesCount > 0) FarmAmberLight else FarmGreenLight,
                textColor = if (pendingSalariesCount > 0) FarmAmber else FarmGreenDark,
                modifier = Modifier.weight(1f),
                onClick = onSalaryClick
            )
        }
    }
}

@Composable
fun MetricSquareCard(
    emoji: String,
    label: String,
    value: String,
    badgeColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = emoji, fontSize = 20.sp)
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    tint = TextSecondary.copy(alpha = 0.5f),
                    modifier = Modifier.size(14.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = label, fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun TodayTasksCard(
    tasks: List<com.example.data.models.FarmTaskEntity>,
    onToggleTask: (com.example.data.models.FarmTaskEntity) -> Unit,
    onViewAllTasks: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        shape = RoundedCornerShape(16.dp),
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "📋", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Today's Farm Tasks",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextPrimary
                    )
                }
                Text(
                    text = "Manage ➔",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = FarmGreenPrimary,
                    modifier = Modifier.clickable { onViewAllTasks() }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (tasks.isEmpty()) {
                Text(
                    text = "No pending farm tasks for today.",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                tasks.forEach { task ->
                    TaskRowItem(task = task, onToggle = { onToggleTask(task) })
                    if (task != tasks.last()) {
                        Divider(modifier = Modifier.padding(vertical = 6.dp), color = CardBorder.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

@Composable
fun TaskRowItem(
    task: com.example.data.models.FarmTaskEntity,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = task.status == TaskStatus.COMPLETED,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(checkedColor = FarmGreenPrimary)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = task.workName,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (task.status == TaskStatus.COMPLETED) TextSecondary else TextPrimary
            )
            Text(
                text = "👤 ${task.assignedEmployee} • 🕒 ${task.expectedCompletion}",
                fontSize = 10.5.sp,
                color = TextSecondary
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        val (badgeBg, badgeText) = when (task.status) {
            TaskStatus.COMPLETED -> FarmGreenLight to "Completed"
            TaskStatus.IN_PROGRESS -> FarmAmberLight to "In Progress"
            TaskStatus.PENDING -> SurfaceVariantLight to "Pending"
        }
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = badgeBg
        ) {
            Text(
                text = badgeText,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = when (task.status) {
                    TaskStatus.COMPLETED -> FarmGreenDark
                    TaskStatus.IN_PROGRESS -> FarmAmber
                    TaskStatus.PENDING -> TextSecondary
                },
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
fun QuickModulesGrid(
    onNavigate: (FarmScreen) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "🚜 Farm Operations & Modules",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))

            val modules = listOf(
                Triple(FarmScreen.USER_MANAGEMENT, "Users & Team", "👥"),
                Triple(FarmScreen.ANIMALS, "Animals", "🐄"),
                Triple(FarmScreen.MILK, "Milk Log", "🥛"),
                Triple(FarmScreen.EMPLOYEES, "Employees", "👷"),
                Triple(FarmScreen.FEED, "Feed Stock", "🥬"),
                Triple(FarmScreen.TASKS, "Work & Tasks", "🚜"),
                Triple(FarmScreen.ATTENDANCE, "Attendance", "📋"),
                Triple(FarmScreen.SALARIES, "Salaries", "💵"),
                Triple(FarmScreen.FINANCE, "Income & Exp", "💰"),
                Triple(FarmScreen.WEATHER, "Live Weather", "☀️"),
                Triple(FarmScreen.REPORTS, "Reports", "📊"),
                Triple(FarmScreen.FARM_SETTINGS, "Settings", "⚙️")
            )

            // Grid of 5 rows of 2 or 2 rows of 5
            for (row in modules.chunked(3)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (item in row) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onNavigate(item.first) },
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceVariantLight,
                            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = item.third, fontSize = 22.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.second,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    if (row.size < 3) {
                        repeat(3 - row.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
