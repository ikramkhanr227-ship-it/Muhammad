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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.UserRole
import com.example.ui.theme.*
import com.example.ui.viewmodel.FarmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSecurityScreen(
    viewModel: FarmViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val currentRole by viewModel.currentRole.collectAsState()
    val focusManager = LocalFocusManager.current

    var currentPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }
    var isNewPassVisible by remember { mutableStateOf(false) }
    var isCurrentPassVisible by remember { mutableStateOf(false) }

    var snackbarMessage by remember { mutableStateOf<String?>(null) }
    var isSuccess by remember { mutableStateOf(false) }

    // Password criteria check
    val hasMinLength = newPass.length >= 8
    val hasUpper = newPass.any { it.isUpperCase() }
    val hasLower = newPass.any { it.isLowerCase() }
    val hasDigit = newPass.any { it.isDigit() }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp)
    ) {
        // User Profile Header Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_security_header_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = FarmGreenDark)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = currentRole.badge.take(2), fontSize = 28.sp)
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentUser?.fullName ?: "Logged In User",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = currentUser?.email ?: "",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = FarmAmber
                            ) {
                                Text(
                                    text = currentRole.title,
                                    color = Color.White,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Account Details Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "📋 Account Details",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = FarmGreenDark
                    )

                    ProfileDetailRow(label = "Employee ID", value = currentUser?.employeeEmpId?.ifEmpty { "N/A" } ?: "N/A")
                    ProfileDetailRow(label = "Department", value = currentUser?.department?.ifEmpty { "Operations" } ?: "Operations")
                    ProfileDetailRow(label = "Phone Number", value = currentUser?.phoneNumber?.ifEmpty { "N/A" } ?: "N/A")
                    ProfileDetailRow(label = "Account Status", value = currentUser?.status?.name ?: "ACTIVE")
                    ProfileDetailRow(label = "Last Logged In", value = currentUser?.lastLogin?.ifEmpty { "Active session" } ?: "Active session")
                }
            }
        }

        // Role Permissions Summary
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "🛡️ Assigned Permissions (${currentRole.title})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = FarmGreenDark
                    )

                    Text(
                        text = currentRole.description,
                        fontSize = 12.5.sp,
                        color = TextSecondary
                    )

                    val permissions = when (currentRole) {
                        UserRole.ADMIN -> listOf(
                            "Full CEO & Owner Access",
                            "User Management & Role Delegation",
                            "All Animals & Health Records",
                            "Milk Production & Sales Management",
                            "Staff Management & Payroll Disbursal",
                            "Financial Transactions & Reports",
                            "Farm System Settings & Configuration"
                        )
                        UserRole.DIRECTOR -> listOf(
                            "Executive Board Overview & Approvals",
                            "All Farm Operations & Livestock",
                            "Milk Production & Inventory Analytics",
                            "Staff Attendance & Payroll Auditing",
                            "Financial Ledger & Monthly Reports",
                            "Farm Configuration & Analytics"
                        )
                        UserRole.MANAGER -> listOf(
                            "Livestock Management (Add, Health, Breeding)",
                            "Feed Inventory & Stock Thresholds",
                            "Staff Daily Attendance & Shift Logs",
                            "Milking Shift Records (Morning / Evening)",
                            "Task Assignment & Operations Dispatch",
                            "Weather & Extreme Temperature Alerts"
                        )
                        UserRole.ACCOUNTANT -> listOf(
                            "Monthly Salaries & Bonus Processing",
                            "Expense & Income Transaction Ledger",
                            "Milk Sales Billing & Rate Auditing",
                            "Profit / Loss Financial Reports",
                            "Farm Cash Flow Analytics"
                        )
                        UserRole.EMPLOYEE -> listOf(
                            "Personal Attendance (Clock-In / Clock-Out)",
                            "Assigned Work & Chore Tasks",
                            "Task Status Update (In Progress / Completed)",
                            "Weather & Temperature Advisories",
                            "Individual Profile & Security Management"
                        )
                    }

                    permissions.forEach { perm ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "✓", color = FarmGreenPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = perm, fontSize = 12.sp, color = TextPrimary)
                        }
                    }
                }
            }
        }

        // Change Password Section
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("change_password_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "🔒 Change Account Password",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = FarmGreenDark
                    )

                    OutlinedTextField(
                        value = currentPass,
                        onValueChange = { currentPass = it },
                        label = { Text("Current Password") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = FarmGreenPrimary)
                        },
                        trailingIcon = {
                            IconButton(onClick = { isCurrentPassVisible = !isCurrentPassVisible }) {
                                Icon(
                                    imageVector = if (isCurrentPassVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = null
                                )
                            }
                        },
                        visualTransformation = if (isCurrentPassVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newPass,
                        onValueChange = { newPass = it },
                        label = { Text("New Password") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.LockReset, contentDescription = null, tint = FarmGreenPrimary)
                        },
                        trailingIcon = {
                            IconButton(onClick = { isNewPassVisible = !isNewPassVisible }) {
                                Icon(
                                    imageVector = if (isNewPassVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = null
                                )
                            }
                        },
                        visualTransformation = if (isNewPassVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Password requirements checklist
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceVariantLight)
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(text = "Password Criteria:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        PasswordCriteriaItem(text = "Minimum 8 characters", isMet = hasMinLength)
                        PasswordCriteriaItem(text = "At least one uppercase letter (A-Z)", isMet = hasUpper)
                        PasswordCriteriaItem(text = "At least one lowercase letter (a-z)", isMet = hasLower)
                        PasswordCriteriaItem(text = "At least one number (0-9)", isMet = hasDigit)
                    }

                    OutlinedTextField(
                        value = confirmPass,
                        onValueChange = { confirmPass = it },
                        label = { Text("Confirm New Password") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.LockReset, contentDescription = null, tint = FarmGreenPrimary)
                        },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            viewModel.changePassword(currentPass, newPass, confirmPass) { success, msg ->
                                isSuccess = success
                                snackbarMessage = msg
                                if (success) {
                                    currentPass = ""
                                    newPass = ""
                                    confirmPass = ""
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary)
                    ) {
                        Text("Update Password", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Logout Section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Button(
                        onClick = { viewModel.logout() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_logout_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = FarmRed)
                    ) {
                        Icon(imageVector = Icons.Default.Logout, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Log Out from Al Hanif Dairy Farm", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    snackbarMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { snackbarMessage = null },
            title = { Text(text = if (isSuccess) "Security Updated" else "Security Notice", fontWeight = FontWeight.Bold) },
            text = { Text(msg) },
            confirmButton = {
                Button(
                    onClick = { snackbarMessage = null },
                    colors = ButtonDefaults.buttonColors(containerColor = if (isSuccess) FarmGreenPrimary else FarmRed)
                ) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
fun ProfileDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 12.5.sp, color = TextSecondary)
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
    }
}
