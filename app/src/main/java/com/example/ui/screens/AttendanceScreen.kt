package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AttendanceStatus
import com.example.data.AttendanceRecordEntity
import com.example.ui.components.BadgeColorsForStatus
import com.example.ui.components.ErpCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.EduTheme
import com.example.ui.theme.MonoFontFamily

@Composable
fun AttendanceScreen(
    records: List<AttendanceRecordEntity>,
    queuedBioCount: Int,
    onUpdateStatus: (AttendanceRecordEntity, String) -> Unit,
    onSyncBiometrics: () -> Unit,
) {
    val present = records.count { it.status == "Present" }
    val late = records.count { it.status == "Late" }
    val absent = records.count { it.status == "Absent" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ErpCard(containerColor = EduTheme.colors.tealBg, contentPadding = 14.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Fingerprint, contentDescription = "Biometric Sync", tint = EduTheme.colors.tealFg)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Biometric X-Face & AIMS Sync", style = MaterialTheme.typography.titleSmall, color = EduTheme.colors.tealFg)
                        Text(
                            if (queuedBioCount > 0) "$queuedBioCount offline logs queued from Windows .EXE agent"
                            else "All biometric terminals synced in real time",
                            style = MaterialTheme.typography.bodySmall,
                            color = EduTheme.colors.tealFg
                        )
                    }
                    Button(
                        onClick = onSyncBiometrics,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("sync_biometric_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = EduTheme.colors.tealFg)
                    ) {
                        Icon(Icons.Rounded.Sync, contentDescription = "Sync", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Sync")
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusBadge("Present: $present", EduTheme.colors.successBg, EduTheme.colors.successFg)
                StatusBadge("Late: $late", EduTheme.colors.warningBg, EduTheme.colors.warningFg)
                StatusBadge("Absent: $absent", EduTheme.colors.dangerBg, EduTheme.colors.dangerFg)
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(records, key = { it.id }) { rec ->
                val (bg, fg) = BadgeColorsForStatus(rec.status)
                ErpCard(contentPadding = 12.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rec.studentName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${rec.className}  •  ${rec.source} (${rec.punchTime})",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                                color = EduTheme.colors.mutedText
                            )
                        }
                        StatusBadge(rec.status, bg, fg)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AttendanceStatus.entries.forEach { st ->
                            val selected = rec.status == st.label
                            FilterChip(
                                selected = selected,
                                onClick = { onUpdateStatus(rec, st.label) },
                                label = { Text(st.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
