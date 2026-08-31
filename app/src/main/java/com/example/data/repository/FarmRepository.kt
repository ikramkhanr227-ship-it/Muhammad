package com.example.data.repository

import com.example.data.local.FarmDao
import com.example.data.models.*
import com.example.data.remote.FarmWeatherData
import com.example.data.remote.WeatherApiClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class FarmAlert(
    val id: String,
    val title: String,
    val description: String,
    val type: AlertType,
    val severity: AlertSeverity,
    val date: String
)

enum class AlertType {
    FEED_LOW_STOCK,
    EMPLOYEE_ABSENT,
    SALARY_DUE,
    VACCINATION_DUE,
    SICK_ANIMAL,
    PREGNANCY_DELIVERY,
    TASK_DEADLINE,
    HEAT_WEATHER
}

enum class AlertSeverity {
    INFO,
    WARNING,
    CRITICAL
}

data class FarmFinancialSummary(
    val totalIncome: Double,
    val totalExpense: Double,
    val netProfit: Double,
    val milkSalesRevenue: Double,
    val feedExpenses: Double,
    val salaryExpenses: Double,
    val otherExpenses: Double
)

class FarmRepository(private val farmDao: FarmDao) {

    // ---------------- ANIMALS ----------------
    val allAnimals: Flow<List<AnimalEntity>> = farmDao.getAllAnimals()

    suspend fun insertAnimal(animal: AnimalEntity) = farmDao.insertAnimal(animal)
    suspend fun updateAnimal(animal: AnimalEntity) = farmDao.updateAnimal(animal)
    suspend fun deleteAnimal(animal: AnimalEntity) = farmDao.deleteAnimal(animal)

    // ---------------- FEEDS ----------------
    val allFeedItems: Flow<List<FeedItemEntity>> = farmDao.getAllFeedItems()

    suspend fun insertFeedItem(feedItem: FeedItemEntity) = farmDao.insertFeedItem(feedItem)
    suspend fun updateFeedItem(feedItem: FeedItemEntity) = farmDao.updateFeedItem(feedItem)
    suspend fun deleteFeedItem(feedItem: FeedItemEntity) = farmDao.deleteFeedItem(feedItem)

    // ---------------- EMPLOYEES ----------------
    val allEmployees: Flow<List<EmployeeEntity>> = farmDao.getAllEmployees()

    suspend fun insertEmployee(employee: EmployeeEntity) = farmDao.insertEmployee(employee)
    suspend fun updateEmployee(employee: EmployeeEntity) = farmDao.updateEmployee(employee)
    suspend fun deleteEmployee(employee: EmployeeEntity) = farmDao.deleteEmployee(employee)

    // ---------------- ATTENDANCE ----------------
    fun getAttendanceForDate(date: String): Flow<List<AttendanceEntity>> =
        farmDao.getAttendanceByDate(date)

    suspend fun markAttendance(attendance: AttendanceEntity) =
        farmDao.insertAttendance(attendance)

    suspend fun updateAttendance(attendance: AttendanceEntity) =
        farmDao.updateAttendance(attendance)

    // ---------------- SALARIES ----------------
    val allSalaries: Flow<List<SalaryRecordEntity>> = farmDao.getAllSalaries()

    suspend fun insertSalary(salary: SalaryRecordEntity) = farmDao.insertSalary(salary)
    suspend fun updateSalary(salary: SalaryRecordEntity) = farmDao.updateSalary(salary)
    suspend fun deleteSalary(salary: SalaryRecordEntity) = farmDao.deleteSalary(salary)

    // ---------------- TASKS ----------------
    val allTasks: Flow<List<FarmTaskEntity>> = farmDao.getAllTasks()
    val ongoingTasks: Flow<List<FarmTaskEntity>> = farmDao.getOngoingTasks()

    suspend fun insertTask(task: FarmTaskEntity) = farmDao.insertTask(task)
    suspend fun updateTask(task: FarmTaskEntity) = farmDao.updateTask(task)
    suspend fun deleteTask(task: FarmTaskEntity) = farmDao.deleteTask(task)

    // ---------------- MILK RECORDS ----------------
    val allMilkRecords: Flow<List<MilkRecordEntity>> = farmDao.getAllMilkRecords()

    suspend fun insertMilkRecord(record: MilkRecordEntity) = farmDao.insertMilkRecord(record)
    suspend fun updateMilkRecord(record: MilkRecordEntity) = farmDao.updateMilkRecord(record)
    suspend fun deleteMilkRecord(record: MilkRecordEntity) = farmDao.deleteMilkRecord(record)

    // ---------------- TRANSACTIONS ----------------
    val allTransactions: Flow<List<TransactionEntity>> = farmDao.getAllTransactions()

    suspend fun insertTransaction(transaction: TransactionEntity) =
        farmDao.insertTransaction(transaction)
    suspend fun updateTransaction(transaction: TransactionEntity) =
        farmDao.updateTransaction(transaction)
    suspend fun deleteTransaction(transaction: TransactionEntity) =
        farmDao.deleteTransaction(transaction)

    // ---------------- USERS & AUTHENTICATION ----------------
    val allUsers: Flow<List<UserEntity>> = farmDao.getAllUsers()

    suspend fun getUserByEmail(email: String): UserEntity? = farmDao.getUserByEmail(email)
    suspend fun getUserByUid(uid: String): UserEntity? = farmDao.getUserByUid(uid)
    suspend fun insertUser(user: UserEntity) = farmDao.insertUser(user)
    suspend fun updateUser(user: UserEntity) = farmDao.updateUser(user)
    suspend fun deleteUser(user: UserEntity) = farmDao.deleteUser(user)

    // ---------------- MEDICAL & VACCINATIONS ----------------
    val allMedicalRecords: Flow<List<MedicalRecordEntity>> = farmDao.getAllMedicalRecords()
    suspend fun insertMedicalRecord(record: MedicalRecordEntity) = farmDao.insertMedicalRecord(record)

    val allVaccinationSchedules: Flow<List<VaccinationScheduleEntity>> = farmDao.getAllVaccinationSchedules()
    suspend fun insertVaccinationSchedule(record: VaccinationScheduleEntity) = farmDao.insertVaccinationSchedule(record)

    // ---------------- SETTINGS ----------------
    val farmSettings: Flow<FarmSettingsEntity?> = farmDao.getFarmSettings()
    suspend fun updateFarmSettings(settings: FarmSettingsEntity) = farmDao.insertFarmSettings(settings)

    // ---------------- INVITATIONS & EMAIL QUEUE ----------------
    val allInvitations: Flow<List<UserInvitationEntity>> = farmDao.getAllInvitations()

    suspend fun getInvitationById(invitationId: String): UserInvitationEntity? =
        farmDao.getInvitationById(invitationId)

    suspend fun getInvitationByCode(code: String): UserInvitationEntity? =
        farmDao.getInvitationByCode(code)

    suspend fun getInvitationByEmail(email: String): UserInvitationEntity? =
        farmDao.getInvitationByEmail(email)

    suspend fun insertInvitation(invitation: UserInvitationEntity) =
        farmDao.insertInvitation(invitation)

    suspend fun updateInvitation(invitation: UserInvitationEntity) =
        farmDao.updateInvitation(invitation)

    suspend fun deleteInvitation(invitation: UserInvitationEntity) =
        farmDao.deleteInvitation(invitation)

    // ---------------- LIVE WEATHER ----------------
    suspend fun fetchLiveWeather(): FarmWeatherData {
        return WeatherApiClient.fetchLiveFarmWeather()
    }
}
