package com.example.data.local

import androidx.room.*
import com.example.data.models.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FarmDao {
    // ---------------- ANIMALS ----------------
    @Query("SELECT * FROM animals ORDER BY id DESC")
    fun getAllAnimals(): Flow<List<AnimalEntity>>

    @Query("SELECT * FROM animals WHERE type = :type ORDER BY id DESC")
    fun getAnimalsByType(type: AnimalType): Flow<List<AnimalEntity>>

    @Query("SELECT * FROM animals WHERE id = :id")
    suspend fun getAnimalById(id: Long): AnimalEntity?

    @Query("SELECT COUNT(*) FROM animals")
    fun getTotalAnimalsCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM animals WHERE type = :type AND status != 'DEAD' AND status != 'SOLD'")
    fun getActiveAnimalsCountByType(type: AnimalType): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnimal(animal: AnimalEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnimals(animals: List<AnimalEntity>)

    @Update
    suspend fun updateAnimal(animal: AnimalEntity)

    @Delete
    suspend fun deleteAnimal(animal: AnimalEntity)

    // ---------------- FEED ITEMS ----------------
    @Query("SELECT * FROM feed_items ORDER BY id ASC")
    fun getAllFeedItems(): Flow<List<FeedItemEntity>>

    @Query("SELECT * FROM feed_items WHERE availableQty <= lowStockThreshold")
    fun getLowStockFeedItems(): Flow<List<FeedItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedItem(feedItem: FeedItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedItems(feedItems: List<FeedItemEntity>)

    @Update
    suspend fun updateFeedItem(feedItem: FeedItemEntity)

    @Delete
    suspend fun deleteFeedItem(feedItem: FeedItemEntity)

    // ---------------- EMPLOYEES ----------------
    @Query("SELECT * FROM employees ORDER BY id ASC")
    fun getAllEmployees(): Flow<List<EmployeeEntity>>

    @Query("SELECT COUNT(*) FROM employees")
    fun getTotalEmployeesCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmployee(employee: EmployeeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmployees(employees: List<EmployeeEntity>)

    @Update
    suspend fun updateEmployee(employee: EmployeeEntity)

    @Delete
    suspend fun deleteEmployee(employee: EmployeeEntity)

    // ---------------- ATTENDANCE ----------------
    @Query("SELECT * FROM attendance WHERE date = :date ORDER BY employeeName ASC")
    fun getAttendanceByDate(date: String): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance ORDER BY id DESC LIMIT 50")
    fun getRecentAttendance(): Flow<List<AttendanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: AttendanceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceList(attendanceList: List<AttendanceEntity>)

    @Update
    suspend fun updateAttendance(attendance: AttendanceEntity)

    // ---------------- SALARY RECORDS ----------------
    @Query("SELECT * FROM salaries ORDER BY id DESC")
    fun getAllSalaries(): Flow<List<SalaryRecordEntity>>

    @Query("SELECT * FROM salaries WHERE status = 'Pending'")
    fun getPendingSalaries(): Flow<List<SalaryRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSalary(salary: SalaryRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSalaries(salaries: List<SalaryRecordEntity>)

    @Update
    suspend fun updateSalary(salary: SalaryRecordEntity)

    @Delete
    suspend fun deleteSalary(salary: SalaryRecordEntity)

    // ---------------- FARM TASKS ----------------
    @Query("SELECT * FROM farm_tasks ORDER BY id DESC")
    fun getAllTasks(): Flow<List<FarmTaskEntity>>

    @Query("SELECT * FROM farm_tasks WHERE status != 'COMPLETED' ORDER BY priority DESC")
    fun getOngoingTasks(): Flow<List<FarmTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: FarmTaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<FarmTaskEntity>)

    @Update
    suspend fun updateTask(task: FarmTaskEntity)

    @Delete
    suspend fun deleteTask(task: FarmTaskEntity)

    // ---------------- MILK RECORDS ----------------
    @Query("SELECT * FROM milk_records ORDER BY date DESC, id DESC")
    fun getAllMilkRecords(): Flow<List<MilkRecordEntity>>

    @Query("SELECT * FROM milk_records WHERE date = :date")
    fun getMilkRecordsByDate(date: String): Flow<List<MilkRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMilkRecord(record: MilkRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMilkRecords(records: List<MilkRecordEntity>)

    @Update
    suspend fun updateMilkRecord(record: MilkRecordEntity)

    @Delete
    suspend fun deleteMilkRecord(record: MilkRecordEntity)

    // ---------------- FINANCIAL TRANSACTIONS ----------------
    @Query("SELECT * FROM financial_transactions ORDER BY date DESC, id DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM financial_transactions WHERE type = :type ORDER BY date DESC")
    fun getTransactionsByType(type: TransactionType): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM financial_transactions WHERE date = :date")
    fun getTransactionsByDate(date: String): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(transactions: List<TransactionEntity>)

    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)

    @Delete
    suspend fun deleteTransaction(transaction: TransactionEntity)

    // ---------------- USERS & AUTHENTICATION ----------------
    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    suspend fun getUserByUid(uid: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<UserEntity>)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Delete
    suspend fun deleteUser(user: UserEntity)

    // ---------------- MEDICAL & VACCINATIONS ----------------
    @Query("SELECT * FROM medical_records ORDER BY date DESC")
    fun getAllMedicalRecords(): Flow<List<MedicalRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicalRecord(record: MedicalRecordEntity): Long

    @Query("SELECT * FROM vaccination_records ORDER BY nextDueDate ASC")
    fun getAllVaccinationSchedules(): Flow<List<VaccinationScheduleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVaccinationSchedule(record: VaccinationScheduleEntity): Long

    // ---------------- SETTINGS ----------------
    @Query("SELECT * FROM farm_settings WHERE id = 1 LIMIT 1")
    fun getFarmSettings(): Flow<FarmSettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFarmSettings(settings: FarmSettingsEntity)

    // ---------------- USER INVITATIONS ----------------
    @Query("SELECT * FROM user_invitations ORDER BY createdAt DESC")
    fun getAllInvitations(): Flow<List<UserInvitationEntity>>

    @Query("SELECT * FROM user_invitations WHERE invitationId = :invitationId LIMIT 1")
    suspend fun getInvitationById(invitationId: String): UserInvitationEntity?

    @Query("SELECT * FROM user_invitations WHERE inviteCode = :code LIMIT 1")
    suspend fun getInvitationByCode(code: String): UserInvitationEntity?

    @Query("SELECT * FROM user_invitations WHERE recipientEmail = :email ORDER BY createdAt DESC LIMIT 1")
    suspend fun getInvitationByEmail(email: String): UserInvitationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvitation(invitation: UserInvitationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvitations(invitations: List<UserInvitationEntity>)

    @Update
    suspend fun updateInvitation(invitation: UserInvitationEntity)

    @Delete
    suspend fun deleteInvitation(invitation: UserInvitationEntity)
}
