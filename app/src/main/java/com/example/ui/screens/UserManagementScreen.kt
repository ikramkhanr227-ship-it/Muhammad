package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.*
import com.example.data.remote.EmailDeliveryResult
import com.example.ui.theme.*
import com.example.ui.viewmodel.FarmViewModel
import java.text.SimpleDateFormat
import java.util.*

enum class UserManagementTab(val title: String, val emoji: String) {
    DIRECTORY("Team Members", "👥"),
    INVITATIONS("Invitations & Queue", "✉️"),
    EMAIL_SERVICE("Email Server & Test", "⚙️")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserManagementScreen(
    viewModel: FarmViewModel,
    modifier: Modifier = Modifier
) {
    val users by viewModel.allUsers.collectAsState()
    val invitations by viewModel.allInvitations.collectAsState()
    val settings by viewModel.farmSettings.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val currentRole by viewModel.currentRole.collectAsState()
    val context = LocalContext.current

    var selectedTab by remember { mutableStateOf(UserManagementTab.DIRECTORY) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedRoleFilter by remember { mutableStateOf<UserRole?>(null) }
    var selectedStatusFilter by remember { mutableStateOf<UserStatus?>(null) }
    
    // Dialog states
    var showInviteDialog by remember { mutableStateOf(false) }
    var showShareAppDialog by remember { mutableStateOf(false) }
    var showTestEmailDialog by remember { mutableStateOf(false) }
    var userToEditRole by remember { mutableStateOf<UserEntity?>(null) }
    var userToApprove by remember { mutableStateOf<UserEntity?>(null) }
    var userToDelete by remember { mutableStateOf<UserEntity?>(null) }
    var invitationToCancel by remember { mutableStateOf<UserInvitationEntity?>(null) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    val isCeoOrOwner = currentRole == UserRole.ADMIN

    val pendingUsers = users.filter { it.status == UserStatus.PENDING_APPROVAL }
    val filteredUsers = users.filter { user ->
        val matchesSearch = user.fullName.contains(searchQuery, ignoreCase = true) ||
                user.email.contains(searchQuery, ignoreCase = true) ||
                user.employeeEmpId.contains(searchQuery, ignoreCase = true)
        val matchesRole = selectedRoleFilter == null || user.role == selectedRoleFilter
        val matchesStatus = selectedStatusFilter == null || user.status == selectedStatusFilter
        matchesSearch && matchesRole && matchesStatus
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            if (isCeoOrOwner) {
                ExtendedFloatingActionButton(
                    onClick = { showInviteDialog = true },
                    containerColor = FarmGreenPrimary,
                    contentColor = Color.White,
                    icon = { Icon(imageVector = Icons.Default.PersonAdd, contentDescription = "Invite User") },
                    text = { Text("Invite Team Member", fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("invite_user_fab")
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp)
        ) {
            // Header Banner
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("user_management_header_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = FarmGreenDark)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "👥 User Management & Access",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Role-based access control (RBAC) & enterprise team invitations",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 12.sp
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilledTonalButton(
                                    onClick = { showShareAppDialog = true },
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = Color.White.copy(alpha = 0.2f),
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = "Share Application",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = "Share", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Stats Summary Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            UserStatCard(
                                title = "Total Users",
                                count = users.size.toString(),
                                icon = "👥",
                                modifier = Modifier.weight(1f)
                            )
                            UserStatCard(
                                title = "Active Staff",
                                count = users.count { it.status == UserStatus.ACTIVE }.toString(),
                                icon = "✅",
                                modifier = Modifier.weight(1f)
                            )
                            UserStatCard(
                                title = "Invitations",
                                count = invitations.size.toString(),
                                icon = "✉️",
                                isHighlight = invitations.any { it.status == InvitationStatus.DELIVERED || it.status == InvitationStatus.PENDING },
                                modifier = Modifier.weight(1f)
                            )
                            UserStatCard(
                                title = "Pending Signups",
                                count = pendingUsers.size.toString(),
                                icon = "⏳",
                                isHighlight = pendingUsers.isNotEmpty(),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Tab Selector
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    UserManagementTab.values().forEach { tab ->
                        val isSelected = selectedTab == tab
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) FarmGreenPrimary else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedTab = tab }
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = tab.emoji, fontSize = 13.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = tab.title,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else TextPrimary
                                )
                                if (tab == UserManagementTab.INVITATIONS && invitations.isNotEmpty()) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isSelected) Color.White else FarmGreenLight
                                    ) {
                                        Text(
                                            text = invitations.size.toString(),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) FarmGreenPrimary else FarmGreenDark,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            when (selectedTab) {
                UserManagementTab.DIRECTORY -> {
                    // Pending Approvals Section (Prominently displayed for CEO/Owner)
                    if (pendingUsers.isNotEmpty() && isCeoOrOwner) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pending_approvals_card"),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = FarmAmberLight.copy(alpha = 0.25f)),
                                border = BorderStroke(1.5.dp, FarmAmber)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = "⚠️", fontSize = 20.sp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = "Pending Account Approvals (${pendingUsers.size})",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = FarmBrown
                                            )
                                            Text(
                                                text = "Users registered via public signup. Assign their role and grant access.",
                                                fontSize = 11.5.sp,
                                                color = TextSecondary
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    pendingUsers.forEach { user ->
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            color = Color.White
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = user.fullName,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.5.sp,
                                                        color = TextPrimary
                                                    )
                                                    Text(
                                                        text = "${user.email} • ${user.phoneNumber}",
                                                        fontSize = 11.sp,
                                                        color = TextSecondary
                                                    )
                                                }

                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Button(
                                                        onClick = { userToApprove = user },
                                                        colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary),
                                                        shape = RoundedCornerShape(8.dp),
                                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                                    ) {
                                                        Text(text = "Approve & Role", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                                    }

                                                    OutlinedButton(
                                                        onClick = {
                                                            viewModel.rejectUser(user)
                                                            snackbarMessage = "Account application for ${user.fullName} was rejected."
                                                        },
                                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = FarmRed),
                                                        shape = RoundedCornerShape(8.dp),
                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                                                    ) {
                                                        Text(text = "Reject", fontSize = 11.5.sp)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Search and Filters Bar
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = { Text("Search by name, email, or employee ID...") },
                                    leadingIcon = {
                                        Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = FarmGreenPrimary)
                                    },
                                    trailingIcon = {
                                        if (searchQuery.isNotEmpty()) {
                                            IconButton(onClick = { searchQuery = "" }) {
                                                Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("user_search_input")
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                // Role filter pills
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    FilterChip(
                                        selected = selectedRoleFilter == null,
                                        onClick = { selectedRoleFilter = null },
                                        label = { Text("All (${users.size})", fontSize = 11.sp) },
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    UserRole.values().forEach { role ->
                                        FilterChip(
                                            selected = selectedRoleFilter == role,
                                            onClick = { selectedRoleFilter = if (selectedRoleFilter == role) null else role },
                                            label = { Text("${role.badge.take(2)} ${role.title}", fontSize = 11.sp) },
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Users List
                    items(filteredUsers, key = { it.uid }) { user ->
                        UserCard(
                            user = user,
                            isCeoOrOwner = isCeoOrOwner,
                            isCurrentUser = user.uid == currentUser?.uid,
                            onEditRole = { userToEditRole = user },
                            onToggleActivation = {
                                viewModel.toggleUserStatus(user)
                                snackbarMessage = "Account status updated for ${user.fullName}."
                            },
                            onResendInvitation = {
                                viewModel.resendInvitation(
                                    UserInvitationEntity(
                                        recipientEmail = user.email,
                                        recipientName = user.fullName,
                                        assignedRole = user.role
                                    )
                                ) { _, msg ->
                                    snackbarMessage = msg
                                }
                            },
                            onDelete = { userToDelete = user }
                        )
                    }
                }

                UserManagementTab.INVITATIONS -> {
                    item {
                        InvitationsHeaderCard(
                            onInviteClick = { showInviteDialog = true },
                            onTestEmailClick = { showTestEmailDialog = true }
                        )
                    }

                    if (invitations.isEmpty()) {
                        item {
                            EmptyInvitationsCard(onInviteClick = { showInviteDialog = true })
                        }
                    } else {
                        items(invitations, key = { it.invitationId }) { invitation ->
                            InvitationCard(
                                invitation = invitation,
                                context = context,
                                onResend = {
                                    viewModel.resendInvitation(invitation) { _, msg ->
                                        snackbarMessage = msg
                                    }
                                },
                                onCancel = { invitationToCancel = invitation },
                                onSmsClick = {
                                    // STRICT REQUIREMENT: "If an SMS button is clicked, show SMS/WhatsApp notification is not configured"
                                    snackbarMessage = "SMS/WhatsApp notification is not configured."
                                }
                            )
                        }
                    }
                }

                UserManagementTab.EMAIL_SERVICE -> {
                    item {
                        EmailServiceConfigCard(
                            settings = settings,
                            viewModel = viewModel,
                            onTestEmailClick = { showTestEmailDialog = true },
                            onSave = { updatedSettings ->
                                viewModel.updateFarmSettings(updatedSettings)
                                snackbarMessage = "Email delivery settings updated successfully."
                            }
                        )
                    }
                }
            }
        }
    }

    // Feedback Dialog
    snackbarMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { snackbarMessage = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (msg.contains("not configured", ignoreCase = true) || msg.contains("failed", ignoreCase = true)) "⚠️ Email Notification Status" else "✓ Notification Status",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            },
            text = { Text(text = msg, fontSize = 13.5.sp, lineHeight = 18.sp) },
            confirmButton = {
                Button(
                    onClick = { snackbarMessage = null },
                    colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary)
                ) {
                    Text("OK")
                }
            }
        )
    }

    // Dialog: Invite User
    if (showInviteDialog) {
        InviteUserDialog(
            onDismiss = { showInviteDialog = false },
            onInvite = { name, email, phone, empId, dept, role ->
                viewModel.inviteUser(name, email, phone, empId, dept, role) { _, msg ->
                    snackbarMessage = msg
                    showInviteDialog = false
                }
            }
        )
    }

    // Dialog: Share Application Link
    if (showShareAppDialog) {
        ShareAppDialog(
            context = context,
            onDismiss = { showShareAppDialog = false }
        )
    }

    // Dialog: Send Test Email / Invitation
    if (showTestEmailDialog) {
        TestEmailDialog(
            viewModel = viewModel,
            onDismiss = { showTestEmailDialog = false }
        )
    }

    // Dialog: Edit User Role
    userToEditRole?.let { user ->
        EditRoleDialog(
            user = user,
            onDismiss = { userToEditRole = null },
            onRoleSelected = { newRole ->
                viewModel.updateUserRole(user, newRole)
                snackbarMessage = "Role for ${user.fullName} updated to ${newRole.title}."
                userToEditRole = null
            }
        )
    }

    // Dialog: Approve User & Assign Role
    userToApprove?.let { user ->
        ApproveUserDialog(
            user = user,
            onDismiss = { userToApprove = null },
            onApprove = { assignedRole ->
                viewModel.approveUser(user, assignedRole)
                snackbarMessage = "Account approved! ${user.fullName} assigned role: ${assignedRole.title}."
                userToApprove = null
            }
        )
    }

    // Dialog: Delete User Confirmation
    userToDelete?.let { user ->
        AlertDialog(
            onDismissRequest = { userToDelete = null },
            title = { Text(text = "Confirm User Deletion", fontWeight = FontWeight.Bold, color = FarmRed) },
            text = {
                Text(
                    text = "Are you sure you want to permanently delete the account for ${user.fullName} (${user.email})? This user will lose all system access.",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteUserAccount(user)
                        snackbarMessage = "User ${user.fullName} was deleted."
                        userToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FarmRed)
                ) {
                    Text("Delete User")
                }
            },
            dismissButton = {
                TextButton(onClick = { userToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Dialog: Cancel Invitation Confirmation
    invitationToCancel?.let { invite ->
        AlertDialog(
            onDismissRequest = { invitationToCancel = null },
            title = { Text(text = "Cancel Invitation", fontWeight = FontWeight.Bold, color = FarmRed) },
            text = {
                Text(
                    text = "Are you sure you want to revoke the invitation for ${invite.recipientName} (${invite.recipientEmail})? The activation link will be invalidated.",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.cancelInvitation(invite) { _, msg ->
                            snackbarMessage = msg
                            invitationToCancel = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FarmRed)
                ) {
                    Text("Revoke Invitation")
                }
            },
            dismissButton = {
                TextButton(onClick = { invitationToCancel = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun InvitationsHeaderCard(
    onInviteClick: () -> Unit,
    onTestEmailClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "✉️ Team Invitations & Email Queue",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = FarmGreenDark
                    )
                    Text(
                        text = "Dispatches secure activation links with pre-assigned roles. Tracks delivery status in real-time.",
                        fontSize = 11.5.sp,
                        color = TextSecondary
                    )
                }

                Button(
                    onClick = onInviteClick,
                    colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "New Invite", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = SurfaceVariantLight,
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "🛠️", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Admin Email Delivery Diagnostics",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    }

                    TextButton(
                        onClick = onTestEmailClick,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(text = "Send Test Invitation →", fontSize = 11.5.sp, color = FarmGreenPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyInvitationsCard(onInviteClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .padding(32.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "📬", fontSize = 42.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "No Invitations Sent Yet",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = TextPrimary
            )
            Text(
                text = "Invite directors, managers, accountants, and farm staff to create their accounts with pre-assigned permissions.",
                fontSize = 12.sp,
                color = TextSecondary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onInviteClick,
                colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(text = "Invite First Team Member", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun InvitationCard(
    invitation: UserInvitationEntity,
    context: Context,
    onResend: () -> Unit,
    onCancel: () -> Unit,
    onSmsClick: () -> Unit
) {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault())
    val createdStr = dateFormat.format(Date(invitation.createdAt))
    val lastSentStr = dateFormat.format(Date(invitation.lastSentAt))
    var isLinkCopied by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("invitation_card_${invitation.invitationId}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = invitation.recipientName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = FarmGreenLight
                        ) {
                            Text(
                                text = invitation.assignedRole.title,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = FarmGreenDark,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = invitation.recipientEmail,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }

                // Delivery Status Pill
                InvitationStatusBadge(status = invitation.status, deliveryStatus = invitation.deliveryStatus)
            }

            Spacer(modifier = Modifier.height(10.dp))
            Divider(color = CardBorder)
            Spacer(modifier = Modifier.height(8.dp))

            // Metadata Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Invite Code", fontSize = 10.sp, color = TextSecondary)
                    Text(
                        text = invitation.inviteCode.ifEmpty { "AH-8942" },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = FarmGreenDark
                    )
                }
                Column {
                    Text(text = "Sent Date", fontSize = 10.sp, color = TextSecondary)
                    Text(text = createdStr, fontSize = 11.sp, color = TextSecondary)
                }
                Column {
                    Text(text = "Expires", fontSize = 10.sp, color = TextSecondary)
                    Text(
                        text = if (System.currentTimeMillis() > invitation.expiresAt) "EXPIRED" else "7 Days",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (System.currentTimeMillis() > invitation.expiresAt) FarmRed else FarmGreenDark
                    )
                }
            }

            // Error / Diagnostic message if delivery failed or not configured
            invitation.errorMessage?.let { err ->
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (err.contains("not configured", ignoreCase = true)) FarmAmberLight.copy(alpha = 0.35f) else Color(0xFFFFEBEE),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = if (err.contains("not configured", ignoreCase = true)) "⚠️" else "❌", fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = err,
                            fontSize = 11.sp,
                            color = if (err.contains("not configured", ignoreCase = true)) FarmBrown else FarmRed,
                            lineHeight = 14.sp
                        )
                    }
                }
            }

            // Provider Response (e.g. 250 OK / 202 Accepted)
            invitation.providerResponse?.let { resp ->
                if (!resp.startsWith("No SMTP") && !resp.startsWith("Delivery Exception")) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Gateway: $resp",
                        fontSize = 10.5.sp,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // SMS action button (shows clear unconfigured feedback)
                TextButton(
                    onClick = onSmsClick,
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(text = "📱 SMS/WhatsApp", fontSize = 11.sp, color = TextSecondary)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Copy Invitation Link
                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val link = invitation.inviteLink.ifEmpty { "https://alhanifdairy.farm/invite?code=${invitation.inviteCode}" }
                            val clip = ClipData.newPlainText("Invitation Link", link)
                            clipboard.setPrimaryClip(clip)
                            isLinkCopied = true
                        },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = if (isLinkCopied) Icons.Default.Check else Icons.Default.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(13.dp),
                            tint = if (isLinkCopied) FarmGreenPrimary else TextPrimary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = if (isLinkCopied) "Copied" else "Copy Link", fontSize = 11.sp)
                    }

                    // Resend Invitation
                    if (invitation.status != InvitationStatus.ACCEPTED) {
                        Button(
                            onClick = onResend,
                            colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Send, contentDescription = null, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Resend", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Cancel / Revoke
                    if (invitation.status != InvitationStatus.ACCEPTED && invitation.status != InvitationStatus.CANCELLED) {
                        IconButton(
                            onClick = onCancel,
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cancel Invitation",
                                tint = FarmRed,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InvitationStatusBadge(status: InvitationStatus, deliveryStatus: EmailDeliveryStatus) {
    val (bgColor, textColor, text) = when (status) {
        InvitationStatus.DELIVERED -> Triple(FarmGreenLight, FarmGreenDark, "✓ Delivered")
        InvitationStatus.SENT -> Triple(Color(0xFFE3F2FD), Color(0xFF1565C0), "📤 Sent")
        InvitationStatus.ACCEPTED -> Triple(Color(0xFFE8F5E9), Color(0xFF2E7D32), "✅ Accepted")
        InvitationStatus.PENDING -> {
            if (deliveryStatus == EmailDeliveryStatus.NOT_CONFIGURED) {
                Triple(FarmAmberLight.copy(alpha = 0.4f), FarmBrown, "⏳ Unconfigured")
            } else {
                Triple(Color(0xFFFFF3E0), Color(0xFFE65100), "⏳ Pending")
            }
        }
        InvitationStatus.FAILED -> Triple(Color(0xFFFFEBEE), FarmRed, "❌ Failed")
        InvitationStatus.EXPIRED -> Triple(Color(0xFFEEEEEE), Color.Gray, "⚠️ Expired")
        InvitationStatus.CANCELLED -> Triple(Color(0xFFFFEBEE), FarmRed, "🚫 Cancelled")
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bgColor
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun EmailServiceConfigCard(
    settings: FarmSettingsEntity,
    viewModel: FarmViewModel,
    onTestEmailClick: () -> Unit,
    onSave: (FarmSettingsEntity) -> Unit
) {
    var host by remember { mutableStateOf(settings.smtpHost) }
    var portStr by remember { mutableStateOf(settings.smtpPort.toString()) }
    var username by remember { mutableStateOf(settings.smtpUsername) }
    var password by remember { mutableStateOf(settings.smtpPassword) }
    var senderEmail by remember { mutableStateOf(settings.senderEmail) }
    var senderName by remember { mutableStateOf(settings.senderName) }
    var emailProviderType by remember { mutableStateOf(settings.emailProviderType) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "⚙️ Email Gateway & SMTP Server Setup",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = FarmGreenDark
                    )
                    Text(
                        text = "Configure SendGrid, Mailgun, custom SMTP, or Firebase Trigger Email for real invitation delivery.",
                        fontSize = 11.5.sp,
                        color = TextSecondary
                    )
                }

                Button(
                    onClick = onTestEmailClick,
                    colors = ButtonDefaults.buttonColors(containerColor = FarmGreenDark),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("Test Email", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
            }

            Divider(color = CardBorder)

            // Provider Type Selector
            Text(text = "Email Service Provider Mode:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    "SMTP_TRANSACTIONAL" to "SMTP / REST Relay",
                    "FIRESTORE_TRIGGER_EMAIL" to "Firestore Mail Queue"
                ).forEach { (mode, label) ->
                    val isSelected = emailProviderType == mode
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) FarmGreenLight else SurfaceVariantLight,
                        border = if (isSelected) BorderStroke(1.5.dp, FarmGreenPrimary) else null,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { emailProviderType = mode }
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = isSelected, onClick = { emailProviderType = mode })
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            OutlinedTextField(
                value = senderEmail,
                onValueChange = { senderEmail = it },
                label = { Text("Sender Email Address") },
                placeholder = { Text("invitations@alhanifdairy.com") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = senderName,
                onValueChange = { senderName = it },
                label = { Text("Sender Display Name") },
                placeholder = { Text("Al Hanif Dairy Farm") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (emailProviderType == "SMTP_TRANSACTIONAL") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = host,
                        onValueChange = { host = it },
                        label = { Text("SMTP Host / Provider URL") },
                        placeholder = { Text("smtp.sendgrid.net") },
                        singleLine = true,
                        modifier = Modifier.weight(2f)
                    )
                    OutlinedTextField(
                        value = portStr,
                        onValueChange = { portStr = it },
                        label = { Text("Port") },
                        placeholder = { Text("587") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("SMTP Username / API Key ID") },
                    placeholder = { Text("apikey or user@example.com") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("SMTP Password / API Key Secret") },
                    placeholder = { Text("••••••••••••••••") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = FarmGreenLight.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "🔥 Firestore Trigger Email Extension Mode",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = FarmGreenDark
                        )
                        Text(
                            text = "When invitations are dispatched, documents are queued in the Firestore 'mail' collection and processed by Firebase Extensions (Trigger Email).",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            lineHeight = 15.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    val updated = settings.copy(
                        smtpHost = host,
                        smtpPort = portStr.toIntOrNull() ?: 587,
                        smtpUsername = username,
                        smtpPassword = password,
                        senderEmail = senderEmail,
                        senderName = senderName,
                        emailProviderType = emailProviderType
                    )
                    onSave(updated)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary)
            ) {
                Text(text = "Save Email Service Settings", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun TestEmailDialog(
    viewModel: FarmViewModel,
    onDismiss: () -> Unit
) {
    var testEmail by remember { mutableStateOf("test.invite@example.com") }
    var isSending by remember { mutableStateOf(false) }
    var testResult by remember { mutableStateOf<EmailDeliveryResult?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "🧪 Send Test Invitation", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = FarmGreenDark)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Dispatch a real test invitation to verify your SMTP server or transactional email provider configuration.",
                    fontSize = 12.5.sp,
                    color = TextSecondary
                )

                OutlinedTextField(
                    value = testEmail,
                    onValueChange = { testEmail = it },
                    label = { Text("Test Recipient Email") },
                    placeholder = { Text("recipient@domain.com") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (isSending) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = FarmGreenPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Connecting to email server...", fontSize = 12.sp, color = TextSecondary)
                    }
                }

                testResult?.let { res ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (res.isSuccess) FarmGreenLight else Color(0xFFFFEBEE),
                        border = BorderStroke(1.dp, if (res.isSuccess) FarmGreenPrimary else FarmRed),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = if (res.isSuccess) "✓ SUCCESS" else "❌ FAILED", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (res.isSuccess) FarmGreenDark else FarmRed)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = res.message, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                            res.providerResponse?.let { resp ->
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = "Logs: $resp", fontSize = 10.5.sp, color = TextSecondary)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (testEmail.isNotBlank()) {
                        isSending = true
                        viewModel.sendTestEmail(testEmail) { result ->
                            isSending = false
                            testResult = result
                        }
                    }
                },
                enabled = !isSending && testEmail.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary)
            ) {
                Text(if (isSending) "Sending..." else "Send Test")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun UserCard(
    user: UserEntity,
    isCeoOrOwner: Boolean,
    isCurrentUser: Boolean,
    onEditRole: () -> Unit,
    onToggleActivation: () -> Unit,
    onResendInvitation: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("user_item_${user.uid}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(
                                when (user.role) {
                                    UserRole.ADMIN -> FarmGreenPrimary
                                    UserRole.DIRECTOR -> FarmGreenDark
                                    UserRole.MANAGER -> FarmBrown
                                    UserRole.ACCOUNTANT -> FarmAmber
                                    UserRole.EMPLOYEE -> Color.Gray
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = user.role.badge.take(2),
                            fontSize = 20.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = user.fullName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                color = TextPrimary
                            )
                            if (isCurrentUser) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = FarmGreenLight
                                ) {
                                    Text(
                                        text = "YOU",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = FarmGreenPrimary,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = "${user.email} • ${user.phoneNumber.ifEmpty { "No phone" }}",
                            fontSize = 11.5.sp,
                            color = TextSecondary
                        )
                    }
                }

                // Status Badge
                StatusBadge(status = user.status)
            }

            Spacer(modifier = Modifier.height(10.dp))
            Divider(color = CardBorder)
            Spacer(modifier = Modifier.height(8.dp))

            // Metadata Row: ID, Dept, Role, Last Login
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Employee ID", fontSize = 10.sp, color = TextSecondary)
                    Text(text = user.employeeEmpId.ifEmpty { "N/A" }, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                }
                Column {
                    Text(text = "Assigned Role", fontSize = 10.sp, color = TextSecondary)
                    Text(text = user.role.title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = FarmGreenDark)
                }
                Column {
                    Text(text = "Department", fontSize = 10.sp, color = TextSecondary)
                    Text(text = user.department.ifEmpty { "Operations" }, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }
                Column {
                    Text(text = "Last Login", fontSize = 10.sp, color = TextSecondary)
                    Text(text = user.lastLogin.ifEmpty { "Never" }, fontSize = 11.5.sp, color = TextSecondary)
                }
            }

            // Action Buttons for CEO / Owner
            if (isCeoOrOwner && !isCurrentUser) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (user.status == UserStatus.INVITED) {
                        OutlinedButton(
                            onClick = onResendInvitation,
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Send, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Resend Invite", fontSize = 11.sp)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }

                    OutlinedButton(
                        onClick = onEditRole,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Change Role", fontSize = 11.sp)
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    OutlinedButton(
                        onClick = onToggleActivation,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (user.status == UserStatus.ACTIVE) FarmBrown else FarmGreenPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (user.status == UserStatus.ACTIVE) "Deactivate" else "Activate",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete User",
                            tint = FarmRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: UserStatus) {
    val (bgColor, textColor, label) = when (status) {
        UserStatus.ACTIVE -> Triple(FarmGreenLight, FarmGreenDark, "Active")
        UserStatus.PENDING_APPROVAL -> Triple(FarmAmberLight.copy(alpha = 0.4f), FarmBrown, "Pending Approval")
        UserStatus.INACTIVE -> Triple(Color(0xFFFFEBEE), FarmRed, "Inactive")
        UserStatus.INVITED -> Triple(Color(0xFFE3F2FD), Color(0xFF1565C0), "Invited")
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bgColor
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun UserStatCard(
    title: String,
    count: String,
    icon: String,
    modifier: Modifier = Modifier,
    isHighlight: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isHighlight) FarmAmber else Color.White.copy(alpha = 0.15f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = icon, fontSize = 16.sp)
            Text(
                text = count,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isHighlight) FarmBrown else Color.White
            )
            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = if (isHighlight) FarmBrown else Color.White.copy(alpha = 0.85f),
                maxLines = 1
            )
        }
    }
}

@Composable
fun InviteUserDialog(
    onDismiss: () -> Unit,
    onInvite: (String, String, String, String, String, UserRole) -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var employeeId by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("Farm Operations") }
    var selectedRole by remember { mutableStateOf(UserRole.EMPLOYEE) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "✉️ Invite New Team Member", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = FarmGreenDark)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Dispatches a secure invitation email with pre-assigned permissions. Recipient creates their own password and verifies their email.",
                    fontSize = 12.sp,
                    color = TextSecondary
                )

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name *") },
                    placeholder = { Text("e.g. Aslam Farooq") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address *") },
                    placeholder = { Text("aslam@alhanifdairy.com") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    placeholder = { Text("+92 300 9876543") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = employeeId,
                        onValueChange = { employeeId = it },
                        label = { Text("Emp ID") },
                        placeholder = { Text("EMP-105") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = department,
                        onValueChange = { department = it },
                        label = { Text("Department") },
                        placeholder = { Text("Milking") },
                        singleLine = true,
                        modifier = Modifier.weight(1.5f)
                    )
                }

                Text(text = "Assign Role & Access Level:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    UserRole.values().forEach { role ->
                        val isSelected = selectedRole == role
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) FarmGreenPrimary else SurfaceVariantLight,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedRole = role }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = role.badge,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onInvite(fullName, email, phone, employeeId, department, selectedRole)
                },
                colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary)
            ) {
                Text("Send Invitation")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun EditRoleDialog(
    user: UserEntity,
    onDismiss: () -> Unit,
    onRoleSelected: (UserRole) -> Unit
) {
    var selectedRole by remember { mutableStateOf(user.role) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "Change Role for ${user.fullName}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Select a new role to update system permissions immediately:",
                    fontSize = 12.sp,
                    color = TextSecondary
                )

                UserRole.values().forEach { role ->
                    val isSelected = role == selectedRole
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) FarmGreenLight else SurfaceVariantLight,
                        border = if (isSelected) BorderStroke(1.5.dp, FarmGreenPrimary) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedRole = role }
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = isSelected, onClick = { selectedRole = role })
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(text = "${role.badge} - ${role.title}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(text = role.description, fontSize = 10.5.sp, color = TextSecondary)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onRoleSelected(selectedRole) },
                colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary)
            ) {
                Text("Update Role")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ApproveUserDialog(
    user: UserEntity,
    onDismiss: () -> Unit,
    onApprove: (UserRole) -> Unit
) {
    var selectedRole by remember { mutableStateOf(UserRole.EMPLOYEE) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "Approve Account: ${user.fullName}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "User signed up with email: ${user.email}\nAssign their official role to activate their account.",
                    fontSize = 12.5.sp,
                    color = TextSecondary
                )

                UserRole.values().forEach { role ->
                    val isSelected = role == selectedRole
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) FarmGreenLight else SurfaceVariantLight,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedRole = role }
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = isSelected, onClick = { selectedRole = role })
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(text = "${role.badge} - ${role.title}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(text = role.description, fontSize = 10.5.sp, color = TextSecondary)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onApprove(selectedRole) },
                colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary)
            ) {
                Text("Approve & Activate")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ShareAppDialog(
    context: Context,
    onDismiss: () -> Unit
) {
    val farmAppUrl = "https://alhanifdairy.farm/login"
    var isCopied by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "🔗 Share Application", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = FarmGreenDark)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Share the Al Hanif Dairy Farm application URL with directors, managers, or authorized team members.",
                    fontSize = 13.sp,
                    color = TextSecondary
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceVariantLight,
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = farmAppUrl,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = FarmGreenDark,
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Al Hanif Dairy Farm URL", farmAppUrl)
                                clipboard.setPrimaryClip(clip)
                                isCopied = true
                            }
                        ) {
                            Icon(
                                imageVector = if (isCopied) Icons.Default.Check else Icons.Default.ContentCopy,
                                contentDescription = "Copy URL",
                                tint = if (isCopied) FarmGreenPrimary else TextSecondary
                            )
                        }
                    }
                }

                // Native Share Intent Button
                Button(
                    onClick = {
                        val sendIntent: Intent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, "Join the Al Hanif Dairy Farm Management System:\n$farmAppUrl")
                            type = "text/plain"
                        }
                        val shareIntent = Intent.createChooser(sendIntent, "Share Al Hanif Dairy Farm")
                        context.startActivity(shareIntent)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = FarmGreenDark)
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share via Other Apps...")
                }

                // Security Note
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = FarmAmberLight.copy(alpha = 0.3f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "🔒", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Security Notice: Sharing this URL does NOT grant access to farm data. Every user must log in with their own authorized individual credentials.",
                            fontSize = 11.sp,
                            color = FarmBrown
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary)
            ) {
                Text("Done")
            }
        }
    )
}
