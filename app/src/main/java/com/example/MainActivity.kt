package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.configureAppCheck
import com.example.data.EcosystemRole
import com.example.data.ErpModule
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.EduSphereTheme
import com.example.viewmodel.ErpViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI / ViewModels / AI calls
        configureAppCheck(this, intent)

        // STEP 2: Enable Edge-to-Edge layout
        enableEdgeToEdge()

        setContent {
            EduSphereAuthGate()
        }
    }
}

@Composable
private fun EduSphereAuthGate() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (currentUser == null) {
        EduSphereTheme(darkTheme = false) {
            AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
        }
    } else {
        val uid = currentUser!!.uid
        val email = currentUser!!.email
        key(uid) {
            EduSphereRootApp(
                uid = uid,
                userEmail = email,
                onSignOut = {
                    signOutUser(credentialManager, scope) {
                        currentUser = null
                    }
                },
                onDeleteAuthUser = {
                    deleteFirebaseAccount(credentialManager).also { res ->
                        if (res.isSuccess) currentUser = null
                    }
                }
            )
        }
    }
}

@Composable
private fun EduSphereRootApp(
    uid: String,
    userEmail: String?,
    onSignOut: () -> Unit,
    onDeleteAuthUser: suspend () -> Result<Unit>,
    vm: ErpViewModel = viewModel(key = uid)
) {
    val snapshot by vm.uiData.collectAsStateWithLifecycle()
    val cloudSyncState by vm.cloudSyncState.collectAsStateWithLifecycle()
    val updateState by vm.updateState.collectAsStateWithLifecycle()
    val gpsState by vm.gpsState.collectAsStateWithLifecycle()
    val liveTrackingRouteId by vm.liveTrackingRouteId.collectAsStateWithLifecycle()
    val activeRole by vm.activeRole.collectAsStateWithLifecycle()
    val activeModule by vm.activeModule.collectAsStateWithLifecycle()
    val sidebarCollapsed by vm.sidebarCollapsed.collectAsStateWithLifecycle()
    val aiDrawerOpen by vm.aiDrawerOpen.collectAsStateWithLifecycle()
    val aiMessages by vm.aiMessages.collectAsStateWithLifecycle()
    val aiState by vm.aiUiState.collectAsStateWithLifecycle()
    val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var showQuickAddStudent by remember { mutableStateOf(false) }

    // Mirror ERP snapshot to school-erp-28909 Firestore on initial sign-in and check for newer release
    LaunchedEffect(uid) {
        vm.syncToCloudNow(silent = true)
        vm.checkForUpdates(silent = true)
    }

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearToast()
        }
    }

    BackHandler(enabled = aiDrawerOpen || activeRole != EcosystemRole.SCHOOL_PORTAL || activeModule != ErpModule.DASHBOARD) {
        when {
            aiDrawerOpen -> vm.setAiDrawerOpen(false)
            activeRole != EcosystemRole.SCHOOL_PORTAL -> vm.selectRole(EcosystemRole.SCHOOL_PORTAL)
            activeModule != ErpModule.DASHBOARD -> vm.selectModule(ErpModule.DASHBOARD)
        }
    }

    val layoutDir = if (snapshot.settings.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    EduSphereTheme(darkTheme = snapshot.settings.darkMode) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideScreen = maxWidth >= 840.dp

                val mainContent: @Composable () -> Unit = {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        topBar = {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                EcosystemRoleBar(
                                    activeRole = activeRole,
                                    onSelectRole = { vm.selectRole(it) }
                                )
                                EduTopBar(
                                    title = if (activeRole == EcosystemRole.SCHOOL_PORTAL) {
                                        activeModule.label
                                    } else {
                                        activeRole.fullTitle
                                    },
                                    subtitle = "${snapshot.activeSchool?.name ?: "EduSphere Campus"} • AY ${snapshot.settings.academicYear}",
                                    queuedBioCount = snapshot.queuedBiometricCount,
                                    showMenuButton = activeRole == EcosystemRole.SCHOOL_PORTAL,
                                    onMenuClick = {
                                        if (isWideScreen) {
                                            vm.toggleSidebarCollapsed()
                                        } else {
                                            scope.launch { drawerState.open() }
                                        }
                                    },
                                    onAiClick = { vm.setAiDrawerOpen(true) }
                                )
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            when (activeRole) {
                                EcosystemRole.SUPER_ADMIN -> SuperAdminScreen(
                                    snapshot = snapshot,
                                    onAddSchool = vm::addSchoolTenant,
                                    onToggleFeature = vm::toggleSchoolFeature,
                                    onSwitchActiveCampus = vm::selectActiveCampusSafe
                                )
                                EcosystemRole.PARENT_STUDENT -> ParentStudentMobilePreview(
                                    snapshot = snapshot,
                                    onJumpModule = { vm.selectModule(it) },
                                    onOpenAi = { vm.setAiDrawerOpen(true) }
                                )
                                EcosystemRole.STAFF_ADMIN -> StaffAdminMobilePreview(
                                    snapshot = snapshot,
                                    onJumpModule = { vm.selectModule(it) },
                                    onApproveFirstLeave = {
                                        snapshot.staff.firstOrNull { it.leaveStatus.startsWith("Pending") }?.let {
                                            vm.approveLeave(it)
                                        }
                                    }
                                )
                                EcosystemRole.DRIVER_GPS -> DriverGpsScreen(
                                    routes = snapshot.routes,
                                    gpsState = gpsState,
                                    liveTrackingRouteId = liveTrackingRouteId,
                                    onStartLiveGps = vm::startLiveDeviceGps,
                                    onStopLiveGps = vm::stopLiveDeviceGps,
                                    onGpsPermissionDenied = vm::onGpsPermissionDenied,
                                    onAdvanceGps = vm::advanceRouteGps,
                                    onTriggerAlert = vm::triggerSafetyAlert
                                )
                                EcosystemRole.BIOMETRIC_EXE -> BiometricExeSimulatorScreen(
                                    logs = snapshot.biometricLogs,
                                    autoSyncEnabled = snapshot.settings.biometricAutoSync,
                                    onSimulatePunch = vm::simulateBiometricPunch,
                                    onPushQueue = vm::syncBiometricDevices
                                )
                                EcosystemRole.SCHOOL_PORTAL -> when (activeModule) {
                                    ErpModule.DASHBOARD -> DashboardScreen(
                                        snapshot = snapshot,
                                        userEmail = userEmail,
                                        cloudSyncState = cloudSyncState,
                                        updateState = updateState,
                                        onSyncCloudNow = { vm.syncToCloudNow(silent = false) },
                                        onNavigateModule = vm::selectModule,
                                        onOpenAi = { vm.setAiDrawerOpen(true) },
                                        onQuickAddStudent = { showQuickAddStudent = true },
                                        onSyncBiometric = vm::syncBiometricDevices,
                                        onSwitchToOwner = { vm.setRbacRole("School Owner") }
                                    )
                                    ErpModule.STUDENTS -> StudentsScreen(
                                        students = snapshot.students,
                                        onAddStudentClick = { showQuickAddStudent = true },
                                        onPromoteStudent = vm::updateStudentStage,
                                        onDeleteStudent = vm::deleteStudent
                                    )
                                    ErpModule.ACADEMICS -> AcademicsScreen(
                                        exams = snapshot.exams,
                                        timetable = snapshot.timetable,
                                        onAddExamResult = vm::addExamResult
                                    )
                                    ErpModule.ATTENDANCE -> AttendanceScreen(
                                        records = snapshot.attendance,
                                        queuedBioCount = snapshot.queuedBiometricCount,
                                        onUpdateStatus = { rec, st -> vm.setAttendanceStatus(rec, st) },
                                        onSyncBiometrics = vm::syncBiometricDevices
                                    )
                                    ErpModule.FEES -> FeesScreen(
                                        schoolName = snapshot.activeSchool?.name ?: "School Management",
                                        invoices = snapshot.invoices,
                                        onCollectFee = vm::collectFee,
                                        onCreateInvoice = vm::createInvoice,
                                        onSendReminders = vm::sendFeeReminders
                                    )
                                    ErpModule.COMMUNICATION -> CommunicationScreen(
                                        messages = snapshot.communications,
                                        onSendBroadcast = vm::sendBroadcast
                                    )
                                    ErpModule.INVENTORY -> InventoryScreen(
                                        items = snapshot.inventory,
                                        onAddItem = vm::addInventoryItem,
                                        onAdjustStock = vm::adjustStock
                                    )
                                    ErpModule.HR_PAYROLL -> HrPayrollScreen(
                                        schoolName = snapshot.activeSchool?.name ?: "School Management",
                                        activeRbacRole = snapshot.settings.rbacRole,
                                        staff = snapshot.staff,
                                        onAddStaff = vm::addStaff,
                                        onSwitchRoleView = vm::setRbacRole,
                                        onApproveLeave = vm::approveLeave,
                                        onPaySalary = vm::markSalaryPaid,
                                        onRunAllPayroll = vm::runAllPayroll
                                    )
                                    ErpModule.LIBRARY -> LibraryScreen(
                                        books = snapshot.books,
                                        onIssueBook = vm::issueBook,
                                        onReturnBook = vm::returnBook
                                    )
                                    ErpModule.TRANSPORT -> TransportScreen(
                                        routes = snapshot.routes,
                                        onAdvanceGps = vm::advanceRouteGps,
                                        onOpenDriverApp = { vm.selectRole(EcosystemRole.DRIVER_GPS) }
                                    )
                                    ErpModule.HOSTEL -> HostelScreen(
                                        rooms = snapshot.hostelRooms,
                                        onAllocateBed = vm::allocateHostelBed
                                    )
                                    ErpModule.LMS -> LmsScreen(
                                        items = snapshot.lmsItems,
                                        onAddLmsItem = vm::addLmsItem
                                    )
                                    ErpModule.REPORTS -> ReportsScreen(
                                        snapshot = snapshot,
                                        onExportReport = vm::exportReportToast
                                    )
                                    ErpModule.SETTINGS -> SettingsScreen(
                                        settings = snapshot.settings,
                                        userEmail = userEmail,
                                        cloudSyncState = cloudSyncState,
                                        updateState = updateState,
                                        onCheckUpdates = { vm.checkForUpdates(silent = false) },
                                        onSyncCloudNow = { vm.syncToCloudNow(silent = false) },
                                        onSignOut = onSignOut,
                                        onDeleteAccount = { onDone ->
                                            scope.launch {
                                                val wipe = vm.wipeAccountData()
                                                if (wipe.isFailure) {
                                                    onDone(wipe)
                                                } else {
                                                    onDone(onDeleteAuthUser())
                                                }
                                            }
                                        },
                                        onUpdateSettings = vm::updateSettings,
                                        onBackupNow = vm::triggerBackupNow
                                    )
                                }
                            }
                        }
                    }
                }

                val allowedModules = remember(snapshot.settings.rbacRole) {
                    com.example.data.allowedModulesForRole(snapshot.settings.rbacRole)
                }
                if (isWideScreen && activeRole == EcosystemRole.SCHOOL_PORTAL) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        SidebarDrawerContent(
                            activeModule = activeModule,
                            schoolName = snapshot.activeSchool?.name ?: "School Management",
                            academicYear = snapshot.settings.academicYear,
                            activeRoleLabel = snapshot.settings.rbacRole,
                            allowedModules = allowedModules,
                            collapsed = sidebarCollapsed,
                            onSelectModule = vm::selectModule,
                            onOpenAi = { vm.setAiDrawerOpen(true) },
                            onToggleCollapse = vm::toggleSidebarCollapsed
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            mainContent()
                        }
                    }
                } else {
                    ModalNavigationDrawer(
                        drawerState = drawerState,
                        gesturesEnabled = activeRole == EcosystemRole.SCHOOL_PORTAL,
                        drawerContent = {
                            SidebarDrawerContent(
                                activeModule = activeModule,
                                schoolName = snapshot.activeSchool?.name ?: "School Management",
                                academicYear = snapshot.settings.academicYear,
                                activeRoleLabel = snapshot.settings.rbacRole,
                                allowedModules = allowedModules,
                                collapsed = false,
                                onSelectModule = { mod ->
                                    vm.selectModule(mod)
                                    scope.launch { drawerState.close() }
                                },
                                onOpenAi = {
                                    scope.launch { drawerState.close() }
                                    vm.setAiDrawerOpen(true)
                                }
                            )
                        }
                    ) {
                        mainContent()
                    }
                }
            }

            if (aiDrawerOpen) {
                AiAssistantDrawerSheet(
                    snapshot = snapshot,
                    messages = aiMessages,
                    aiState = aiState,
                    onSendPrompt = vm::sendAiMessage,
                    onClearChat = vm::clearAiChat,
                    onDismiss = { vm.setAiDrawerOpen(false) }
                )
            }

            if (showQuickAddStudent) {
                AddStudentDialog(
                    onDismiss = { showQuickAddStudent = false },
                    onSave = { name, cls, sec, guard, phone, house, fee, stage ->
                        vm.addStudent(name, cls, sec, guard, phone, house, fee, stage)
                        showQuickAddStudent = false
                    }
                )
            }
        }
    }
}

private fun ErpViewModel.selectActiveCampusSafe(schoolId: Int) = selectActiveSchool(schoolId)
