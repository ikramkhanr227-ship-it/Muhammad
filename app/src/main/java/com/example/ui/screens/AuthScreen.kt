package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.UserEntity
import com.example.data.models.UserInvitationEntity
import com.example.data.models.UserRole
import com.example.ui.theme.*
import com.example.ui.viewmodel.FarmViewModel

enum class AuthMode {
    LOGIN,
    SIGN_UP,
    REDEEM_INVITE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    viewModel: FarmViewModel,
    modifier: Modifier = Modifier
) {
    var authMode by remember { mutableStateOf(AuthMode.LOGIN) }
    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }
    var isSuccessMessage by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(FarmGreenDark, FarmGreenPrimary.copy(alpha = 0.85f), BackgroundLight)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // App Logo and Name
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🐄", fontSize = 42.sp)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Al Hanif Dairy Farm",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp
            )

            Text(
                text = "Modern Livestock & Dairy Operations Management",
                color = FarmAmberLight,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Main Auth Form Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_form_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Auth Mode Switcher Tab
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SurfaceVariantLight)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { authMode = AuthMode.LOGIN },
                            shape = RoundedCornerShape(10.dp),
                            color = if (authMode == AuthMode.LOGIN) FarmGreenPrimary else Color.Transparent
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Login",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = if (authMode == AuthMode.LOGIN) Color.White else TextSecondary
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { authMode = AuthMode.SIGN_UP },
                            shape = RoundedCornerShape(10.dp),
                            color = if (authMode == AuthMode.SIGN_UP) FarmGreenPrimary else Color.Transparent
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Sign Up",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = if (authMode == AuthMode.SIGN_UP) Color.White else TextSecondary
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1.2f)
                                .clickable { authMode = AuthMode.REDEEM_INVITE },
                            shape = RoundedCornerShape(10.dp),
                            color = if (authMode == AuthMode.REDEEM_INVITE) FarmGreenPrimary else Color.Transparent
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "✉️ Invite Code",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = if (authMode == AuthMode.REDEEM_INVITE) Color.White else TextSecondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    AnimatedContent(
                        targetState = authMode,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "AuthModeAnimation"
                    ) { mode ->
                        when (mode) {
                            AuthMode.LOGIN -> {
                                LoginForm(
                                    viewModel = viewModel,
                                    onForgotPasswordClick = { showForgotPasswordDialog = true },
                                    onSwitchToSignUp = { authMode = AuthMode.SIGN_UP },
                                    onSwitchToRedeem = { authMode = AuthMode.REDEEM_INVITE },
                                    onFeedback = { success, msg ->
                                        isSuccessMessage = success
                                        snackbarMessage = msg
                                    }
                                )
                            }
                            AuthMode.SIGN_UP -> {
                                SignUpForm(
                                    viewModel = viewModel,
                                    onSwitchToLogin = { authMode = AuthMode.LOGIN },
                                    onFeedback = { success, msg ->
                                        isSuccessMessage = success
                                        snackbarMessage = msg
                                        if (success) {
                                            authMode = AuthMode.LOGIN
                                        }
                                    }
                                )
                            }
                            AuthMode.REDEEM_INVITE -> {
                                RedeemInvitationForm(
                                    viewModel = viewModel,
                                    onSwitchToLogin = { authMode = AuthMode.LOGIN },
                                    onFeedback = { success, msg ->
                                        isSuccessMessage = success
                                        snackbarMessage = msg
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Quick Demo Account Selector (Allows 1-tap testing of all 5 roles)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quick_demo_logins_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "⚡ Quick Demo Role Logins",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = FarmGreenDark
                        )
                        Text(
                            text = "5 Roles Available",
                            fontSize = 10.5.sp,
                            color = TextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        DemoRolePill(
                            title = "CEO",
                            badge = "👑",
                            role = UserRole.ADMIN,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                viewModel.login("admin@alhanifdairy.com", "Admin@123", true) { success, msg ->
                                    isSuccessMessage = success
                                    snackbarMessage = msg
                                }
                            }
                        )
                        DemoRolePill(
                            title = "Director",
                            badge = "🏛️",
                            role = UserRole.DIRECTOR,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                viewModel.login("director@alhanifdairy.com", "Director@123", true) { success, msg ->
                                    isSuccessMessage = success
                                    snackbarMessage = msg
                                }
                            }
                        )
                        DemoRolePill(
                            title = "Manager",
                            badge = "👨‍🌾",
                            role = UserRole.MANAGER,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                viewModel.login("manager@alhanifdairy.com", "Manager@123", true) { success, msg ->
                                    isSuccessMessage = success
                                    snackbarMessage = msg
                                }
                            }
                        )
                        DemoRolePill(
                            title = "Finance",
                            badge = "💼",
                            role = UserRole.ACCOUNTANT,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                viewModel.login("accountant@alhanifdairy.com", "Account@123", true) { success, msg ->
                                    isSuccessMessage = success
                                    snackbarMessage = msg
                                }
                            }
                        )
                        DemoRolePill(
                            title = "Staff",
                            badge = "👷",
                            role = UserRole.EMPLOYEE,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                viewModel.login("staff@alhanifdairy.com", "Staff@123", true) { success, msg ->
                                    isSuccessMessage = success
                                    snackbarMessage = msg
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Non-intrusive FARIKRAM LLC Attribution Footer
            FarikramSponsorshipBanner()

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Feedback Banner
        snackbarMessage?.let { msg ->
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = if (isSuccessMessage) FarmGreenDark else FarmRed,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isSuccessMessage) "✓" else "✕",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = msg,
                        color = Color.White,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { snackbarMessage = null },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Dismiss", tint = Color.White)
                    }
                }
            }
        }
    }

    if (showForgotPasswordDialog) {
        ForgotPasswordDialog(
            onDismiss = { showForgotPasswordDialog = false },
            onSubmit = { email ->
                viewModel.resetPassword(email) { success, msg ->
                    isSuccessMessage = success
                    snackbarMessage = msg
                    showForgotPasswordDialog = false
                }
            }
        )
    }
}

