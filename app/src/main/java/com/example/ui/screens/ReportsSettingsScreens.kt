package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.currentDatePretty
import com.example.core.formatInr
import com.example.core.sharePlainText
import com.example.data.ErpSettingsEntity
import com.example.data.RBAC_ROLES
import com.example.data.SUPPORTED_LANGUAGES
import com.example.ui.components.ErpCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.EduTheme
import com.example.ui.theme.MonoFontFamily
import com.example.viewmodel.ErpUiSnapshot

@Composable
fun ReportsScreen(
    snapshot: ErpUiSnapshot,
    onExportReport: (String) -> Unit,
) {
    val context = LocalContext.current
    var previewTitle by remember { mutableStateOf<String?>(null) }

    val templates = listOf(
        Triple("Term 1 Report Card", "CBSE, NCERT & other boards • A1–E grades, CGPA & remarks", "PDF / Print"),
        Triple("Transfer Certificate (TC)", "CBSE / NCERT / State board format with serial no", "Official"),
        Triple("Bonafide Student Certificate", "Instant digital seal for scholarship & passport needs", "PDF"),
        Triple("Fee Collection Register (₹)", "INR Indian numbering ledger • UPI/Card/Bank breakup", "CSV / Excel"),
        Triple("Biometric Attendance Audit", "X-Face / AIMS / manual override compliance export", "XLSX"),
        Triple("HR Payroll Summary", "Department-wise Basic, HRA, DA & net disbursement", "PDF"),
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Certificates & Reports", style = MaterialTheme.typography.headlineSmall)
            Text("CBSE, NCERT & other board templates & exports", style = MaterialTheme.typography.bodySmall, color = EduTheme.colors.mutedText)
        }
        items(templates) { (title, desc, format) ->
            ErpCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(2.dp))
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = EduTheme.colors.mutedText)
                    }
                    StatusBadge(format, EduTheme.colors.purpleBg, EduTheme.colors.purpleFg)
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { previewTitle = title }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("Preview")
                    }
                    Button(onClick = { onExportReport(title) }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Icon(Icons.Rounded.Download, contentDescription = "Export", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Generate")
                    }
                }
            }
        }
    }

    previewTitle?.let { title ->
        AlertDialog(
            onDismissRequest = { previewTitle = null },
            title = { Text(title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(snapshot.activeSchool?.name ?: "School Management", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Text("Board: ${snapshot.activeSchool?.board ?: "CBSE • NCERT"}  •  AY ${snapshot.settings.academicYear}")
                    HorizontalDivider()
                    Text("Students Tracked: ${snapshot.students.size}  •  Staff: ${snapshot.staff.size}")
                    Text("Attendance Rate: ${snapshot.attendanceRatePct}%  •  Fees Paid: ${formatInr(snapshot.totalCollectedInr)}", style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily))
                    Text("Pending Dues: ${formatInr(snapshot.totalPendingInr)}", style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily))
                    Text("Issued Date: ${currentDatePretty()}")
                    Text("Generated by School Management • Real time backup", style = MaterialTheme.typography.labelSmall, color = EduTheme.colors.tealFg)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val schoolName = snapshot.activeSchool?.name ?: "School Management"
                    val board = snapshot.activeSchool?.board ?: "CBSE / NCERT"
                    sharePlainText(
                        context = context,
                        subject = "$title • $schoolName",
                        body = buildString {
                            appendLine("$schoolName — $title")
                            appendLine("Board: $board • AY ${snapshot.settings.academicYear}")
                            appendLine("Students: ${snapshot.students.size} | Staff: ${snapshot.staff.size}")
                            appendLine("Attendance Rate: ${snapshot.attendanceRatePct}%")
                            appendLine("Fees Collected: ${formatInr(snapshot.totalCollectedInr)}")
                            appendLine("Pending Dues: ${formatInr(snapshot.totalPendingInr)}")
                            append("Generated: ${currentDatePretty()} (School Management)")
                        }
                    )
                    onExportReport(title)
                    previewTitle = null
                }) { Text("Share / Export") }
            },
            dismissButton = { TextButton(onClick = { previewTitle = null }) { Text("Close") } }
        )
    }
}

