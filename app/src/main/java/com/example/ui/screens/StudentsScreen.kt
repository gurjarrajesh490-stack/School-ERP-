package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.dialPhoneNumber
import com.example.core.formatInr
import com.example.core.sharePlainText
import com.example.data.StudentEntity
import com.example.data.StudentLifecycleStage
import com.example.ui.components.*
import com.example.ui.theme.EduTheme
import com.example.ui.theme.Indigo700
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PureWhite

@Composable
fun StudentsScreen(
    students: List<StudentEntity>,
    onAddStudentClick: () -> Unit,
    onPromoteStudent: (StudentEntity, String) -> Unit,
    onDeleteStudent: (StudentEntity) -> Unit,
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedStage by remember { mutableStateOf("All") }
    var selectedStudent by remember { mutableStateOf<StudentEntity?>(null) }

    val stages = listOf("All") + StudentLifecycleStage.entries.map { it.label }
    val filtered = remember(students, searchQuery, selectedStage) {
        students.filter { s ->
            val matchStage = selectedStage == "All" || s.stage.equals(selectedStage, ignoreCase = true)
            val matchQuery = searchQuery.isBlank() ||
                s.name.contains(searchQuery, ignoreCase = true) ||
                s.admissionNo.contains(searchQuery, ignoreCase = true) ||
                s.className.contains(searchQuery, ignoreCase = true)
            matchStage && matchQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Student Lifecycle", style = MaterialTheme.typography.headlineSmall)
                    Text("Admission → Active → Promoted → Alumni", style = MaterialTheme.typography.bodySmall, color = EduTheme.colors.mutedText)
                }
                Button(
                    onClick = onAddStudentClick,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("add_student_btn")
                ) {
                    Icon(Icons.Rounded.PersonAdd, contentDescription = "Add Student", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Admit")
                }
            }

            SearchInputField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Search student name, admission no, class…",
                testTag = "student_search_input"
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                stages.forEach { stage ->
                    val count = if (stage == "All") students.size else students.count { it.stage == stage }
                    FilterChip(
                        selected = selectedStage == stage,
                        onClick = { selectedStage = stage },
                        label = { Text("$stage ($count)") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            ErpEmptyState(
                icon = Icons.Rounded.School,
                title = "No matching students",
                subtitle = "Try clearing your search filter or admit a new student."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { student ->
                    val (badgeBg, badgeFg) = BadgeColorsForStatus(student.stage)
                    ErpCard(onClick = { selectedStudent = student }, contentPadding = 14.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(EduTheme.colors.indigoBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = student.name.split(" ").take(2).mapNotNull { it.firstOrNull() }.joinToString(""),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = EduTheme.colors.indigoFg
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(student.name, style = MaterialTheme.typography.titleMedium)
                                    StatusBadge(student.stage, badgeBg, badgeFg)
                                }
                                Text(
                                    "${student.admissionNo}  •  ${student.className}-${student.section} (Roll ${student.rollNo})",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                                    color = EduTheme.colors.mutedText
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text("Attn: ${student.attendancePercent}%", style = MaterialTheme.typography.labelMedium, color = EduTheme.colors.tealFg)
                                    Text(
                                        text = if (student.feeDueInr > 0) "Due: ${formatInr(student.feeDueInr)}" else "Fees Clear",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (student.feeDueInr > 0) EduTheme.colors.warningFg else EduTheme.colors.successFg
                                    )
                                    Text("House: ${student.house}", style = MaterialTheme.typography.labelMedium, color = EduTheme.colors.mutedText)
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }

    selectedStudent?.let { st ->
        AlertDialog(
            onDismissRequest = { selectedStudent = null },
            title = { Text(st.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Admission No: ${st.admissionNo}", style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily))
                    Text("Class: ${st.className}-${st.section} • House: ${st.house}")
                    Text("Guardian: ${st.guardianName} (${st.phone})")
                    Text("Bus Route: ${st.busRoute} • Blood Group: ${st.bloodGroup}")
                    Text("Current Stage: ${st.stage}")
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { dialPhoneNumber(context, st.phone) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("call_parent_btn")
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = stringResource(R.string.cd_call_parent), modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Call")
                        }
                        FilledTonalButton(
                            onClick = {
                                val feeText = if (st.feeDueInr > 0) "Pending Fee: ${formatInr(st.feeDueInr)}" else "Fees: Paid"
                                sharePlainText(
                                    context = context,
                                    subject = "Student Update: ${st.name}",
                                    body = buildString {
                                        appendLine("School Management • Student Progress")
                                        appendLine("Student: ${st.name} (${st.admissionNo})")
                                        appendLine("Class: ${st.className}-${st.section}")
                                        appendLine("Attendance: ${st.attendancePercent}%")
                                        appendLine(feeText)
                                        appendLine("Stage: ${st.stage}")
                                    }
                                )
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("share_student_btn")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = stringResource(R.string.cd_share_update), modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Share")
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Move Lifecycle Stage:", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StudentLifecycleStage.entries.forEach { stage ->
                            AssistChip(
                                onClick = {
                                    onPromoteStudent(st, stage.label)
                                    selectedStudent = null
                                },
                                label = { Text(stage.label) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedStudent = null }) { Text("Done") }
            },
            dismissButton = {
                TextButton(onClick = {
                    onDeleteStudent(st)
                    selectedStudent = null
                }) {
                    Text("Archive", color = EduTheme.colors.dangerFg)
                }
            }
        )
    }
}

@Composable
fun AddStudentDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, className: String, section: String, guardian: String, phone: String, house: String, feeDue: Int, stage: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var className by remember { mutableStateOf("Class 10") }
    var section by remember { mutableStateOf("A") }
    var guardian by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("+91 ") }
    var house by remember { mutableStateOf("Ashoka") }
    var feeText by remember { mutableStateOf("24000") }
    var stage by remember { mutableStateOf("Admission") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Student Admission") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name*") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("new_student_name"))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = className, onValueChange = { className = it }, label = { Text("Class") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = section, onValueChange = { section = it }, label = { Text("Sec") }, singleLine = true, modifier = Modifier.width(72.dp))
                }
                OutlinedTextField(value = guardian, onValueChange = { guardian = it }, label = { Text("Guardian Name*") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Parent Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = house, onValueChange = { house = it }, label = { Text("House") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = feeText, onValueChange = { feeText = it.filter(Char::isDigit) }, label = { Text("Fee Due (₹)") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Admission", "Active").forEach { s ->
                        FilterChip(selected = stage == s, onClick = { stage = s }, label = { Text(s) }, modifier = Modifier.heightIn(min = 48.dp))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && guardian.isNotBlank()) {
                        onSave(name, className, section, guardian, phone, house, feeText.toIntOrNull() ?: 0, stage)
                    }
                },
                enabled = name.isNotBlank() && guardian.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Indigo700, contentColor = PureWhite),
                modifier = Modifier.testTag("save_student_btn")
            ) {
                Text("Enroll Student")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
