package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.example.data.models.EmployeeEntity
import com.example.data.models.SalaryRecordEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.FarmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalaryScreen(
    viewModel: FarmViewModel,
    modifier: Modifier = Modifier
) {
    val salaryRecords by viewModel.salaryRecords.collectAsState()
    val employees by viewModel.employees.collectAsState()

    var showPayDialog by remember { mutableStateOf<SalaryRecordEntity?>(null) }
    var showGenerateSalaryDialog by remember { mutableStateOf(false) }

    val totalPayroll = salaryRecords.sumOf { it.netSalary }
    val paidTotal = salaryRecords.filter { it.status == "Paid" }.sumOf { it.netSalary }
    val pendingTotal = salaryRecords.filter { it.status == "Pending" }.sumOf { it.netSalary }
    val pendingCount = salaryRecords.count { it.status == "Pending" }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showGenerateSalaryDialog = true },
                containerColor = FarmGreenPrimary,
                contentColor = Color.White,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Generate Slip") },
                modifier = Modifier.testTag("generate_salary_fab")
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
                        text = "💵 PAYROLL & SALARY DISBURSAL",
                        color = FarmAmberLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Total Monthly Payroll: Rs. ${totalPayroll.toInt()}",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "✓ Paid: Rs. ${paidTotal.toInt()}", color = FarmGreenContainer, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(text = "⏳ Pending: Rs. ${pendingTotal.toInt()} ($pendingCount staff)", color = FarmAmberLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Salaries list
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(salaryRecords, key = { it.id }) { record ->
                    SalaryRecordCard(
                        record = record,
                        onPayNow = { showPayDialog = record }
                    )
                }
            }
        }
    }

    if (showPayDialog != null) {
        PaySalaryDialog(
            salary = showPayDialog!!,
            onConfirm = { method ->
                viewModel.markSalaryPaid(showPayDialog!!, method)
                showPayDialog = null
            },
            onDismiss = { showPayDialog = null }
        )
    }

    if (showGenerateSalaryDialog) {
        GenerateSalarySlipDialog(
            employees = employees,
            onSave = {
                viewModel.saveSalaryRecord(it)
                showGenerateSalaryDialog = false
            },
            onDismiss = { showGenerateSalaryDialog = false }
        )
    }
}

@Composable
fun SalaryRecordCard(
    record: SalaryRecordEntity,
    onPayNow: () -> Unit
) {
    val isPaid = record.status == "Paid"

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
                        text = record.employeeName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = "${record.designation} • ${record.monthYear}",
                        fontSize = 11.5.sp,
                        color = TextSecondary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isPaid) FarmGreenLight else FarmAmberLight
                ) {
                    Text(
                        text = if (isPaid) "✓ Paid (${record.paymentMethod})" else "⏳ Pending Payout",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isPaid) FarmGreenDark else FarmAmber,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp), color = CardBorder.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Basic", fontSize = 10.sp, color = TextSecondary)
                    Text(text = "Rs. ${record.basicSalary.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                }
                Column {
                    Text(text = "Advance Deduction", fontSize = 10.sp, color = TextSecondary)
                    Text(text = "- Rs. ${record.advanceDeduction.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = FarmRed)
                }
                Column {
                    Text(text = "Bonus/OT", fontSize = 10.sp, color = TextSecondary)
                    Text(text = "+ Rs. ${record.bonusOvertime.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = FarmGreenDark)
                }
                Column {
                    Text(text = "Net Payable", fontSize = 10.sp, color = TextSecondary)
                    Text(text = "Rs. ${record.netSalary.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = FarmGreenPrimary)
                }
            }

            if (!isPaid) {
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onPayNow,
                    colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Disburse & Mark Paid (Rs. ${record.netSalary.toInt()})", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }
            } else if (record.paymentDate.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Paid on ${record.paymentDate} via ${record.paymentMethod}",
                    fontSize = 10.5.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
fun PaySalaryDialog(
    salary: SalaryRecordEntity,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedMethod by remember { mutableStateOf("Bank Transfer") }
    val methods = listOf("Bank Transfer", "Cash", "JazzCash / EasyPaisa")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "💵 Settle Salary Payment", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Employee: ${salary.employeeName}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(text = "Month: ${salary.monthYear}", fontSize = 12.sp, color = TextSecondary)
                Text(text = "Net Amount: Rs. ${salary.netSalary.toInt()}", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = FarmGreenPrimary)

                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Select Payment Method:", fontSize = 12.sp, fontWeight = FontWeight.Bold)

                methods.forEach { method ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedMethod = method }
                    ) {
                        RadioButton(selected = selectedMethod == method, onClick = { selectedMethod = method })
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = method, fontSize = 13.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedMethod) },
                colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary)
            ) {
                Text("Confirm Disbursal")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun GenerateSalarySlipDialog(
    employees: List<EmployeeEntity>,
    onSave: (SalaryRecordEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedEmployee by remember { mutableStateOf(employees.firstOrNull()) }
    var monthYear by remember { mutableStateOf("August 2026") }
    var basicSalary by remember { mutableStateOf(selectedEmployee?.basicSalary?.toInt()?.toString() ?: "35000") }
    var advanceDeduction by remember { mutableStateOf(selectedEmployee?.advanceLoan?.toInt()?.toString() ?: "0") }
    var bonus by remember { mutableStateOf("2000") }

    LaunchedEffect(selectedEmployee) {
        selectedEmployee?.let {
            basicSalary = it.basicSalary.toInt().toString()
            advanceDeduction = it.advanceLoan.toInt().toString()
        }
    }

    val basic = basicSalary.toDoubleOrNull() ?: 0.0
    val adv = advanceDeduction.toDoubleOrNull() ?: 0.0
    val bon = bonus.toDoubleOrNull() ?: 0.0
    val net = (basic - adv + bon).coerceAtLeast(0.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("➕ Generate Salary Record", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(text = "Select Employee:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    employees.take(5).forEach { emp ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedEmployee = emp }
                        ) {
                            RadioButton(selected = selectedEmployee?.id == emp.id, onClick = { selectedEmployee = emp })
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "${emp.name} (${emp.designation})", fontSize = 12.sp)
                        }
                    }

                    OutlinedTextField(
                        value = monthYear,
                        onValueChange = { monthYear = it },
                        label = { Text("Salary Month") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = basicSalary,
                        onValueChange = { basicSalary = it },
                        label = { Text("Basic Salary (Rs.)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = advanceDeduction,
                        onValueChange = { advanceDeduction = it },
                        label = { Text("Advance / Loan Deduction (Rs.)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = bonus,
                        onValueChange = { bonus = it },
                        label = { Text("Bonus / Overtime (Rs.)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Calculated Net Salary: Rs. ${net.toInt()}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = FarmGreenPrimary
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    selectedEmployee?.let { emp ->
                        onSave(
                            SalaryRecordEntity(
                                employeeId = emp.id,
                                employeeName = emp.name,
                                designation = emp.designation,
                                monthYear = monthYear,
                                basicSalary = basic,
                                advanceDeduction = adv,
                                bonusOvertime = bon,
                                netSalary = net,
                                status = "Pending"
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary)
            ) {
                Text("Create Record")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
