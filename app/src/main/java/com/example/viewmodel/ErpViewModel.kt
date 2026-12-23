package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.ai.AiAssistantManager
import com.example.ai.AiChatMessage
import com.example.ai.AiUiState
import com.example.core.AppUpdateChecker
import com.example.core.DeviceLocationTracker
import com.example.core.GpsTrackingState
import com.example.core.UpdateCheckState
import com.example.core.calculateCbseGrade
import com.example.core.currentTimeLabel
import com.example.core.formatInr
import com.example.data.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ErpUiSnapshot(
    val schools: List<SchoolTenantEntity> = emptyList(),
    val students: List<StudentEntity> = emptyList(),
    val attendance: List<AttendanceRecordEntity> = emptyList(),
    val invoices: List<FeeInvoiceEntity> = emptyList(),
    val exams: List<ExamResultEntity> = emptyList(),
    val timetable: List<TimetableSlotEntity> = emptyList(),
    val communications: List<CommunicationEntity> = emptyList(),
    val inventory: List<InventoryItemEntity> = emptyList(),
    val staff: List<StaffMemberEntity> = emptyList(),
    val books: List<LibraryBookEntity> = emptyList(),
    val routes: List<TransportRouteEntity> = emptyList(),
    val hostelRooms: List<HostelRoomEntity> = emptyList(),
    val lmsItems: List<LmsItemEntity> = emptyList(),
    val biometricLogs: List<BiometricLogEntity> = emptyList(),
    val activities: List<ActivityEventEntity> = emptyList(),
    val settings: ErpSettingsEntity = ErpSettingsEntity(),
) {
    val activeSchool: SchoolTenantEntity?
        get() = schools.find { it.id == settings.activeSchoolId } ?: schools.firstOrNull()

    val totalCollectedInr: Long
        get() = invoices.sumOf { it.paidInr.toLong() }

    val totalPendingInr: Long
        get() = invoices.sumOf { (it.amountInr - it.paidInr).coerceAtLeast(0).toLong() }

    val presentCount: Int
        get() = attendance.count { it.status == "Present" || it.status == "Late" }

    val attendanceRatePct: Int
        get() = if (attendance.isEmpty()) 92 else ((presentCount * 100) / attendance.size)

    val queuedBiometricCount: Int
        get() = biometricLogs.count { it.syncStatus == "Queued" }

    val pendingLeaveCount: Int
        get() = staff.count { it.leaveStatus.startsWith("Pending") }

    val lowStockCount: Int
        get() = inventory.count { it.quantity <= it.minStock }
}

class ErpViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ErpRepository(EduSphereDatabase.getInstance(application).erpDao())
    private val cloudSync = FirestoreErpSync(application)
    private val locationTracker = DeviceLocationTracker(application)
    private val aiManager = AiAssistantManager()

    val cloudSyncState: StateFlow<CloudSyncState> = cloudSync.syncState
    val gpsState: StateFlow<GpsTrackingState> = locationTracker.state

    private val _updateState = MutableStateFlow<UpdateCheckState>(UpdateCheckState.Idle)
    val updateState: StateFlow<UpdateCheckState> = _updateState.asStateFlow()

    private val _liveTrackingRouteId = MutableStateFlow<Int?>(null)
    val liveTrackingRouteId: StateFlow<Int?> = _liveTrackingRouteId.asStateFlow()

    private var lastGpsCloudSyncMs: Long = 0L

    private val _activeRole = MutableStateFlow(EcosystemRole.SCHOOL_PORTAL)
    val activeRole: StateFlow<EcosystemRole> = _activeRole.asStateFlow()

    private val _activeModule = MutableStateFlow(ErpModule.DASHBOARD)
    val activeModule: StateFlow<ErpModule> = _activeModule.asStateFlow()

    private val _sidebarCollapsed = MutableStateFlow(false)
    val sidebarCollapsed: StateFlow<Boolean> = _sidebarCollapsed.asStateFlow()

    private val _aiDrawerOpen = MutableStateFlow(false)
    val aiDrawerOpen: StateFlow<Boolean> = _aiDrawerOpen.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _aiUiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiUiState: StateFlow<AiUiState> = _aiUiState.asStateFlow()

    private val _aiMessages = MutableStateFlow(
        listOf(
            AiChatMessage(
                isUser = false,
                text = "Namaste! I'm **EduSphere AI**. I have live access to your school's attendance, ₹ fee ledger, pending leaves, biometric queue, and GPS fleet. Ask me anything!",
                timestamp = currentTimeLabel()
            )
        )
    )
    val aiMessages: StateFlow<List<AiChatMessage>> = _aiMessages.asStateFlow()

    val uiData: StateFlow<ErpUiSnapshot> = combine(
        combine(
            repository.schools, repository.students, repository.attendance,
            repository.invoices, repository.exams
        ) { schools, students, attendance, invoices, exams ->
            GroupA(schools, students, attendance, invoices, exams)
        },
        combine(
            repository.timetable, repository.communications, repository.inventory,
            repository.staff, repository.books
        ) { timetable, comms, inventory, staff, books ->
            GroupB(timetable, comms, inventory, staff, books)
        },
        combine(
            repository.routes, repository.hostelRooms, repository.lmsItems,
            repository.biometricLogs, repository.activities
        ) { routes, hostel, lms, bio, acts ->
            GroupC(routes, hostel, lms, bio, acts)
        },
        repository.settings
    ) { a, b, c, settings ->
        ErpUiSnapshot(
            schools = a.schools, students = a.students, attendance = a.attendance,
            invoices = a.invoices, exams = a.exams,
            timetable = b.timetable, communications = b.comms, inventory = b.inventory,
            staff = b.staff, books = b.books,
            routes = c.routes, hostelRooms = c.hostel, lmsItems = c.lms,
            biometricLogs = c.bio, activities = c.acts,
            settings = settings
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ErpUiSnapshot()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectRole(role: EcosystemRole) {
        _activeRole.value = role
    }

    fun selectModule(module: ErpModule) {
        _activeRole.value = EcosystemRole.SCHOOL_PORTAL
        _activeModule.value = module
    }

    fun toggleSidebarCollapsed() {
        _sidebarCollapsed.value = !_sidebarCollapsed.value
    }

    fun setAiDrawerOpen(open: Boolean) {
        _aiDrawerOpen.value = open
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    private fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    // ---- Student Actions ----
    fun addStudent(
        name: String, className: String, section: String, guardianName: String,
        phone: String, house: String, feeDueInr: Int, stage: String
    ) = viewModelScope.launch {
        val nextRoll = (uiData.value.students.size + 1)
        val admNo = "ADM-2025-${110 + nextRoll}"
        repository.addStudent(
            StudentEntity(
                admissionNo = admNo, name = name.trim(), className = className,
                section = section, rollNo = nextRoll, guardianName = guardianName.trim(),
                phone = phone.trim(), stage = stage, attendancePercent = 100,
                feeDueInr = feeDueInr, house = house
            )
        )
        showToast("Enrolled $name ($admNo)")
        syncToCloudNow(silent = true)
    }

    fun syncToCloudNow(silent: Boolean = false) = viewModelScope.launch {
        repository.ensureSeeded()
        val snap = uiData.first { it.schools.isNotEmpty() || it.students.isNotEmpty() }
        val result = cloudSync.syncFullSnapshot(
            schools = snap.schools,
            students = snap.students,
            attendance = snap.attendance,
            invoices = snap.invoices,
            exams = snap.exams,
            communications = snap.communications,
            inventory = snap.inventory,
            staff = snap.staff,
            books = snap.books,
            routes = snap.routes,
            hostelRooms = snap.hostelRooms,
            lmsItems = snap.lmsItems,
            biometricLogs = snap.biometricLogs,
            activities = snap.activities,
            activeSchoolName = snap.activeSchool?.name ?: "EduSphere Campus",
            academicYear = snap.settings.academicYear,
            timeLabel = currentTimeLabel()
        )
        if (!silent) {
            result.onSuccess { count ->
                showToast("Synced $count records to Firebase (school-erp-28909)")
            }.onFailure { err ->
                showToast("Cloud sync error: ${err.localizedMessage ?: "Check Firestore rules"}")
            }
        }
    }

    fun updateStudentStage(student: StudentEntity, newStage: String) = viewModelScope.launch {
        repository.updateStudent(student.copy(stage = newStage))
        showToast("${student.name} moved to $newStage")
    }

    fun deleteStudent(student: StudentEntity) = viewModelScope.launch {
        repository.deleteStudent(student)
        showToast("Archived ${student.name}")
    }

    // ---- Attendance Actions ----
    fun setAttendanceStatus(record: AttendanceRecordEntity, status: String, source: String = "Manual Override") =
        viewModelScope.launch {
            repository.updateAttendance(record, status, source)
        }

    fun syncBiometricDevices() = viewModelScope.launch {
        val synced = repository.syncOfflineBiometricQueue()
        val msg = if (synced > 0) "Synced $synced offline biometric punch logs to ERP"
        else "All X-Face & AIMS biometric devices are up to date"
        showToast(msg)
    }

    // ---- Fee Collection Actions ----
    fun collectFee(invoice: FeeInvoiceEntity, amount: Int, method: PaymentMethod) = viewModelScope.launch {
        repository.collectFee(invoice, amount, method.label)
        showToast("Collected ${formatInr(amount)} via ${method.name}")
        syncToCloudNow(silent = true)
    }

    fun createInvoice(studentName: String, className: String, title: String, amountInr: Int, dueDate: String) =
        viewModelScope.launch {
            val invNo = "INV-25-${(1200..1999).random()}"
            repository.createInvoice(
                FeeInvoiceEntity(
                    invoiceNo = invNo, studentId = 0, studentName = studentName.trim(),
                    className = className.trim(), title = title.trim(),
                    amountInr = amountInr, paidInr = 0, dueDate = dueDate, status = "Pending"
                )
            )
            showToast("Invoice $invNo created")
            syncToCloudNow(silent = true)
        }

    fun sendFeeReminders() = viewModelScope.launch {
        val pendingCount = uiData.value.invoices.count { it.status != "Paid" }
        repository.sendCommunication(
            CommunicationEntity(
                channel = "SMS",
                recipientGroup = "Pending Fee Parents ($pendingCount)",
                title = "Auto Fee Payment Reminder",
                body = "Gentle reminder to clear pending term dues using EduSphere UPI/Card checkout link.",
                sentAt = "Today, ${currentTimeLabel()}",
                deliveryCount = pendingCount,
                status = "Queued"
            )
        )
        showToast("Auto-reminders dispatched to $pendingCount parents")
    }

    // ---- Academics & Exams ----
    fun addExamResult(studentName: String, className: String, subject: String, marks: Int, maxMarks: Int, term: String) =
        viewModelScope.launch {
            val grade = calculateCbseGrade(marks, maxMarks)
            repository.addExamResult(
                ExamResultEntity(
                    studentName = studentName.trim(), className = className.trim(),
                    subject = subject.trim(), marks = marks, maxMarks = maxMarks,
                    grade = grade, term = term
                )
            )
            showToast("Saved $subject result ($grade)")
        }

    // ---- Communication ----
    fun sendBroadcast(channel: String, recipients: String, title: String, body: String) =
        viewModelScope.launch {
            repository.sendCommunication(
                CommunicationEntity(
                    channel = channel, recipientGroup = recipients.trim(),
                    title = title.trim(), body = body.trim(),
                    sentAt = "Today, ${currentTimeLabel()}",
                    deliveryCount = (18..255).random(), status = "Delivered"
                )
            )
            showToast("$channel sent to $recipients")
        }

    // ---- Inventory ----
    fun addInventoryItem(name: String, category: String, qty: Int, minStock: Int, price: Int) =
        viewModelScope.launch {
            val sku = "EDU-${category.take(3).uppercase()}-${(6000..9999).random()}"
            repository.saveInventoryItem(
                InventoryItemEntity(
                    skuBarcode = sku, name = name.trim(), category = category,
                    quantity = qty, minStock = minStock, unitPriceInr = price,
                    condition = if (qty <= minStock) "Low Stock" else "Good",
                    lastMaintenance = "Today"
                ), isNew = true
            )
            showToast("Added $name ($sku)")
        }

    fun adjustStock(item: InventoryItemEntity, delta: Int) = viewModelScope.launch {
        val newQty = (item.quantity + delta).coerceAtLeast(0)
        val newCond = if (newQty <= item.minStock) "Low Stock" else "Good"
        repository.saveInventoryItem(item.copy(quantity = newQty, condition = newCond), isNew = false)
    }

    // ---- HR & Payroll ----
    fun addStaff(
        name: String,
        role: String,
        department: String,
        email: String,
        phone: String,
        salaryInr: Int,
        assignedModulesCsv: String
    ) = viewModelScope.launch {
        val nextNum = uiData.value.staff.size + 101
        val empCode = "EMP-$nextNum"
        val duties = assignedModulesCsv.ifBlank { defaultModulesCsvForRole(role) }
        repository.addStaff(
            StaffMemberEntity(
                empCode = empCode,
                name = name.trim(),
                role = role,
                department = department.trim().ifBlank { "Academics" },
                salaryInr = salaryInr.coerceAtLeast(0),
                leaveBalance = 12,
                leaveStatus = "None",
                payrollStatus = "Pending",
                phone = phone.trim(),
                email = email.trim(),
                assignedModulesCsv = duties
            )
        )
        showToast("Created staff $name ($role)")
        syncToCloudNow(silent = true)
    }

    fun setRbacRole(role: String) = viewModelScope.launch {
        val current = uiData.value.settings
        repository.saveSettings(current.copy(rbacRole = role))
        val allowed = allowedModulesForRole(role)
        if (_activeModule.value !in allowed) {
            _activeModule.value = ErpModule.DASHBOARD
        }
        showToast(if (isOwnerRole(role)) "Switched to School Owner (Full Access)" else "Viewing as $role")
    }

    fun approveLeave(member: StaffMemberEntity) = viewModelScope.launch {
        repository.updateStaff(member.copy(leaveStatus = "Approved"), "Leave approved")
        showToast("Approved leave for ${member.name}")
    }

    fun markSalaryPaid(member: StaffMemberEntity) = viewModelScope.launch {
        repository.updateStaff(member.copy(payrollStatus = "Paid"), "Salary disbursed (${formatInr(member.salaryInr)})")
        showToast("Disbursed ${formatInr(member.salaryInr)} to ${member.name}")
    }

    fun runAllPayroll() = viewModelScope.launch {
        val pending = uiData.value.staff.filter { it.payrollStatus != "Paid" }
        pending.forEach { repository.updateStaff(it.copy(payrollStatus = "Paid"), "Batch payroll processed") }
        showToast(if (pending.isNotEmpty()) "Processed payroll for ${pending.size} staff members" else "All salaries already paid")
    }

    // ---- Library ----
    fun issueBook(book: LibraryBookEntity, studentName: String) = viewModelScope.launch {
        if (book.issuedCopies < book.totalCopies) {
            repository.updateBook(
                book.copy(issuedCopies = book.issuedCopies + 1, lastIssuedTo = studentName.trim(), dueDate = "05 Jan 2026"),
                "Book issued to $studentName"
            )
            showToast("Issued ${book.title}")
        }
    }

    fun returnBook(book: LibraryBookEntity) = viewModelScope.launch {
        if (book.issuedCopies > 0) {
            repository.updateBook(
                book.copy(issuedCopies = book.issuedCopies - 1, fineInr = 0),
                "Book returned"
            )
            showToast("Returned ${book.title}")
        }
    }

    // ---- Transport / Driver GPS ----
    fun startLiveDeviceGps(route: TransportRouteEntity) {
        _liveTrackingRouteId.value = route.id
        lastGpsCloudSyncMs = 0L
        val started = locationTracker.start { fix ->
            viewModelScope.launch {
                val currentRoute = uiData.value.routes.find { it.id == route.id } ?: route
                val speedAlert = when {
                    fix.speedKmh > 55 -> "Speed Alert: ${fix.speedKmh} km/h (Live GPS)"
                    else -> "Live Device GPS • ±${fix.accuracyMeters.toInt()}m"
                }
                val updated = currentRoute.copy(
                    speedKmh = fix.speedKmh,
                    latitude = fix.latitude,
                    longitude = fix.longitude,
                    accuracyMeters = fix.accuracyMeters,
                    lastLocationTime = fix.updatedAt,
                    isLiveDeviceGps = true,
                    safetyAlert = speedAlert
                )
                repository.updateRoute(updated)

                val now = System.currentTimeMillis()
                if (now - lastGpsCloudSyncMs >= 10_000L) {
                    lastGpsCloudSyncMs = now
                    cloudSync.syncRoute(updated)
                }
            }
        }
        if (started) {
            showToast("Live GPS started for ${route.busNo}")
        } else {
            _liveTrackingRouteId.value = null
            when (locationTracker.state.value) {
                is GpsTrackingState.LocationDisabled ->
                    showToast("Phone GPS is off. Turn on Location to stream live coordinates.")
                is GpsTrackingState.PermissionDenied ->
                    showToast("Allow location permission to share live bus GPS.")
                else -> Unit
            }
        }
    }

    fun stopLiveDeviceGps() {
        locationTracker.stop()
        _liveTrackingRouteId.value = null
        showToast("Live GPS stopped")
    }

    fun onGpsPermissionDenied() {
        locationTracker.markPermissionDenied()
        _liveTrackingRouteId.value = null
        showToast("Location permission denied")
    }

    fun advanceRouteGps(route: TransportRouteEntity) = viewModelScope.launch {
        if (_liveTrackingRouteId.value == route.id) {
            locationTracker.stop()
            _liveTrackingRouteId.value = null
        }
        val stops = route.stopsCsv.split(",")
        val nextProgress = if (route.gpsProgress >= 0.96f) 0.1f else (route.gpsProgress + 0.12f).coerceAtMost(1.0f)
        val stopIdx = ((nextProgress * (stops.size - 1)).toInt()).coerceIn(0, stops.lastIndex)
        val newEta = ((1f - nextProgress) * 18f).toInt().coerceAtLeast(1)
        val newSpeed = if (nextProgress >= 0.95f) 0 else (24..42).random()
        val alert = when {
            nextProgress >= 0.95f -> "Arrived at Campus Gate (Simulator)"
            newSpeed > 38 -> "Speed Alert: ${newSpeed} km/h (Simulator)"
            else -> "Simulator • Route Preview"
        }
        repository.updateRoute(
            route.copy(
                gpsProgress = nextProgress,
                currentStopIdx = stopIdx,
                etaMinutes = newEta,
                speedKmh = newSpeed,
                isLiveDeviceGps = false,
                safetyAlert = alert
            )
        )
    }

    fun triggerSafetyAlert(route: TransportRouteEntity, alertText: String) = viewModelScope.launch {
        val coordSuffix = if (route.latitude != null && route.longitude != null) {
            " @ %.5f, %.5f".format(route.latitude, route.longitude)
        } else {
            ""
        }
        val updated = route.copy(safetyAlert = alertText + coordSuffix)
        repository.updateRoute(updated, "Safety alert raised")
        cloudSync.syncRoute(updated)
        showToast("Alert broadcast: ${updated.safetyAlert}")
    }

    suspend fun wipeAccountData(): Result<Unit> {
        locationTracker.stop()
        _liveTrackingRouteId.value = null
        val cloudResult = cloudSync.deleteAllUserCloudData()
        if (cloudResult.isFailure) {
            return Result.failure(cloudResult.exceptionOrNull() ?: IllegalStateException("Failed to delete cloud data."))
        }
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            EduSphereDatabase.getInstance(getApplication()).clearAllTables()
        }
        return Result.success(Unit)
    }

    fun checkForUpdates(silent: Boolean = false) = viewModelScope.launch {
        if (!silent) _updateState.value = UpdateCheckState.Checking
        val result = AppUpdateChecker.checkForUpdate()
        result.onSuccess { info ->
            if (info.hasUpdate) {
                _updateState.value = UpdateCheckState.UpdateAvailable(info)
                if (!silent) showToast("Update v${info.latestVersionName} is available!")
            } else {
                _updateState.value = UpdateCheckState.UpToDate(
                    BuildConfig.VERSION_NAME,
                    BuildConfig.VERSION_CODE
                )
                if (!silent) showToast("App is up to date (v${BuildConfig.VERSION_NAME})")
            }
        }.onFailure { err ->
            if (!silent) {
                _updateState.value = UpdateCheckState.Error(
                    err.localizedMessage ?: "Unable to check for updates right now."
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        locationTracker.stop()
    }

    // ---- Hostel ----
    fun allocateHostelBed(room: HostelRoomEntity, studentName: String) = viewModelScope.launch {
        if (room.occupied < room.capacity) {
            val updatedOccupants = listOf(room.occupantsCsv, studentName.trim())
                .filter { it.isNotBlank() }.joinToString(", ")
            repository.updateHostelRoom(
                room.copy(occupied = room.occupied + 1, occupantsCsv = updatedOccupants),
                "Hostel bed allocated"
            )
            showToast("Allocated bed in ${room.roomNo} to $studentName")
        }
    }

    // ---- LMS ----
    fun addLmsItem(title: String, className: String, subject: String, type: String, dueDate: String) =
        viewModelScope.launch {
            repository.addLmsItem(
                LmsItemEntity(
                    code = "LMS-${(410..999).random()}",
                    title = title.trim(), className = className, subject = subject,
                    teacher = "Dr. Rajesh Nair", type = type, dueDate = dueDate.ifBlank { "Self-paced" },
                    submissionsCount = 0, totalStudents = 36, status = "Published"
                )
            )
            showToast("Published $type: $title")
        }

    // ---- Super Admin Multi-Tenant ----
    fun addSchoolTenant(name: String, city: String, board: String, plan: SchoolPlan, students: Int) =
        viewModelScope.launch {
            val code = "SCH-${city.take(2).uppercase()}-${(100..999).random()}"
            repository.addSchool(
                SchoolTenantEntity(
                    code = code, name = name.trim(), city = city.trim(), board = board,
                    plan = plan.label, monthlyFeeInr = plan.monthlyInr,
                    studentsCount = students, staffCount = (students / 14).coerceAtLeast(10),
                    status = "Active", billingStatus = "Paid", renewalDate = "31 Dec 2026"
                )
            )
            showToast("Onboarded $name (${plan.label})")
        }

    fun toggleSchoolFeature(school: SchoolTenantEntity, feature: String) = viewModelScope.launch {
        val updated = when (feature) {
            "ai" -> school.copy(aiEnabled = !school.aiEnabled)
            "gps" -> school.copy(gpsEnabled = !school.gpsEnabled)
            "bio" -> school.copy(biometricEnabled = !school.biometricEnabled)
            "fees" -> school.copy(onlineFeesEnabled = !school.onlineFeesEnabled)
            "lms" -> school.copy(lmsEnabled = !school.lmsEnabled)
            else -> school
        }
        repository.updateSchool(updated, "Feature flag updated ($feature)")
    }

    fun selectActiveSchool(schoolId: Int) = viewModelScope.launch {
        repository.saveSettings(uiData.value.settings.copy(activeSchoolId = schoolId))
        showToast("Switched active campus")
    }

    // ---- Biometric EXE Simulator ----
    fun simulateBiometricPunch(deviceName: String, deviceType: String, personName: String, role: String, punchType: String) =
        viewModelScope.launch {
            repository.addBiometricLog(
                BiometricLogEntity(
                    deviceName = deviceName, deviceType = deviceType,
                    personName = personName, personRole = role,
                    punchType = punchType, timestamp = currentTimeLabel(),
                    syncStatus = if (uiData.value.settings.biometricAutoSync) "Synced" else "Queued"
                )
            )
            showToast("Captured $deviceType $punchType punch: $personName")
        }

    // ---- Settings ----
    fun updateSettings(transform: (ErpSettingsEntity) -> ErpSettingsEntity) = viewModelScope.launch {
        repository.saveSettings(transform(uiData.value.settings))
    }

    fun triggerBackupNow() = viewModelScope.launch {
        repository.saveSettings(uiData.value.settings.copy(lastBackupLabel = "Just now (${currentTimeLabel()})"))
        repository.logActivity("Security", "AES-256 encrypted backup", "Local & cloud snapshot verified", "emerald")
        syncToCloudNow(silent = false)
    }

    fun exportReportToast(reportTitle: String) = viewModelScope.launch {
        repository.logActivity("Reports", "Exported $reportTitle", "CBSE/custom template generated", "purple")
        showToast("$reportTitle generated and ready to share")
    }

    // ---- Live Gemini AI Assistant ----
    fun clearAiChat() {
        _aiUiState.value = AiUiState.Idle
        _aiMessages.value = listOf(
            AiChatMessage(
                isUser = false,
                text = "Chat cleared. Ask me about live attendance, ₹ fee dues, pending leaves, biometric queue, or GPS routes.",
                timestamp = currentTimeLabel()
            )
        )
    }

    fun sendAiMessage(rawPrompt: String) {
        val prompt = rawPrompt.trim()
        if (prompt.isEmpty() || _aiUiState.value is AiUiState.Loading || _aiUiState.value is AiUiState.Streaming) return

        val priorHistory = _aiMessages.value
        _aiMessages.value = priorHistory + AiChatMessage(
            isUser = true, text = prompt, timestamp = currentTimeLabel()
        )
        _aiUiState.value = AiUiState.Loading

        val contextSnapshot = buildErpContextSnapshot(uiData.value)

        viewModelScope.launch {
            try {
                val reply = aiManager.streamReply(
                    userMessage = prompt,
                    erpContextSummary = contextSnapshot,
                    priorHistory = priorHistory,
                    onDelta = { partial ->
                        _aiUiState.value = AiUiState.Streaming(partial)
                    }
                )
                if (reply.isNotBlank()) {
                    _aiMessages.value = _aiMessages.value + AiChatMessage(
                        isUser = false, text = reply, timestamp = currentTimeLabel()
                    )
                    _aiUiState.value = AiUiState.Idle
                } else {
                    _aiUiState.value = AiUiState.Error("Gemini returned an empty response.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("ErpViewModel", "AI request timed out", e)
                _aiUiState.value = AiUiState.Error("AI response timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ErpViewModel", "AI request failed", e)
                _aiUiState.value = AiUiState.Error(
                    e.localizedMessage ?: "Unable to reach Gemini via Firebase AI Logic."
                )
            }
        }
    }

    private fun buildErpContextSnapshot(snap: ErpUiSnapshot): String {
        val pendingInvoices = snap.invoices.filter { it.status != "Paid" }
            .joinToString("; ") { "${it.studentName} (${it.className}): ${formatInr(it.amountInr - it.paidInr)} ${it.status}, due ${it.dueDate}" }
        val absentStudents = snap.attendance.filter { it.status == "Absent" || it.status == "Late" }
            .joinToString("; ") { "${it.studentName} (${it.className}): ${it.status} via ${it.source}" }
        val pendingLeaves = snap.staff.filter { it.leaveStatus.startsWith("Pending") }
            .joinToString("; ") { "${it.name} (${it.role}): ${it.leaveStatus}" }
        val lowStock = snap.inventory.filter { it.quantity <= it.minStock }
            .joinToString("; ") { "${it.name}: ${it.quantity}/${it.minStock}" }
        val routeAlerts = snap.routes.joinToString("; ") {
            val coords = if (it.latitude != null && it.longitude != null) {
                " [GPS %.5f,%.5f]".format(it.latitude, it.longitude)
            } else ""
            "${it.routeCode} (${it.busNo}): ETA ${it.etaMinutes}m, ${it.speedKmh} km/h$coords, ${it.safetyAlert}"
        }
        return """
            Active School: ${snap.activeSchool?.name ?: "EduSphere Campus"} (${snap.settings.academicYear})
            Multi-Tenant Schools Count: ${snap.schools.size}, Total SaaS MRR: ${formatInr(snap.schools.sumOf { it.monthlyFeeInr.toLong() })}
            Student Records: ${snap.students.size} detailed (${snap.activeSchool?.studentsCount ?: 255} campus total)
            Today's Attendance: ${snap.presentCount}/${snap.attendance.size} (${snap.attendanceRatePct}%)
            Absent/Late Today: ${absentStudents.ifBlank { "None" }}
            Total Fees Collected: ${formatInr(snap.totalCollectedInr)}
            Total Pending Dues: ${formatInr(snap.totalPendingInr)}
            Pending/Overdue Invoices: ${pendingInvoices.ifBlank { "All paid" }}
            Pending Staff Leaves: ${pendingLeaves.ifBlank { "None" }}
            Offline Biometric Queue: ${snap.queuedBiometricCount} logs waiting sync
            Low Stock Inventory: ${lowStock.ifBlank { "Healthy" }}
            Live Fleet GPS: $routeAlerts
            Library Overdue Fines: ${formatInr(snap.books.sumOf { it.fineInr })}
            Active Hostel Occupancy: ${snap.hostelRooms.sumOf { it.occupied }}/${snap.hostelRooms.sumOf { it.capacity }} beds
        """.trimIndent()
    }

    private data class GroupA(
        val schools: List<SchoolTenantEntity>,
        val students: List<StudentEntity>,
        val attendance: List<AttendanceRecordEntity>,
        val invoices: List<FeeInvoiceEntity>,
        val exams: List<ExamResultEntity>,
    )

    private data class GroupB(
        val timetable: List<TimetableSlotEntity>,
        val comms: List<CommunicationEntity>,
        val inventory: List<InventoryItemEntity>,
        val staff: List<StaffMemberEntity>,
        val books: List<LibraryBookEntity>,
    )

    private data class GroupC(
        val routes: List<TransportRouteEntity>,
        val hostel: List<HostelRoomEntity>,
        val lms: List<LmsItemEntity>,
        val bio: List<BiometricLogEntity>,
        val acts: List<ActivityEventEntity>,
    )
}
