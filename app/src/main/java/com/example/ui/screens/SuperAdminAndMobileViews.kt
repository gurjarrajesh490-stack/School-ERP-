package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.formatInr
import com.example.data.ErpModule
import com.example.data.SchoolPlan
import com.example.data.SchoolTenantEntity
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.ErpUiSnapshot

@Composable
fun SuperAdminScreen(
    snapshot: ErpUiSnapshot,
    onAddSchool: (name: String, city: String, board: String, plan: SchoolPlan, students: Int) -> Unit,
    onToggleFeature: (SchoolTenantEntity, String) -> Unit,
    onSwitchActiveCampus: (Int) -> Unit,
) {
    var showAddSchool by remember { mutableStateOf(false) }
    val mrr = snapshot.schools.sumOf { it.monthlyFeeInr.toLong() }
    val totalStudents = snapshot.schools.sumOf { it.studentsCount }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(Indigo950, Purple700)))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge("MULTI-TENANT SAAS • UNLIMITED SCHOOLS", Teal400.copy(alpha = 0.25f), Teal400)
                    Text("Super Admin Panel", style = MaterialTheme.typography.headlineMedium, color = PureWhite)
                    Text("Manage tenant schools, plans, INR billing, usage analytics & live feature flags.", style = MaterialTheme.typography.bodySmall, color = Indigo100)
                    Spacer(Modifier.height(6.dp))
                    Button(
                        onClick = { showAddSchool = true },
                        colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = Indigo950),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("onboard_school_btn")
                    ) {
                        Icon(Icons.Rounded.AddBusiness, contentDescription = "Onboard School", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Onboard School")
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("Monthly MRR", formatInr(mrr), "${snapshot.schools.size} Tenants", Icons.Rounded.CurrencyRupee, EduTheme.colors.successBg, EduTheme.colors.successFg, Modifier.weight(1f), useMono = true)
                KpiCard("Annual ARR", formatInr(mrr * 12), "SaaS Run-Rate", Icons.Rounded.TrendingUp, EduTheme.colors.indigoBg, EduTheme.colors.indigoFg, Modifier.weight(1f), useMono = true)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("Total Learners", "$totalStudents", "Across India", Icons.Rounded.School, EduTheme.colors.purpleBg, EduTheme.colors.purpleFg, Modifier.weight(1f))
                KpiCard("Total Staff", "${snapshot.schools.sumOf { it.staffCount }}", "99.98% Uptime", Icons.Rounded.Groups, EduTheme.colors.tealBg, EduTheme.colors.tealFg, Modifier.weight(1f))
            }
        }

        item {
            SectionHeader("Subscription Plans", subtitle = "No hidden royalties • Cloud isolated tenants")
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SchoolPlan.entries.forEach { plan ->
                    ErpCard(modifier = Modifier.weight(1f), contentPadding = 10.dp) {
                        Text(plan.label, style = MaterialTheme.typography.titleSmall, color = EduTheme.colors.indigoFg)
                        Text(formatInr(plan.monthlyInr), style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily))
                        Text("/mo • ${plan.maxStudentsLabel}", style = MaterialTheme.typography.labelSmall, color = EduTheme.colors.mutedText)
                    }
                }
            }
        }

        item { SectionHeader("Tenant Schools & Feature Toggles", subtitle = "Toggle live modules per campus") }

        items(snapshot.schools, key = { it.id }) { school ->
            val isActiveCampus = school.id == snapshot.settings.activeSchoolId
            val (sBg, sFg) = BadgeColorsForStatus(school.status)
            ErpCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(school.name, style = MaterialTheme.typography.titleMedium)
                        Text("${school.code} • ${school.city} • ${school.board}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily), color = EduTheme.colors.mutedText)
                        Text("${school.plan} • ${formatInr(school.monthlyFeeInr)}/mo • ${school.studentsCount} students", style = MaterialTheme.typography.bodySmall)
                    }
                    StatusBadge(school.status, sBg, sFg)
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = school.aiEnabled, onClick = { onToggleFeature(school, "ai") }, label = { Text("AI") }, modifier = Modifier.heightIn(min = 48.dp))
                    FilterChip(selected = school.gpsEnabled, onClick = { onToggleFeature(school, "gps") }, label = { Text("GPS") }, modifier = Modifier.heightIn(min = 48.dp))
                    FilterChip(selected = school.biometricEnabled, onClick = { onToggleFeature(school, "bio") }, label = { Text("Bio") }, modifier = Modifier.heightIn(min = 48.dp))
                    FilterChip(selected = school.lmsEnabled, onClick = { onToggleFeature(school, "lms") }, label = { Text("LMS") }, modifier = Modifier.heightIn(min = 48.dp))
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Billing: ${school.billingStatus} • Renews ${school.renewalDate}", style = MaterialTheme.typography.labelSmall, color = EduTheme.colors.mutedText)
                    if (isActiveCampus) {
                        StatusBadge("Active Campus", EduTheme.colors.tealBg, EduTheme.colors.tealFg)
                    } else {
                        TextButton(onClick = { onSwitchActiveCampus(school.id) }) {
                            Text("Set Active")
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showAddSchool) {
        var name by remember { mutableStateOf("") }
        var city by remember { mutableStateOf("Hyderabad") }
        var board by remember { mutableStateOf("CBSE") }
        var students by remember { mutableStateOf("650") }
        var plan by remember { mutableStateOf(SchoolPlan.GROWTH) }

        AlertDialog(
            onDismissRequest = { showAddSchool = false },
            title = { Text("Onboard New School Tenant") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("School Name*") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = board, onValueChange = { board = it }, label = { Text("Board") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("CBSE", "NCERT", "ICSE", "State Board", "Other").forEach { b ->
                            FilterChip(
                                selected = board.equals(b, ignoreCase = true),
                                onClick = { board = b },
                                label = { Text(b) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                    OutlinedTextField(value = students, onValueChange = { students = it.filter(Char::isDigit) }, label = { Text("Student Capacity") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SchoolPlan.entries.forEach { p ->
                            FilterChip(selected = plan == p, onClick = { plan = p }, label = { Text(p.label) }, modifier = Modifier.heightIn(min = 48.dp))
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onAddSchool(name, city, board, plan, students.toIntOrNull() ?: 500)
                            showAddSchool = false
                        }
                    },
                    enabled = name.isNotBlank()
                ) { Text("Provision Tenant") }
            },
            dismissButton = { TextButton(onClick = { showAddSchool = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun ParentStudentMobilePreview(
    snapshot: ErpUiSnapshot,
    onJumpModule: (ErpModule) -> Unit,
    onOpenAi: () -> Unit,
) {
    val student = snapshot.students.firstOrNull()
    val pendingFee = snapshot.invoices.firstOrNull { it.status != "Paid" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                StatusBadge("MOBILE APP PREVIEW • 13 MODULES", EduTheme.colors.successBg, EduTheme.colors.successFg)
                Spacer(Modifier.height(4.dp))
                Text("Parent & Student App", style = MaterialTheme.typography.headlineSmall)
            }
        }
        item {
            MobilePhoneFrame(title = "EduSphere Parent", accentColor = Emerald500) {
                // Header card inside phone
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.horizontalGradient(listOf(Teal600, Emerald600)))
                        .padding(14.dp)
                ) {
                    Column {
                        Text("Namaste, ${student?.guardianName ?: "Rajesh Sharma"}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = PureWhite)
                        Text("${student?.name ?: "Aarav Sharma"} • ${student?.className ?: "Class 10"}-${student?.section ?: "A"}", style = MaterialTheme.typography.bodySmall, color = Teal100)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatusBadge("Attn: ${student?.attendancePercent ?: 96}%", PureWhite.copy(alpha = 0.22f), PureWhite)
                            StatusBadge("Bus: ETA ${snapshot.routes.firstOrNull()?.etaMinutes ?: 5}m", PureWhite.copy(alpha = 0.22f), PureWhite)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))

                // Fee Alert inside phone
                pendingFee?.let { inv ->
                    ErpCard(containerColor = EduTheme.colors.warningBg, contentPadding = 10.dp, onClick = { onJumpModule(ErpModule.FEES) }) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Fee Due: ${formatInr(inv.amountInr - inv.paidInr)}", style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily), color = EduTheme.colors.warningFg)
                                Text("${inv.title} • Tap to Pay UPI", style = MaterialTheme.typography.labelSmall, color = EduTheme.colors.warningFg)
                            }
                            Icon(Icons.Rounded.ChevronRight, contentDescription = "Pay Fee", tint = EduTheme.colors.warningFg)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }

                // 13 Module Grid
                Text("13 Connected Modules", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                val modules = listOf(
                    Triple("Attendance", Icons.Rounded.FactCheck, ErpModule.ATTENDANCE),
                    Triple("Homework", Icons.Rounded.Assignment, ErpModule.LMS),
                    Triple("Timetable", Icons.Rounded.CalendarMonth, ErpModule.ACADEMICS),
                    Triple("Fees UPI", Icons.Rounded.CurrencyRupee, ErpModule.FEES),
                    Triple("Reports", Icons.Rounded.WorkspacePremium, ErpModule.REPORTS),
                    Triple("Chat", Icons.Rounded.Forum, ErpModule.COMMUNICATION),
                    Triple("Bus GPS", Icons.Rounded.DirectionsBus, ErpModule.TRANSPORT),
                    Triple("Library", Icons.Rounded.LocalLibrary, ErpModule.LIBRARY),
                    Triple("Hostel", Icons.Rounded.Apartment, ErpModule.HOSTEL),
                    Triple("Exams", Icons.Rounded.Quiz, ErpModule.ACADEMICS),
                    Triple("Notices", Icons.Rounded.Notifications, ErpModule.COMMUNICATION),
                    Triple("Leave", Icons.Rounded.EventBusy, ErpModule.ATTENDANCE),
                )
                modules.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(bottom = 6.dp)) {
                        row.forEach { (label, icon, dest) ->
                            QuickAccessTile(
                                label = label,
                                icon = icon,
                                bg = EduTheme.colors.tealBg,
                                fg = EduTheme.colors.tealFg,
                                onClick = { onJumpModule(dest) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                QuickAccessTile(
                    label = "13. Ask AI Tutor & School Assistant",
                    icon = Icons.Rounded.AutoAwesome,
                    bg = EduTheme.colors.purpleBg,
                    fg = EduTheme.colors.purpleFg,
                    onClick = onOpenAi,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun StaffAdminMobilePreview(
    snapshot: ErpUiSnapshot,
    onJumpModule: (ErpModule) -> Unit,
    onApproveFirstLeave: () -> Unit,
) {
    val staff = snapshot.staff.firstOrNull()
    val pendingLeave = snapshot.staff.firstOrNull { it.leaveStatus.startsWith("Pending") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                StatusBadge("MOBILE APP PREVIEW • 16 MODULES", EduTheme.colors.indigoBg, EduTheme.colors.indigoFg)
                Spacer(Modifier.height(4.dp))
                Text("Staff & Admin App", style = MaterialTheme.typography.headlineSmall)
            }
        }
        item {
            MobilePhoneFrame(title = "EduSphere Staff", accentColor = Indigo500) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.horizontalGradient(listOf(Indigo950, Indigo600)))
                        .padding(14.dp)
                ) {
                    Column {
                        Text(staff?.name ?: "Dr. Rajesh Nair", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = PureWhite)
                        Text("${staff?.role ?: "Principal"} • ${snapshot.settings.rbacRole}", style = MaterialTheme.typography.bodySmall, color = Indigo100)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusBadge("${snapshot.presentCount} Present", PureWhite.copy(alpha = 0.2f), PureWhite)
                            StatusBadge("${snapshot.pendingLeaveCount} Leaves Pending", Amber500.copy(alpha = 0.35f), PureWhite)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))

                pendingLeave?.let { p ->
                    ErpCard(containerColor = EduTheme.colors.indigoBg, contentPadding = 10.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Leave Request: ${p.name}", style = MaterialTheme.typography.labelLarge, color = EduTheme.colors.indigoFg)
                                Text("${p.role} • ${p.leaveStatus}", style = MaterialTheme.typography.labelSmall, color = EduTheme.colors.indigoFg)
                            }
                            Button(onClick = onApproveFirstLeave, modifier = Modifier.heightIn(min = 48.dp)) {
                                Text("Approve")
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }

                Text("16 Staff & Admin Modules", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                val modules = listOf(
                    Triple("Mark Attn", Icons.Rounded.FactCheck, ErpModule.ATTENDANCE),
                    Triple("Gradebook", Icons.Rounded.Grading, ErpModule.ACADEMICS),
                    Triple("Leaves", Icons.Rounded.EventAvailable, ErpModule.HR_PAYROLL),
                    Triple("Timetable", Icons.Rounded.CalendarMonth, ErpModule.ACADEMICS),
                    Triple("Notices", Icons.Rounded.Campaign, ErpModule.COMMUNICATION),
                    Triple("Payroll", Icons.Rounded.AccountBalanceWallet, ErpModule.HR_PAYROLL),
                    Triple("Students", Icons.Rounded.School, ErpModule.STUDENTS),
                    Triple("Fees", Icons.Rounded.CurrencyRupee, ErpModule.FEES),
                    Triple("Library", Icons.Rounded.LocalLibrary, ErpModule.LIBRARY),
                    Triple("Inventory", Icons.Rounded.Inventory2, ErpModule.INVENTORY),
                    Triple("Transport", Icons.Rounded.DirectionsBus, ErpModule.TRANSPORT),
                    Triple("Hostel", Icons.Rounded.Apartment, ErpModule.HOSTEL),
                    Triple("LMS", Icons.Rounded.LaptopChromebook, ErpModule.LMS),
                    Triple("Exams", Icons.Rounded.Quiz, ErpModule.ACADEMICS),
                    Triple("CBSE Certs", Icons.Rounded.WorkspacePremium, ErpModule.REPORTS),
                    Triple("Settings", Icons.Rounded.Settings, ErpModule.SETTINGS),
                )
                modules.chunked(4).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.padding(bottom = 5.dp)) {
                        row.forEach { (label, icon, dest) ->
                            QuickAccessTile(
                                label = label,
                                icon = icon,
                                bg = EduTheme.colors.indigoBg,
                                fg = EduTheme.colors.indigoFg,
                                onClick = { onJumpModule(dest) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}