@Composable
fun SettingsScreen(
    settings: ErpSettingsEntity,
    userEmail: String?,
    cloudSyncState: com.example.data.CloudSyncState,
    updateState: com.example.core.UpdateCheckState,
    onCheckUpdates: () -> Unit,
    onSyncCloudNow: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: (onDone: (Result<Unit>) -> Unit) -> Unit,
    onUpdateSettings: ((ErpSettingsEntity) -> ErpSettingsEntity) -> Unit,
    onBackupNow: () -> Unit,
) {
    val context = LocalContext.current
    var showPrivacyPolicy by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }
    var deleteError by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Platform Settings", style = MaterialTheme.typography.headlineSmall)
            Text("Multi-language (22+ incl. RTL), cloud backup & privacy controls", style = MaterialTheme.typography.bodySmall, color = EduTheme.colors.mutedText)
        }

        // Firebase Cloud Sync & Google Account Card
        item {
            ErpCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.CloudDone, contentDescription = "Cloud Sync", tint = EduTheme.colors.tealFg)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Firebase Console Sync", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Project: school-erp-28909",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                            color = EduTheme.colors.mutedText
                        )
                    }
                    when (cloudSyncState) {
                        is com.example.data.CloudSyncState.Syncing ->
                            StatusBadge("SYNCING…", EduTheme.colors.warningBg, EduTheme.colors.warningFg)
                        is com.example.data.CloudSyncState.Synced ->
                            StatusBadge("${cloudSyncState.docCount} DOCS", EduTheme.colors.successBg, EduTheme.colors.successFg)
                        is com.example.data.CloudSyncState.Error ->
                            StatusBadge("ERROR", EduTheme.colors.dangerBg, EduTheme.colors.dangerFg)
                        com.example.data.CloudSyncState.Idle ->
                            StatusBadge("READY", EduTheme.colors.indigoBg, EduTheme.colors.indigoFg)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Signed in as: ${userEmail ?: "Google Account"}",
                    style = MaterialTheme.typography.bodySmall
                )
                when (cloudSyncState) {
                    is com.example.data.CloudSyncState.Synced -> Text(
                        "Last cloud sync: ${cloudSyncState.lastSyncedLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = EduTheme.colors.successFg
                    )
                    is com.example.data.CloudSyncState.Error -> Text(
                        cloudSyncState.message,
                        style = MaterialTheme.typography.labelSmall,
                        color = EduTheme.colors.dangerFg
                    )
                    else -> Unit
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onSyncCloudNow,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.CloudUpload, contentDescription = "Sync Now", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Sync Now")
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Logout, contentDescription = "Sign Out", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Sign Out")
                    }
                }
            }
        }

        // Backup & App Preferences Card
        item {
            ErpCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Backup, contentDescription = "Backups", tint = EduTheme.colors.successFg)
                    Text("Cloud Backup & Preferences", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.weight(1f))
                    StatusBadge("HTTPS / TLS", EduTheme.colors.successBg, EduTheme.colors.successFg)
                }
                Spacer(Modifier.height(8.dp))
                Text("Last Backup: ${settings.lastBackupLabel}", style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily), color = EduTheme.colors.mutedText)
                Spacer(Modifier.height(8.dp))
                SettingToggle("Automated Cloud Backup", settings.autoCloudBackup) { v ->
                    onUpdateSettings { it.copy(autoCloudBackup = v) }
                }
                SettingToggle("Auto Fee Reminders (SMS/UPI)", settings.autoFeeReminders) { v ->
                    onUpdateSettings { it.copy(autoFeeReminders = v) }
                }
                SettingToggle("Biometric Auto-Sync (.EXE Agent)", settings.biometricAutoSync) { v ->
                    onUpdateSettings { it.copy(biometricAutoSync = v) }
                }
                SettingToggle("Dark Console Theme", settings.darkMode) { v ->
                    onUpdateSettings { it.copy(darkMode = v) }
                }
                Spacer(Modifier.height(8.dp))
                Button(onClick = onBackupNow, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Icon(Icons.Rounded.Backup, contentDescription = "Backup Now", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Run Cloud Backup Now")
                }
            }
        }

        // App Version & In-Place Updates Card (Play Store compliant)
        item {
            ErpCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.SystemUpdate, contentDescription = "App Updates", tint = EduTheme.colors.tealFg)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("App Version & Updates", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Installed: v${com.example.BuildConfig.VERSION_NAME} (Build ${com.example.BuildConfig.VERSION_CODE})",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                            color = EduTheme.colors.mutedText
                        )
                    }
                    when (updateState) {
                        is com.example.core.UpdateCheckState.UpdateAvailable ->
                            StatusBadge("v${updateState.info.latestVersionName}", EduTheme.colors.tealBg, EduTheme.colors.tealFg)
                        is com.example.core.UpdateCheckState.UpToDate ->
                            StatusBadge("UP TO DATE", EduTheme.colors.successBg, EduTheme.colors.successFg)
                        is com.example.core.UpdateCheckState.Checking ->
                            StatusBadge("CHECKING…", EduTheme.colors.warningBg, EduTheme.colors.warningFg)
                        else -> Unit
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "New versions use the same App ID and signing key so you can install updates directly over the old app without losing data.",
                    style = MaterialTheme.typography.bodySmall,
                    color = EduTheme.colors.mutedText
                )
                if (updateState is com.example.core.UpdateCheckState.Error) {
                    Spacer(Modifier.height(6.dp))
                    Text(updateState.message, style = MaterialTheme.typography.labelSmall, color = EduTheme.colors.dangerFg)
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onCheckUpdates,
                        enabled = updateState !is com.example.core.UpdateCheckState.Checking,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Check for updates", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Check Updates")
                    }
                    if (updateState is com.example.core.UpdateCheckState.UpdateAvailable) {
                        Button(
                            onClick = { com.example.core.AppUpdateChecker.openUpdatePage(context, updateState.info.releaseUrl) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Text("Update Now")
                        }
                    } else {
                        FilledTonalButton(
                            onClick = { com.example.core.AppUpdateChecker.openUpdatePage(context) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Text("Releases Page")
                        }
                    }
                }
            }
        }

        // Play Store Privacy & Account Deletion Card
        item {
            ErpCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.PrivacyTip, contentDescription = "Privacy & Account", tint = EduTheme.colors.indigoFg)
                    Text("Privacy & Account Deletion", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Review how your school data and optional foreground GPS are handled, or permanently delete your account and all cloud/local data.",
                    style = MaterialTheme.typography.bodySmall,
                    color = EduTheme.colors.mutedText
                )
                deleteError?.let { err ->
                    Spacer(Modifier.height(6.dp))
                    StatusBadge(err, EduTheme.colors.dangerBg, EduTheme.colors.dangerFg, modifier = Modifier.fillMaxWidth())
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { showPrivacyPolicy = true },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.PrivacyTip, contentDescription = "Privacy Policy", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Privacy Policy")
                    }
                    Button(
                        onClick = {
                            deleteError = null
                            showDeleteConfirm = true
                        },
                        enabled = !isDeleting,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EduTheme.colors.dangerFg,
                            contentColor = androidx.compose.ui.graphics.Color.White
                        ),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = "Delete Account", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isDeleting) "Deleting…" else "Delete Account")
                    }
                }
            }
        }

        // Multi-Language & Live RTL Switch
        item {
            ErpCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Language & RTL (${SUPPORTED_LANGUAGES.size} Languages)", style = MaterialTheme.typography.titleMedium)
                    StatusBadge(if (settings.isRtl) "RTL Active" else "LTR Active", EduTheme.colors.tealBg, EduTheme.colors.tealFg)
                }
                Spacer(Modifier.height(8.dp))
                Text("Selecting Urdu, Arabic, Hebrew, or Persian switches the entire layout direction to RTL live.", style = MaterialTheme.typography.bodySmall, color = EduTheme.colors.mutedText)
                Spacer(Modifier.height(10.dp))
                SUPPORTED_LANGUAGES.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 6.dp)) {
                        row.forEach { lang ->
                            FilterChip(
                                selected = settings.languageCode == lang.code,
                                onClick = {
                                    onUpdateSettings {
                                        it.copy(languageCode = lang.code, isRtl = lang.isRtl)
                                    }
                                },
                                label = { Text("${lang.nativeName} (${lang.name.substringBefore(" ")})", maxLines = 1) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            )
                        }
                    }
                }
            }
        }

        // RBAC Role Preview
        item {
            ErpCard {
                Text("RBAC Active Permission Profile", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RBAC_ROLES.forEach { role ->
                        FilterChip(
                            selected = settings.rbacRole == role,
                            onClick = { onUpdateSettings { it.copy(rbacRole = role) } },
                            label = { Text(role) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }

    if (showPrivacyPolicy) {
        com.example.ui.components.PrivacyPolicyDialog(onDismiss = { showPrivacyPolicy = false })
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { if (!isDeleting) showDeleteConfirm = false },
            icon = { Icon(Icons.Rounded.DeleteForever, contentDescription = "Delete Account", tint = EduTheme.colors.dangerFg) },
            title = { Text("Delete Account & All Data?") },
            text = {
                Text(
                    "This permanently deletes your Google sign-in account in this app, all Firebase cloud backup records, and all local data on this device. This action cannot be undone.",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        isDeleting = true
                        showDeleteConfirm = false
                        onDeleteAccount { result ->
                            isDeleting = false
                            result.onFailure { err ->
                                deleteError = err.localizedMessage ?: "Account deletion failed. Please sign in again and retry."
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EduTheme.colors.dangerFg,
                        contentColor = androidx.compose.ui.graphics.Color.White
                    )
                ) {
                    Text("Delete Permanently")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SettingToggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
