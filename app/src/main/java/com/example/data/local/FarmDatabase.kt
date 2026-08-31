package com.example.data.local

import android.content.Context
import androidx.room.*
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.models.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class FarmTypeConverters {
    @TypeConverter
    fun fromAnimalType(value: AnimalType): String = value.name

    @TypeConverter
    fun toAnimalType(value: String): AnimalType = AnimalType.valueOf(value)

    @TypeConverter
    fun fromHealthStatus(value: HealthStatus): String = value.name

    @TypeConverter
    fun toHealthStatus(value: String): HealthStatus = HealthStatus.valueOf(value)

    @TypeConverter
    fun fromPregnancyStatus(value: PregnancyStatus): String = value.name

    @TypeConverter
    fun toPregnancyStatus(value: String): PregnancyStatus = PregnancyStatus.valueOf(value)

    @TypeConverter
    fun fromAnimalStatus(value: AnimalStatus): String = value.name

    @TypeConverter
    fun toAnimalStatus(value: String): AnimalStatus = AnimalStatus.valueOf(value)

    @TypeConverter
    fun fromTaskPriority(value: TaskPriority): String = value.name

    @TypeConverter
    fun toTaskPriority(value: String): TaskPriority = TaskPriority.valueOf(value)

    @TypeConverter
    fun fromTaskStatus(value: TaskStatus): String = value.name

    @TypeConverter
    fun toTaskStatus(value: String): TaskStatus = TaskStatus.valueOf(value)

    @TypeConverter
    fun fromTransactionType(value: TransactionType): String = value.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType = TransactionType.valueOf(value)

    @TypeConverter
    fun fromUserRole(value: UserRole): String = value.name

    @TypeConverter
    fun toUserRole(value: String): UserRole = try {
        UserRole.valueOf(value)
    } catch (e: Exception) {
        UserRole.EMPLOYEE
    }

    @TypeConverter
    fun fromUserStatus(value: UserStatus): String = value.name

    @TypeConverter
    fun toUserStatus(value: String): UserStatus = try {
        UserStatus.valueOf(value)
    } catch (e: Exception) {
        UserStatus.ACTIVE
    }

    @TypeConverter
    fun fromInvitationStatus(value: InvitationStatus): String = value.name

    @TypeConverter
    fun toInvitationStatus(value: String): InvitationStatus = try {
        InvitationStatus.valueOf(value)
    } catch (e: Exception) {
        InvitationStatus.PENDING
    }

    @TypeConverter
    fun fromEmailDeliveryStatus(value: EmailDeliveryStatus): String = value.name

    @TypeConverter
    fun toEmailDeliveryStatus(value: String): EmailDeliveryStatus = try {
        EmailDeliveryStatus.valueOf(value)
    } catch (e: Exception) {
        EmailDeliveryStatus.NOT_CONFIGURED
    }
}

@Database(
    entities = [
        UserEntity::class,
        UserInvitationEntity::class,
        AnimalEntity::class,
        FeedItemEntity::class,
        EmployeeEntity::class,
        AttendanceEntity::class,
        SalaryRecordEntity::class,
        FarmTaskEntity::class,
        MilkRecordEntity::class,
        TransactionEntity::class,
        MedicalRecordEntity::class,
        VaccinationScheduleEntity::class,
        FarmSettingsEntity::class
    ],
    version = 4,
    exportSchema = false
)
@TypeConverters(FarmTypeConverters::class)
abstract class FarmDatabase : RoomDatabase() {
    abstract fun farmDao(): FarmDao

