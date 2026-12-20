package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.core.formatInr
import com.example.data.HostelRoomEntity
import com.example.data.LmsItemEntity
import com.example.data.LmsItemType
import com.example.data.TransportRouteEntity
import com.example.ui.components.BadgeColorsForStatus
import com.example.ui.components.ErpCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

@Composable
fun TransportScreen(
    routes: List<TransportRouteEntity>,
    onAdvanceGps: (TransportRouteEntity) -> Unit,
    onOpenDriverApp: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Transport & Fleet GPS", style = MaterialTheme.typography.headlineSmall)
                    Text("Live route tracking, ETA & safety alerts", style = MaterialTheme.typography.bodySmall, color = EduTheme.colors.mutedText)
                }
                FilledTonalButton(onClick = onOpenDriverApp, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Driver App")
                }
            }
        }
        items(routes, key = { it.id }) { route ->
            val stops = route.stopsCsv.split(",")
            ErpCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${route.routeCode}  •  ${route.routeName}", style = MaterialTheme.typography.titleMedium)
                        Text("${route.busNo} • Driver: ${route.driverName} (${route.driverPhone})", style = MaterialTheme.typography.bodySmall, color = EduTheme.colors.mutedText)
                    }
                    StatusBadge(
                        text = if (route.isLiveDeviceGps) "LIVE GPS" else "ETA ${route.etaMinutes} min",
                        bg = if (route.isLiveDeviceGps) EduTheme.colors.successBg else EduTheme.colors.tealBg,
                        fg = if (route.isLiveDeviceGps) EduTheme.colors.successFg else EduTheme.colors.tealFg
                    )
                }
                Spacer(Modifier.height(10.dp))
                LiveRouteMapCanvas(progress = route.gpsProgress, modifier = Modifier.fillMaxWidth().height(110.dp))
                if (route.latitude != null && route.longitude != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Lat %.5f, Lng %.5f • ±%dm • %s".format(
                            route.latitude,
                            route.longitude,
                            route.accuracyMeters?.toInt() ?: 0,
                            route.lastLocationTime.ifBlank { "just now" }
                        ),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = EduTheme.colors.successFg
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Next Stop: ${stops.getOrElse(route.currentStopIdx) { "Campus" }}", style = MaterialTheme.typography.labelLarge)
                        Text("${route.speedKmh} km/h  •  ${route.safetyAlert}", style = MaterialTheme.typography.bodySmall, color = EduTheme.colors.mutedText)
                    }
                    Button(onClick = { onAdvanceGps(route) }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("Step GPS")
                    }
                }
            }
        }
    }
}

@Composable
fun LiveRouteMapCanvas(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val gridColor = Slate200
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFEEF6FF))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // subtle map grid
            for (i in 1..6) {
                drawLine(gridColor, Offset(w * i / 7f, 0f), Offset(w * i / 7f, h), strokeWidth = 1.5f)
            }
            for (j in 1..3) {
                drawLine(gridColor, Offset(0f, h * j / 4f), Offset(w, h * j / 4f), strokeWidth = 1.5f)
            }

            val p0 = Offset(w * 0.08f, h * 0.72f)
            val p1 = Offset(w * 0.34f, h * 0.25f)
            val p2 = Offset(w * 0.62f, h * 0.70f)
            val p3 = Offset(w * 0.91f, h * 0.30f)

            val path = Path().apply {
                moveTo(p0.x, p0.y)
                lineTo(p1.x, p1.y)
                lineTo(p2.x, p2.y)
                lineTo(p3.x, p3.y)
            }
            drawPath(
                path = path,
                color = Indigo500.copy(alpha = 0.35f),
                style = Stroke(width = 10f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f)))
            )

            // Stops
            listOf(p0, p1, p2, p3).forEachIndexed { idx, pt ->
                drawCircle(
                    color = if (idx == 3) Emerald500 else Indigo700,
                    radius = if (idx == 3) 11f else 8f,
                    center = pt
                )
            }

            // Interpolate current bus point
            val t = progress.coerceIn(0f, 1f)
            val seg = (t * 3f).toInt().coerceIn(0, 2)
            val localT = (t * 3f) - seg
            val pts = listOf(p0, p1, p2, p3)
            val bx = pts[seg].x + (pts[seg + 1].x - pts[seg].x) * localT
            val by = pts[seg].y + (pts[seg + 1].y - pts[seg].y) * localT

            drawCircle(color = Purple600.copy(alpha = 0.25f), radius = 26f, center = Offset(bx, by))
            drawCircle(color = Rose500, radius = 13f, center = Offset(bx, by))
            drawCircle(color = PureWhite, radius = 5f, center = Offset(bx, by))
        }
    }
}

