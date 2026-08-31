package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class UserRole(val title: String, val badge: String, val description: String) {
    ADMIN("CEO / Owner", "👑 CEO/Owner", "Full access to all farm operations, user management, security & financials"),
    DIRECTOR("Director", "🏛️ Director", "Executive management dashboard, reports, livestock & operational insights"),
    MANAGER("Farm Manager", "👨‍🌾 Manager", "Animals, Employees, Attendance, Feed, Milk Production, Tasks & Reports"),
    ACCOUNTANT("Accountant", "💼 Finance", "Salaries, Expenses, Income, Milk Revenue & Financial Reports"),
    EMPLOYEE("Employee", "👷 Staff", "View own profile, mark attendance, view assigned tasks & update status")
}

enum class UserStatus(val title: String) {
    ACTIVE("Active"),
    PENDING_APPROVAL("Pending Approval"),
    INACTIVE("Inactive"),
    INVITED("Invited")
}

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val uid: String, // email or generated UID
    val fullName: String,
    val email: String,
    val phoneNumber: String = "",
    val employeeEmpId: String = "",
    val department: String = "Operations",
    val role: UserRole = UserRole.EMPLOYEE,
    val status: UserStatus = UserStatus.ACTIVE,
    val passwordHash: String = "",
    val lastLogin: String = "Active now",
    val createdAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = true
)

enum class AnimalType(val displayName: String, val emoji: String) {
    COW("Cow", "🐄"),
    BUFFALO("Buffalo", "🐃"),
    GOAT("Goat", "🐐"),
    SHEEP("Sheep / Other", "🐑")
}

enum class HealthStatus(val displayName: String) {
    HEALTHY("Healthy"),
    SICK("Sick"),
    UNDER_OBSERVATION("Under Observation"),
    QUARANTINED("Quarantined")
}

enum class PregnancyStatus(val displayName: String) {
    NOT_PREGNANT("Not Pregnant"),
    INSEMINATED("Inseminated"),
    CONFIRMED_PREGNANT("Confirmed Pregnant"),
    LACTATING("Lactating")
}

enum class AnimalStatus(val displayName: String) {
    ACTIVE("Active"),
    SICK("Sick"),
    SOLD("Sold"),
    DEAD("Dead")
}

@Entity(tableName = "animals")
data class AnimalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tagId: String, // e.g. COW-101, BUF-202
    val name: String,
    val type: AnimalType,
    val breed: String, // Sahiwal, Friesian, Nili-Ravi, Beetal, etc.
    val gender: String = "Female",
    val dateOfBirth: String = "2023-03-10",
    val ageYears: Int = 3,
    val ageMonths: Int = 0,
    val purchaseDate: String = "2024-01-15",
    val purchasePrice: Double = 180000.0,
    val healthStatus: HealthStatus = HealthStatus.HEALTHY,
    val vaccinationRecord: String = "FMD Vaccine (Done), Anthrax (Due)",
    val medicalHistory: String = "Routine deworming completed",
    val pregnancyStatus: PregnancyStatus = PregnancyStatus.NOT_PREGNANT,
    val expectedDeliveryDate: String = "", // YYYY-MM-DD
    val dailyMilkLiters: Double = 16.0,
    val feedRequirementKg: Double = 25.0,
    val status: AnimalStatus = AnimalStatus.ACTIVE,
    val notes: String = ""
)

@Entity(tableName = "feed_items")
data class FeedItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val feedType: String, // Green Fodder, Dry Fodder, Silage, Wheat Straw, Maize, Feed/Mineral Mix, Other Supplements
    val availableQty: Double, // in kg or bags
    val unit: String = "kg",
    val dailyConsumption: Double, // kg per day
    val requiredQuantity: Double = 5000.0, // target inventory
    val lowStockThreshold: Double = 200.0,
    val supplier: String = "Punjab Agro Feeds",
    val purchaseDate: String = "2026-08-15",
    val purchasePrice: Double = 45000.0, // in Rs.
    val notes: String = ""
)

@Entity(tableName = "employees")
data class EmployeeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val empId: String, // EMP-01
    val name: String,
    val cnic: String = "35201-1234567-1",
    val contact: String,
    val designation: String, // Farm Manager, Milker, Cleaner, Feeder, Veterinarian, Driver
    val joiningDate: String = "2023-05-10",
    val basicSalary: Double = 35000.0,
    val salaryStatus: String = "Pending", // Paid / Pending
    val todayAttendance: String = "Present", // Present / Absent / Leave
    val workingHours: Int = 8,
    val assignedWork: String = "Milking & Shed Cleaning",
    val advanceLoan: Double = 5000.0,
    val address: String = "Near Dairy Complex, Farm Staff Quarters",
    val status: String = "Active", // Active / On Leave / Inactive
    val emergencyContact: String = "+92 300 1234567"
)

@Entity(tableName = "attendance")
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val employeeId: Long,
    val employeeEmpId: String,
    val employeeName: String,
    val date: String, // YYYY-MM-DD
    val checkInTime: String = "06:00 AM",
    val checkOutTime: String = "03:00 PM",
    val status: String = "Present", // Present / Absent / Leave
    val overtimeHours: Double = 0.0,
    val dailyRemarks: String = "On duty punctually"
)

@Entity(tableName = "salaries")
data class SalaryRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val employeeId: Long,
    val employeeName: String,
    val designation: String,
    val monthYear: String, // e.g. "August 2026"
    val basicSalary: Double,
    val advanceDeduction: Double = 0.0,
    val deductions: Double = 0.0,
    val bonusOvertime: Double = 0.0,
    val netSalary: Double,
    val paymentDate: String = "",
    val status: String = "Pending", // Paid / Pending
    val paymentMethod: String = "Bank Transfer", // Cash / Bank Transfer / JazzCash
    val notes: String = ""
)

