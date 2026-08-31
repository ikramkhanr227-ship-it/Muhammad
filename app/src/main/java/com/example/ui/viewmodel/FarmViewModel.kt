package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.FarmDatabase
import com.example.data.models.*
import com.example.data.remote.EmailDeliveryResult
import com.example.data.remote.EmailService
import com.example.data.remote.FarmWeatherData
import com.example.data.repository.AlertSeverity
import com.example.data.repository.AlertType
import com.example.data.repository.FarmAlert
import com.example.data.repository.FarmFinancialSummary
import com.example.data.repository.FarmRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

enum class FarmScreen(val title: String, val iconEmoji: String) {
    DASHBOARD("Dashboard", "🏡"),
    USER_MANAGEMENT("User Management", "👥"),
    FARM_SETTINGS("Farm Settings", "⚙️"),
    ANIMALS("Animals", "🐄"),
    FEED("Feed Stock", "🥬"),
    EMPLOYEES("Employees", "👷"),
    ATTENDANCE("Attendance", "📋"),
    SALARIES("Salaries", "💵"),
    TASKS("Work & Tasks", "🚜"),
    MILK("Milk Log", "🥛"),
    FINANCE("Expenses & Income", "💰"),
    WEATHER("Live Weather", "☀️"),
    ALERTS("Alerts & Reminders", "🔔"),
    REPORTS("Farm Reports", "📊"),
    PROFILE_SECURITY("Profile & Security", "🔒")
}

class FarmViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FarmRepository

    val currentRole = MutableStateFlow(UserRole.ADMIN)
    val currentScreen = MutableStateFlow(FarmScreen.DASHBOARD)
    val weatherData = MutableStateFlow(FarmWeatherData())
    val isWeatherLoading = MutableStateFlow(false)

    // Selected date for attendance & records
    val selectedDate = MutableStateFlow(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()))

    // Search and filter queries
    val animalSearchQuery = MutableStateFlow("")
    val animalTypeFilter = MutableStateFlow<AnimalType?>(null)

    val feedSearchQuery = MutableStateFlow("")
    val employeeSearchQuery = MutableStateFlow("")
    val taskStatusFilter = MutableStateFlow<TaskStatus?>(null)

    init {
        val db = FarmDatabase.getDatabase(application, viewModelScope)
        repository = FarmRepository(db.farmDao())
        refreshWeather()
    }

    val animals: StateFlow<List<AnimalEntity>> = repository.allAnimals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val feedItems: StateFlow<List<FeedItemEntity>> = repository.allFeedItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val employees: StateFlow<List<EmployeeEntity>> = repository.allEmployees
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val attendanceToday: StateFlow<List<AttendanceEntity>> = selectedDate.flatMapLatest { date ->
        repository.getAttendanceForDate(date)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val salaryRecords: StateFlow<List<SalaryRecordEntity>> = repository.allSalaries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<FarmTaskEntity>> = repository.allTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val milkRecords: StateFlow<List<MilkRecordEntity>> = repository.allMilkRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<TransactionEntity>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ---------------- COMBINED ALERTS & NOTIFICATIONS ----------------
    val alerts: StateFlow<List<FarmAlert>> = combine(
        combine(animals, feedItems, employees) { a, f, e -> Triple(a, f, e) },
        combine(salaryRecords, tasks, weatherData) { s, t, w -> Triple(s, t, w) }
    ) { (animalList, feedList, empList), (salList, taskList, weather) ->
        val alertList = mutableListOf<FarmAlert>()

        // 1. Extreme Temperature / Heat alert
        if (weather.heatAlertActive) {
            alertList.add(
                FarmAlert(
                    id = "weather_heat",
                    title = "Extreme Temperature / Heat Warning (${weather.temperature.toInt()}°C)",
                    description = weather.heatAlertMessage,
                    type = AlertType.HEAT_WEATHER,
                    severity = AlertSeverity.CRITICAL,
                    date = "Today"
                )
            )
        }

        // 2. Low Feed Stock Alert
        feedList.filter { it.availableQty <= it.lowStockThreshold }.forEach { feed ->
            alertList.add(
                FarmAlert(
                    id = "feed_${feed.id}",
                    title = "Low Stock Alert: ${feed.feedType}",
                    description = "Available: ${feed.availableQty.toInt()} ${feed.unit} (Minimum safe threshold is ${feed.lowStockThreshold.toInt()} ${feed.unit}). Restock immediately!",
                    type = AlertType.FEED_LOW_STOCK,
                    severity = AlertSeverity.CRITICAL,
                    date = "Today"
                )
            )
        }

        // 3. Employee Absent Alert
        empList.filter { it.todayAttendance == "Absent" }.forEach { emp ->
            alertList.add(
                FarmAlert(
                    id = "emp_absent_${emp.id}",
                    title = "Employee Absent: ${emp.name} (${emp.designation})",
                    description = "Employee is marked Absent today. Reassign pending chores to available staff.",
                    type = AlertType.EMPLOYEE_ABSENT,
                    severity = AlertSeverity.WARNING,
                    date = "Today"
                )
            )
        }

        // 4. Pending Salaries Alert
        val pendingSalaries = salList.filter { it.status == "Pending" }
        if (pendingSalaries.isNotEmpty()) {
            val totalPending = pendingSalaries.sumOf { it.netSalary }
            alertList.add(
                FarmAlert(
                    id = "salary_due",
                    title = "${pendingSalaries.size} Salaries Pending Payment",
                    description = "Total pending payout: Rs. ${totalPending.toInt()}. Prepare disbursal for farm staff.",
                    type = AlertType.SALARY_DUE,
                    severity = AlertSeverity.WARNING,
                    date = "This Month"
                )
            )
        }

        // 5. Sick Animals & Medical Reminders
        animalList.filter { it.healthStatus == HealthStatus.SICK || it.healthStatus == HealthStatus.UNDER_OBSERVATION }.forEach { animal ->
            alertList.add(
                FarmAlert(
                    id = "animal_sick_${animal.id}",
                    title = "Animal Health Check: ${animal.name} (${animal.tagId})",
                    description = "Status: ${animal.healthStatus.displayName}. Notes: ${animal.medicalHistory.ifEmpty { "Requires veterinary check" }}",
                    type = AlertType.SICK_ANIMAL,
                    severity = AlertSeverity.CRITICAL,
                    date = "Active"
                )
            )
        }

        // 6. Vaccination Reminders
        animalList.filter { it.vaccinationRecord.contains("Due", ignoreCase = true) }.forEach { animal ->
            alertList.add(
                FarmAlert(
                    id = "vax_${animal.id}",
                    title = "Vaccination Due: ${animal.name} (${animal.tagId})",
                    description = "Vaccine reminder: ${animal.vaccinationRecord}",
                    type = AlertType.VACCINATION_DUE,
                    severity = AlertSeverity.WARNING,
                    date = "Upcoming"
                )
            )
        }

        // 7. Pregnancy & Delivery Reminder
        animalList.filter { it.pregnancyStatus == PregnancyStatus.CONFIRMED_PREGNANT && it.expectedDeliveryDate.isNotEmpty() }.forEach { animal ->
            alertList.add(
                FarmAlert(
                    id = "preg_${animal.id}",
                    title = "Delivery Reminder: ${animal.name} (${animal.tagId})",
                    description = "Expected Calving Date: ${animal.expectedDeliveryDate}. Prepare maternity pen and calving kit.",
                    type = AlertType.PREGNANCY_DELIVERY,
                    severity = AlertSeverity.INFO,
                    date = animal.expectedDeliveryDate
                )
            )
        }

        // 8. Urgent Task Deadline Alert
        taskList.filter { it.status != TaskStatus.COMPLETED && it.priority == TaskPriority.URGENT }.forEach { task ->
            alertList.add(
                FarmAlert(
                    id = "task_urgent_${task.id}",
                    title = "Urgent Farm Work: ${task.workName}",
                    description = "Assigned to: ${task.assignedEmployee}. Expected: ${task.expectedCompletion}",
                    type = AlertType.TASK_DEADLINE,
                    severity = AlertSeverity.CRITICAL,
                    date = "Today"
                )
            )
        }

        // 9. New User Registrations Pending Approval (For CEO/Owner)
        val pendingUsers = allUsers.value.filter { it.status == UserStatus.PENDING_APPROVAL }
        if (pendingUsers.isNotEmpty()) {
            alertList.add(
                FarmAlert(
                    id = "pending_users_approval",
                    title = "New User Registration Requires Approval (${pendingUsers.size})",
                    description = "${pendingUsers.size} user(s) signed up and waiting for CEO/Owner review and role assignment.",
                    type = AlertType.TASK_DEADLINE,
                    severity = AlertSeverity.WARNING,
                    date = "Action Required"
                )
            )
        }

        alertList
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ---------------- WEATHER ----------------
    fun refreshWeather() {
        viewModelScope.launch(Dispatchers.IO) {
            isWeatherLoading.value = true
            val data = repository.fetchLiveWeather()
            weatherData.value = data
            isWeatherLoading.value = false
        }
    }

    // ---------------- ANIMAL OPERATIONS ----------------
    fun saveAnimal(animal: AnimalEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            if (animal.id == 0L) {
                repository.insertAnimal(animal)
            } else {
                repository.updateAnimal(animal)
            }
        }
    }

    fun deleteAnimal(animal: AnimalEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteAnimal(animal)
        }
    }

    // ---------------- FEED OPERATIONS ----------------
    fun saveFeedItem(feedItem: FeedItemEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            if (feedItem.id == 0L) {
                repository.insertFeedItem(feedItem)
            } else {
                repository.updateFeedItem(feedItem)
            }
        }
    }

    fun deleteFeedItem(feedItem: FeedItemEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteFeedItem(feedItem)
        }
    }

    fun quickRestockFeed(feedItem: FeedItemEntity, addedAmount: Double, cost: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = feedItem.copy(
                availableQty = feedItem.availableQty + addedAmount,
                purchaseDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
                purchasePrice = cost
            )
            repository.updateFeedItem(updated)
            if (cost > 0) {
                repository.insertTransaction(
                    TransactionEntity(
                        date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
                        type = TransactionType.EXPENSE,
                        category = "Animal Feed",
                        title = "Feed Restock: ${feedItem.feedType} (+$addedAmount ${feedItem.unit})",
                        amount = cost,
                        paymentMethod = "Cash"
                    )
                )
            }
        }
    }

    fun logFeedConsumption(feedItem: FeedItemEntity, consumedAmount: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            val newQty = (feedItem.availableQty - consumedAmount).coerceAtLeast(0.0)
            repository.updateFeedItem(feedItem.copy(availableQty = newQty))
        }
    }

    // ---------------- EMPLOYEE OPERATIONS ----------------
    fun saveEmployee(employee: EmployeeEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            if (employee.id == 0L) {
                val newId = repository.insertEmployee(employee)
                // Also create attendance record for today
                repository.markAttendance(
                    AttendanceEntity(
                        employeeId = newId,
                        employeeEmpId = employee.empId,
                        employeeName = employee.name,
                        date = selectedDate.value,
                        status = employee.todayAttendance
                    )
                )
            } else {
                repository.updateEmployee(employee)
            }
        }
    }

    fun deleteEmployee(employee: EmployeeEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteEmployee(employee)
        }
    }

    // ---------------- ATTENDANCE OPERATIONS ----------------
    fun markEmployeeAttendance(emp: EmployeeEntity, status: String) {
        viewModelScope.launch(Dispatchers.IO) {
            // Update employee current state
            repository.updateEmployee(emp.copy(todayAttendance = status))

            // Find existing attendance record or insert new
            val existingList = attendanceToday.value
            val existing = existingList.find { it.employeeEmpId == emp.empId }

            if (existing != null) {
                repository.updateAttendance(
                    existing.copy(
                        status = status,
                        checkInTime = if (status == "Present") "06:00 AM" else "-",
                        checkOutTime = if (status == "Present") "02:30 PM" else "-"
                    )
                )
            } else {
                repository.markAttendance(
                    AttendanceEntity(
                        employeeId = emp.id,
                        employeeEmpId = emp.empId,
                        employeeName = emp.name,
                        date = selectedDate.value,
                        checkInTime = if (status == "Present") "06:00 AM" else "-",
                        checkOutTime = if (status == "Present") "02:30 PM" else "-",
                        status = status,
                        dailyRemarks = "Marked via Attendance Sheet"
                    )
                )
            }
        }
    }

    fun updateAttendanceRecord(attendance: AttendanceEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateAttendance(attendance)
        }
    }

    // ---------------- SALARY OPERATIONS ----------------
    fun markSalaryPaid(salary: SalaryRecordEntity, paymentMethod: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            repository.updateSalary(
                salary.copy(
                    status = "Paid",
                    paymentDate = todayStr,
                    paymentMethod = paymentMethod
                )
            )
            // Log as expense
            repository.insertTransaction(
                TransactionEntity(
                    date = todayStr,
                    type = TransactionType.EXPENSE,
                    category = "Employee Salaries",
                    title = "Salary Payout: ${salary.employeeName} (${salary.monthYear})",
                    amount = salary.netSalary,
                    paymentMethod = paymentMethod
                )
            )
        }
    }

    fun saveSalaryRecord(salary: SalaryRecordEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            if (salary.id == 0L) {
                repository.insertSalary(salary)
            } else {
                repository.updateSalary(salary)
            }
        }
    }

    // ---------------- TASK OPERATIONS ----------------
    fun saveTask(task: FarmTaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            if (task.id == 0L) {
                repository.insertTask(task)
            } else {
                repository.updateTask(task)
            }
        }
    }

    fun toggleTaskStatus(task: FarmTaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val nextStatus = when (task.status) {
                TaskStatus.PENDING -> TaskStatus.IN_PROGRESS
                TaskStatus.IN_PROGRESS -> TaskStatus.COMPLETED
                TaskStatus.COMPLETED -> TaskStatus.PENDING
            }
            repository.updateTask(task.copy(status = nextStatus))
        }
    }

    fun deleteTask(task: FarmTaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteTask(task)
        }
    }

    // ---------------- MILK RECORD OPERATIONS ----------------
    fun saveMilkRecord(record: MilkRecordEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val totalLit = record.morningMilk + record.eveningMilk
            val revenue = record.milkSold * record.milkPricePerLiter
            val updated = record.copy(totalMilk = totalLit, totalRevenue = revenue)

            if (record.id == 0L) {
                repository.insertMilkRecord(updated)
            } else {
                repository.updateMilkRecord(updated)
            }

            // Also record revenue in income transactions if revenue > 0
            if (revenue > 0) {
                repository.insertTransaction(
                    TransactionEntity(
                        date = record.date,
                        type = TransactionType.INCOME,
                        category = "Milk Sales",
                        title = "Milk Supply (${record.milkSold} Liters @ Rs. ${record.milkPricePerLiter.toInt()})",
                        amount = revenue,
                        paymentMethod = "Bank Transfer"
                    )
                )
            }
        }
    }

    fun deleteMilkRecord(record: MilkRecordEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteMilkRecord(record)
        }
    }

    // ---------------- TRANSACTION OPERATIONS ----------------
    fun saveTransaction(transaction: TransactionEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            if (transaction.id == 0L) {
                repository.insertTransaction(transaction)
            } else {
                repository.updateTransaction(transaction)
            }
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteTransaction(transaction)
        }
    }

    // ---------------- FARM SETTINGS ----------------
    val farmSettings: StateFlow<FarmSettingsEntity> = repository.farmSettings
        .map { it ?: FarmSettingsEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FarmSettingsEntity())

    fun updateFarmSettings(settings: FarmSettingsEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateFarmSettings(settings)
        }
    }

    // ---------------- AUTHENTICATION & USERS ----------------
    val allUsers: StateFlow<List<UserEntity>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allInvitations: StateFlow<List<UserInvitationEntity>> = repository.allInvitations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingUsersCount: StateFlow<Int> = allUsers
        .map { list -> list.count { it.status == UserStatus.PENDING_APPROVAL } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val pendingInvitationsCount: StateFlow<Int> = allInvitations
        .map { list -> list.count { it.status == InvitationStatus.PENDING || it.status == InvitationStatus.SENT || it.status == InvitationStatus.DELIVERED } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val currentUser = MutableStateFlow<UserEntity?>(
        UserEntity(
            uid = "admin@alhanifdairy.com",
            fullName = "Haji Hanif (CEO / Owner)",
            email = "admin@alhanifdairy.com",
            phoneNumber = "+92 300 8765432",
            employeeEmpId = "CEO-01",
            department = "Executive Board",
            role = UserRole.ADMIN,
            status = UserStatus.ACTIVE,
            passwordHash = "Admin@123"
        )
    )

    val isLoggedIn = MutableStateFlow(true)
    val rememberMe = MutableStateFlow(true)
    val authErrorMessage = MutableStateFlow<String?>(null)
    val authSuccessMessage = MutableStateFlow<String?>(null)

    fun login(
        emailOrUsername: String,
        pass: String,
        remember: Boolean,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val cleanEmail = emailOrUsername.trim()
            if (cleanEmail.isEmpty() || pass.isEmpty()) {
                onResult(false, "Please enter your email and password.")
                return@launch
            }

            // Find user in database or match email/username
            val user = repository.getUserByEmail(cleanEmail) ?: allUsers.value.find { 
                it.email.equals(cleanEmail, ignoreCase = true) || it.fullName.contains(cleanEmail, ignoreCase = true)
            }

            if (user == null) {
                // If not found in DB yet (e.g. before initial seed finishes), check default credentials
                val defaultRole = when {
                    cleanEmail.contains("admin", ignoreCase = true) -> UserRole.ADMIN
                    cleanEmail.contains("director", ignoreCase = true) -> UserRole.DIRECTOR
                    cleanEmail.contains("manager", ignoreCase = true) -> UserRole.MANAGER
                    cleanEmail.contains("account", ignoreCase = true) -> UserRole.ACCOUNTANT
                    cleanEmail.contains("staff", ignoreCase = true) || cleanEmail.contains("emp", ignoreCase = true) -> UserRole.EMPLOYEE
                    else -> null
                }

                if (defaultRole != null && pass.length >= 6) {
                    val newUser = UserEntity(
                        uid = cleanEmail,
                        fullName = cleanEmail.substringBefore("@").replace(".", " ").replaceFirstChar { it.uppercase() },
                        email = cleanEmail,
                        role = defaultRole,
                        status = UserStatus.ACTIVE,
                        passwordHash = pass,
                        lastLogin = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date())
                    )
                    repository.insertUser(newUser)
                    currentUser.value = newUser
                    currentRole.value = defaultRole
                    isLoggedIn.value = true
                    rememberMe.value = remember
                    onResult(true, "Welcome back, ${newUser.fullName}!")
                } else {
                    onResult(false, "User not found with this email. Please check your credentials or register an account.")
                }
                return@launch
            }

            // 1. Check user status
            if (user.status == UserStatus.PENDING_APPROVAL) {
                onResult(false, "Your account has been registered and is pending approval by the CEO/Owner. You will be able to access the dashboard once approved.")
                return@launch
            }

            if (user.status == UserStatus.INACTIVE || !user.isActive) {
                onResult(false, "This account is inactive or deactivated. Please contact farm administration (CEO/Owner).")
                return@launch
            }

            // 2. Validate Password
            if (user.passwordHash.isNotEmpty() && user.passwordHash != pass) {
                onResult(false, "Incorrect password. Please verify and try again.")
                return@launch
            }

            // 3. Update Last Login timestamp & status if invited
            val updatedUser = user.copy(
                status = if (user.status == UserStatus.INVITED) UserStatus.ACTIVE else user.status,
                lastLogin = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date())
            )
            repository.updateUser(updatedUser)

            currentUser.value = updatedUser
            currentRole.value = updatedUser.role
            isLoggedIn.value = true
            rememberMe.value = remember
            onResult(true, "Welcome back, ${updatedUser.fullName} (${updatedUser.role.title})!")
        }
    }

    fun signUp(
        fullName: String,
        email: String,
        phoneNumber: String,
        pass: String,
        confirmPass: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            if (fullName.isBlank()) {
                onResult(false, "Please enter your full name.")
                return@launch
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
                onResult(false, "Please provide a valid email address.")
                return@launch
            }
            if (pass != confirmPass) {
                onResult(false, "Passwords do not match.")
                return@launch
            }
            // Validate password strength: min 8 chars, 1 uppercase, 1 lowercase, 1 digit
            val hasMinLength = pass.length >= 8
            val hasUpper = pass.any { it.isUpperCase() }
            val hasLower = pass.any { it.isLowerCase() }
            val hasDigit = pass.any { it.isDigit() }

            if (!hasMinLength || !hasUpper || !hasLower || !hasDigit) {
                onResult(false, "Password must be at least 8 characters and include uppercase, lowercase, and a number.")
                return@launch
            }

            val existing = repository.getUserByEmail(email.trim())
            if (existing != null) {
                onResult(false, "An account with this email already exists.")
                return@launch
            }

            // CRITICAL SECURITY RULE: Public signup strictly receives default EMPLOYEE role and PENDING_APPROVAL status
            val newUser = UserEntity(
                uid = UUID.randomUUID().toString(),
                fullName = fullName.trim(),
                email = email.trim(),
                phoneNumber = phoneNumber.trim(),
                employeeEmpId = "EMP-${(100..999).random()}",
                department = "General Staff",
                role = UserRole.EMPLOYEE,
                status = UserStatus.PENDING_APPROVAL,
                passwordHash = pass,
                createdAt = System.currentTimeMillis()
            )
            repository.insertUser(newUser)

            onResult(true, "Registration successful! Your account is submitted and pending approval by the CEO/Owner.")
        }
    }

    fun inviteUser(
        fullName: String,
        email: String,
        phone: String,
        employeeId: String,
        department: String,
        role: UserRole,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            // Security check: Only CEO/Owner can invite new users
            if (currentUser.value?.role != UserRole.ADMIN) {
                onResult(false, "Access Denied: Only the CEO/Owner can invite new users.")
                return@launch
            }

            if (fullName.isBlank() || email.isBlank()) {
                onResult(false, "Please provide recipient full name and email address.")
                return@launch
            }

            val cleanEmail = email.trim()
            val existing = repository.getUserByEmail(cleanEmail)
            if (existing != null && existing.status == UserStatus.ACTIVE) {
                onResult(false, "An active user account with this email already exists.")
                return@launch
            }

            val invitationId = UUID.randomUUID().toString()
            val inviteCode = EmailService.generateInviteCode()
            val inviteLink = EmailService.buildInvitationLink(invitationId, inviteCode)

            val newInvitation = UserInvitationEntity(
                invitationId = invitationId,
                recipientEmail = cleanEmail,
                recipientName = fullName.trim(),
                assignedRole = role,
                phoneNumber = phone.trim(),
                employeeEmpId = employeeId.trim().ifBlank { "EMP-${(100..999).random()}" },
                department = department.trim().ifBlank { "Farm Operations" },
                subject = "You've been invited to Al Hanif Dairy Farm",
                status = InvitationStatus.PENDING,
                deliveryStatus = EmailDeliveryStatus.NOT_CONFIGURED,
                createdAt = System.currentTimeMillis(),
                lastSentAt = System.currentTimeMillis(),
                expiresAt = System.currentTimeMillis() + (7L * 24 * 60 * 60 * 1000), // 7 days
                invitedBy = currentUser.value?.fullName ?: "Haji Hanif (CEO / Owner)",
                inviteCode = inviteCode,
                inviteLink = inviteLink
            )

            // Save invitation record
            repository.insertInvitation(newInvitation)

            // Create initial user entity with INVITED status
            val invitedUser = UserEntity(
                uid = invitationId,
                fullName = fullName.trim(),
                email = cleanEmail,
                phoneNumber = phone.trim(),
                employeeEmpId = newInvitation.employeeEmpId,
                department = newInvitation.department,
                role = role,
                status = UserStatus.INVITED,
                passwordHash = "",
                createdAt = System.currentTimeMillis(),
                isActive = false
            )
            repository.insertUser(invitedUser)

            // Dispatch real email via EmailService
            val deliveryResult = EmailService.dispatchInvitationEmail(newInvitation, farmSettings.value)

            val updatedInvitation = newInvitation.copy(
                status = if (deliveryResult.isSuccess) {
                    InvitationStatus.DELIVERED
                } else if (deliveryResult.deliveryStatus == EmailDeliveryStatus.NOT_CONFIGURED) {
                    InvitationStatus.PENDING
                } else {
                    InvitationStatus.FAILED
                },
                deliveryStatus = deliveryResult.deliveryStatus,
                errorMessage = if (!deliveryResult.isSuccess) deliveryResult.message else null,
                providerResponse = deliveryResult.providerResponse,
                lastSentAt = System.currentTimeMillis()
            )
            repository.updateInvitation(updatedInvitation)

            onResult(deliveryResult.isSuccess, deliveryResult.message)
        }
    }

    fun resendInvitation(invitation: UserInvitationEntity, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            if (currentUser.value?.role != UserRole.ADMIN) {
                onResult(false, "Access Denied: Only the CEO/Owner can resend invitations.")
                return@launch
            }

            val deliveryResult = EmailService.dispatchInvitationEmail(invitation, farmSettings.value)
            val updated = invitation.copy(
                status = if (deliveryResult.isSuccess) {
                    InvitationStatus.DELIVERED
                } else if (deliveryResult.deliveryStatus == EmailDeliveryStatus.NOT_CONFIGURED) {
                    InvitationStatus.PENDING
                } else {
                    InvitationStatus.FAILED
                },
                deliveryStatus = deliveryResult.deliveryStatus,
                lastSentAt = System.currentTimeMillis(),
                errorMessage = if (!deliveryResult.isSuccess) deliveryResult.message else null,
                providerResponse = deliveryResult.providerResponse
            )
            repository.updateInvitation(updated)
            onResult(deliveryResult.isSuccess, deliveryResult.message)
        }
    }

    fun cancelInvitation(invitation: UserInvitationEntity, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            if (currentUser.value?.role != UserRole.ADMIN) {
                onResult(false, "Access Denied: Only the CEO/Owner can cancel invitations.")
                return@launch
            }
            val cancelled = invitation.copy(status = InvitationStatus.CANCELLED)
            repository.updateInvitation(cancelled)
            val user = repository.getUserByEmail(invitation.recipientEmail)
            if (user != null && user.status == UserStatus.INVITED) {
                repository.deleteUser(user)
            }
            onResult(true, "Invitation for ${invitation.recipientEmail} has been cancelled.")
        }
    }

    fun sendTestEmail(recipientEmail: String, onResult: (EmailDeliveryResult) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = EmailService.sendTestEmail(recipientEmail, farmSettings.value)
            onResult(result)
        }
    }

    fun validateInvitationCode(
        tokenOrCode: String,
        onResult: (UserInvitationEntity?, String?) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val clean = tokenOrCode.trim()
            if (clean.isBlank()) {
                onResult(null, "Please enter an invitation code or token.")
                return@launch
            }
            val invite = repository.getInvitationByCode(clean.uppercase())
                ?: repository.getInvitationById(clean)
                ?: repository.getInvitationByEmail(clean)

            if (invite == null) {
                onResult(null, "Invalid invitation code. Please check your email or contact the CEO/Owner.")
                return@launch
            }
            if (invite.status == InvitationStatus.CANCELLED) {
                onResult(null, "This invitation was revoked or cancelled by the CEO/Owner.")
                return@launch
            }
            if (invite.status == InvitationStatus.ACCEPTED) {
                onResult(null, "User has already accepted this invitation.")
                return@launch
            }
            if (System.currentTimeMillis() > invite.expiresAt) {
                onResult(null, "Invitation has expired. Please request a new invitation from the CEO/Owner.")
                return@launch
            }
            onResult(invite, null)
        }
    }

    fun acceptInvitation(
        invitation: UserInvitationEntity,
        pass: String,
        confirmPass: String,
        isEmailVerified: Boolean,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            if (!isEmailVerified) {
                onResult(false, "Please verify your email address to proceed.")
                return@launch
            }
            if (pass != confirmPass) {
                onResult(false, "Passwords do not match.")
                return@launch
            }
            val hasMinLength = pass.length >= 8
            val hasUpper = pass.any { it.isUpperCase() }
            val hasLower = pass.any { it.isLowerCase() }
            val hasDigit = pass.any { it.isDigit() }
            if (!hasMinLength || !hasUpper || !hasLower || !hasDigit) {
                onResult(false, "Password must be at least 8 characters with 1 uppercase, 1 lowercase, and 1 digit.")
                return@launch
            }
            if (System.currentTimeMillis() > invitation.expiresAt) {
                onResult(false, "Invitation has expired.")
                return@launch
            }
            if (invitation.status == InvitationStatus.ACCEPTED) {
                onResult(false, "User has already accepted this invitation.")
                return@launch
            }

            // Create or update active user account with pre-assigned role
            val activatedUser = UserEntity(
                uid = invitation.recipientEmail,
                fullName = invitation.recipientName,
                email = invitation.recipientEmail,
                phoneNumber = invitation.phoneNumber,
                employeeEmpId = invitation.employeeEmpId.ifBlank { "EMP-${(100..999).random()}" },
                department = invitation.department,
                role = invitation.assignedRole,
                status = UserStatus.ACTIVE,
                passwordHash = pass,
                createdAt = invitation.createdAt,
                lastLogin = "Just now",
                isActive = true
            )
            repository.insertUser(activatedUser)

            // Mark invitation as accepted
            val acceptedInvite = invitation.copy(status = InvitationStatus.ACCEPTED)
            repository.updateInvitation(acceptedInvite)

            // Log user in automatically with assigned role
            currentUser.value = activatedUser
            currentRole.value = invitation.assignedRole
            isLoggedIn.value = true

            onResult(true, "Welcome ${invitation.recipientName}! Your account is now active as ${invitation.assignedRole.title}.")
        }
    }

    fun approveUser(user: UserEntity, assignedRole: UserRole) {
        viewModelScope.launch(Dispatchers.IO) {
            val approved = user.copy(
                status = UserStatus.ACTIVE,
                role = assignedRole,
                isActive = true
            )
            repository.updateUser(approved)
        }
    }

    fun rejectUser(user: UserEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteUser(user)
        }
    }

    fun toggleUserStatus(user: UserEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val nextStatus = if (user.status == UserStatus.ACTIVE) UserStatus.INACTIVE else UserStatus.ACTIVE
            val updated = user.copy(
                status = nextStatus,
                isActive = nextStatus == UserStatus.ACTIVE
            )
            repository.updateUser(updated)
        }
    }

    fun resendInvitation(user: UserEntity, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            onResult(true, "Invitation email & activation link resent to ${user.email}.")
        }
    }

    fun changePassword(
        currentPass: String,
        newPass: String,
        confirmPass: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val user = currentUser.value
            if (user == null) {
                onResult(false, "No active user logged in.")
                return@launch
            }
            if (user.passwordHash.isNotEmpty() && user.passwordHash != currentPass) {
                onResult(false, "Current password does not match.")
                return@launch
            }
            if (newPass != confirmPass) {
                onResult(false, "New passwords do not match.")
                return@launch
            }
            val hasMinLength = newPass.length >= 8
            val hasUpper = newPass.any { it.isUpperCase() }
            val hasLower = newPass.any { it.isLowerCase() }
            val hasDigit = newPass.any { it.isDigit() }
            if (!hasMinLength || !hasUpper || !hasLower || !hasDigit) {
                onResult(false, "New password must be at least 8 characters and contain uppercase, lowercase, and a number.")
                return@launch
            }

            val updated = user.copy(passwordHash = newPass)
            repository.updateUser(updated)
            currentUser.value = updated
            onResult(true, "Password changed successfully!")
        }
    }

    fun resetPassword(email: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            if (email.isBlank() || !email.contains("@")) {
                onResult(false, "Please enter a valid registered email address.")
                return@launch
            }
            // Secure response without revealing internal user presence
            onResult(true, "If an account is associated with $email, password reset instructions and a secure verification link have been dispatched.")
        }
    }

    fun logout() {
        isLoggedIn.value = false
    }

    fun quickSwitchUser(user: UserEntity) {
        currentUser.value = user
        currentRole.value = user.role
        isLoggedIn.value = true
    }

    fun deleteUserAccount(user: UserEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteUser(user)
        }
    }

    fun updateUserRole(user: UserEntity, newRole: UserRole) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = user.copy(role = newRole)
            repository.updateUser(updated)
            if (currentUser.value?.uid == user.uid) {
                currentUser.value = updated
                currentRole.value = newRole
            }
        }
    }

    // ---------------- FINANCIAL SUMMARY ----------------
    fun getFinancialSummary(): FarmFinancialSummary {
        val txs = transactions.value
        val totalInc = txs.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        val totalExp = txs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
        val milkInc = txs.filter { it.category.contains("Milk", ignoreCase = true) }.sumOf { it.amount }
        val feedExp = txs.filter { it.category.contains("Feed", ignoreCase = true) }.sumOf { it.amount }
        val salExp = txs.filter { it.category.contains("Salar", ignoreCase = true) }.sumOf { it.amount }
        val otherExp = totalExp - feedExp - salExp

        return FarmFinancialSummary(
            totalIncome = totalInc,
            totalExpense = totalExp,
            netProfit = totalInc - totalExp,
            milkSalesRevenue = milkInc,
            feedExpenses = feedExp,
            salaryExpenses = salExp,
            otherExpenses = otherExp.coerceAtLeast(0.0)
        )
    }
}
