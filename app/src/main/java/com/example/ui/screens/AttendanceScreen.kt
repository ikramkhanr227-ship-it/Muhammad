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
import com.example.data.models.AttendanceEntity
import com.example.data.models.EmployeeEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.FarmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreen(
    viewModel: FarmViewModel,
    modifier: Modifier = Modifier
) {
    val employees by viewModel.employees.collectAsState()
    val attendanceToday by viewModel.attendanceToday.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()

    val presentCount = employees.count { it.todayAttendance == "Present" }
    val absentCount = employees.count { it.todayAttendance == "Absent" }
    val leaveCount = employees.count { it.todayAttendance == "Leave" }

    var selectedAttendanceToEdit by remember { mutableStateOf<AttendanceEntity?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
    ) {
        // Date & Stats banner
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = FarmGreenDark)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "📋 DAILY ATTENDANCE REGISTER",
                            color = FarmAmberLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Date: $selectedDate",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "${employees.size} Total Staff",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    AttendanceStatPill("✓ Present", "$presentCount", FarmGreenLight, FarmGreenDark)
                    AttendanceStatPill("✕ Absent", "$absentCount", FarmRedLight, FarmRed)
                    AttendanceStatPill("✈ Leave", "$leaveCount", FarmAmberLight, FarmAmber)
                }
            }
        }

        // Attendance list
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(employees, key = { it.id }) { emp ->
                val att = attendanceToday.find { it.employeeEmpId == emp.empId }
                AttendanceRowCard(
                    employee = emp,
                    attendance = att,
                    onStatusChange = { status ->
                        viewModel.markEmployeeAttendance(emp, status)
                    },
                    onEditTime = {
                        val record = att ?: AttendanceEntity(
                            employeeId = emp.id,
                            employeeEmpId = emp.empId,
                            employeeName = emp.name,
                            date = selectedDate,
                            status = emp.todayAttendance
                        )
                        selectedAttendanceToEdit = record
                    }
                )
            }
        }
    }

    if (selectedAttendanceToEdit != null) {
        EditAttendanceTimeDialog(
            attendance = selectedAttendanceToEdit!!,
            onSave = {
                viewModel.updateAttendanceRecord(it)
                selectedAttendanceToEdit = null
            },
            onDismiss = { selectedAttendanceToEdit = null }
        )
    }
}

@Composable
fun AttendanceStatPill(label: String, count: String, bgColor: Color, textColor: Color) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, fontSize = 12.sp, color = textColor, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = count, fontSize = 14.sp, color = textColor, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
fun AttendanceRowCard(
    employee: EmployeeEntity,
    attendance: AttendanceEntity?,
    onStatusChange: (String) -> Unit,
    onEditTime: () -> Unit
) {
    val currentStatus = employee.todayAttendance

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${employee.name} (${employee.empId})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = employee.designation,
                        fontSize = 11.5.sp,
                        color = TextSecondary
                    )
                }

                // 3 Status Selector Buttons
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    StatusButton("Present", currentStatus == "Present", FarmGreenDark) { onStatusChange("Present") }
                    StatusButton("Absent", currentStatus == "Absent", FarmRed) { onStatusChange("Absent") }
                    StatusButton("Leave", currentStatus == "Leave", FarmAmber) { onStatusChange("Leave") }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Time & Overtime row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEditTime() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "🕒 In: ${attendance?.checkInTime ?: "06:00 AM"} • Out: ${attendance?.checkOutTime ?: "02:30 PM"}",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                    if ((attendance?.overtimeHours ?: 0.0) > 0.0) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = FarmAmberLight
                        ) {
                            Text(
                                text = "+${attendance?.overtimeHours}h OT",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = FarmAmber,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                }

                Text(
                    text = "Edit Time ✏️",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = FarmGreenPrimary
                )
            }
        }
    }
}

@Composable
fun StatusButton(label: String, isSelected: Boolean, activeColor: Color, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) activeColor else SurfaceVariantLight,
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) Color.White else TextSecondary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun EditAttendanceTimeDialog(
    attendance: AttendanceEntity,
    onSave: (AttendanceEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var checkIn by remember { mutableStateOf(attendance.checkInTime) }
    var checkOut by remember { mutableStateOf(attendance.checkOutTime) }
    var overtime by remember { mutableStateOf(attendance.overtimeHours.toString()) }
    var remarks by remember { mutableStateOf(attendance.dailyRemarks) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "🕒 Timing & Overtime: ${attendance.employeeName}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = checkIn,
                    onValueChange = { checkIn = it },
                    label = { Text("Check-In Time") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = checkOut,
                    onValueChange = { checkOut = it },
                    label = { Text("Check-Out Time") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = overtime,
                    onValueChange = { overtime = it },
                    label = { Text("Overtime Hours") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = remarks,
                    onValueChange = { remarks = it },
                    label = { Text("Daily Remarks / Notes") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        attendance.copy(
                            checkInTime = checkIn,
                            checkOutTime = checkOut,
                            overtimeHours = overtime.toDoubleOrNull() ?: 0.0,
                            dailyRemarks = remarks
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary)
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
