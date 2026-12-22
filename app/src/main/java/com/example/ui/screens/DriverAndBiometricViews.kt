package com.example.ui.screens

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.DeviceLocationTracker
import com.example.core.GpsTrackingState
import com.example.data.BiometricLogEntity
import com.example.data.TransportRouteEntity
import com.example.ui.components.ErpCard
import com.example.ui.components.MobilePhoneFrame
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun DriverGpsScreen(
    routes: List<TransportRouteEntity>,
    gpsState: GpsTrackingState,
    liveTrackingRouteId: Int?,
    onStartLiveGps: (TransportRouteEntity) -> Unit,
    onStopLiveGps: () -> Unit,
    onGpsPermissionDenied: () -> Unit,
    onAdvanceGps: (TransportRouteEntity) -> Unit,
    onTriggerAlert: (TransportRouteEntity, String) -> Unit,
) {
    val context = LocalContext.current
    var selectedRouteId by remember(routes) { mutableStateOf(routes.firstOrNull()?.id ?: 0) }
    var autoSimulate by remember { mutableStateOf(false) }

    val route = routes.find { it.id == selectedRouteId } ?: routes.firstOrNull()
    val isTrackingSelected = route != null && liveTrackingRouteId == route.id &&
        (gpsState is GpsTrackingState.Acquiring || gpsState is GpsTrackingState.Tracking)

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            autoSimulate = false
            route?.let { onStartLiveGps(it) }
        } else {
            onGpsPermissionDenied()
        }
    }

    LaunchedEffect(autoSimulate, route?.id) {
        while (autoSimulate && route != null) {
            delay(2200)
            onAdvanceGps(route)
        }
    }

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
                val (badgeLabel, badgeBg, badgeFg) = when {
                    gpsState is GpsTrackingState.Tracking && liveTrackingRouteId == route?.id ->
                        Triple("LIVE DEVICE GPS • SYNCING", EduTheme.colors.successBg, EduTheme.colors.successFg)
                    gpsState is GpsTrackingState.Acquiring && liveTrackingRouteId == route?.id ->
                        Triple("ACQUIRING GPS FIX…", EduTheme.colors.warningBg, EduTheme.colors.warningFg)
                    gpsState is GpsTrackingState.LocationDisabled ->
                        Triple("PHONE GPS IS OFF", EduTheme.colors.dangerBg, EduTheme.colors.dangerFg)
                    gpsState is GpsTrackingState.PermissionDenied ->
                        Triple("LOCATION PERMISSION NEEDED", EduTheme.colors.warningBg, EduTheme.colors.warningFg)
                    autoSimulate ->
                        Triple("TRIP SIMULATOR ACTIVE", EduTheme.colors.purpleBg, EduTheme.colors.purpleFg)
                    else ->
                        Triple("READY • LIVE GPS OR SIMULATOR", EduTheme.colors.purpleBg, EduTheme.colors.purpleFg)
                }
                StatusBadge(badgeLabel, badgeBg, badgeFg)
                Spacer(Modifier.height(4.dp))
                Text("Driver App Live GPS", style = MaterialTheme.typography.headlineSmall)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                routes.forEach { r ->
                    FilterChip(
                        selected = r.id == route?.id,
                        onClick = { selectedRouteId = r.id },
                        label = { Text(r.routeCode) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
        }

        route?.let { r ->
            val stops = r.stopsCsv.split(",")
            item {
                MobilePhoneFrame(title = "Driver GPS • ${r.busNo}", accentColor = Purple600) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.horizontalGradient(listOf(Indigo700, Purple600)))
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(r.driverName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = PureWhite)
                                Text("${r.busNo} • ${r.studentsCount} Students Onboard", style = MaterialTheme.typography.bodySmall, color = Indigo100)
                            }
                            StatusBadge(
                                text = if (isTrackingSelected) "LIVE GPS" else "ETA ${r.etaMinutes}m",
                                bg = Teal400.copy(alpha = 0.25f),
                                fg = Teal400
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))

                    // Prominent Location Disclosure (Google Play Policy)
                    Text(
                        text = "Location is accessed only in the foreground while you tap \"Use My Live Phone GPS\" to share live bus coordinates with your school account. No background tracking.",
                        style = MaterialTheme.typography.labelSmall,
                        color = EduTheme.colors.mutedText
                    )
                    Spacer(Modifier.height(6.dp))

                    // Primary Real Device GPS control
                    Button(
                        onClick = {
                            if (isTrackingSelected) {
                                onStopLiveGps()
                            } else {
                                autoSimulate = false
                                if (DeviceLocationTracker.hasForegroundLocationPermission(context)) {
                                    onStartLiveGps(r)
                                } else {
                                    permissionLauncher.launch(DeviceLocationTracker.REQUIRED_PERMISSIONS)
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("driver_live_gps_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isTrackingSelected) Rose500 else Teal600,
                            contentColor = PureWhite
                        )
                    ) {
                        Icon(
                            if (isTrackingSelected) Icons.Rounded.GpsOff else Icons.Rounded.MyLocation,
                            contentDescription = stringResource(R.string.cd_live_gps),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isTrackingSelected) "Stop Live Phone GPS" else "Use My Live Phone GPS")
                    }

                    if (gpsState is GpsTrackingState.PermissionDenied) {
                        Spacer(Modifier.height(8.dp))
                        ErpCard(contentPadding = 10.dp) {
                            Text(
                                stringResource(R.string.gps_permission_denied),
                                style = MaterialTheme.typography.bodySmall,
                                color = EduTheme.colors.dangerFg
                            )
                            Spacer(Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = {
                                    val intent = Intent(
                                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                        Uri.fromParts("package", context.packageName, null)
                                    )
                                    try { context.startActivity(intent) } catch (_: ActivityNotFoundException) {}
                                },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("open_app_settings_btn")
                            ) {
                                Icon(Icons.Rounded.Settings, contentDescription = stringResource(R.string.cd_location_settings), modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Open App Settings")
                            }
                        }
                    } else if (gpsState is GpsTrackingState.LocationDisabled) {
                        Spacer(Modifier.height(8.dp))
                        ErpCard(contentPadding = 10.dp) {
                            Text(
                                stringResource(R.string.gps_disabled_message),
                                style = MaterialTheme.typography.bodySmall,
                                color = EduTheme.colors.dangerFg
                            )
                            Spacer(Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = {
                                    val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                                    try { context.startActivity(intent) } catch (_: ActivityNotFoundException) {}
                                },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("open_location_settings_btn")
                            ) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = stringResource(R.string.cd_location_settings), modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Turn On Phone GPS")
                            }
                        }
                    } else if (gpsState is GpsTrackingState.Error) {
                        Spacer(Modifier.height(8.dp))
                        StatusBadge(
                            text = gpsState.message,
                            bg = EduTheme.colors.dangerBg,
                            fg = EduTheme.colors.dangerFg,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    // Real coordinates card when a hardware fix exists
                    if (r.latitude != null && r.longitude != null) {
                        ErpCard(modifier = Modifier.fillMaxWidth(), contentPadding = 10.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        if (r.isLiveDeviceGps) "Live Coordinates (Device GPS)" else "Last Recorded GPS Fix",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EduTheme.colors.mutedText
                                    )
                                    Text(
                                        "%.5f, %.5f".format(r.latitude, r.longitude),
                                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily)
                                    )
                                    Text(
                                        "Accuracy ±${r.accuracyMeters?.toInt() ?: 0}m • Updated ${r.lastLocationTime.ifBlank { "now" }}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EduTheme.colors.successFg
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val uri = Uri.parse(
                                            "geo:${r.latitude},${r.longitude}?q=${r.latitude},${r.longitude}(${Uri.encode(r.busNo)})"
                                        )
                                        val mapIntent = Intent(Intent.ACTION_VIEW, uri)
                                        try { context.startActivity(mapIntent) } catch (_: ActivityNotFoundException) {}
                                    },
                                    modifier = Modifier.testTag("open_in_maps_btn")
                                ) {
                                    Icon(
                                        Icons.Rounded.Map,
                                        contentDescription = stringResource(R.string.cd_open_maps),
                                        tint = Indigo700
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                    }

                    LiveRouteMapCanvas(
                        progress = r.gpsProgress,
                        modifier = Modifier.fillMaxWidth().height(160.dp)
                    )
                    Spacer(Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ErpCard(modifier = Modifier.weight(1f), contentPadding = 10.dp) {
                            Text("Speed", style = MaterialTheme.typography.labelSmall, color = EduTheme.colors.mutedText)
                            Text("${r.speedKmh} km/h", style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily))
                        }
                        ErpCard(modifier = Modifier.weight(1f), contentPadding = 10.dp) {
                            Text("Next Stop", style = MaterialTheme.typography.labelSmall, color = EduTheme.colors.mutedText)
                            Text(stops.getOrElse(r.currentStopIdx) { "Campus" }, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                        }
                    }
                    Spacer(Modifier.height(8.dp))

                    StatusBadge(
                        text = r.safetyAlert,
                        bg = if (r.safetyAlert.contains("SOS") || r.safetyAlert.contains("Speed")) EduTheme.colors.dangerBg else EduTheme.colors.successBg,
                        fg = if (r.safetyAlert.contains("SOS") || r.safetyAlert.contains("Speed")) EduTheme.colors.dangerFg else EduTheme.colors.successFg,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (isTrackingSelected) onStopLiveGps()
                                autoSimulate = !autoSimulate
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("driver_simulate_btn"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (autoSimulate) Rose500 else Indigo700
                            )
                        ) {
                            Icon(
                                if (autoSimulate) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Simulate",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(if (autoSimulate) "Pause Sim" else "Simulate")
                        }
                        FilledTonalButton(
                            onClick = { onAdvanceGps(r) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Text("Step Route")
                        }
                    }
                    Spacer(Modifier.height(8.dp))

                    // Driver action bar (Traffic / SOS)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { onTriggerAlert(r, "Delay Alert: +8m Traffic near junction") },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp)
                        ) {
                            Icon(Icons.Rounded.Traffic, contentDescription = "Traffic Alert", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Traffic", style = MaterialTheme.typography.labelMedium)
                        }
                        Button(
                            onClick = { onTriggerAlert(r, "SOS Safety Alert sent to School Admin & Parents!") },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Rose500, contentColor = PureWhite),
                            contentPadding = PaddingValues(horizontal = 6.dp)
                        ) {
                            Icon(Icons.Rounded.Sos, contentDescription = "SOS", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("SOS Alert", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BiometricExeSimulatorScreen(
    logs: List<BiometricLogEntity>,
    autoSyncEnabled: Boolean,
    onSimulatePunch: (deviceName: String, deviceType: String, personName: String, role: String, punchType: String) -> Unit,
    onPushQueue: () -> Unit,
) {
    val queuedCount = logs.count { it.syncStatus == "Queued" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ConsoleBg),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Fake Windows .EXE Title Bar
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ConsoleSurface,
                border = BorderStroke(1.dp, ConsoleBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.DesktopWindows, contentDescription = "Windows Agent", tint = Teal400)
                            Column {
                                Text("EduSphere_Biometric_Agent_v4.2.exe", style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily), color = PureWhite)
                                Text("AES-256 TLS Tunnel • X-Face / AIMS / ZKTeco Multi-Device", style = MaterialTheme.typography.labelSmall, color = Slate400)
                            }
                        }
                        StatusBadge(
                            text = if (autoSyncEnabled) "AUTO SYNC" else "OFFLINE MODE",
                            bg = if (autoSyncEnabled) Color(0xFF064E3B) else Color(0xFF78350F),
                            fg = if (autoSyncEnabled) Color(0xFF6EE7B7) else Color(0xFFFCD34D)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DeviceStatusMini("Gate-1 X-Face", "ONLINE • 192.168.1.41", Color(0xFF10B981), Modifier.weight(1f))
                        DeviceStatusMini("Staff AIMS", "ONLINE • 192.168.1.42", Color(0xFF10B981), Modifier.weight(1f))
                        DeviceStatusMini("Gate-2 Finger", "BUFFERED", Color(0xFFF59E0B), Modifier.weight(1f))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Offline Queue: $queuedCount logs",
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                            color = if (queuedCount > 0) Color(0xFFFCD34D) else Color(0xFF6EE7B7)
                        )
                        Button(
                            onClick = onPushQueue,
                            colors = ButtonDefaults.buttonColors(containerColor = Teal600, contentColor = PureWhite),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("push_bio_queue_btn")
                        ) {
                            Icon(Icons.Rounded.CloudUpload, contentDescription = "Push Queue", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Push Queue to ERP")
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onSimulatePunch("Gate-1 X-Face Pro", "X-Face", "Ananya Verma", "Student • 10-A", "IN") },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            border = BorderStroke(1.dp, ConsoleBorder)
                        ) {
                            Text("+ X-Face Log", color = Teal400)
                        }
                        OutlinedButton(
                            onClick = { onSimulatePunch("Staff AIMS Terminal", "AIMS", "Aman Gupta", "AI & CS Lead", "OUT") },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            border = BorderStroke(1.dp, ConsoleBorder)
                        ) {
                            Text("+ AIMS Log", color = Indigo100)
                        }
                    }
                }
            }
        }

        item {
            Text(
                "LIVE DEVICE LOG STREAM",
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                color = Slate400
            )
        }

        items(logs, key = { it.id }) { log ->
            val synced = log.syncStatus == "Synced"
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ConsoleSurface,
                border = BorderStroke(1.dp, ConsoleBorder)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "[${log.timestamp}] ${log.punchType} • ${log.personName}",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily, fontWeight = FontWeight.SemiBold),
                            color = PureWhite
                        )
                        Text(
                            "${log.deviceName} (${log.deviceType}) • ${log.personRole}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                            color = Slate400
                        )
                    }
                    StatusBadge(
                        text = log.syncStatus.uppercase(),
                        bg = if (synced) Color(0xFF064E3B) else Color(0xFF78350F),
                        fg = if (synced) Color(0xFF6EE7B7) else Color(0xFFFCD34D)
                    )
                }
            }
        }
    }
}

@Composable
private fun DeviceStatusMini(name: String, ip: String, dot: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = ConsoleBg,
        border = BorderStroke(1.dp, ConsoleBorder)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(modifier = Modifier.size(7.dp).clip(RoundedCornerShape(99.dp)).background(dot))
                Text(name, style = MaterialTheme.typography.labelSmall, color = PureWhite, maxLines = 1)
            }
            Text(ip, style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily), color = Slate400, maxLines = 1)
        }
    }
}
