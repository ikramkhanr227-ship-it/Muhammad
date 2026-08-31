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
import com.example.data.models.EmployeeEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.FarmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeeScreen(
    viewModel: FarmViewModel,
    modifier: Modifier = Modifier
) {
    val employees by viewModel.employees.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var employeeToEdit by remember { mutableStateOf<EmployeeEntity?>(null) }
    var selectedEmployeeDetail by remember { mutableStateOf<EmployeeEntity?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredEmployees = employees.filter { emp ->
        searchQuery.isBlank() ||
                emp.name.contains(searchQuery, ignoreCase = true) ||
                emp.designation.contains(searchQuery, ignoreCase = true) ||
                emp.empId.contains(searchQuery, ignoreCase = true)
    }

    val totalStaff = employees.size
    val presentCount = employees.count { it.todayAttendance == "Present" }
    val absentCount = employees.count { it.todayAttendance == "Absent" }
    val totalAdvance = employees.sumOf { it.advanceLoan }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    employeeToEdit = null
                    showAddDialog = true
                },
                containerColor = FarmGreenPrimary,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_employee_fab")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Employee")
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
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = FarmGreenDark)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "👥 FARM WORKFORCE & EMPLOYEES",
                        color = FarmAmberLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$totalStaff Total Employees",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "✓ $presentCount Present Today", color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp)
                        Text(text = "✕ $absentCount Absent", color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp)
                        Text(text = "Loans: Rs. ${totalAdvance.toInt()}", color = FarmAmberLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Search box
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search employee by name, ID or role...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            )

            // Employee list
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredEmployees, key = { it.id }) { emp ->
                    EmployeeCardItem(
                        employee = emp,
                        onClick = { selectedEmployeeDetail = emp },
                        onEdit = {
                            employeeToEdit = emp
                            showAddDialog = true
                        },
                        onToggleAttendance = { status ->
                            viewModel.markEmployeeAttendance(emp, status)
                        }
                    )
                }
            }
        }
    }

    // Detail Dialog
    if (selectedEmployeeDetail != null) {
        EmployeeDetailDialog(
            employee = selectedEmployeeDetail!!,
            onDismiss = { selectedEmployeeDetail = null },
            onEdit = {
                employeeToEdit = selectedEmployeeDetail
                selectedEmployeeDetail = null
                showAddDialog = true
            }
        )
    }

    // Add / Edit Dialog
    if (showAddDialog) {
        AddEditEmployeeDialog(
            employeeToEdit = employeeToEdit,
            onSave = {
                viewModel.saveEmployee(it)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }
}

@Composable
fun EmployeeCardItem(
    employee: EmployeeEntity,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onToggleAttendance: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(FarmGreenLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = employee.name.take(2).uppercase(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = FarmGreenDark
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = employee.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = SurfaceVariantLight
                            ) {
                                Text(
                                    text = employee.empId,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Text(
                            text = employee.designation,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = FarmGreenPrimary
                        )
                    }
                }

                // Attendance toggle chips
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    val isPresent = employee.todayAttendance == "Present"
                    val isAbsent = employee.todayAttendance == "Absent"
                    val isLeave = employee.todayAttendance == "Leave"

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isPresent) FarmGreenDark else SurfaceVariantLight,
                        modifier = Modifier.clickable { onToggleAttendance("Present") }
                    ) {
                        Text(
                            text = "P",
                            color = if (isPresent) Color.White else TextSecondary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isAbsent) FarmRed else SurfaceVariantLight,
                        modifier = Modifier.clickable { onToggleAttendance("Absent") }
                    ) {
                        Text(
                            text = "A",
                            color = if (isAbsent) Color.White else TextSecondary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isLeave) FarmAmber else SurfaceVariantLight,
                        modifier = Modifier.clickable { onToggleAttendance("Leave") }
                    ) {
                        Text(
                            text = "L",
                            color = if (isLeave) Color.White else TextSecondary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp), color = CardBorder.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Salary", fontSize = 10.sp, color = TextSecondary)
                    Text(
                        text = "Rs. ${employee.basicSalary.toInt()}/mo",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = TextPrimary
                    )
                }
                Column {
                    Text(text = "Advance Loan", fontSize = 10.sp, color = TextSecondary)
                    Text(
                        text = if (employee.advanceLoan > 0) "Rs. ${employee.advanceLoan.toInt()}" else "None",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (employee.advanceLoan > 0) FarmAmber else FarmGreenDark
                    )
                }
                Column {
                    Text(text = "Contact", fontSize = 10.sp, color = TextSecondary)
                    Text(
                        text = employee.contact,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = FarmBlue
                    )
                }
            }

            if (employee.assignedWork.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "🚜 Assigned: ${employee.assignedWork}",
                    fontSize = 11.sp,
                    color = TextSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun EmployeeDetailDialog(
    employee: EmployeeEntity,
    onDismiss: () -> Unit,
    onEdit: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(text = "${employee.name} (${employee.empId})", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(text = employee.designation, fontSize = 13.sp, color = FarmGreenPrimary)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                DetailRow("CNIC Number", employee.cnic)
                DetailRow("Contact Phone", employee.contact)
                DetailRow("Joining Date", employee.joiningDate)
                DetailRow("Monthly Salary", "Rs. ${employee.basicSalary.toInt()}")
                DetailRow("Salary Status", employee.salaryStatus)
                DetailRow("Today's Attendance", employee.todayAttendance)
                DetailRow("Daily Hours", "${employee.workingHours} Hours/shift")
                DetailRow("Assigned Work", employee.assignedWork)
                DetailRow("Advance / Loan Balance", "Rs. ${employee.advanceLoan.toInt()}")
            }
        },
        confirmButton = {
            Button(
                onClick = onEdit,
                colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary)
            ) {
                Text("Edit Profile")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun AddEditEmployeeDialog(
    employeeToEdit: EmployeeEntity?,
    onSave: (EmployeeEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var empId by remember { mutableStateOf(employeeToEdit?.empId ?: "EMP-${(11..99).random()}") }
    var name by remember { mutableStateOf(employeeToEdit?.name ?: "") }
    var cnic by remember { mutableStateOf(employeeToEdit?.cnic ?: "35202-0000000-1") }
    var contact by remember { mutableStateOf(employeeToEdit?.contact ?: "0300-0000000") }
    var designation by remember { mutableStateOf(employeeToEdit?.designation ?: "Milker") }
    var salary by remember { mutableStateOf(employeeToEdit?.basicSalary?.toInt()?.toString() ?: "32000") }
    var assignedWork by remember { mutableStateOf(employeeToEdit?.assignedWork ?: "Milking & Shed Maintenance") }
    var advanceLoan by remember { mutableStateOf(employeeToEdit?.advanceLoan?.toInt()?.toString() ?: "0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (employeeToEdit == null) "➕ Add New Employee" else "✏️ Edit Employee",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = empId,
                        onValueChange = { empId = it },
                        label = { Text("Employee ID") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = designation,
                        onValueChange = { designation = it },
                        label = { Text("Designation (Manager, Milker, Feeder, etc.)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = contact,
                        onValueChange = { contact = it },
                        label = { Text("Contact Phone") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = cnic,
                        onValueChange = { cnic = it },
                        label = { Text("CNIC Number") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = salary,
                        onValueChange = { salary = it },
                        label = { Text("Monthly Salary (Rs.)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = advanceLoan,
                        onValueChange = { advanceLoan = it },
                        label = { Text("Advance / Loan (Rs.)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = assignedWork,
                        onValueChange = { assignedWork = it },
                        label = { Text("Assigned Daily Work / Tasks") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val entity = (employeeToEdit ?: EmployeeEntity(
                            empId = empId,
                            name = name,
                            cnic = cnic,
                            contact = contact,
                            designation = designation
                        )).copy(
                            empId = empId,
                            name = name,
                            cnic = cnic,
                            contact = contact,
                            designation = designation,
                            basicSalary = salary.toDoubleOrNull() ?: 30000.0,
                            advanceLoan = advanceLoan.toDoubleOrNull() ?: 0.0,
                            assignedWork = assignedWork
                        )
                        onSave(entity)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary)
            ) {
                Text("Save Employee")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
