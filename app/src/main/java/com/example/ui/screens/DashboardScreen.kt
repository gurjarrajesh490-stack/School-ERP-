package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.core.AppUpdateChecker
import com.example.core.UpdateCheckState
import com.example.core.currentGreeting
import com.example.core.formatInr
import com.example.data.ActivityEventEntity
import com.example.data.CloudSyncState
import com.example.data.ErpModule
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.ErpUiSnapshot

@Composable
fun DashboardScreen(
    snapshot: ErpUiSnapshot,
    userEmail: String?,
    cloudSyncState: CloudSyncState,
    updateState: UpdateCheckState,
    onSyncCloudNow: () -> Unit,
    onNavigateModule: (ErpModule) -> Unit,
    onOpenAi: () -> Unit,
    onQuickAddStudent: () -> Unit,
    onSyncBiometric: () -> Unit,
    onSwitchToOwner: () -> Unit,
) {
    val context = LocalContext.current
    val activeSchool = snapshot.activeSchool
    val totalCollected = snapshot.totalCollectedInr
    val totalBilled = (totalCollected + snapshot.totalPendingInr).coerceAtLeast(1L)
    val collectedFraction = totalCollected.toFloat() / totalBilled.toFloat()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Greeting Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(Indigo950, Indigo700, Teal600)))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(
                            text = "AY ${snapshot.settings.academicYear}",
                            bg = PureWhite.copy(alpha = 0.16f),
                            fg = PureWhite
                        )
                        StatusBadge(
                            text = activeSchool?.board ?: "CBSE • NCERT",
                            bg = Teal400.copy(alpha = 0.25f),
                            fg = Teal400
                        )
                    }
                    Text(
                        text = "${currentGreeting()}, ${activeSchool?.name ?: "School Management"}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite
                    )
                    val (backupText, backupIcon, backupColor) = when (cloudSyncState) {
                        is CloudSyncState.Syncing -> Triple("Real time backup syncing…", Icons.Rounded.Sync, Color(0xFFFCD34D))
                        is CloudSyncState.Synced -> Triple("Backup synced • ${cloudSyncState.docCount} records", Icons.Rounded.CloudDone, Teal400)
                        is CloudSyncState.Error -> Triple("Backup retry needed • Tap to sync", Icons.Rounded.CloudOff, Color(0xFFFCA5A5))
                        CloudSyncState.Idle -> Triple("Real time backup ready • Tap to sync", Icons.Rounded.CloudQueue, Indigo100)
                    }
                    Surface(
                        onClick = onSyncCloudNow,
                        color = PureWhite.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(99.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("dashboard_backup_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                backupIcon,
                                contentDescription = stringResource(R.string.cd_sync_backup),
                                tint = backupColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = backupText,
                                style = MaterialTheme.typography.labelMedium,
                                color = PureWhite
                            )
                        }
                    }
                    Text(
                        text = if (com.example.data.isOwnerRole(snapshot.settings.rbacRole)) {
                            "School Owner • ${userEmail ?: "Google Account"}"
                        } else {
                            "Viewing as ${snapshot.settings.rbacRole} • ${userEmail ?: "Owner Account"}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Teal400
                    )
                    Text(
                        text = "Manage attendance, ₹ fees, staff roles, exams & live GPS in one place.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Indigo100
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onQuickAddStudent,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PureWhite,
                                contentColor = Indigo950
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("hero_add_student_btn")
                        ) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = "Add Student", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Student", style = MaterialTheme.typography.labelLarge)
                        }
                        FilledTonalButton(
                            onClick = { onNavigateModule(ErpModule.HR_PAYROLL) },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = Teal400.copy(alpha = 0.25f),
                                contentColor = PureWhite
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("hero_add_staff_btn")
                        ) {
                            Icon(Icons.Rounded.Groups, contentDescription = "Staff", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Staff", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = onOpenAi,
                            border = androidx.compose.foundation.BorderStroke(1.dp, PureWhite.copy(alpha = 0.5f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("hero_ai_btn")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = "Ask AI", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("AI", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    if (!com.example.data.isOwnerRole(snapshot.settings.rbacRole)) {
                        TextButton(
                            onClick = onSwitchToOwner,
                            colors = ButtonDefaults.textButtonColors(contentColor = Teal400),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = "Back to Owner", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Switch back to School Owner (Full Access)")
                        }
                    }
                }
            }
        }

        // Update Available Banner (Play Store policy compliant: opens external release link)
        if (updateState is UpdateCheckState.UpdateAvailable) {
            item {
                ErpCard(contentPadding = 12.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Rounded.SystemUpdate,
                            contentDescription = "Update available",
                            tint = EduTheme.colors.tealFg
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "New Update: v${updateState.info.latestVersionName}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                "Install over the existing app without deleting data.",
                                style = MaterialTheme.typography.bodySmall,
                                color = EduTheme.colors.mutedText
                            )
                        }
                        Button(
                            onClick = { AppUpdateChecker.openUpdatePage(context, updateState.info.releaseUrl) },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("dashboard_update_now_btn")
                        ) {
                            Text("Update")
                        }
                    }
                }
            }
        }

        // KPI Grid (Total Students, Present Today, Attendance Rate %, Total Classes, Fee Collection ₹)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard(
                        label = "Total Students",
                        value = "${activeSchool?.studentsCount ?: 255}",
                        subtitle = "${snapshot.students.size} Active Profiles",
                        icon = Icons.Rounded.School,
                        accentBg = EduTheme.colors.indigoBg,
                        accentFg = EduTheme.colors.indigoFg,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateModule(ErpModule.STUDENTS) }
                    )
                    KpiCard(
                        label = "Present Today",
                        value = "${snapshot.presentCount}/${snapshot.attendance.size}",
                        subtitle = "X-Face Sync",
                        icon = Icons.Rounded.FactCheck,
                        accentBg = EduTheme.colors.successBg,
                        accentFg = EduTheme.colors.successFg,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateModule(ErpModule.ATTENDANCE) }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard(
                        label = "Attendance Rate",
                        value = "${snapshot.attendanceRatePct}%",
                        subtitle = "Daily Avg",
                        icon = Icons.Rounded.TrendingUp,
                        accentBg = EduTheme.colors.tealBg,
                        accentFg = EduTheme.colors.tealFg,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateModule(ErpModule.ATTENDANCE) }
                    )
                    KpiCard(
                        label = "Total Classes",
                        value = "18",
                        subtitle = "CBSE, NCERT & More",
                        icon = Icons.Rounded.MeetingRoom,
                        accentBg = EduTheme.colors.purpleBg,
                        accentFg = EduTheme.colors.purpleFg,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateModule(ErpModule.ACADEMICS) }
                    )
                }
                KpiCard(
                    label = "Fee Collection (INR • FY 2025–26)  •  Pending: ${formatInr(snapshot.totalPendingInr)}",
                    value = formatInr(totalCollected),
                    subtitle = "${(collectedFraction * 100).toInt()}% Collected",
                    icon = Icons.Rounded.CurrencyRupee,
                    accentBg = EduTheme.colors.warningBg,
                    accentFg = EduTheme.colors.warningFg,
                    useMono = true,
                    onClick = { onNavigateModule(ErpModule.FEES) }
                )
            }
        }

        // Quick Access Tiles (2 rows x 4 columns)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Quick Access",
                    subtitle = "Jump directly into core ERP workflows"
                )
                val tiles = listOf(
                    QuickTileSpec("Add Student", Icons.Rounded.PersonAdd, EduTheme.colors.indigoBg, EduTheme.colors.indigoFg, onQuickAddStudent),
                    QuickTileSpec("Fees", Icons.Rounded.CurrencyRupee, EduTheme.colors.warningBg, EduTheme.colors.warningFg) { onNavigateModule(ErpModule.FEES) },
                    QuickTileSpec("Attendance", Icons.Rounded.FactCheck, EduTheme.colors.successBg, EduTheme.colors.successFg) { onNavigateModule(ErpModule.ATTENDANCE) },
                    QuickTileSpec("Exams", Icons.Rounded.MenuBook, EduTheme.colors.purpleBg, EduTheme.colors.purpleFg) { onNavigateModule(ErpModule.ACADEMICS) },
                    QuickTileSpec("Timetable", Icons.Rounded.CalendarMonth, EduTheme.colors.tealBg, EduTheme.colors.tealFg) { onNavigateModule(ErpModule.ACADEMICS) },
                    QuickTileSpec("Transport", Icons.Rounded.DirectionsBus, EduTheme.colors.infoBg, EduTheme.colors.infoFg) { onNavigateModule(ErpModule.TRANSPORT) },
                    QuickTileSpec("Rooms", Icons.Rounded.Apartment, EduTheme.colors.dangerBg, EduTheme.colors.dangerFg) { onNavigateModule(ErpModule.HOSTEL) },
                    QuickTileSpec("Settings", Icons.Rounded.Settings, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant) { onNavigateModule(ErpModule.SETTINGS) },
                )
                tiles.chunked(4).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowItems.forEach { t ->
                            QuickAccessTile(
                                label = t.label,
                                icon = t.icon,
                                bg = t.bg,
                                fg = t.fg,
                                onClick = t.onClick,
                                modifier = Modifier.weight(1f),
                                testTag = "quick_${t.label.lowercase().replace(" ", "_")}"
                            )
                        }
                    }
                }
            }
        }

        // Analytics Row: Attendance Trend & Fee Collection Donut
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = "Campus Analytics", subtitle = "Real-time insights from local ERP ledger")
                ErpCard {
                    Text("Weekly Attendance Trend", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    AttendanceBarChart(
                        values = listOf(
                            "Mon" to 0.94f,
                            "Tue" to 0.91f,
                            "Wed" to 0.95f,
                            "Thu" to 0.89f,
                            "Fri" to 0.93f,
                            "Today" to (snapshot.attendanceRatePct / 100f).coerceIn(0.1f, 1f)
                        )
                    )
                }
                ErpCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        FeeCollectionDonut(
                            collectedFraction = collectedFraction,
                            centerLabel = "${(collectedFraction * 100).toInt()}%",
                            centerSubLabel = "Collected"
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Fee Collection Breakdown", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Collected: ${formatInr(totalCollected)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                                color = EduTheme.colors.successFg
                            )
                            Text(
                                "Pending: ${formatInr(snapshot.totalPendingInr)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                                color = EduTheme.colors.warningFg
                            )
                            TextButton(
                                onClick = onSyncBiometric,
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Icon(Icons.Rounded.Sync, contentDescription = "Sync Biometrics", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "Sync ${snapshot.queuedBiometricCount} Biometric Logs",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent Activities Feed
        item {
            SectionHeader(
                title = "Recent Activities",
                subtitle = "Admissions, fees, attendance, exams & routes"
            )
        }
        items(snapshot.activities.take(8), key = { it.id }) { event ->
            ActivityFeedRow(event = event)
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

private data class QuickTileSpec(
    val label: String,
    val icon: ImageVector,
    val bg: Color,
    val fg: Color,
    val onClick: () -> Unit,
)

@Composable
private fun ActivityFeedRow(event: ActivityEventEntity) {
    val (bg, fg, icon) = when (event.colorKey) {
        "emerald" -> Triple(EduTheme.colors.successBg, EduTheme.colors.successFg, Icons.Rounded.CurrencyRupee)
        "teal" -> Triple(EduTheme.colors.tealBg, EduTheme.colors.tealFg, Icons.Rounded.Fingerprint)
        "purple" -> Triple(EduTheme.colors.purpleBg, EduTheme.colors.purpleFg, Icons.Rounded.MenuBook)
        "amber" -> Triple(EduTheme.colors.warningBg, EduTheme.colors.warningFg, Icons.Rounded.DirectionsBus)
        else -> Triple(EduTheme.colors.indigoBg, EduTheme.colors.indigoFg, Icons.Rounded.PersonAdd)
    }
    ErpCard(contentPadding = 12.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = event.category, tint = fg, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(event.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(event.subtitle, style = MaterialTheme.typography.bodySmall, color = EduTheme.colors.mutedText)
            }
            Text(event.timeLabel, style = MaterialTheme.typography.labelSmall, color = EduTheme.colors.mutedText)
        }
    }
}
