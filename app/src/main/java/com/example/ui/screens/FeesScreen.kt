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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.formatInr
import com.example.core.sharePlainText
import com.example.data.FeeInvoiceEntity
import com.example.data.PaymentMethod
import com.example.ui.components.*
import com.example.ui.theme.EduTheme
import com.example.ui.theme.Indigo700
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PureWhite

@Composable
fun FeesScreen(
    schoolName: String,
    invoices: List<FeeInvoiceEntity>,
    onCollectFee: (FeeInvoiceEntity, Int, PaymentMethod) -> Unit,
    onCreateInvoice: (studentName: String, className: String, title: String, amount: Int, dueDate: String) -> Unit,
    onSendReminders: () -> Unit,
) {
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }
    var filterStatus by remember { mutableStateOf("All") }
    var checkoutInvoice by remember { mutableStateOf<FeeInvoiceEntity?>(null) }
    var receiptInvoice by remember { mutableStateOf<FeeInvoiceEntity?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val collectedTotal = invoices.sumOf { it.paidInr.toLong() }
    val pendingTotal = invoices.sumOf { (it.amountInr - it.paidInr).coerceAtLeast(0).toLong() }

    val filtered = remember(invoices, search, filterStatus) {
        invoices.filter { inv ->
            val stOk = filterStatus == "All" || inv.status.equals(filterStatus, ignoreCase = true)
            val qOk = search.isBlank() ||
                inv.studentName.contains(search, ignoreCase = true) ||
                inv.invoiceNo.contains(search, ignoreCase = true) ||
                inv.title.contains(search, ignoreCase = true)
            stOk && qOk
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
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard(
                    label = "Total Collected",
                    value = formatInr(collectedTotal),
                    subtitle = "UPI & Bank",
                    icon = Icons.Rounded.Verified,
                    accentBg = EduTheme.colors.successBg,
                    accentFg = EduTheme.colors.successFg,
                    useMono = true,
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    label = "Pending Dues",
                    value = formatInr(pendingTotal),
                    subtitle = "${invoices.count { it.status != "Paid" }} Invoices",
                    icon = Icons.Rounded.Schedule,
                    accentBg = EduTheme.colors.warningBg,
                    accentFg = EduTheme.colors.warningFg,
                    useMono = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { showCreateDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("create_invoice_btn")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "New Invoice", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("New Invoice")
                }
                FilledTonalButton(
                    onClick = onSendReminders,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("send_reminders_btn")
                ) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = "Send Reminders", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Auto Reminders")
                }
            }

            SearchInputField(
                query = search,
                onQueryChange = { search = it },
                placeholder = "Search invoice, student, fee head…",
                testTag = "fee_search_input"
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Pending", "Partial", "Overdue", "Paid").forEach { st ->
                    FilterChip(
                        selected = filterStatus == st,
                        onClick = { filterStatus = st },
                        label = { Text(st) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { inv ->
                val due = (inv.amountInr - inv.paidInr).coerceAtLeast(0)
                val (bg, fg) = BadgeColorsForStatus(inv.status)
                ErpCard(contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(inv.studentName, style = MaterialTheme.typography.titleMedium)
                            Text("${inv.invoiceNo}  •  ${inv.className}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily), color = EduTheme.colors.mutedText)
                            Text(inv.title, style = MaterialTheme.typography.bodySmall, color = EduTheme.colors.mutedText)
                        }
                        StatusBadge(inv.status, bg, fg)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Total ${formatInr(inv.amountInr)}  •  Paid ${formatInr(inv.paidInr)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily)
                            )
                            Text(
                                text = if (due > 0) "Balance: ${formatInr(due)} (Due ${inv.dueDate})" else "Receipt: ${inv.receiptNo}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (due > 0) EduTheme.colors.dangerFg else EduTheme.colors.successFg
                            )
                        }
                        if (due > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        sharePlainText(
                                            context = context,
                                            subject = "Fee Reminder: ${inv.invoiceNo}",
                                            body = buildString {
                                                appendLine("$schoolName • Fee Reminder")
                                                appendLine("Student: ${inv.studentName} (${inv.className})")
                                                appendLine("Invoice: ${inv.invoiceNo} - ${inv.title}")
                                                appendLine("Balance Due: ${formatInr(due)}")
                                                appendLine("Due Date: ${inv.dueDate}")
                                                append("Please clear dues at the earliest. Thank you!")
                                            }
                                        )
                                    },
                                    modifier = Modifier.testTag("share_fee_reminder_${inv.id}")
                                ) {
                                    Icon(
                                        Icons.Rounded.Share,
                                        contentDescription = stringResource(R.string.cd_send_fee_reminder),
                                        tint = Indigo700
                                    )
                                }
                                Button(
                                    onClick = { checkoutInvoice = inv },
                                    colors = ButtonDefaults.buttonColors(containerColor = Indigo700, contentColor = PureWhite),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("collect_fee_${inv.id}")
                                ) {
                                    Text("Pay / Collect")
                                }
                            }
                        } else {
                            OutlinedButton(
                                onClick = { receiptInvoice = inv },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.ReceiptLong, contentDescription = "Receipt", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Receipt")
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    // UPI / Card / Net Banking / Wallet Checkout Modal
    checkoutInvoice?.let { inv ->
        val due = (inv.amountInr - inv.paidInr).coerceAtLeast(0)
        var amountInput by remember(inv.id) { mutableStateOf(due.toString()) }
        var selectedMethod by remember { mutableStateOf(PaymentMethod.UPI) }

        AlertDialog(
            onDismissRequest = { checkoutInvoice = null },
            title = { Text("Collect Fee Checkout") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${inv.studentName} • ${inv.invoiceNo}", style = MaterialTheme.typography.titleSmall)
                    Text("Balance Due: ${formatInr(due)}", style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily), color = EduTheme.colors.indigoFg)
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { amountInput = it.filter(Char::isDigit) },
                        label = { Text("Amount to Pay (₹)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("checkout_amount_input")
                    )
                    Text("Select Payment Method:", style = MaterialTheme.typography.labelLarge)
                    PaymentMethod.entries.forEach { method ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            RadioButton(selected = selectedMethod == method, onClick = { selectedMethod = method })
                            Text(method.label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val pay = (amountInput.toIntOrNull() ?: 0).coerceIn(1, due.coerceAtLeast(1))
                        onCollectFee(inv, pay, selectedMethod)
                        checkoutInvoice = null
                    },
                    modifier = Modifier.testTag("confirm_payment_btn")
                ) {
                    Text("Confirm ₹${amountInput.ifBlank { "0" }}")
                }
            },
            dismissButton = { TextButton(onClick = { checkoutInvoice = null }) { Text("Cancel") } }
        )
    }

    // Digital Receipt Modal
    receiptInvoice?.let { inv ->
        AlertDialog(
            onDismissRequest = { receiptInvoice = null },
            title = { Text("Digital Fee Receipt") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge("PAID • VERIFIED", EduTheme.colors.successBg, EduTheme.colors.successFg)
                    Spacer(Modifier.height(4.dp))
                    Text("Receipt No: ${inv.receiptNo}", style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily))
                    Text("Invoice: ${inv.invoiceNo}")
                    Text("Student: ${inv.studentName} (${inv.className})")
                    Text("Fee Head: ${inv.title}")
                    Text("Amount Paid: ${formatInr(inv.paidInr)}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontFamily = MonoFontFamily))
                    Text("Method: ${inv.paymentMethod.ifBlank { "UPI / Online" }}")
                    Text("Date: ${inv.paidAt.ifBlank { "Today" }}")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        sharePlainText(
                            context = context,
                            subject = "Fee Receipt ${inv.receiptNo}",
                            body = buildString {
                                appendLine("$schoolName • Official Fee Receipt")
                                appendLine("Status: PAID • VERIFIED")
                                appendLine("Receipt No: ${inv.receiptNo}")
                                appendLine("Invoice: ${inv.invoiceNo}")
                                appendLine("Student: ${inv.studentName} (${inv.className})")
                                appendLine("Fee Head: ${inv.title}")
                                appendLine("Amount Paid: ${formatInr(inv.paidInr)}")
                                appendLine("Method: ${inv.paymentMethod.ifBlank { "UPI / Online" }}")
                                append("Date: ${inv.paidAt.ifBlank { "Today" }}")
                            }
                        )
                    },
                    modifier = Modifier.testTag("share_receipt_btn")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = stringResource(R.string.cd_share_receipt), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share Receipt")
                }
            },
            dismissButton = { TextButton(onClick = { receiptInvoice = null }) { Text("Close") } }
        )
    }

    if (showCreateDialog) {
        var student by remember { mutableStateOf("") }
        var className by remember { mutableStateOf("Class 10-A") }
        var title by remember { mutableStateOf("Q4 Tuition Fee") }
        var amount by remember { mutableStateOf("18500") }
        var due by remember { mutableStateOf("31 Dec 2025") }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Generate Fee Invoice") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = student, onValueChange = { student = it }, label = { Text("Student Name*") }, singleLine = true)
                    OutlinedTextField(value = className, onValueChange = { className = it }, label = { Text("Class") }, singleLine = true)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Fee Description") }, singleLine = true)
                    OutlinedTextField(value = amount, onValueChange = { amount = it.filter(Char::isDigit) }, label = { Text("Amount (₹)") }, singleLine = true)
                    OutlinedTextField(value = due, onValueChange = { due = it }, label = { Text("Due Date") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (student.isNotBlank()) {
                            onCreateInvoice(student, className, title, amount.toIntOrNull() ?: 1000, due)
                            showCreateDialog = false
                        }
                    },
                    enabled = student.isNotBlank()
                ) { Text("Create Invoice") }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") } }
        )
    }
}
