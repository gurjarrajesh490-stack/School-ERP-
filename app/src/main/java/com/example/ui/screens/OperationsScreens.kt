package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.dialPhoneNumber
import com.example.core.formatInr
import com.example.core.sharePlainText
import com.example.data.InventoryItemEntity
import com.example.data.LibraryBookEntity
import com.example.data.STAFF_ASSIGNABLE_ROLES
import com.example.data.StaffMemberEntity
import com.example.data.defaultModulesCsvForRole
import com.example.ui.components.BadgeColorsForStatus
import com.example.ui.components.ErpCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.EduTheme
import com.example.ui.theme.MonoFontFamily

@Composable
fun InventoryScreen(
    items: List<InventoryItemEntity>,
    onAddItem: (name: String, category: String, qty: Int, minStock: Int, price: Int) -> Unit,
    onAdjustStock: (InventoryItemEntity, Int) -> Unit,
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
                Text("Inventory & Assets", style = MaterialTheme.typography.headlineSmall)
                Text("Stock, barcodes & maintenance log", style = MaterialTheme.typography.bodySmall, color = EduTheme.colors.mutedText)
            }
            Button(onClick = { showAdd = true }, modifier = Modifier.heightIn(min = 48.dp)) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Asset", modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add")
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(items, key = { it.id }) { item ->
                val (bg, fg) = BadgeColorsForStatus(item.condition)
                ErpCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, style = MaterialTheme.typography.titleMedium)
                            Text("SKU: ${item.skuBarcode}  •  ${item.category}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily), color = EduTheme.colors.mutedText)
                            Text("Unit: ${formatInr(item.unitPriceInr)}  •  Maint: ${item.lastMaintenance}", style = MaterialTheme.typography.bodySmall, color = EduTheme.colors.mutedText)
                        }
                        StatusBadge(item.condition, bg, fg)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Stock: ${item.quantity} (Min ${item.minStock})",
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            FilledTonalIconButton(onClick = { onAdjustStock(item, -1) }) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Decrease stock")
                            }
                            FilledTonalIconButton(onClick = { onAdjustStock(item, 1) }) {
                                Icon(Icons.Rounded.Add, contentDescription = "Increase stock")
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Science Lab") }
        var qty by remember { mutableStateOf("10") }
        var min by remember { mutableStateOf("5") }
        var price by remember { mutableStateOf("2500") }

        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add Inventory Asset") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Asset Name*") }, singleLine = true)
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = qty, onValueChange = { qty = it.filter(Char::isDigit) }, label = { Text("Qty") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = min, onValueChange = { min = it.filter(Char::isDigit) }, label = { Text("Min Alert") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = price, onValueChange = { price = it.filter(Char::isDigit) }, label = { Text("Unit Price (₹)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onAddItem(name, category, qty.toIntOrNull() ?: 1, min.toIntOrNull() ?: 5, price.toIntOrNull() ?: 0)
                            showAdd = false
                        }
                    },
                    enabled = name.isNotBlank()
                ) { Text("Save Asset") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun HrPayrollScreen(
    schoolName: String,
    activeRbacRole: String,
    staff: List<StaffMemberEntity>,
    onAddStaff: (name: String, role: String, department: String, email: String, phone: String, salaryInr: Int, assignedModulesCsv: String) -> Unit,
    onSwitchRoleView: (String) -> Unit,
    onApproveLeave: (StaffMemberEntity) -> Unit,
    onPaySalary: (StaffMemberEntity) -> Unit,
    onRunAllPayroll: () -> Unit,
) {
    val context = LocalContext.current
    var slipMember by remember { mutableStateOf<StaffMemberEntity?>(null) }
    var showCreateStaff by remember { mutableStateOf(false) }
    val monthlyPayroll = staff.sumOf { it.salaryInr.toLong() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ErpCard(containerColor = EduTheme.colors.purpleBg, contentPadding = 14.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Monthly Payroll • ${staff.size} Staff", style = MaterialTheme.typography.labelLarge, color = EduTheme.colors.purpleFg)
                        Text(formatInr(monthlyPayroll), style = MaterialTheme.typography.headlineMedium.copy(fontFamily = MonoFontFamily), color = EduTheme.colors.purpleFg)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilledTonalButton(
                            onClick = { showCreateStaff = true },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("create_staff_button")
                        ) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = "Create Staff", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Create")
                        }
                        Button(onClick = onRunAllPayroll, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text("Pay All")
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Active View: $activeRbacRole  •  Tap 'View as Role' on any staff card to see their workspace.",
                    style = MaterialTheme.typography.labelSmall,
                    color = EduTheme.colors.purpleFg
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(staff, key = { it.id }) { m ->
                val (pBg, pFg) = BadgeColorsForStatus(m.payrollStatus)
                val duties = m.assignedModulesCsv.ifBlank { defaultModulesCsvForRole(m.role) }
                ErpCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(m.name, style = MaterialTheme.typography.titleMedium)
                            Text("${m.empCode} • ${m.role} • ${m.department}", style = MaterialTheme.typography.bodySmall, color = EduTheme.colors.mutedText)
                            if (m.email.isNotBlank()) {
                                Text(m.email, style = MaterialTheme.typography.labelSmall, color = EduTheme.colors.indigoFg)
                            }
                            Text("Salary: ${formatInr(m.salaryInr)}/mo  •  Leaves: ${m.leaveBalance} left", style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily))
                        }
                        StatusBadge(m.payrollStatus, pBg, pFg)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Duties: $duties",
                        style = MaterialTheme.typography.labelSmall,
                        color = EduTheme.colors.mutedText
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (m.leaveStatus.startsWith("Pending")) {
                            FilledTonalButton(onClick = { onApproveLeave(m) }, modifier = Modifier.heightIn(min = 48.dp)) {
                                Text("Approve Leave (${m.leaveStatus.substringAfter(" ")})")
                            }
                        }
                        if (m.payrollStatus != "Paid") {
                            Button(onClick = { onPaySalary(m) }, modifier = Modifier.heightIn(min = 48.dp)) {
                                Text("Pay Salary")
                            }
                        }
                        OutlinedButton(
                            onClick = { onSwitchRoleView(m.role) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Visibility, contentDescription = "View as role", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("View as Role")
                        }
                        OutlinedButton(onClick = { slipMember = m }, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text("Slip")
                        }
                        if (m.phone.isNotBlank()) {
                            IconButton(onClick = { dialPhoneNumber(context, m.phone) }) {
                                Icon(Icons.Rounded.Call, contentDescription = "Call staff")
                            }
                        }
                        IconButton(
                            onClick = {
                                sharePlainText(
                                    context,
                                    "Staff Role Assignment - $schoolName",
                                    buildString {
                                        appendLine("$schoolName — Staff Assignment")
                                        appendLine("Name: ${m.name} (${m.empCode})")
                                        appendLine("Role: ${m.role} • ${m.department}")
                                        if (m.email.isNotBlank()) appendLine("Email: ${m.email}")
                                        appendLine("Assigned Duties: $duties")
                                    }
                                )
                            }
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = "Share staff assignment")
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (showCreateStaff) {
        var name by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var department by remember { mutableStateOf("Academics") }
        var salary by remember { mutableStateOf("35000") }
        var selectedRole by remember { mutableStateOf(STAFF_ASSIGNABLE_ROLES.first()) }
        val previewDuties = remember(selectedRole) { defaultModulesCsvForRole(selectedRole) }

        AlertDialog(
            onDismissRequest = { showCreateStaff = false },
            title = { Text("Create Staff Member") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Assign a role — each staff member gets the modules matching their job.",
                        style = MaterialTheme.typography.bodySmall,
                        color = EduTheme.colors.mutedText
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name*") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Staff Gmail / Email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Phone") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = salary,
                            onValueChange = { salary = it.filter(Char::isDigit) },
                            label = { Text("Salary (₹)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = department,
                        onValueChange = { department = it },
                        label = { Text("Department") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Select Staff Role", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        STAFF_ASSIGNABLE_ROLES.forEach { role ->
                            FilterChip(
                                selected = selectedRole == role,
                                onClick = { selectedRole = role },
                                label = { Text(role) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                    Surface(
                        color = EduTheme.colors.indigoBg,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Assigned Duties: $previewDuties",
                            style = MaterialTheme.typography.labelSmall,
                            color = EduTheme.colors.indigoFg,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onAddStaff(
                                name,
                                selectedRole,
                                department,
                                email,
                                phone,
                                salary.toIntOrNull() ?: 0,
                                previewDuties
                            )
                            showCreateStaff = false
                        }
                    },
                    enabled = name.isNotBlank(),
                    modifier = Modifier.testTag("save_staff_button")
                ) { Text("Create Staff") }
            },
            dismissButton = { TextButton(onClick = { showCreateStaff = false }) { Text("Cancel") } }
        )
    }

    slipMember?.let { m ->
        val hra = (m.salaryInr * 0.25).toInt()
        val basic = (m.salaryInr * 0.65).toInt()
        val da = m.salaryInr - basic - hra
        AlertDialog(
            onDismissRequest = { slipMember = null },
            title = { Text("Salary Slip • Dec 2025") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(m.name, style = MaterialTheme.typography.titleMedium)
                    Text("${m.empCode} • ${m.role}")
                    HorizontalDivider()
                    Text("Basic Pay: ${formatInr(basic)}", style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily))
                    Text("HRA (25%): ${formatInr(hra)}", style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily))
                    Text("DA & Allowances: ${formatInr(da)}", style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily))
                    HorizontalDivider()
                    Text("Net Credited: ${formatInr(m.salaryInr)}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontFamily = MonoFontFamily), color = EduTheme.colors.successFg)
                }
            },
            confirmButton = { Button(onClick = { slipMember = null }) { Text("Done") } }
        )
    }
}

@Composable
fun LibraryScreen(
    books: List<LibraryBookEntity>,
    onIssueBook: (LibraryBookEntity, String) -> Unit,
    onReturnBook: (LibraryBookEntity) -> Unit,
) {
    var issueTarget by remember { mutableStateOf<LibraryBookEntity?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Library Management", style = MaterialTheme.typography.headlineSmall)
            Text("ISBN catalog, issue/return & overdue fines (₹)", style = MaterialTheme.typography.bodySmall, color = EduTheme.colors.mutedText)
        }
        items(books, key = { it.id }) { book ->
            val available = (book.totalCopies - book.issuedCopies).coerceAtLeast(0)
            ErpCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(book.title, style = MaterialTheme.typography.titleMedium)
                        Text("${book.author} • ${book.category}", style = MaterialTheme.typography.bodySmall, color = EduTheme.colors.mutedText)
                        Text("ISBN: ${book.isbn}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily), color = EduTheme.colors.mutedText)
                    }
                    StatusBadge(
                        text = "$available / ${book.totalCopies} Free",
                        bg = if (available > 0) EduTheme.colors.successBg else EduTheme.colors.dangerBg,
                        fg = if (available > 0) EduTheme.colors.successFg else EduTheme.colors.dangerFg
                    )
                }
                if (book.fineInr > 0) {
                    Spacer(Modifier.height(6.dp))
                    StatusBadge("Overdue Fine: ${formatInr(book.fineInr)} • Last: ${book.lastIssuedTo}", EduTheme.colors.dangerBg, EduTheme.colors.dangerFg)
                } else if (book.lastIssuedTo.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text("Last issued to ${book.lastIssuedTo} (Due ${book.dueDate})", style = MaterialTheme.typography.labelSmall, color = EduTheme.colors.mutedText)
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { issueTarget = book },
                        enabled = available > 0,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Issue") }
                    OutlinedButton(
                        onClick = { onReturnBook(book) },
                        enabled = book.issuedCopies > 0,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Return") }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }

    issueTarget?.let { b ->
        var student by remember { mutableStateOf("Aarav Sharma") }
        AlertDialog(
            onDismissRequest = { issueTarget = null },
            title = { Text("Issue Book") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(b.title, style = MaterialTheme.typography.titleSmall)
                    OutlinedTextField(value = student, onValueChange = { student = it }, label = { Text("Student Name") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (student.isNotBlank()) {
                        onIssueBook(b, student)
                        issueTarget = null
                    }
                }) { Text("Confirm Issue") }
            },
            dismissButton = { TextButton(onClick = { issueTarget = null }) { Text("Cancel") } }
        )
    }
}
