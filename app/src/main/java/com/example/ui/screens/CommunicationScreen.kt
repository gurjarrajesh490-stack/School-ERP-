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
import androidx.compose.ui.unit.dp
import com.example.data.CommChannel
import com.example.data.CommunicationEntity
import com.example.ui.components.ErpCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.EduTheme

@Composable
fun CommunicationScreen(
    messages: List<CommunicationEntity>,
    onSendBroadcast: (channel: String, recipients: String, title: String, body: String) -> Unit
) {
    var channelFilter by remember { mutableStateOf("All") }
    var showCompose by remember { mutableStateOf(false) }

    val filtered = remember(messages, channelFilter) {
        messages.filter { channelFilter == "All" || it.channel.equals(channelFilter, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Communication Hub", style = MaterialTheme.typography.headlineSmall)
                    Text("SMS, Email, Push & In-App Chat", style = MaterialTheme.typography.bodySmall, color = EduTheme.colors.mutedText)
                }
                Button(onClick = { showCompose = true }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(Icons.Rounded.Campaign, contentDescription = "Compose", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Broadcast")
                }
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                (listOf("All") + CommChannel.entries.map { it.label }).forEach { ch ->
                    FilterChip(
                        selected = channelFilter == ch,
                        onClick = { channelFilter = ch },
                        label = { Text(ch) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { msg ->
                val (bg, fg) = when (msg.channel) {
                    "SMS" -> EduTheme.colors.warningBg to EduTheme.colors.warningFg
                    "Email" -> EduTheme.colors.indigoBg to EduTheme.colors.indigoFg
                    "Push" -> EduTheme.colors.purpleBg to EduTheme.colors.purpleFg
                    else -> EduTheme.colors.tealBg to EduTheme.colors.tealFg
                }
                ErpCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(msg.channel, bg, fg)
                        Text(msg.sentAt, style = MaterialTheme.typography.labelSmall, color = EduTheme.colors.mutedText)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(msg.title, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(msg.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("To: ${msg.recipientGroup}", style = MaterialTheme.typography.labelSmall, color = EduTheme.colors.mutedText)
                        StatusBadge("${msg.deliveryCount} • ${msg.status}", EduTheme.colors.successBg, EduTheme.colors.successFg)
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (showCompose) {
        var channel by remember { mutableStateOf("Push") }
        var recipients by remember { mutableStateOf("All Parents & Students") }
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showCompose = false },
            title = { Text("Send Broadcast") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CommChannel.entries.forEach { ch ->
                            FilterChip(selected = channel == ch.label, onClick = { channel = ch.label }, label = { Text(ch.label) }, modifier = Modifier.heightIn(min = 48.dp))
                        }
                    }
                    OutlinedTextField(value = recipients, onValueChange = { recipients = it }, label = { Text("Recipient Group") }, singleLine = true)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Subject / Title*") }, singleLine = true)
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Message Body*") }, minLines = 3)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank() && body.isNotBlank()) {
                            onSendBroadcast(channel, recipients, title, body)
                            showCompose = false
                        }
                    },
                    enabled = title.isNotBlank() && body.isNotBlank()
                ) { Text("Send Now") }
            },
            dismissButton = { TextButton(onClick = { showCompose = false }) { Text("Cancel") } }
        )
    }
}
