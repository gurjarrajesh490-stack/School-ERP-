package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.core.calculateCbseGrade
import com.example.data.ExamResultEntity
import com.example.data.TimetableSlotEntity
import com.example.ui.components.ErpCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.EduTheme
import com.example.ui.theme.MonoFontFamily

@Composable
fun AcademicsScreen(
    exams: List<ExamResultEntity>,
    timetable: List<TimetableSlotEntity>,
    onAddExamResult: (student: String, className: String, subject: String, marks: Int, maxMarks: Int, term: String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PrimaryTabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Marks & Grades") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Timetable") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Online Exams") })
        }

        when (selectedTab) {
            0 -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("CBSE, NCERT & Other Boards", style = MaterialTheme.typography.titleMedium)
                    Button(onClick = { showAddDialog = true }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add Marks", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add Marks")
                    }
                }
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(exams, key = { it.id }) { r ->
                        ErpCard(contentPadding = 14.dp) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${r.studentName}  •  ${r.subject}", style = MaterialTheme.typography.titleMedium)
                                    Text("${r.className}  •  ${r.term}", style = MaterialTheme.typography.bodySmall, color = EduTheme.colors.mutedText)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("${r.marks}/${r.maxMarks}", style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily))
                                    Spacer(Modifier.height(3.dp))
                                    StatusBadge(
                                        text = "Grade ${r.grade}",
                                        bg = if (r.grade.startsWith("A")) EduTheme.colors.successBg else EduTheme.colors.indigoBg,
                                        fg = if (r.grade.startsWith("A")) EduTheme.colors.successFg else EduTheme.colors.indigoFg
                                    )
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
            1 -> {
                LazyColumn(
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(timetable, key = { it.id }) { slot ->
                        ErpCard(contentPadding = 14.dp) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StatusBadge("P${slot.period}", EduTheme.colors.indigoBg, EduTheme.colors.indigoFg)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${slot.subject} • ${slot.className}", style = MaterialTheme.typography.titleMedium)
                                    Text("${slot.teacher} • Room ${slot.room}", style = MaterialTheme.typography.bodySmall, color = EduTheme.colors.mutedText)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(slot.day, style = MaterialTheme.typography.labelLarge)
                                    Text(slot.timeRange, style = MaterialTheme.typography.labelSmall, color = EduTheme.colors.mutedText)
                                }
                            }
                        }
                    }
                }
            }
            else -> {
                val onlineExams = listOf(
                    Triple("CBSE Pre-Board Physics Mock", "Class 12-A • 60 min • 45 Qs", "Live Now"),
                    Triple("Mental Maths Olympiad Test", "Class 10-A • 45 min • 30 Qs", "Scheduled • Tomorrow"),
                    Triple("English Grammar Term Quiz", "Class 9-B • 30 min • 25 Qs", "Published"),
                )
                LazyColumn(
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(onlineExams) { (title, meta, status) ->
                        ErpCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Quiz, contentDescription = title, tint = EduTheme.colors.purpleFg)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(title, style = MaterialTheme.typography.titleMedium)
                                    Text(meta, style = MaterialTheme.typography.bodySmall, color = EduTheme.colors.mutedText)
                                }
                                StatusBadge(status, EduTheme.colors.purpleBg, EduTheme.colors.purpleFg)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var student by remember { mutableStateOf("Aarav Sharma") }
        var className by remember { mutableStateOf("Class 10-A") }
        var subject by remember { mutableStateOf("Science") }
        var marks by remember { mutableStateOf("92") }
        var term by remember { mutableStateOf("Term 1 CBSE") }
        val previewGrade = calculateCbseGrade(marks.toIntOrNull() ?: 0)

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Enter Exam Marks") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = student, onValueChange = { student = it }, label = { Text("Student Name") }, singleLine = true)
                    OutlinedTextField(value = className, onValueChange = { className = it }, label = { Text("Class") }, singleLine = true)
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = marks,
                            onValueChange = { marks = it.filter(Char::isDigit).take(3) },
                            label = { Text("Marks / 100") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        StatusBadge("CBSE: $previewGrade", EduTheme.colors.successBg, EduTheme.colors.successFg)
                    }
                    OutlinedTextField(value = term, onValueChange = { term = it }, label = { Text("Exam Term") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val m = (marks.toIntOrNull() ?: 0).coerceIn(0, 100)
                    onAddExamResult(student, className, subject, m, 100, term)
                    showAddDialog = false
                }) { Text("Save Result") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }
}
