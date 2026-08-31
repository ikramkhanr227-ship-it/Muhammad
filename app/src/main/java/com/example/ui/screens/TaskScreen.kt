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
import com.example.data.models.FarmTaskEntity
import com.example.data.models.TaskPriority
import com.example.data.models.TaskStatus
import com.example.ui.theme.*
import com.example.ui.viewmodel.FarmViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskScreen(
    viewModel: FarmViewModel,
    modifier: Modifier = Modifier
) {
    val tasks by viewModel.tasks.collectAsState()
    val employees by viewModel.employees.collectAsState()
    var selectedStatusFilter by remember { mutableStateOf<TaskStatus?>(null) }
    var showAddTaskDialog by remember { mutableStateOf(false) }

    val filteredTasks = tasks.filter { task ->
        selectedStatusFilter == null || task.status == selectedStatusFilter
    }

    val completedCount = tasks.count { it.status == TaskStatus.COMPLETED }
    val inProgressCount = tasks.count { it.status == TaskStatus.IN_PROGRESS }
    val pendingCount = tasks.count { it.status == TaskStatus.PENDING }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddTaskDialog = true },
                containerColor = FarmGreenPrimary,
                contentColor = Color.White,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("New Farm Task") },
                modifier = Modifier.testTag("add_task_fab")
            )
        }
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Header stats
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = FarmGreenDark)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🚜 FARM OPERATIONS & WORK TASKS",
                        color = FarmAmberLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${tasks.size} Total Scheduled Farm Operations",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "✓ $completedCount Completed", color = FarmGreenContainer, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(text = "⚡ $inProgressCount In Progress", color = FarmAmberLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(text = "⏳ $pendingCount Pending", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                    }
                }
            }

            // Status Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedStatusFilter == null,
                    onClick = { selectedStatusFilter = null },
                    label = { Text("All Tasks (${tasks.size})") }
                )
                FilterChip(
                    selected = selectedStatusFilter == TaskStatus.IN_PROGRESS,
                    onClick = { selectedStatusFilter = if (selectedStatusFilter == TaskStatus.IN_PROGRESS) null else TaskStatus.IN_PROGRESS },
                    label = { Text("In Progress ($inProgressCount)") }
                )
                FilterChip(
                    selected = selectedStatusFilter == TaskStatus.PENDING,
                    onClick = { selectedStatusFilter = if (selectedStatusFilter == TaskStatus.PENDING) null else TaskStatus.PENDING },
                    label = { Text("Pending ($pendingCount)") }
                )
                FilterChip(
                    selected = selectedStatusFilter == TaskStatus.COMPLETED,
                    onClick = { selectedStatusFilter = if (selectedStatusFilter == TaskStatus.COMPLETED) null else TaskStatus.COMPLETED },
                    label = { Text("Completed ($completedCount)") }
                )
            }

            // Task list
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredTasks, key = { it.id }) { task ->
                    TaskCardDetailed(
                        task = task,
                        onToggle = { viewModel.toggleTaskStatus(task) },
                        onDelete = { viewModel.deleteTask(task) }
                    )
                }
            }
        }
    }

    if (showAddTaskDialog) {
        AddTaskDialog(
            employees = employees.map { it.name },
            onSave = {
                viewModel.saveTask(it)
                showAddTaskDialog = false
            },
            onDismiss = { showAddTaskDialog = false }
        )
    }
}

@Composable
fun TaskCardDetailed(
    task: FarmTaskEntity,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val isCompleted = task.status == TaskStatus.COMPLETED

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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Checkbox(
                        checked = isCompleted,
                        onCheckedChange = { onToggle() },
                        colors = CheckboxDefaults.colors(checkedColor = FarmGreenPrimary)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = task.workName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = if (isCompleted) TextSecondary else TextPrimary
                        )
                        Text(
                            text = "Assigned to: ${task.assignedEmployee}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = FarmGreenDark
                        )
                    }
                }

                // Priority Badge
                val (pBg, pText) = when (task.priority) {
                    TaskPriority.URGENT -> FarmRedLight to FarmRed
                    TaskPriority.HIGH -> FarmAmberLight to FarmAmber
                    TaskPriority.MEDIUM -> FarmBlueLight to FarmBlue
                    TaskPriority.LOW -> SurfaceVariantLight to TextSecondary
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = pBg
                ) {
                    Text(
                        text = task.priority.displayName,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = pText,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🕒 Deadline: ${task.expectedCompletion} • Start: ${task.startDate}",
                    fontSize = 11.5.sp,
                    color = TextSecondary
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when (task.status) {
                        TaskStatus.COMPLETED -> FarmGreenLight
                        TaskStatus.IN_PROGRESS -> FarmAmberLight
                        TaskStatus.PENDING -> SurfaceVariantLight
                    },
                    modifier = Modifier.clickable { onToggle() }
                ) {
                    Text(
                        text = when (task.status) {
                            TaskStatus.COMPLETED -> "✓ Completed"
                            TaskStatus.IN_PROGRESS -> "⚡ In Progress (Tap)"
                            TaskStatus.PENDING -> "⏳ Pending (Tap)"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (task.status) {
                            TaskStatus.COMPLETED -> FarmGreenDark
                            TaskStatus.IN_PROGRESS -> FarmAmber
                            TaskStatus.PENDING -> TextSecondary
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (task.notes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "📝 ${task.notes}",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskDialog(
    employees: List<String>,
    onSave: (FarmTaskEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val predefinedTasks = listOf(
        "Shed Cleaning & Disinfection",
        "Morning & Evening Milking",
        "Animal Feeding & Mineral Ration",
        "Fodder Cutting & Silage Mixing",
        "Veterinary Vaccination & Health Check",
        "Water Tank Cleaning & Refill",
        "Farm Machinery Maintenance",
        "Maternity Pen Preparation"
    )

    var workName by remember { mutableStateOf(predefinedTasks.first()) }
    var assignedEmployee by remember { mutableStateOf(employees.firstOrNull() ?: "Ali Hassan") }
    var expectedTime by remember { mutableStateOf("11:30 AM") }
    var priority by remember { mutableStateOf(TaskPriority.HIGH) }
    var remarks by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("➕ Schedule Farm Task", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(text = "Task / Work Name:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = workName,
                        onValueChange = { workName = it },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Quick Task Presets:", fontSize = 11.sp, color = TextSecondary)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        predefinedTasks.take(4).forEach { p ->
                            FilterChip(
                                selected = workName == p,
                                onClick = { workName = p },
                                label = { Text(p.take(18) + "...", fontSize = 10.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = assignedEmployee,
                        onValueChange = { assignedEmployee = it },
                        label = { Text("Assigned Employee") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = expectedTime,
                        onValueChange = { expectedTime = it },
                        label = { Text("Expected Completion Time") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Priority Level:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TaskPriority.values().forEach { prio ->
                            FilterChip(
                                selected = priority == prio,
                                onClick = { priority = prio },
                                label = { Text(prio.displayName, fontSize = 10.sp) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = remarks,
                        onValueChange = { remarks = it },
                        label = { Text("Additional Remarks") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (workName.isNotBlank()) {
                        onSave(
                            FarmTaskEntity(
                                taskId = "TSK-${(100..999).random()}",
                                workName = workName,
                                assignedEmployee = assignedEmployee,
                                startDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
                                expectedCompletion = expectedTime,
                                priority = priority,
                                notes = remarks,
                                status = TaskStatus.PENDING
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary)
            ) {
                Text("Schedule Task")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