enum class TaskPriority(val displayName: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
    URGENT("Urgent")
}

enum class TaskStatus(val displayName: String) {
    PENDING("Pending"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed")
}

@Entity(tableName = "farm_tasks")
data class FarmTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskId: String, // TSK-01
    val workName: String, // Shed Cleaning, Feeding, Milking, Vaccination, Fodder Cutting, Water Tank Cleaning, Equipment Maintenance, Farm Cleaning
    val assignedEmployee: String,
    val startDate: String,
    val expectedCompletion: String,
    val status: TaskStatus = TaskStatus.PENDING,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val notes: String = ""
)

@Entity(tableName = "milk_records")
data class MilkRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String, // YYYY-MM-DD
    val animalId: String, // COW-101 or "All Herd"
    val animalType: AnimalType = AnimalType.COW,
    val morningMilk: Double, // Liters
    val eveningMilk: Double, // Liters
    val totalMilk: Double, // Morning + Evening
    val milkSold: Double, // Liters
    val milkUsedOnFarm: Double, // Liters (calves, staff tea, etc.)
    val milkPricePerLiter: Double = 180.0, // Rs. per Liter
    val totalRevenue: Double = 0.0, // milkSold * milkPricePerLiter
    val fatPercentage: Double = 4.2,
    val notes: String = ""
)

enum class TransactionType {
    INCOME,
    EXPENSE
}

@Entity(tableName = "financial_transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String, // YYYY-MM-DD
    val type: TransactionType,
    val category: String, // Animal Feed, Employee Salaries, Medicines, Electricity, Water, Transportation, Maintenance, Other Expenses | Milk Sales, Animal Sales, Other Income
    val title: String,
    val amount: Double,
    val paymentMethod: String = "Cash",
    val notes: String = ""
)

@Entity(tableName = "medical_records")
data class MedicalRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val animalTagId: String,
    val date: String,
    val diagnosis: String,
    val treatment: String,
    val veterinarian: String,
    val cost: Double = 0.0,
    val followUpDate: String = "",
    val status: String = "Ongoing" // Ongoing / Recovered
)

@Entity(tableName = "vaccination_records")
data class VaccinationScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vaccineName: String,
    val targetAnimalType: String,
    val administrationDate: String,
    val nextDueDate: String,
    val batchNumber: String = "",
    val administeredBy: String = "Dr. Asif (Vet)",
    val status: String = "Completed" // Completed / Scheduled / Overdue
)

enum class InvitationStatus(val title: String, val badge: String) {
    PENDING("Pending", "⏳ Pending"),
    SENT("Sent", "📤 Sent"),
    DELIVERED("Delivered", "✓ Delivered"),
    ACCEPTED("Accepted", "✅ Accepted"),
    EXPIRED("Expired", "⚠️ Expired"),
    FAILED("Failed", "❌ Failed"),
    CANCELLED("Cancelled", "🚫 Cancelled")
}

enum class EmailDeliveryStatus(val title: String) {
    NOT_CONFIGURED("Not Configured"),
    QUEUED("Queued"),
    PROCESSING("Processing"),
    SENT("Sent"),
    DELIVERED("Delivered / Success"),
    FAILED("Failed")
}

@Entity(tableName = "user_invitations")
data class UserInvitationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invitationId: String = java.util.UUID.randomUUID().toString(),
    val recipientEmail: String,
    val recipientName: String,
    val assignedRole: UserRole,
    val phoneNumber: String = "",
    val employeeEmpId: String = "",
    val department: String = "Farm Operations",
    val subject: String = "You've been invited to Al Hanif Dairy Farm",
    val status: InvitationStatus = InvitationStatus.PENDING,
    val deliveryStatus: EmailDeliveryStatus = EmailDeliveryStatus.NOT_CONFIGURED,
    val createdAt: Long = System.currentTimeMillis(),
    val lastSentAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + (7L * 24 * 60 * 60 * 1000), // 7 days
    val invitedBy: String = "Haji Hanif (CEO / Owner)",
    val inviteCode: String = "", // Easy 6-character code (e.g. AH-9821)
    val inviteLink: String = "",
    val errorMessage: String? = null,
    val providerResponse: String? = null
)

@Entity(tableName = "farm_settings")
data class FarmSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val farmName: String = "Al Hanif Dairy Farm",
    val ownerName: String = "Haji Hanif (CEO / Owner)",
    val phone: String = "+92 300 8765432",
    val email: String = "admin@alhanifdairy.com",
    val address: String = "Al Hanif Dairy Estate, Multan Road, Punjab, Pakistan",
    val farmLogoEmoji: String = "🐄",
    val currency: String = "PKR (Rs.)",
    val timeZone: String = "PKT (UTC+5)",
    val measurementUnits: String = "Metric (Kg / Liters)",
    val defaultMilkPrice: Double = 185.0,
    val lowFeedThresholdKg: Double = 200.0,
    val enableHeatAlerts: Boolean = true,
    val enableLowFeedAlerts: Boolean = true,
    val enableSalaryDueAlerts: Boolean = true,
    val enableInseminationAlerts: Boolean = true,
    // Email Provider & SMTP Configuration
    val smtpHost: String = "",
    val smtpPort: Int = 587,
    val smtpUsername: String = "",
    val smtpPassword: String = "",
    val senderEmail: String = "invitations@alhanifdairy.com",
    val senderName: String = "Al Hanif Dairy Farm",
    val useTls: Boolean = true,
    val emailProviderType: String = "SMTP_TRANSACTIONAL", // SMTP_TRANSACTIONAL, FIRESTORE_TRIGGER_EMAIL, SENDGRID, MAILGUN
    val firestoreMailCollection: String = "mail"
)