@Composable
fun HostelScreen(
    rooms: List<HostelRoomEntity>,
    onAllocateBed: (HostelRoomEntity, String) -> Unit,
) {
    var allocateTarget by remember { mutableStateOf<HostelRoomEntity?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Hostel Management", style = MaterialTheme.typography.headlineSmall)
            Text("Blocks, room allocation & term hostel fees (₹)", style = MaterialTheme.typography.bodySmall, color = EduTheme.colors.mutedText)
        }
        items(rooms, key = { it.id }) { room ->
            val full = room.occupied >= room.capacity
            ErpCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${room.blockName} • Room ${room.roomNo}", style = MaterialTheme.typography.titleMedium)
                        Text("Warden: ${room.warden} • Term Fee: ${formatInr(room.feePerTermInr)}", style = MaterialTheme.typography.bodySmall, color = EduTheme.colors.mutedText)
                    }
                    StatusBadge(
                        "${room.occupied}/${room.capacity} Beds",
                        if (full) EduTheme.colors.dangerBg else EduTheme.colors.successBg,
                        if (full) EduTheme.colors.dangerFg else EduTheme.colors.successFg
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text("Occupants: ${room.occupantsCsv}", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { allocateTarget = room },
                    enabled = !full,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(if (full) "Room Full" else "Allocate Bed")
                }
            }
        }
    }

    allocateTarget?.let { r ->
        var student by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { allocateTarget = null },
            title = { Text("Allocate Hostel Bed • ${r.roomNo}") },
            text = {
                OutlinedTextField(value = student, onValueChange = { student = it }, label = { Text("Student Name*") }, singleLine = true)
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (student.isNotBlank()) {
                            onAllocateBed(r, student)
                            allocateTarget = null
                        }
                    },
                    enabled = student.isNotBlank()
                ) { Text("Confirm") }
            },
            dismissButton = { TextButton(onClick = { allocateTarget = null }) { Text("Cancel") } }
        )
    }
}

@Composable
fun LmsScreen(
    items: List<LmsItemEntity>,
    onAddLmsItem: (title: String, className: String, subject: String, type: String, due: String) -> Unit,
) {
    var showAdd by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("LMS & Online Classes", style = MaterialTheme.typography.headlineSmall)
                Text("Materials, assignments & online tests", style = MaterialTheme.typography.bodySmall, color = EduTheme.colors.mutedText)
            }
            Button(onClick = { showAdd = true }, modifier = Modifier.heightIn(min = 48.dp)) {
                Icon(Icons.Rounded.Add, contentDescription = "Publish", modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Publish")
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(items, key = { it.id }) { item ->
                val (bg, fg) = BadgeColorsForStatus(item.status)
                ErpCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            StatusBadge(item.type, EduTheme.colors.indigoBg, EduTheme.colors.indigoFg)
                            Spacer(Modifier.height(6.dp))
                            Text(item.title, style = MaterialTheme.typography.titleMedium)
                            Text("${item.className} • ${item.subject} • ${item.teacher}", style = MaterialTheme.typography.bodySmall, color = EduTheme.colors.mutedText)
                        }
                        StatusBadge(item.status, bg, fg)
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (item.submissionsCount.toFloat() / item.totalStudents.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("${item.submissionsCount}/${item.totalStudents} submitted • Due: ${item.dueDate}", style = MaterialTheme.typography.labelSmall, color = EduTheme.colors.mutedText)
                }
            }
        }
    }

    if (showAdd) {
        var title by remember { mutableStateOf("") }
        var className by remember { mutableStateOf("Class 10-A") }
        var subject by remember { mutableStateOf("Mathematics") }
        var type by remember { mutableStateOf(LmsItemType.ASSIGNMENT.label) }
        var due by remember { mutableStateOf("30 Dec 2025") }

        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Publish LMS Content") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title*") }, singleLine = true)
                    OutlinedTextField(value = className, onValueChange = { className = it }, label = { Text("Class") }, singleLine = true)
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        LmsItemType.entries.forEach { t ->
                            FilterChip(selected = type == t.label, onClick = { type = t.label }, label = { Text(t.label.substringBefore(" ")) }, modifier = Modifier.heightIn(min = 48.dp))
                        }
                    }
                    OutlinedTextField(value = due, onValueChange = { due = it }, label = { Text("Due Date") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onAddLmsItem(title, className, subject, type, due)
                            showAdd = false
                        }
                    },
                    enabled = title.isNotBlank()
                ) { Text("Publish") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}
