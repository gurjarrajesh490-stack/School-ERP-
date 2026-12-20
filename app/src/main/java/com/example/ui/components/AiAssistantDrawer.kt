package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.AiChatMessage
import com.example.ai.AiUiState
import com.example.core.formatInr
import com.example.ui.theme.*
import com.example.viewmodel.ErpUiSnapshot

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantDrawerSheet(
    snapshot: ErpUiSnapshot,
    messages: List<AiChatMessage>,
    aiState: AiUiState,
    onSendPrompt: (String) -> Unit,
    onClearChat: () -> Unit,
    onDismiss: () -> Unit,
) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val isBusy = aiState is AiUiState.Loading || aiState is AiUiState.Streaming

    LaunchedEffect(messages.size, aiState) {
        val target = messages.size + (if (aiState is AiUiState.Streaming || aiState is AiUiState.Loading) 1 else 0)
        if (target > 0) listState.animateScrollToItem(target - 1)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxHeight(0.88f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(Indigo950, Purple700)))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(PureWhite.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = "AI", tint = Teal400)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "EduSphere AI Assistant",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = PureWhite
                    )
                    Text(
                        "Grounded in live Room ERP data",
                        style = MaterialTheme.typography.labelSmall,
                        color = Indigo100
                    )
                }
                IconButton(onClick = onClearChat) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear chat", tint = PureWhite)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close AI drawer", tint = PureWhite)
                }
            }

            // Live Context Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusBadge("Attendance ${snapshot.attendanceRatePct}%", EduTheme.colors.tealBg, EduTheme.colors.tealFg)
                StatusBadge("Collected ${formatInr(snapshot.totalCollectedInr)}", EduTheme.colors.successBg, EduTheme.colors.successFg)
                StatusBadge("Due ${formatInr(snapshot.totalPendingInr)}", EduTheme.colors.warningBg, EduTheme.colors.warningFg)
                StatusBadge("${snapshot.queuedBiometricCount} Bio Queued", EduTheme.colors.purpleBg, EduTheme.colors.purpleFg)
            }

            // Quick Prompt Suggestions
            val suggestions = listOf(
                "Summarize pending fee dues in ₹",
                "Who is absent or late today?",
                "What pending tasks need principal approval?",
                "Give a fleet GPS & biometric health check"
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                suggestions.forEach { prompt ->
                    SuggestionChip(
                        onClick = { if (!isBusy) onSendPrompt(prompt) },
                        label = { Text(prompt, style = MaterialTheme.typography.labelMedium) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            // Message Thread
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    ChatBubble(isUser = msg.isUser, text = msg.text, timestamp = msg.timestamp)
                }

                when (aiState) {
                    is AiUiState.Loading -> {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(10.dp))
                                Text("Analyzing live ERP snapshot…", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    is AiUiState.Streaming -> {
                        item {
                            ChatBubble(isUser = false, text = aiState.partialText, timestamp = "Live…")
                        }
                    }
                    is AiUiState.Error -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = EduTheme.colors.dangerBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.ErrorOutline, contentDescription = "Error", tint = EduTheme.colors.dangerFg)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = aiState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = EduTheme.colors.dangerFg,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                    AiUiState.Idle -> Unit
                }
            }

            // Input Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_prompt_input"),
                        placeholder = { Text("Ask about fees, attendance, tasks…") },
                        singleLine = false,
                        maxLines = 3,
                        shape = RoundedCornerShape(16.dp)
                    )
                    FilledIconButton(
                        onClick = {
                            if (inputText.isNotBlank() && !isBusy) {
                                onSendPrompt(inputText)
                                inputText = ""
                            }
                        },
                        enabled = inputText.isNotBlank() && !isBusy,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("ai_send_button"),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = Indigo700,
                            contentColor = PureWhite
                        )
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send message")
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(isUser: Boolean, text: String, timestamp: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 310.dp),
            shape = RoundedCornerShape(
                topStart = 16.dp, topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 16.dp
            ),
            color = if (isUser) Indigo700 else MaterialTheme.colorScheme.surface,
            tonalElevation = if (isUser) 0.dp else 1.dp
        ) {
            Column(modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp)) {
                Text(
                    text = formatBoldText(text),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser) PureWhite else MaterialTheme.colorScheme.onSurface
                )
                if (timestamp.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = timestamp,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isUser) Indigo100 else EduTheme.colors.mutedText
                    )
                }
            }
        }
    }
}

private fun formatBoldText(raw: String): AnnotatedString = buildAnnotatedString {
    var i = 0
    while (i < raw.length) {
        if (i + 1 < raw.length && raw[i] == '*' && raw[i + 1] == '*') {
            val end = raw.indexOf("**", i + 2)
            if (end != -1) {
                pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                append(raw.substring(i + 2, end))
                pop()
                i = end + 2
                continue
            }
        }
        append(raw[i])
        i++
    }
}
