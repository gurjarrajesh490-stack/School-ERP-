package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "schools")
data class SchoolTenantEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val code: String,
    val name: String,
    val city: String,
    val board: String,
    val plan: String,
    val monthlyFeeInr: Int,
    val studentsCount: Int,
    val staffCount: Int,
    val status: String,
    val aiEnabled: Boolean = true,
    val gpsEnabled: Boolean = true,
    val biometricEnabled: Boolean = true,
    val onlineFeesEnabled: Boolean = true,
    val lmsEnabled: Boolean = true,
    val billingStatus: String = "Paid",
    val renewalDate: String = "31 Mar 2026",
)

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val admissionNo: String,
    val name: String,
    val className: String,
    val section: String,
    val rollNo: Int,
    val guardianName: String,
    val phone: String,
    val stage: String,
    val attendancePercent: Int,
    val feeDueInr: Int,
    val house: String,
    val busRoute: String = "R-01",
    val bloodGroup: String = "O+",
)

@Entity(tableName = "attendance_records")
data class AttendanceRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: Int,
    val studentName: String,
    val className: String,
    val date: String,
    val status: String,
    val source: String,
    val punchTime: String,
)

@Entity(tableName = "fee_invoices")
data class FeeInvoiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val invoiceNo: String,
    val studentId: Int,
    val studentName: String,
    val className: String,
    val title: String,
    val amountInr: Int,
    val paidInr: Int,
    val dueDate: String,
    val status: String,
    val paymentMethod: String = "",
    val receiptNo: String = "",
    val paidAt: String = "",
)

@Entity(tableName = "exam_results")
data class ExamResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentName: String,
    val className: String,
    val subject: String,
    val marks: Int,
    val maxMarks: Int,
    val grade: String,
    val term: String,
)

@Entity(tableName = "timetable_slots")
data class TimetableSlotEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val day: String,
    val period: Int,
    val timeRange: String,
    val className: String,
    val subject: String,
    val teacher: String,
    val room: String,
)

@Entity(tableName = "communications")
data class CommunicationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val channel: String,
    val recipientGroup: String,
    val title: String,
    val body: String,
    val sentAt: String,
    val deliveryCount: Int,
    val status: String,
)

@Entity(tableName = "inventory_items")
data class InventoryItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val skuBarcode: String,
    val name: String,
    val category: String,
    val quantity: Int,
    val minStock: Int,
    val unitPriceInr: Int,
    val condition: String,
    val lastMaintenance: String,
)

@Entity(tableName = "staff_members")
data class StaffMemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val empCode: String,
    val name: String,
    val role: String,
    val department: String,
    val salaryInr: Int,
    val leaveBalance: Int,
    val leaveStatus: String,
    val payrollStatus: String,
    val phone: String,
    val email: String = "",
    val assignedModulesCsv: String = "",
)

@Entity(tableName = "library_books")
data class LibraryBookEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val isbn: String,
    val title: String,
    val author: String,
    val category: String,
    val totalCopies: Int,
    val issuedCopies: Int,
    val lastIssuedTo: String = "",
    val dueDate: String = "",
    val fineInr: Int = 0,
)

@Entity(tableName = "transport_routes")
data class TransportRouteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val routeCode: String,
    val routeName: String,
    val busNo: String,
    val driverName: String,
    val driverPhone: String,
    val stopsCsv: String,
    val currentStopIdx: Int,
    val etaMinutes: Int,
    val speedKmh: Int,
    val gpsProgress: Float,
    val safetyAlert: String,
    val studentsCount: Int,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val accuracyMeters: Float? = null,
    val lastLocationTime: String = "",
    val isLiveDeviceGps: Boolean = false,
)

@Entity(tableName = "hostel_rooms")
data class HostelRoomEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val blockName: String,
    val roomNo: String,
    val capacity: Int,
    val occupied: Int,
    val occupantsCsv: String,
    val feePerTermInr: Int,
    val warden: String,
)

@Entity(tableName = "lms_items")
data class LmsItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val code: String,
    val title: String,
    val className: String,
    val subject: String,
    val teacher: String,
    val type: String,
    val dueDate: String,
    val submissionsCount: Int,
    val totalStudents: Int,
    val status: String,
)

@Entity(tableName = "biometric_logs")
data class BiometricLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val deviceName: String,
    val deviceType: String,
    val personName: String,
    val personRole: String,
    val punchType: String,
    val timestamp: String,
    val syncStatus: String,
)

@Entity(tableName = "activities")
data class ActivityEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String,
    val title: String,
    val subtitle: String,
    val timeLabel: String,
    val colorKey: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "erp_settings")
data class ErpSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val activeSchoolId: Int = 1,
    val academicYear: String = "2025 - 2026",
    val languageCode: String = "en",
    val isRtl: Boolean = false,
    val darkMode: Boolean = false,
    val rbacRole: String = "School Owner",
    val aesEncryptionEnabled: Boolean = true,
    val autoCloudBackup: Boolean = true,
    val lastBackupLabel: String = "Today, 03:30 AM",
    val autoFeeReminders: Boolean = true,
    val biometricAutoSync: Boolean = true,
)
