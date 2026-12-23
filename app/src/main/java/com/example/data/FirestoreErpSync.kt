package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

sealed interface CloudSyncState {
    data object Idle : CloudSyncState
    data object Syncing : CloudSyncState
    data class Synced(val lastSyncedLabel: String, val docCount: Int) : CloudSyncState
    data class Error(val message: String) : CloudSyncState
}

/**
 * Mirrors EduSphere Room records to Cloud Firestore in the user's configured Firebase project
 * (`school-erp-28909`), strictly scoped under `users/{uid}/{collection}/{recordId}` using
 * `R.string.firestore_database_id` and `FieldValue.serverTimestamp()`.
 */
class FirestoreErpSync(context: Context) {
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
        context.applicationContext.getString(R.string.firestore_database_id)
    )
    private val auth = Firebase.auth

    private val _syncState = MutableStateFlow<CloudSyncState>(CloudSyncState.Idle)
    val syncState: StateFlow<CloudSyncState> = _syncState.asStateFlow()

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before syncing to Firestore.")

    suspend fun ensureUserProfile(activeSchoolName: String, academicYear: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val user = auth.currentUser
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val exists = docRef.get().await().exists()
            val payload = if (exists) {
                mapOf(
                    "email" to user?.email,
                    "displayName" to user?.displayName,
                    "activeSchoolName" to activeSchoolName.take(200),
                    "academicYear" to academicYear.take(40),
                    "role" to "School Owner",
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
            } else {
                mapOf(
                    "userId" to uid,
                    "email" to user?.email,
                    "displayName" to user?.displayName,
                    "activeSchoolName" to activeSchoolName.take(200),
                    "academicYear" to academicYear.take(40),
                    "role" to "School Owner",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
            }
            if (exists) docRef.update(payload).await() else docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertRecord(
        collection: String,
        recordId: String,
        recordType: String,
        title: String,
        subtitle: String? = null,
        status: String? = null,
        amountInr: Int? = null,
        dataMap: Map<String, Any?> = emptyMap()
    ): Result<Unit> {
        val safeId = recordId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "rec_1" }
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/$collection/$safeId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection(collection).document(safeId)
            docPath = docRef.path
            writeRecordDoc(docRef, uid, recordType, title, subtitle, status, amountInr, dataMap)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteRecord(collection: String, recordId: String): Result<Unit> {
        val safeId = recordId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/$collection/$safeId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection(collection).document(safeId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun writeRecordDoc(
        docRef: DocumentReference,
        uid: String,
        recordType: String,
        title: String,
        subtitle: String?,
        status: String?,
        amountInr: Int?,
        dataMap: Map<String, Any?>
    ) {
        val cleanMap = dataMap.filterValues { it != null }
        val exists = docRef.get().await().exists()
        val payload = if (exists) {
            mapOf(
                "recordType" to recordType.take(40),
                "title" to title.take(250).ifBlank { "Untitled" },
                "subtitle" to subtitle?.take(300),
                "status" to status?.take(60),
                "amountInr" to amountInr,
                "dataMap" to cleanMap,
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
        } else {
            mapOf(
                "userId" to uid,
                "recordType" to recordType.take(40),
                "title" to title.take(250).ifBlank { "Untitled" },
                "subtitle" to subtitle?.take(300),
                "status" to status?.take(60),
                "amountInr" to amountInr,
                "dataMap" to cleanMap,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
        }
        if (exists) {
            docRef.update(payload).await()
        } else {
            docRef.set(payload, SetOptions.merge()).await()
        }
    }

    suspend fun syncFullSnapshot(
        schools: List<SchoolTenantEntity>,
        students: List<StudentEntity>,
        attendance: List<AttendanceRecordEntity>,
        invoices: List<FeeInvoiceEntity>,
        exams: List<ExamResultEntity>,
        communications: List<CommunicationEntity>,
        inventory: List<InventoryItemEntity>,
        staff: List<StaffMemberEntity>,
        books: List<LibraryBookEntity>,
        routes: List<TransportRouteEntity>,
        hostelRooms: List<HostelRoomEntity>,
        lmsItems: List<LmsItemEntity>,
        biometricLogs: List<BiometricLogEntity>,
        activities: List<ActivityEventEntity>,
        activeSchoolName: String,
        academicYear: String,
        timeLabel: String
    ): Result<Int> {
        _syncState.value = CloudSyncState.Syncing
        var currentPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            requireUserId()
            ensureUserProfile(activeSchoolName, academicYear).getOrThrow()
            var count = 0

            schools.forEach { s ->
                currentPath = "schools/school_${s.id}"
                upsertRecord("schools", "school_${s.id}", "school", s.name, "${s.city} • ${s.board} • ${s.plan}", s.status, s.monthlyFeeInr,
                    mapOf("code" to s.code, "city" to s.city, "board" to s.board, "plan" to s.plan, "studentsCount" to s.studentsCount, "staffCount" to s.staffCount, "aiEnabled" to s.aiEnabled, "gpsEnabled" to s.gpsEnabled)
                ).getOrThrow()
                count++
            }
            students.forEach { st ->
                currentPath = "students/student_${st.id}"
                upsertRecord("students", "student_${st.id}", "student", st.name, "${st.admissionNo} • ${st.className}-${st.section}", st.stage, st.feeDueInr,
                    mapOf("admissionNo" to st.admissionNo, "className" to st.className, "section" to st.section, "rollNo" to st.rollNo, "guardianName" to st.guardianName, "phone" to st.phone, "house" to st.house, "attendancePercent" to st.attendancePercent)
                ).getOrThrow()
                count++
            }
            invoices.forEach { inv ->
                currentPath = "invoices/invoice_${inv.id}"
                upsertRecord("invoices", "invoice_${inv.id}", "invoice", "${inv.invoiceNo} • ${inv.studentName}", inv.title, inv.status, inv.amountInr,
                    mapOf("invoiceNo" to inv.invoiceNo, "studentName" to inv.studentName, "className" to inv.className, "paidInr" to inv.paidInr, "dueDate" to inv.dueDate, "paymentMethod" to inv.paymentMethod, "receiptNo" to inv.receiptNo)
                ).getOrThrow()
                count++
            }
            attendance.forEach { a ->
                upsertRecord("attendance", "attn_${a.id}", "attendance", a.studentName, "${a.className} • ${a.date} • ${a.source}", a.status, null,
                    mapOf("studentId" to a.studentId, "className" to a.className, "date" to a.date, "source" to a.source, "punchTime" to a.punchTime)
                ).getOrThrow()
                count++
            }
            exams.forEach { ex ->
                upsertRecord("exams", "exam_${ex.id}", "exam", "${ex.studentName} • ${ex.subject}", "${ex.className} • ${ex.term}", "Grade ${ex.grade}", null,
                    mapOf("marks" to ex.marks, "maxMarks" to ex.maxMarks, "grade" to ex.grade, "term" to ex.term)
                ).getOrThrow()
                count++
            }
            communications.forEach { c ->
                upsertRecord("communications", "comm_${c.id}", "communication", c.title, c.recipientGroup, c.status, null,
                    mapOf("channel" to c.channel, "body" to c.body, "sentAt" to c.sentAt, "deliveryCount" to c.deliveryCount)
                ).getOrThrow()
                count++
            }
            inventory.forEach { i ->
                upsertRecord("inventory", "inv_${i.id}", "inventory", i.name, "${i.skuBarcode} • ${i.category}", i.condition, i.unitPriceInr,
                    mapOf("skuBarcode" to i.skuBarcode, "quantity" to i.quantity, "minStock" to i.minStock, "lastMaintenance" to i.lastMaintenance)
                ).getOrThrow()
                count++
            }
            staff.forEach { m ->
                upsertRecord("staff", "staff_${m.id}", "staff", m.name, "${m.empCode} • ${m.role} • ${m.department}", m.payrollStatus, m.salaryInr,
                    mapOf("empCode" to m.empCode, "role" to m.role, "department" to m.department, "email" to m.email, "phone" to m.phone, "assignedModules" to m.assignedModulesCsv, "leaveBalance" to m.leaveBalance, "leaveStatus" to m.leaveStatus)
                ).getOrThrow()
                count++
            }
            books.forEach { b ->
                upsertRecord("books", "book_${b.id}", "book", b.title, "${b.author} • ${b.isbn}", "Issued ${b.issuedCopies}/${b.totalCopies}", b.fineInr,
                    mapOf("isbn" to b.isbn, "author" to b.author, "category" to b.category, "totalCopies" to b.totalCopies, "issuedCopies" to b.issuedCopies)
                ).getOrThrow()
                count++
            }
            routes.forEach { r ->
                upsertRecord("routes", "route_${r.id}", "route", "${r.routeCode} • ${r.routeName}", "${r.busNo} • ${r.driverName}", r.safetyAlert, null,
                    mapOf(
                        "busNo" to r.busNo,
                        "driverName" to r.driverName,
                        "etaMinutes" to r.etaMinutes,
                        "speedKmh" to r.speedKmh,
                        "studentsCount" to r.studentsCount,
                        "latitude" to r.latitude,
                        "longitude" to r.longitude,
                        "accuracyMeters" to r.accuracyMeters?.toDouble(),
                        "lastLocationTime" to r.lastLocationTime,
                        "isLiveDeviceGps" to r.isLiveDeviceGps
                    )
                ).getOrThrow()
                count++
            }
            hostelRooms.forEach { h ->
                upsertRecord("hostel_rooms", "room_${h.id}", "hostel_room", "${h.blockName} • ${h.roomNo}", h.occupantsCsv, "${h.occupied}/${h.capacity} Beds", h.feePerTermInr,
                    mapOf("blockName" to h.blockName, "roomNo" to h.roomNo, "capacity" to h.capacity, "occupied" to h.occupied, "warden" to h.warden)
                ).getOrThrow()
                count++
            }
            lmsItems.forEach { l ->
                upsertRecord("lms_items", "lms_${l.id}", "lms_item", l.title, "${l.className} • ${l.subject} • ${l.type}", l.status, null,
                    mapOf("code" to l.code, "type" to l.type, "teacher" to l.teacher, "dueDate" to l.dueDate, "submissionsCount" to l.submissionsCount)
                ).getOrThrow()
                count++
            }
            biometricLogs.forEach { b ->
                upsertRecord("biometric_logs", "bio_${b.id}", "biometric_log", "${b.punchType} • ${b.personName}", "${b.deviceName} (${b.deviceType})", b.syncStatus, null,
                    mapOf("deviceName" to b.deviceName, "deviceType" to b.deviceType, "personRole" to b.personRole, "timestamp" to b.timestamp)
                ).getOrThrow()
                count++
            }
            activities.take(15).forEach { act ->
                upsertRecord("activities", "act_${act.id}", "activity", act.title, act.subtitle, act.category, null,
                    mapOf("timeLabel" to act.timeLabel, "colorKey" to act.colorKey)
                ).getOrThrow()
                count++
            }

            _syncState.value = CloudSyncState.Synced(timeLabel, count)
            Log.d("FirestoreErpSync", "Synced $count ERP records to school-erp-28909")
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val friendly = e.localizedMessage ?: "Firestore sync failed"
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            _syncState.value = CloudSyncState.Error(friendly)
            Result.failure(e)
        }
    }

    suspend fun syncRoute(route: TransportRouteEntity): Result<Unit> =
        upsertRecord(
            collection = "routes",
            recordId = "route_${route.id}",
            recordType = "route",
            title = "${route.routeCode} • ${route.routeName}",
            subtitle = "${route.busNo} • ${route.driverName}",
            status = route.safetyAlert,
            amountInr = null,
            dataMap = mapOf(
                "busNo" to route.busNo,
                "driverName" to route.driverName,
                "etaMinutes" to route.etaMinutes,
                "speedKmh" to route.speedKmh,
                "studentsCount" to route.studentsCount,
                "latitude" to route.latitude,
                "longitude" to route.longitude,
                "accuracyMeters" to route.accuracyMeters?.toDouble(),
                "lastLocationTime" to route.lastLocationTime,
                "isLiveDeviceGps" to route.isLiveDeviceGps
            )
        )

    suspend fun deleteAllUserCloudData(): Result<Int> {
        val collections = listOf(
            "students", "invoices", "attendance", "schools", "exams",
            "communications", "inventory", "staff", "books", "routes",
            "hostel_rooms", "lms_items", "biometric_logs", "activities"
        )
        var currentPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val userDoc = db.collection("users").document(uid)
            var deleted = 0
            for (col in collections) {
                currentPath = "users/$uid/$col"
                val docs = userDoc.collection(col).get().await().documents
                for (doc in docs) {
                    doc.reference.delete().await()
                    deleted++
                }
            }
            currentPath = userDoc.path
            userDoc.delete().await()
            _syncState.value = CloudSyncState.Idle
            Result.success(deleted)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, currentPath)
            Result.failure(e)
        }
    }
}
