package com.example.data

import com.example.core.currentDateIso
import com.example.core.currentDatePretty
import com.example.core.currentTimeLabel
import com.example.core.formatInr
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ErpRepository(private val dao: ErpDao) {
    val schools: Flow<List<SchoolTenantEntity>> = dao.observeSchools()
    val students: Flow<List<StudentEntity>> = dao.observeStudents()
    val attendance: Flow<List<AttendanceRecordEntity>> = dao.observeAttendance()
    val invoices: Flow<List<FeeInvoiceEntity>> = dao.observeInvoices()
    val exams: Flow<List<ExamResultEntity>> = dao.observeExams()
    val timetable: Flow<List<TimetableSlotEntity>> = dao.observeTimetable()
    val communications: Flow<List<CommunicationEntity>> = dao.observeCommunications()
    val inventory: Flow<List<InventoryItemEntity>> = dao.observeInventory()
    val staff: Flow<List<StaffMemberEntity>> = dao.observeStaff()
    val books: Flow<List<LibraryBookEntity>> = dao.observeBooks()
    val routes: Flow<List<TransportRouteEntity>> = dao.observeRoutes()
    val hostelRooms: Flow<List<HostelRoomEntity>> = dao.observeHostelRooms()
    val lmsItems: Flow<List<LmsItemEntity>> = dao.observeLmsItems()
    val biometricLogs: Flow<List<BiometricLogEntity>> = dao.observeBiometricLogs()
    val activities: Flow<List<ActivityEventEntity>> = dao.observeActivities()
    val settings: Flow<ErpSettingsEntity> = dao.observeSettings().map { it ?: ErpSettingsEntity() }

    suspend fun ensureSeeded() {
        if (dao.countSchools() == 0) {
            dao.insertSchools(SampleDataSeeder.schools())
            dao.insertStudents(SampleDataSeeder.students())
            dao.insertAttendanceList(SampleDataSeeder.attendance())
            dao.insertInvoices(SampleDataSeeder.invoices())
            dao.insertExams(SampleDataSeeder.exams())
            dao.insertTimetable(SampleDataSeeder.timetable())
            dao.insertCommunications(SampleDataSeeder.communications())
            dao.insertInventoryList(SampleDataSeeder.inventory())
            dao.insertStaffList(SampleDataSeeder.staff())
            dao.insertBooks(SampleDataSeeder.books())
            dao.insertRoutes(SampleDataSeeder.routes())
            dao.insertHostelRooms(SampleDataSeeder.hostelRooms())
            dao.insertLmsItems(SampleDataSeeder.lmsItems())
            dao.insertBiometricLogs(SampleDataSeeder.biometricLogs())
            dao.insertActivities(SampleDataSeeder.activities())
            dao.upsertSettings(ErpSettingsEntity())
        }
    }

    suspend fun logActivity(category: String, title: String, subtitle: String, colorKey: String) {
        dao.insertActivity(
            ActivityEventEntity(
                category = category,
                title = title,
                subtitle = subtitle,
                timeLabel = currentTimeLabel(),
                colorKey = colorKey,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun addStudent(student: StudentEntity) {
        val id = dao.insertStudent(student).toInt()
        dao.insertAttendance(
            AttendanceRecordEntity(
                studentId = id,
                studentName = student.name,
                className = "${student.className}-${student.section}",
                date = currentDateIso(),
                status = "Present",
                source = "Admission Desk",
                punchTime = currentTimeLabel()
            )
        )
        if (student.feeDueInr > 0) {
            dao.insertInvoice(
                FeeInvoiceEntity(
                    invoiceNo = "INV-25-${1100 + id}",
                    studentId = id,
                    studentName = student.name,
                    className = "${student.className}-${student.section}",
                    title = "Admission & Tuition Fee",
                    amountInr = student.feeDueInr,
                    paidInr = 0,
                    dueDate = "30 Dec 2025",
                    status = "Pending"
                )
            )
        }
        logActivity("Admission", "New student admission", "${student.name} enrolled in ${student.className}-${student.section}", "indigo")
    }

    suspend fun updateStudent(student: StudentEntity) {
        dao.updateStudent(student)
        logActivity("Students", "Student lifecycle updated", "${student.name} moved to ${student.stage}", "purple")
    }

    suspend fun deleteStudent(student: StudentEntity) {
        dao.deleteStudentById(student.id)
        logActivity("Students", "Student record archived", "${student.name} (${student.admissionNo})", "amber")
    }

    suspend fun updateAttendance(record: AttendanceRecordEntity, newStatus: String, source: String) {
        dao.updateAttendance(
            record.copy(
                status = newStatus,
                source = source,
                punchTime = if (newStatus == "Absent" || newStatus == "Excused") "--" else currentTimeLabel()
            )
        )
        logActivity("Attendance", "Attendance updated", "${record.studentName} marked $newStatus ($source)", "teal")
    }

    suspend fun collectFee(invoice: FeeInvoiceEntity, amountToPay: Int, method: String) {
        val updatedPaid = (invoice.paidInr + amountToPay).coerceAtMost(invoice.amountInr)
        val status = when {
            updatedPaid >= invoice.amountInr -> "Paid"
            updatedPaid > 0 -> "Partial"
            else -> invoice.status
        }
        val receipt = invoice.receiptNo.ifBlank { "RCP-2025-${(9200..9999).random()}" }
        dao.updateInvoice(
            invoice.copy(
                paidInr = updatedPaid,
                status = status,
                paymentMethod = method,
                receiptNo = receipt,
                paidAt = currentDatePretty()
            )
        )
        logActivity("Fees", "Fee received via ${method.substringBefore(" ")}", "${invoice.studentName} • ${formatInr(amountToPay)} ($receipt)", "emerald")
    }

    suspend fun createInvoice(invoice: FeeInvoiceEntity) {
        dao.insertInvoice(invoice)
        logActivity("Fees", "Invoice generated", "${invoice.invoiceNo} • ${invoice.studentName} (${formatInr(invoice.amountInr)})", "indigo")
    }

    suspend fun addExamResult(result: ExamResultEntity) {
        dao.insertExam(result)
        logActivity("Exams", "Exam result published", "${result.studentName} scored ${result.marks}/${result.maxMarks} (${result.grade}) in ${result.subject}", "purple")
    }

    suspend fun sendCommunication(comm: CommunicationEntity) {
        dao.insertCommunication(comm)
        logActivity("Communication", "${comm.channel} broadcast sent", "${comm.title} → ${comm.recipientGroup}", "indigo")
    }

    suspend fun saveInventoryItem(item: InventoryItemEntity, isNew: Boolean) {
        if (isNew) {
            dao.insertInventory(item)
            logActivity("Inventory", "Asset added", "${item.name} (${item.skuBarcode}) • Qty ${item.quantity}", "teal")
        } else {
            dao.updateInventory(item)
        }
    }

    suspend fun addStaff(member: StaffMemberEntity) {
        dao.insertStaff(member)
        logActivity("HR & Payroll", "Staff account created", "${member.name} • ${member.role}", "purple")
    }

    suspend fun updateStaff(member: StaffMemberEntity, logText: String) {
        dao.updateStaff(member)
        logActivity("HR & Payroll", logText, "${member.name} • ${member.role}", "purple")
    }

    suspend fun updateBook(book: LibraryBookEntity, logText: String) {
        dao.updateBook(book)
        logActivity("Library", logText, "${book.title} (${book.isbn})", "teal")
    }

    suspend fun updateRoute(route: TransportRouteEntity, logText: String? = null) {
        dao.updateRoute(route)
        if (logText != null) {
            logActivity("Transport", logText, "${route.busNo} (${route.routeCode}) • ETA ${route.etaMinutes}m", "amber")
        }
    }

    suspend fun updateHostelRoom(room: HostelRoomEntity, logText: String) {
        dao.updateHostelRoom(room)
        logActivity("Hostel", logText, "${room.blockName} ${room.roomNo} (${room.occupied}/${room.capacity})", "indigo")
    }

    suspend fun addLmsItem(item: LmsItemEntity) {
        dao.insertLmsItem(item)
        logActivity("LMS", "New ${item.type} published", "${item.title} for ${item.className}", "purple")
    }

    suspend fun addSchool(school: SchoolTenantEntity) {
        dao.insertSchool(school)
        logActivity("SaaS", "New school onboarded", "${school.name}, ${school.city} (${school.plan})", "indigo")
    }

    suspend fun updateSchool(school: SchoolTenantEntity, logText: String) {
        dao.updateSchool(school)
        logActivity("SaaS", logText, "${school.name} • ${school.plan}", "teal")
    }

    suspend fun addBiometricLog(log: BiometricLogEntity) {
        dao.insertBiometricLog(log)
    }

    suspend fun syncOfflineBiometricQueue(): Int {
        val synced = dao.markAllBiometricLogsSynced()
        if (synced > 0) {
            logActivity("Biometric", "Offline queue synced", "$synced punch logs pushed from Windows .EXE agent", "emerald")
        }
        return synced
    }

    suspend fun saveSettings(settings: ErpSettingsEntity) {
        dao.upsertSettings(settings)
    }
}
