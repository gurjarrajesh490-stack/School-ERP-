package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ErpDao {
    // Schools
    @Query("SELECT * FROM schools ORDER BY id ASC")
    fun observeSchools(): Flow<List<SchoolTenantEntity>>
    @Query("SELECT COUNT(*) FROM schools")
    suspend fun countSchools(): Int
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchools(items: List<SchoolTenantEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchool(item: SchoolTenantEntity)
    @Update
    suspend fun updateSchool(item: SchoolTenantEntity)

    // Students
    @Query("SELECT * FROM students ORDER BY id DESC")
    fun observeStudents(): Flow<List<StudentEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudents(items: List<StudentEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(item: StudentEntity): Long
    @Update
    suspend fun updateStudent(item: StudentEntity)
    @Query("DELETE FROM students WHERE id = :id")
    suspend fun deleteStudentById(id: Int)

    // Attendance
    @Query("SELECT * FROM attendance_records ORDER BY id DESC")
    fun observeAttendance(): Flow<List<AttendanceRecordEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceList(items: List<AttendanceRecordEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(item: AttendanceRecordEntity)
    @Update
    suspend fun updateAttendance(item: AttendanceRecordEntity)

    // Fees
    @Query("SELECT * FROM fee_invoices ORDER BY id DESC")
    fun observeInvoices(): Flow<List<FeeInvoiceEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoices(items: List<FeeInvoiceEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(item: FeeInvoiceEntity)
    @Update
    suspend fun updateInvoice(item: FeeInvoiceEntity)

    // Exams
    @Query("SELECT * FROM exam_results ORDER BY id DESC")
    fun observeExams(): Flow<List<ExamResultEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExams(items: List<ExamResultEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExam(item: ExamResultEntity)

    // Timetable
    @Query("SELECT * FROM timetable_slots ORDER BY day ASC, period ASC")
    fun observeTimetable(): Flow<List<TimetableSlotEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimetable(items: List<TimetableSlotEntity>)

    // Communications
    @Query("SELECT * FROM communications ORDER BY id DESC")
    fun observeCommunications(): Flow<List<CommunicationEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommunications(items: List<CommunicationEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommunication(item: CommunicationEntity)

    // Inventory
    @Query("SELECT * FROM inventory_items ORDER BY id DESC")
    fun observeInventory(): Flow<List<InventoryItemEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventoryList(items: List<InventoryItemEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventory(item: InventoryItemEntity)
    @Update
    suspend fun updateInventory(item: InventoryItemEntity)

    // Staff
    @Query("SELECT * FROM staff_members ORDER BY id ASC")
    fun observeStaff(): Flow<List<StaffMemberEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStaffList(items: List<StaffMemberEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStaff(item: StaffMemberEntity)
    @Update
    suspend fun updateStaff(item: StaffMemberEntity)

    // Library
    @Query("SELECT * FROM library_books ORDER BY id ASC")
    fun observeBooks(): Flow<List<LibraryBookEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooks(items: List<LibraryBookEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(item: LibraryBookEntity)
    @Update
    suspend fun updateBook(item: LibraryBookEntity)

    // Transport
    @Query("SELECT * FROM transport_routes ORDER BY id ASC")
    fun observeRoutes(): Flow<List<TransportRouteEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutes(items: List<TransportRouteEntity>)
    @Update
    suspend fun updateRoute(item: TransportRouteEntity)

    // Hostel
    @Query("SELECT * FROM hostel_rooms ORDER BY blockName ASC, roomNo ASC")
    fun observeHostelRooms(): Flow<List<HostelRoomEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHostelRooms(items: List<HostelRoomEntity>)
    @Update
    suspend fun updateHostelRoom(item: HostelRoomEntity)

    // LMS
    @Query("SELECT * FROM lms_items ORDER BY id DESC")
    fun observeLmsItems(): Flow<List<LmsItemEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLmsItems(items: List<LmsItemEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLmsItem(item: LmsItemEntity)

    // Biometric logs
    @Query("SELECT * FROM biometric_logs ORDER BY id DESC")
    fun observeBiometricLogs(): Flow<List<BiometricLogEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBiometricLogs(items: List<BiometricLogEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBiometricLog(item: BiometricLogEntity)
    @Query("UPDATE biometric_logs SET syncStatus = 'Synced' WHERE syncStatus = 'Queued'")
    suspend fun markAllBiometricLogsSynced(): Int

    // Activities
    @Query("SELECT * FROM activities ORDER BY createdAt DESC LIMIT 40")
    fun observeActivities(): Flow<List<ActivityEventEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivities(items: List<ActivityEventEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(item: ActivityEventEntity)

    // Settings
    @Query("SELECT * FROM erp_settings WHERE id = 1")
    fun observeSettings(): Flow<ErpSettingsEntity?>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: ErpSettingsEntity)
}