    companion object {
        @Volatile
        private var INSTANCE: FarmDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): FarmDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FarmDatabase::class.java,
                    "al_hanif_farm.db"
                ).fallbackToDestructiveMigration()
                    .addCallback(FarmDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class FarmDatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialFarmData(database.farmDao())
                    }
                }
            }
        }

        suspend fun populateInitialFarmData(dao: FarmDao) {
            // 0. Seed Users with all 5 Supported Roles & Demo Accounts
            val users = listOf(
                UserEntity(
                    uid = "admin@alhanifdairy.com",
                    fullName = "Haji Hanif (CEO / Owner)",
                    email = "admin@alhanifdairy.com",
                    phoneNumber = "+92 300 8765432",
                    employeeEmpId = "CEO-01",
                    department = "Executive Board",
                    role = UserRole.ADMIN,
                    status = UserStatus.ACTIVE,
                    passwordHash = "Admin@123",
                    createdAt = System.currentTimeMillis()
                ),
                UserEntity(
                    uid = "director@alhanifdairy.com",
                    fullName = "Tariq Mahmood",
                    email = "director@alhanifdairy.com",
                    phoneNumber = "+92 300 9988112",
                    employeeEmpId = "DIR-01",
                    department = "Strategic Management",
                    role = UserRole.DIRECTOR,
                    status = UserStatus.ACTIVE,
                    passwordHash = "Director@123",
                    createdAt = System.currentTimeMillis()
                ),
                UserEntity(
                    uid = "manager@alhanifdairy.com",
                    fullName = "Muhammad Aslam",
                    email = "manager@alhanifdairy.com",
                    phoneNumber = "+92 300 1234567",
                    employeeEmpId = "MGR-01",
                    department = "Farm Operations",
                    role = UserRole.MANAGER,
                    status = UserStatus.ACTIVE,
                    passwordHash = "Manager@123",
                    createdAt = System.currentTimeMillis()
                ),
                UserEntity(
                    uid = "accountant@alhanifdairy.com",
                    fullName = "Zubair Ahmed",
                    email = "accountant@alhanifdairy.com",
                    phoneNumber = "+92 301 5566778",
                    employeeEmpId = "ACC-01",
                    department = "Finance & Accounts",
                    role = UserRole.ACCOUNTANT,
                    status = UserStatus.ACTIVE,
                    passwordHash = "Account@123",
                    createdAt = System.currentTimeMillis()
                ),
                UserEntity(
                    uid = "staff@alhanifdairy.com",
                    fullName = "Rashid Ali",
                    email = "staff@alhanifdairy.com",
                    phoneNumber = "+92 302 3344556",
                    employeeEmpId = "EMP-03",
                    department = "Dairy Barn & Milking",
                    role = UserRole.EMPLOYEE,
                    status = UserStatus.ACTIVE,
                    passwordHash = "Staff@123",
                    createdAt = System.currentTimeMillis()
                ),
                UserEntity(
                    uid = "bilal.applicant@alhanifdairy.com",
                    fullName = "Bilal Khan (New Applicant)",
                    email = "bilal.applicant@alhanifdairy.com",
                    phoneNumber = "+92 305 9988776",
                    employeeEmpId = "PEND-01",
                    department = "Livestock Handling",
                    role = UserRole.EMPLOYEE,
                    status = UserStatus.PENDING_APPROVAL,
                    passwordHash = "Bilal@123",
                    createdAt = System.currentTimeMillis() - 86400000L
                )
            )
            dao.insertUsers(users)

            // Settings Seed
            dao.insertFarmSettings(
                FarmSettingsEntity(
                    id = 1,
                    farmName = "Al Hanif Dairy Farm",
                    ownerName = "Haji Hanif & Sons",
                    phone = "+92 300 8765432",
                    email = "admin@alhanifdairy.com",
                    address = "Al Hanif Dairy Estate, Multan Road, Punjab, Pakistan"
                )
            )

            // 1. Animals Seed (Representative of 80 Cows, 100 Buffaloes, 100 Goats, Sheep/Others)
            val animals = mutableListOf<AnimalEntity>()

            // Sample Cows
            animals.add(AnimalEntity(tagId = "COW-101", name = "Kamli", type = AnimalType.COW, breed = "Sahiwal Pure", ageYears = 4, ageMonths = 2, purchaseDate = "2024-03-12", purchasePrice = 240000.0, healthStatus = HealthStatus.HEALTHY, vaccinationRecord = "FMD (Done: Jul 2026), Anthrax (Due: Sep 2026)", medicalHistory = "Regular multivitamins & mineral licking block", pregnancyStatus = PregnancyStatus.CONFIRMED_PREGNANT, expectedDeliveryDate = "2026-09-25", dailyMilkLiters = 18.5, feedRequirementKg = 28.0, status = AnimalStatus.ACTIVE, notes = "High milk yield cow, prime breeder."))
            animals.add(AnimalEntity(tagId = "COW-102", name = "Gulabo", type = AnimalType.COW, breed = "Cholistani Cross", ageYears = 3, ageMonths = 6, purchaseDate = "2024-06-18", purchasePrice = 210000.0, healthStatus = HealthStatus.HEALTHY, vaccinationRecord = "FMD (Done), Black Quarter (Done)", medicalHistory = "Dewormed on 1st Aug", pregnancyStatus = PregnancyStatus.LACTATING, expectedDeliveryDate = "", dailyMilkLiters = 22.0, feedRequirementKg = 30.0, status = AnimalStatus.ACTIVE, notes = "Excellent morning yield."))
            animals.add(AnimalEntity(tagId = "COW-103", name = "Rani", type = AnimalType.COW, breed = "Holstein Friesian Cross", ageYears = 5, ageMonths = 1, purchaseDate = "2023-11-05", purchasePrice = 320000.0, healthStatus = HealthStatus.UNDER_OBSERVATION, vaccinationRecord = "Lumpy Skin (Done), Anthrax (Due)", medicalHistory = "Mild mastitis treated last week, recovering well", pregnancyStatus = PregnancyStatus.NOT_PREGNANT, expectedDeliveryDate = "", dailyMilkLiters = 26.5, feedRequirementKg = 35.0, status = AnimalStatus.SICK, notes = "Keep under veterinary observation."))
            animals.add(AnimalEntity(tagId = "COW-104", name = "Chanda", type = AnimalType.COW, breed = "Red Sindhi", ageYears = 2, ageMonths = 10, purchaseDate = "2025-01-20", purchasePrice = 175000.0, healthStatus = HealthStatus.HEALTHY, vaccinationRecord = "All Core Vaccines Up to Date", medicalHistory = "None", pregnancyStatus = PregnancyStatus.INSEMINATED, expectedDeliveryDate = "2026-11-10", dailyMilkLiters = 14.0, feedRequirementKg = 24.0, status = AnimalStatus.ACTIVE, notes = "First lactation upcoming."))
            animals.add(AnimalEntity(tagId = "COW-105", name = "Bhoori", type = AnimalType.COW, breed = "Jersey Cross", ageYears = 4, ageMonths = 0, purchaseDate = "2024-04-10", purchasePrice = 260000.0, healthStatus = HealthStatus.HEALTHY, vaccinationRecord = "FMD (Done)", medicalHistory = "Calcium booster given", pregnancyStatus = PregnancyStatus.LACTATING, expectedDeliveryDate = "", dailyMilkLiters = 20.0, feedRequirementKg = 26.0, status = AnimalStatus.ACTIVE, notes = "Active milking group A."))

            // Sample Buffaloes
            animals.add(AnimalEntity(tagId = "BUF-201", name = "Kajal", type = AnimalType.BUFFALO, breed = "Nili-Ravi Pure", ageYears = 5, ageMonths = 4, purchaseDate = "2023-08-14", purchasePrice = 380000.0, healthStatus = HealthStatus.HEALTHY, vaccinationRecord = "HS Hemorrhagic Septicemia (Done), FMD (Done)", medicalHistory = "Routine checkup passed", pregnancyStatus = PregnancyStatus.CONFIRMED_PREGNANT, expectedDeliveryDate = "2026-09-18", dailyMilkLiters = 19.0, feedRequirementKg = 38.0, status = AnimalStatus.ACTIVE, notes = "Top fat content milk (7.2% fat)."))
            animals.add(AnimalEntity(tagId = "BUF-202", name = "Shikra", type = AnimalType.BUFFALO, breed = "Kundi Buffalo", ageYears = 4, ageMonths = 8, purchaseDate = "2024-02-28", purchasePrice = 350000.0, healthStatus = HealthStatus.HEALTHY, vaccinationRecord = "HS Vaccine (Done)", medicalHistory = "None", pregnancyStatus = PregnancyStatus.LACTATING, expectedDeliveryDate = "", dailyMilkLiters = 16.5, feedRequirementKg = 36.0, status = AnimalStatus.ACTIVE, notes = "Very docile, steady yield."))
            animals.add(AnimalEntity(tagId = "BUF-203", name = "Billi", type = AnimalType.BUFFALO, breed = "Nili-Ravi", ageYears = 6, ageMonths = 0, purchaseDate = "2023-01-10", purchasePrice = 360000.0, healthStatus = HealthStatus.HEALTHY, vaccinationRecord = "HS (Done), Anthrax (Due)", medicalHistory = "Hoof trimmed in July", pregnancyStatus = PregnancyStatus.NOT_PREGNANT, expectedDeliveryDate = "", dailyMilkLiters = 17.0, feedRequirementKg = 37.0, status = AnimalStatus.ACTIVE, notes = "Milking group B."))

            // Sample Goats
            animals.add(AnimalEntity(tagId = "GOAT-301", name = "Moti", type = AnimalType.GOAT, breed = "Beetal Pure (Amritsari)", ageYears = 2, ageMonths = 3, purchaseDate = "2025-02-10", purchasePrice = 65000.0, healthStatus = HealthStatus.HEALTHY, vaccinationRecord = "PPR Vaccine (Done), Enterotoxemia (Done)", medicalHistory = "Routine vitamin A/D injection", pregnancyStatus = PregnancyStatus.CONFIRMED_PREGNANT, expectedDeliveryDate = "2026-09-08", dailyMilkLiters = 3.5, feedRequirementKg = 4.5, status = AnimalStatus.ACTIVE, notes = "Twin delivery anticipated."))
            animals.add(AnimalEntity(tagId = "GOAT-302", name = "Sultan", type = AnimalType.GOAT, breed = "Kamori / Dera Din Panah", ageYears = 1, ageMonths = 8, purchaseDate = "2025-05-15", purchasePrice = 55000.0, healthStatus = HealthStatus.HEALTHY, vaccinationRecord = "PPR (Done)", medicalHistory = "Dewormed", pregnancyStatus = PregnancyStatus.NOT_PREGNANT, expectedDeliveryDate = "", dailyMilkLiters = 0.0, feedRequirementKg = 4.0, status = AnimalStatus.ACTIVE, notes = "Breeding buck."))
            animals.add(AnimalEntity(tagId = "GOAT-303", name = "Barfi", type = AnimalType.GOAT, breed = "Teddy Goat", ageYears = 2, ageMonths = 0, purchaseDate = "2025-03-01", purchasePrice = 42000.0, healthStatus = HealthStatus.HEALTHY, vaccinationRecord = "PPR (Done), Goat Pox (Done)", medicalHistory = "None", pregnancyStatus = PregnancyStatus.LACTATING, expectedDeliveryDate = "", dailyMilkLiters = 2.8, feedRequirementKg = 3.8, status = AnimalStatus.ACTIVE, notes = "High prolificacy breed."))

            // Sample Sheep / Others
            animals.add(AnimalEntity(tagId = "SHP-401", name = "Sheero", type = AnimalType.SHEEP, breed = "Kajli Sheep", ageYears = 2, ageMonths = 6, purchaseDate = "2025-04-12", purchasePrice = 48000.0, healthStatus = HealthStatus.HEALTHY, vaccinationRecord = "Enterotoxemia (Done)", medicalHistory = "Sheared last month", pregnancyStatus = PregnancyStatus.NOT_PREGNANT, expectedDeliveryDate = "", dailyMilkLiters = 1.2, feedRequirementKg = 3.5, status = AnimalStatus.ACTIVE, notes = "Premium wool & meat stock."))

            dao.insertAnimals(animals)

            // 2. Feed Management Seed (Green Fodder, Dry Fodder, Silage, Wheat Straw, Maize, Feed/Mineral Mix, Other Supplements)
            val feeds = listOf(
                FeedItemEntity(feedType = "Green Fodder (Barseem/Maize)", availableQty = 3400.0, unit = "kg", dailyConsumption = 850.0, requiredQuantity = 5000.0, lowStockThreshold = 1000.0, supplier = "Al-Rehman Farm Fields", purchaseDate = "2026-08-28", purchasePrice = 28000.0, notes = "Fresh cut fodder delivered daily"),
                FeedItemEntity(feedType = "Corn Silage (Premium Fermented)", availableQty = 6200.0, unit = "kg", dailyConsumption = 600.0, requiredQuantity = 8000.0, lowStockThreshold = 1500.0, supplier = "Punjab Silage Hub", purchaseDate = "2026-08-20", purchasePrice = 75000.0, notes = "High energy silage bunker #2"),
                FeedItemEntity(feedType = "Wheat Straw (Bhoosa)", availableQty = 450.0, unit = "kg", dailyConsumption = 220.0, requiredQuantity = 2000.0, lowStockThreshold = 500.0, supplier = "Multan Agri Store", purchaseDate = "2026-08-10", purchasePrice = 18000.0, notes = "⚠️ LOW STOCK: Needs immediate restocking!"),
                FeedItemEntity(feedType = "Maize Grain (Crushed)", availableQty = 1200.0, unit = "kg", dailyConsumption = 180.0, requiredQuantity = 2500.0, lowStockThreshold = 400.0, supplier = "Faisalabad Grain Market", purchaseDate = "2026-08-22", purchasePrice = 42000.0, notes = "Concentrate feed mix base"),
                FeedItemEntity(feedType = "Dairy Warda Feed / Mineral Mix", availableQty = 850.0, unit = "kg", dailyConsumption = 140.0, requiredQuantity = 1500.0, lowStockThreshold = 300.0, supplier = "Supreme Feed Mills", purchaseDate = "2026-08-25", purchasePrice = 58000.0, notes = "Contains DCP, Calcium, Vitamin ADE & Bypass Fat"),
                FeedItemEntity(feedType = "Dry Fodder / Hay (Rhodes Grass)", availableQty = 980.0, unit = "kg", dailyConsumption = 160.0, requiredQuantity = 2000.0, lowStockThreshold = 400.0, supplier = "Sindh Hay Exporters", purchaseDate = "2026-08-18", purchasePrice = 24000.0, notes = "Good fiber source"),
                FeedItemEntity(feedType = "Molasses & Liquid Supplements", availableQty = 320.0, unit = "Liters", dailyConsumption = 45.0, requiredQuantity = 600.0, lowStockThreshold = 100.0, supplier = "Premier Sugar Mills", purchaseDate = "2026-08-15", purchasePrice = 12500.0, notes = "Sweetener & appetite stimulator")
            )
            dao.insertFeedItems(feeds)

            // 3. Employee Management Seed (10 Staff Members)
            val employees = listOf(
                EmployeeEntity(empId = "EMP-01", name = "Muhammad Aslam", cnic = "35202-1234567-1", contact = "0300-1234567", designation = "Farm Manager", joiningDate = "2022-01-10", basicSalary = 65000.0, salaryStatus = "Paid", todayAttendance = "Present", workingHours = 9, assignedWork = "Overall farm management & inventory control", advanceLoan = 0.0),
                EmployeeEntity(empId = "EMP-02", name = "Tariq Mehmood", cnic = "35201-9876543-3", contact = "0301-7654321", designation = "Lead Veterinarian / Doctor", joiningDate = "2022-06-01", basicSalary = 75000.0, salaryStatus = "Paid", todayAttendance = "Present", workingHours = 8, assignedWork = "Vaccination, insemination & animal health checkups", advanceLoan = 10000.0),
                EmployeeEntity(empId = "EMP-03", name = "Rashid Ali", cnic = "35202-4455667-7", contact = "0302-3344556", designation = "Senior Milker", joiningDate = "2023-02-15", basicSalary = 38000.0, salaryStatus = "Pending", todayAttendance = "Present", workingHours = 8, assignedWork = "Morning & Evening automatic parlor milking", advanceLoan = 5000.0),
                EmployeeEntity(empId = "EMP-04", name = "Farooq Ahmad", cnic = "35201-5566778-9", contact = "0303-9988776", designation = "Assistant Milker", joiningDate = "2023-04-10", basicSalary = 32000.0, salaryStatus = "Pending", todayAttendance = "Present", workingHours = 8, assignedWork = "Teat dipping, udder wash & milk can transfer", advanceLoan = 2000.0),
                EmployeeEntity(empId = "EMP-05", name = "Allah Ditta", cnic = "35202-7788990-1", contact = "0304-4455667", designation = "Feeder / TMR Operator", joiningDate = "2023-03-01", basicSalary = 34000.0, salaryStatus = "Pending", todayAttendance = "Present", workingHours = 8, assignedWork = "Silage mixing, green fodder feeding in sheds A & B", advanceLoan = 3000.0),
                EmployeeEntity(empId = "EMP-06", name = "Sajid Hussain", cnic = "35201-3322110-5", contact = "0305-1122334", designation = "Feed Cutter / Field Worker", joiningDate = "2023-08-20", basicSalary = 30000.0, salaryStatus = "Pending", todayAttendance = "Absent", workingHours = 8, assignedWork = "Fodder cutting and chaff cutter machine operation", advanceLoan = 6000.0),
                EmployeeEntity(empId = "EMP-07", name = "Ghulam Nabi", cnic = "35202-6655443-3", contact = "0306-7788991", designation = "Shed Cleaner & Sanitation", joiningDate = "2023-09-01", basicSalary = 28000.0, salaryStatus = "Pending", todayAttendance = "Present", workingHours = 8, assignedWork = "Manure removal, pressure washing sheds & bedding spread", advanceLoan = 0.0),
                EmployeeEntity(empId = "EMP-08", name = "Bilal Khan", cnic = "35201-8899001-2", contact = "0307-5566443", designation = "Shed Cleaner", joiningDate = "2024-01-15", basicSalary = 28000.0, salaryStatus = "Pending", todayAttendance = "Present", workingHours = 8, assignedWork = "Water trough cleaning and goat shed maintenance", advanceLoan = 1500.0),
                EmployeeEntity(empId = "EMP-09", name = "Zafar Iqbal", cnic = "35202-2233445-6", contact = "0308-3322119", designation = "Farm Driver & Logistics", joiningDate = "2023-11-01", basicSalary = 35000.0, salaryStatus = "Paid", todayAttendance = "Present", workingHours = 8, assignedWork = "Milk chiller delivery to collection center & fodder haulage", advanceLoan = 4000.0),
                EmployeeEntity(empId = "EMP-10", name = "Haider Ali", cnic = "35201-7766554-4", contact = "0309-8877665", designation = "Security Guard & Night Watch", joiningDate = "2024-02-01", basicSalary = 26000.0, salaryStatus = "Pending", todayAttendance = "Leave", workingHours = 12, assignedWork = "Gate monitoring & perimeter safety", advanceLoan = 0.0)
            )
            dao.insertEmployees(employees)

            // 4. Attendance Today
            val todayDate = "2026-08-30"
            val attendanceList = employees.map { emp ->
                AttendanceEntity(
                    employeeId = emp.id,
                    employeeEmpId = emp.empId,
                    employeeName = emp.name,
                    date = todayDate,
                    checkInTime = if (emp.todayAttendance == "Present") "06:00 AM" else "-",
                    checkOutTime = if (emp.todayAttendance == "Present") "02:30 PM" else "-",
                    status = emp.todayAttendance,
                    overtimeHours = if (emp.empId == "EMP-03" || emp.empId == "EMP-05") 1.5 else 0.0,
                    dailyRemarks = when (emp.todayAttendance) {
                        "Present" -> "Completed assigned chores"
                        "Absent" -> "Informed via phone (Family emergency)"
                        "Leave" -> "Approved medical leave"
                        else -> "Routine shift"
                    }
                )
            }
            dao.insertAttendanceList(attendanceList)

            // 5. Salary Records
            val salaries = listOf(
                SalaryRecordEntity(employeeId = 1, employeeName = "Muhammad Aslam", designation = "Farm Manager", monthYear = "August 2026", basicSalary = 65000.0, advanceDeduction = 0.0, deductions = 0.0, bonusOvertime = 5000.0, netSalary = 70000.0, paymentDate = "2026-08-28", status = "Paid", paymentMethod = "Bank Transfer", notes = "Performance bonus included"),
                SalaryRecordEntity(employeeId = 2, employeeName = "Tariq Mehmood", designation = "Lead Veterinarian", monthYear = "August 2026", basicSalary = 75000.0, advanceDeduction = 5000.0, deductions = 0.0, bonusOvertime = 0.0, netSalary = 70000.0, paymentDate = "2026-08-28", status = "Paid", paymentMethod = "Bank Transfer", notes = "Advance adjusted"),
                SalaryRecordEntity(employeeId = 3, employeeName = "Rashid Ali", designation = "Senior Milker", monthYear = "August 2026", basicSalary = 38000.0, advanceDeduction = 3000.0, deductions = 0.0, bonusOvertime = 2500.0, netSalary = 37500.0, paymentDate = "", status = "Pending", paymentMethod = "Cash", notes = "Pending payout on 1st"),
                SalaryRecordEntity(employeeId = 4, employeeName = "Farooq Ahmad", designation = "Assistant Milker", monthYear = "August 2026", basicSalary = 32000.0, advanceDeduction = 1000.0, deductions = 0.0, bonusOvertime = 1500.0, netSalary = 32500.0, paymentDate = "", status = "Pending", paymentMethod = "Cash", notes = "Pending payout"),
                SalaryRecordEntity(employeeId = 5, employeeName = "Allah Ditta", designation = "Feeder", monthYear = "August 2026", basicSalary = 34000.0, advanceDeduction = 2000.0, deductions = 0.0, bonusOvertime = 1800.0, netSalary = 33800.0, paymentDate = "", status = "Pending", paymentMethod = "JazzCash", notes = "Pending payout")
            )
            dao.insertSalaries(salaries)

            // 6. Farm Tasks Seed
            val tasks = listOf(
                FarmTaskEntity(taskId = "TSK-101", workName = "Animal Shed Cleaning & Sanitization", assignedEmployee = "Ghulam Nabi & Bilal Khan", startDate = "06:30 AM", expectedCompletion = "10:30 AM", status = TaskStatus.IN_PROGRESS, priority = TaskPriority.HIGH, notes = "Scrape alleys, wash feed bunks & spread fresh lime powder"),
                FarmTaskEntity(taskId = "TSK-102", workName = "Morning Herd Milking & Quality Testing", assignedEmployee = "Rashid Ali & Farooq Ahmad", startDate = "05:00 AM", expectedCompletion = "08:30 AM", status = TaskStatus.COMPLETED, priority = TaskPriority.URGENT, notes = "Record fat & lactometer reading before chilling"),
                FarmTaskEntity(taskId = "TSK-103", workName = "Animal Feeding (TMR Ration Mix)", assignedEmployee = "Allah Ditta", startDate = "07:00 AM", expectedCompletion = "09:30 AM", status = TaskStatus.COMPLETED, priority = TaskPriority.HIGH, notes = "Morning ration distributed in shed 1 and buffalo wing"),
                FarmTaskEntity(taskId = "TSK-104", workName = "Fodder Cutting & Silage Haulage", assignedEmployee = "Sajid Hussain", startDate = "11:00 AM", expectedCompletion = "02:00 PM", status = TaskStatus.PENDING, priority = TaskPriority.MEDIUM, notes = "Cut 1.5 tons green corn from Field #3"),
                FarmTaskEntity(taskId = "TSK-105", workName = "Anthrax & FMD Booster Vaccination", assignedEmployee = "Dr. Tariq Mehmood", startDate = "02:00 PM", expectedCompletion = "05:00 PM", status = TaskStatus.PENDING, priority = TaskPriority.HIGH, notes = "Administer booster to 25 heifers in quarantine pen"),
                FarmTaskEntity(taskId = "TSK-106", workName = "Water Tank Cleaning & Chiller Service", assignedEmployee = "Ghulam Nabi", startDate = "03:00 PM", expectedCompletion = "05:30 PM", status = TaskStatus.PENDING, priority = TaskPriority.MEDIUM, notes = "Flush main overhead tank & check misting nozzles")
            )
            dao.insertTasks(tasks)

            // 7. Milk Records (Today and recent logs)
            val milkLogs = listOf(
                MilkRecordEntity(date = todayDate, animalId = "Whole Herd", animalType = AnimalType.COW, morningMilk = 620.0, eveningMilk = 480.0, totalMilk = 1100.0, milkSold = 1020.0, milkUsedOnFarm = 80.0, milkPricePerLiter = 185.0, totalRevenue = 188700.0, fatPercentage = 4.4, notes = "High quality batch, collected by Dairy Plant"),
                MilkRecordEntity(date = "2026-08-29", animalId = "Whole Herd", animalType = AnimalType.COW, morningMilk = 610.0, eveningMilk = 475.0, totalMilk = 1085.0, milkSold = 1010.0, milkUsedOnFarm = 75.0, milkPricePerLiter = 185.0, totalRevenue = 186850.0, fatPercentage = 4.3, notes = "Delivered on schedule"),
                MilkRecordEntity(date = "2026-08-28", animalId = "Whole Herd", animalType = AnimalType.COW, morningMilk = 630.0, eveningMilk = 490.0, totalMilk = 1120.0, milkSold = 1045.0, milkUsedOnFarm = 75.0, milkPricePerLiter = 185.0, totalRevenue = 193325.0, fatPercentage = 4.5, notes = "Good yield after silage change")
            )
            dao.insertMilkRecords(milkLogs)

            // 8. Financial Transactions (Income & Expenses)
            val transactions = listOf(
                TransactionEntity(date = todayDate, type = TransactionType.INCOME, category = "Milk Sales", title = "Daily Milk Supply (1020 Liters)", amount = 188700.0, paymentMethod = "Bank Transfer", notes = "Milk delivered to processing client"),
                TransactionEntity(date = todayDate, type = TransactionType.EXPENSE, category = "Animal Feed", title = "Green Fodder Harvest Delivery", amount = 14500.0, paymentMethod = "Cash", notes = "Paid to local supplier"),
                TransactionEntity(date = todayDate, type = TransactionType.EXPENSE, category = "Medicines", title = "Mastitis & Vitamin Injections", amount = 6800.0, paymentMethod = "Cash", notes = "Vet pharmacy purchase"),
                TransactionEntity(date = "2026-08-29", type = TransactionType.EXPENSE, category = "Electricity", title = "Monthly WAPDA Tube-well & Chiller Bill", amount = 48500.0, paymentMethod = "Bank Transfer", notes = "Electricity bill settled"),
                TransactionEntity(date = "2026-08-28", type = TransactionType.EXPENSE, category = "Employee Salaries", title = "Manager & Vet Salary Payout", amount = 140000.0, paymentMethod = "Bank Transfer", notes = "August early payout"),
                TransactionEntity(date = "2026-08-27", type = TransactionType.INCOME, category = "Animal Sales", title = "Sold 2 Male Breeding Calves", amount = 190000.0, paymentMethod = "Cash", notes = "Sold to Sheikhupura Farm")
            )
            dao.insertTransactions(transactions)
        }
    }
}
