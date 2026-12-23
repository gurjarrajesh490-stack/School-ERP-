package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuOpen
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.EcosystemRole
import com.example.data.ErpModule
import com.example.ui.theme.*

fun iconForRole(role: EcosystemRole): ImageVector = when (role) {
    EcosystemRole.SCHOOL_PORTAL -> Icons.Rounded.Dashboard
    EcosystemRole.SUPER_ADMIN -> Icons.Rounded.Domain
    EcosystemRole.PARENT_STUDENT -> Icons.Rounded.FamilyRestroom
    EcosystemRole.STAFF_ADMIN -> Icons.Rounded.Badge
    EcosystemRole.DRIVER_GPS -> Icons.Rounded.DirectionsBus
    EcosystemRole.BIOMETRIC_EXE -> Icons.Rounded.Fingerprint
}

fun iconForModule(module: ErpModule): ImageVector = when (module) {
    ErpModule.DASHBOARD -> Icons.Rounded.Dashboard
    ErpModule.STUDENTS -> Icons.Rounded.School
    ErpModule.ACADEMICS -> Icons.Rounded.MenuBook
    ErpModule.ATTENDANCE -> Icons.Rounded.FactCheck
    ErpModule.FEES -> Icons.Rounded.CurrencyRupee
    ErpModule.COMMUNICATION -> Icons.Rounded.Forum
    ErpModule.INVENTORY -> Icons.Rounded.Inventory2
    ErpModule.HR_PAYROLL -> Icons.Rounded.Groups
    ErpModule.LIBRARY -> Icons.Rounded.LocalLibrary
    ErpModule.TRANSPORT -> Icons.Rounded.DirectionsBus
    ErpModule.HOSTEL -> Icons.Rounded.Apartment
    ErpModule.LMS -> Icons.Rounded.LaptopChromebook
    ErpModule.REPORTS -> Icons.Rounded.WorkspacePremium
    ErpModule.SETTINGS -> Icons.Rounded.Settings
}

@Composable
fun EcosystemRoleBar(
    activeRole: EcosystemRole,
    onSelectRole: (EcosystemRole) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Indigo950)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        EcosystemRole.entries.forEach { role ->
            val selected = role == activeRole
            val chipBg = if (selected) {
                Brush.horizontalGradient(listOf(Indigo600, Purple600))
            } else {
                Brush.horizontalGradient(listOf(Color(0xFF282560), Color(0xFF282560)))
            }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("role_chip_${role.name.lowercase()}")
                    .clip(RoundedCornerShape(999.dp))
                    .background(chipBg)
                    .clickable { onSelectRole(role) }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = iconForRole(role),
                        contentDescription = role.shortLabel,
                        tint = if (selected) PureWhite else Color(0xFFC7D2FE),
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = role.shortLabel,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (selected) PureWhite else Color(0xFFE0E7FF),
                        maxLines = 1
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (selected) Teal400.copy(alpha = 0.25f) else Color(0x33FFFFFF))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = role.badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) Teal400 else Color(0xFFC7D2FE),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EduTopBar(
    title: String,
    subtitle: String,
    queuedBioCount: Int,
    onMenuClick: () -> Unit,
    onAiClick: () -> Unit,
    showMenuButton: Boolean = true,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showMenuButton) {
                IconButton(
                    onClick = onMenuClick,
                    modifier = Modifier.testTag("sidebar_toggle_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = "Open navigation sidebar",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            } else {
                Spacer(Modifier.width(8.dp))
            }

            // Brand Crest dot
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.linearGradient(listOf(Indigo700, Teal600))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.School,
                    contentDescription = "EduSphere logo",
                    tint = PureWhite,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = EduTheme.colors.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (queuedBioCount > 0) {
                Box(
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(EduTheme.colors.warningBg)
                        .padding(horizontal = 7.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "$queuedBioCount Q",
                        style = MaterialTheme.typography.labelSmall,
                        color = EduTheme.colors.warningFg
                    )
                }
            }

            FilledTonalButton(
                onClick = onAiClick,
                modifier = Modifier
                    .testTag("open_ai_button")
                    .heightIn(min = 48.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = EduTheme.colors.purpleBg,
                    contentColor = EduTheme.colors.purpleFg
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "AI Assistant",
                    modifier = Modifier.size(17.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text("AI", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun SidebarDrawerContent(
    activeModule: ErpModule,
    schoolName: String,
    academicYear: String,
    activeRoleLabel: String = "School Owner",
    allowedModules: Set<ErpModule> = ErpModule.entries.toSet(),
    collapsed: Boolean = false,
    onSelectModule: (ErpModule) -> Unit,
    onOpenAi: () -> Unit,
    onToggleCollapse: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(if (collapsed) 76.dp else 270.dp)
            .background(EduTheme.colors.sidebarBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 10.dp, vertical = 12.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (collapsed) Arrangement.Center else Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.linearGradient(listOf(Indigo500, Teal400))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.School, contentDescription = "School Management", tint = PureWhite, modifier = Modifier.size(20.dp))
                }
                if (!collapsed) {
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "School Mgmt",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = PureWhite
                        )
                        Text(
                            text = "AY $academicYear",
                            style = MaterialTheme.typography.labelSmall,
                            color = Teal400
                        )
                    }
                }
            }
            if (onToggleCollapse != null && !collapsed) {
                IconButton(onClick = onToggleCollapse) {
                    Icon(
                        Icons.AutoMirrored.Rounded.MenuOpen,
                        contentDescription = "Collapse sidebar",
                        tint = Color(0xFFC7D2FE)
                    )
                }
            }
        }

        if (!collapsed) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0x22FFFFFF))
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Column {
                    Text(
                        text = schoolName,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFFE0E7FF),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Role: $activeRoleLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = Teal400,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        } else if (onToggleCollapse != null) {
            IconButton(
                onClick = onToggleCollapse,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Icon(Icons.Rounded.Menu, contentDescription = "Expand sidebar", tint = Color(0xFFC7D2FE))
            }
        }

        Spacer(Modifier.height(6.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            ErpModule.entries.filter { it in allowedModules }.forEach { module ->
                val selected = module == activeModule
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("nav_${module.name.lowercase()}")
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (selected) EduTheme.colors.sidebarActiveBg else Color.Transparent
                        )
                        .clickable { onSelectModule(module) }
                        .padding(horizontal = if (collapsed) 0.dp else 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = if (collapsed) Arrangement.Center else Arrangement.Start
                ) {
                    Icon(
                        imageVector = iconForModule(module),
                        contentDescription = module.label,
                        tint = if (selected) PureWhite else Color(0xFFA5B4FC),
                        modifier = Modifier.size(20.dp)
                    )
                    if (!collapsed) {
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = module.label,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) PureWhite else EduTheme.colors.sidebarFg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // AI Assistant Entry in Sidebar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("nav_ai_assistant")
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.horizontalGradient(listOf(Purple600, Indigo600)))
                .clickable(onClick = onOpenAi)
                .padding(horizontal = if (collapsed) 0.dp else 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (collapsed) Arrangement.Center else Arrangement.Start
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color(0x33FFFFFF)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = "AI Assistant", tint = PureWhite, modifier = Modifier.size(15.dp))
            }
            if (!collapsed) {
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = "AI Assistant Drawer",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = PureWhite,
                        maxLines = 1
                    )
                    Text(
                        text = "Live ERP Q&A • Gemini",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFEDE9FE),
                        maxLines = 1
                    )
                }
            }
        }
    }
}