@Composable
fun LoginForm(
    viewModel: FarmViewModel,
    onForgotPasswordClick: () -> Unit,
    onSwitchToSignUp: () -> Unit,
    onSwitchToRedeem: () -> Unit,
    onFeedback: (Boolean, String) -> Unit
) {
    var emailOrUsername by remember { mutableStateOf("admin@alhanifdairy.com") }
    var password by remember { mutableStateOf("Admin@123") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(true) }
    val focusManager = LocalFocusManager.current

    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = emailOrUsername,
            onValueChange = { emailOrUsername = it },
            label = { Text("Email or Username") },
            placeholder = { Text("admin@alhanifdairy.com") },
            leadingIcon = {
                Icon(imageVector = Icons.Default.Email, contentDescription = "Email", tint = FarmGreenPrimary)
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("login_email_input"),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = FarmGreenPrimary,
                focusedLabelColor = FarmGreenPrimary
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            placeholder = { Text("••••••••") },
            leadingIcon = {
                Icon(imageVector = Icons.Default.Lock, contentDescription = "Password", tint = FarmGreenPrimary)
            },
            trailingIcon = {
                IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                    Icon(
                        imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = "Toggle Password Visibility",
                        tint = TextSecondary
                    )
                }
            },
            visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("login_password_input"),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                    viewModel.login(emailOrUsername, password, rememberMe, onFeedback)
                }
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = FarmGreenPrimary,
                focusedLabelColor = FarmGreenPrimary
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { rememberMe = !rememberMe }
            ) {
                Checkbox(
                    checked = rememberMe,
                    onCheckedChange = { rememberMe = it },
                    colors = CheckboxDefaults.colors(checkedColor = FarmGreenPrimary),
                    modifier = Modifier.testTag("remember_me_checkbox")
                )
                Text(text = "Remember Me", fontSize = 12.5.sp, color = TextPrimary)
            }

            TextButton(
                onClick = onForgotPasswordClick,
                modifier = Modifier.testTag("forgot_password_button")
            ) {
                Text(
                    text = "Forgot Password?",
                    fontSize = 12.5.sp,
                    color = FarmGreenPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                focusManager.clearFocus()
                viewModel.login(emailOrUsername, password, rememberMe, onFeedback)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("login_submit_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Login, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Login to Al Hanif Dairy Farm", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Don't have an account?", fontSize = 12.5.sp, color = TextSecondary)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Sign Up / Create Account",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = FarmGreenPrimary,
                modifier = Modifier
                    .clickable { onSwitchToSignUp() }
                    .testTag("switch_to_signup_button")
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Received an email invite?", fontSize = 12.sp, color = TextSecondary)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Accept Invitation & Set Password",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = FarmGreenDark,
                modifier = Modifier.clickable { onSwitchToRedeem() }
            )
        }
    }
}

@Composable
fun SignUpForm(
    viewModel: FarmViewModel,
    onSwitchToLogin: () -> Unit,
    onFeedback: (Boolean, String) -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    // Password criteria check
    val hasMinLength = password.length >= 8
    val hasUpper = password.any { it.isUpperCase() }
    val hasLower = password.any { it.isLowerCase() }
    val hasDigit = password.any { it.isDigit() }

    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            label = { Text("Full Name") },
            placeholder = { Text("e.g. Bilal Khan") },
            leadingIcon = {
                Icon(imageVector = Icons.Default.Person, contentDescription = "Name", tint = FarmGreenPrimary)
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_fullname_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = FarmGreenPrimary,
                focusedLabelColor = FarmGreenPrimary
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Address") },
            placeholder = { Text("name@alhanifdairy.com") },
            leadingIcon = {
                Icon(imageVector = Icons.Default.Email, contentDescription = "Email", tint = FarmGreenPrimary)
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_email_input"),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = FarmGreenPrimary,
                focusedLabelColor = FarmGreenPrimary
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = phoneNumber,
            onValueChange = { phoneNumber = it },
            label = { Text("Phone Number") },
            placeholder = { Text("+92 300 1234567") },
            leadingIcon = {
                Icon(imageVector = Icons.Default.Phone, contentDescription = "Phone", tint = FarmGreenPrimary)
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_phone_input"),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = FarmGreenPrimary,
                focusedLabelColor = FarmGreenPrimary
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Security Notice Banner regarding Role Assignment
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = SurfaceVariantLight,
            border = BorderStroke(1.dp, FarmGreenPrimary.copy(alpha = 0.3f))
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "🛡️", fontSize = 18.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Standard Staff Registration",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        color = FarmGreenDark
                    )
                    Text(
                        text = "New accounts are registered as Employee and pending approval by the CEO/Owner before access is granted.",
                        fontSize = 10.5.sp,
                        color = TextSecondary,
                        lineHeight = 14.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            placeholder = { Text("Min 8 chars, 1 upper, 1 lower, 1 digit") },
            leadingIcon = {
                Icon(imageVector = Icons.Default.Lock, contentDescription = "Password", tint = FarmGreenPrimary)
            },
            trailingIcon = {
                IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                    Icon(
                        imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = "Toggle Visibility",
                        tint = TextSecondary
                    )
                }
            },
            visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_password_input"),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = FarmGreenPrimary,
                focusedLabelColor = FarmGreenPrimary
            )
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Password Validation Checklist
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(SurfaceVariantLight)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = "Password Requirements:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            PasswordCriteriaItem(text = "Minimum 8 characters", isMet = hasMinLength)
            PasswordCriteriaItem(text = "At least one uppercase letter (A-Z)", isMet = hasUpper)
            PasswordCriteriaItem(text = "At least one lowercase letter (a-z)", isMet = hasLower)
            PasswordCriteriaItem(text = "At least one number (0-9)", isMet = hasDigit)
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text("Confirm Password") },
            placeholder = { Text("Re-enter password") },
            leadingIcon = {
                Icon(imageVector = Icons.Default.LockReset, contentDescription = "Confirm Password", tint = FarmGreenPrimary)
            },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_confirm_password_input"),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = FarmGreenPrimary,
                focusedLabelColor = FarmGreenPrimary
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                focusManager.clearFocus()
                viewModel.signUp(
                    fullName = fullName,
                    email = email,
                    phoneNumber = phoneNumber,
                    pass = password,
                    confirmPass = confirmPassword,
                    onResult = onFeedback
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("signup_submit_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.PersonAdd, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Create Account", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Already have an account?", fontSize = 12.5.sp, color = TextSecondary)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Back to Login",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = FarmGreenPrimary,
                modifier = Modifier
                    .clickable { onSwitchToLogin() }
                    .testTag("switch_to_login_button")
            )
        }
    }
}

@Composable
fun RedeemInvitationForm(
    viewModel: FarmViewModel,
    onSwitchToLogin: () -> Unit,
    onFeedback: (Boolean, String) -> Unit
) {
    var inviteCodeInput by remember { mutableStateOf("") }
    var validatedInvitation by remember { mutableStateOf<UserInvitationEntity?>(null) }
    var isValidating by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var isEmailVerified by remember { mutableStateOf(true) }

    val hasMinLength = password.length >= 8
    val hasUpper = password.any { it.isUpperCase() }
    val hasLower = password.any { it.isLowerCase() }
    val hasDigit = password.any { it.isDigit() }

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (validatedInvitation == null) {
            Text(
                text = "✉️ Redeem Official Invitation",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = FarmGreenDark
            )
            Text(
                text = "Enter the unique invitation code (e.g. AH-9842) or invitation token received in your invitation email to activate your account.",
                fontSize = 12.5.sp,
                color = TextSecondary
            )

            OutlinedTextField(
                value = inviteCodeInput,
                onValueChange = {
                    inviteCodeInput = it
                    validationError = null
                },
                label = { Text("Invitation Code or Email") },
                placeholder = { Text("e.g. AH-1234 or email@domain.com") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Key, contentDescription = null, tint = FarmGreenPrimary)
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            validationError?.let { err ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFFFEBEE),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = err,
                        color = FarmRed,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            Button(
                onClick = {
                    if (inviteCodeInput.isNotBlank()) {
                        isValidating = true
                        validationError = null
                        viewModel.validateInvitationCode(inviteCodeInput) { invite, err ->
                            isValidating = false
                            if (invite != null) {
                                validatedInvitation = invite
                            } else {
                                validationError = err ?: "Invalid invitation code."
                            }
                        }
                    }
                },
                enabled = !isValidating && inviteCodeInput.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary)
            ) {
                if (isValidating) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                } else {
                    Text(text = "Verify Invitation", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            val invite = validatedInvitation!!
            
            // Validated invitation banner
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = FarmGreenLight,
                border = BorderStroke(1.5.dp, FarmGreenPrimary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "✓ Invitation Verified", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = FarmGreenDark)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Name: ${invite.recipientName}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text(text = "Email: ${invite.recipientEmail}", fontSize = 12.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "Pre-assigned Role: ", fontSize = 12.sp, color = TextSecondary)
                        Surface(shape = RoundedCornerShape(6.dp), color = FarmGreenDark) {
                            Text(
                                text = "${invite.assignedRole.badge} ${invite.assignedRole.title}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Text(
                text = "Set Up Your Personal Password:",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = TextPrimary
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("New Password") },
                placeholder = { Text("Min 8 chars, 1 upper, 1 lower, 1 digit") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = FarmGreenPrimary)
                },
                trailingIcon = {
                    IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                        Icon(
                            imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = null,
                            tint = TextSecondary
                        )
                    }
                },
                visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Requirements Checklist
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(SurfaceVariantLight)
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                PasswordCriteriaItem(text = "Minimum 8 characters", isMet = hasMinLength)
                PasswordCriteriaItem(text = "At least one uppercase letter (A-Z)", isMet = hasUpper)
                PasswordCriteriaItem(text = "At least one lowercase letter (a-z)", isMet = hasLower)
                PasswordCriteriaItem(text = "At least one number (0-9)", isMet = hasDigit)
            }

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text("Confirm Password") },
                placeholder = { Text("Re-enter password") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.LockReset, contentDescription = null, tint = FarmGreenPrimary)
                },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { isEmailVerified = !isEmailVerified }
            ) {
                Checkbox(
                    checked = isEmailVerified,
                    onCheckedChange = { isEmailVerified = it },
                    colors = CheckboxDefaults.colors(checkedColor = FarmGreenPrimary)
                )
                Text(text = "I confirm ownership of ${invite.recipientEmail}", fontSize = 12.sp, color = TextPrimary)
            }

            Button(
                onClick = {
                    viewModel.acceptInvitation(
                        invitation = invite,
                        pass = password,
                        confirmPass = confirmPassword,
                        isEmailVerified = isEmailVerified,
                        onResult = onFeedback
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary)
            ) {
                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Activate Account & Enter Farm", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Back to Login",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = FarmGreenPrimary,
                modifier = Modifier.clickable { onSwitchToLogin() }
            )
        }
    }
}

@Composable
fun FarikramSponsorshipBanner(modifier: Modifier = Modifier) {
    var showDialog by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable { showDialog = true },
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "✨ Powered & Supported by ",
                fontSize = 11.5.sp,
                color = TextSecondary
            )
            Text(
                text = "FARIKRAM LLC",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = FarmGreenDark
            )
            Text(
                text = " — Business & Digital Solutions",
                fontSize = 11.sp,
                color = TextSecondary
            )
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🌐 FARIKRAM LLC", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = FarmGreenDark)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "FARIKRAM LLC — Business & Digital Solutions",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Delivering enterprise technology, cloud software architecture, and specialized agricultural business automation systems.",
                        fontSize = 13.sp,
                        color = TextSecondary,
                        lineHeight = 18.sp
                    )
                    Text(
                        text = "Providing technology infrastructure & system engineering for Al Hanif Dairy Farm.",
                        fontSize = 12.sp,
                        color = FarmGreenPrimary,
                        fontWeight = FontWeight.Medium
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary)
                ) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
fun PasswordCriteriaItem(text: String, isMet: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = if (isMet) "✓" else "○",
            color = if (isMet) FarmGreenPrimary else TextSecondary,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            color = if (isMet) FarmGreenDark else TextSecondary,
            fontSize = 10.5.sp
        )
    }
}

@Composable
fun DemoRolePill(
    title: String,
    badge: String,
    role: UserRole,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(10.dp),
        color = SurfaceVariantLight,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = badge, fontSize = 16.sp)
            Text(text = title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        }
    }
}

@Composable
fun ForgotPasswordDialog(
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var email by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "🔒 Reset Password", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Enter your registered email address. We will dispatch secure password recovery instructions directly to your inbox.",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Registered Email") },
                    placeholder = { Text("user@alhanifdairy.com") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Email, contentDescription = "Email", tint = FarmGreenPrimary)
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(email) },
                colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary)
            ) {
                Text("Send Reset Link")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
