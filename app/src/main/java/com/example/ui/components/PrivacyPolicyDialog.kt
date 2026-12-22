package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.EduTheme

@Composable
fun PrivacyPolicyDialog(
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                Icons.Rounded.PrivacyTip,
                contentDescription = "Privacy Policy",
                tint = EduTheme.colors.indigoFg
            )
        },
        title = { Text("Privacy Policy & Data Safety") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PolicySection(
                    title = "1. Data We Collect",
                    body = "When you sign in with Google, we receive your name, email address, and Google user ID to authenticate your account. School records you create (students, attendance, fees, staff, exams, and routes) are entered directly by you."
                )
                PolicySection(
                    title = "2. Foreground Location (Optional)",
                    body = "Location permission is requested only when a driver taps \"Use My Live Phone GPS\". Coordinates are collected strictly in the foreground while tracking is active. We never track location in the background."
                )
                PolicySection(
                    title = "3. Storage & Security",
                    body = "Your records are stored locally on your device and synced over HTTPS/TLS to your private account scope in Firebase Cloud Firestore. We do not sell user data or serve third-party ads."
                )
                PolicySection(
                    title = "4. Account & Data Deletion",
                    body = "You can permanently delete your account, cloud backup records, and local app data at any time from Settings → Delete Account & Data."
                )
                PolicySection(
                    title = "5. Contact & Support",
                    body = "For privacy or data requests, contact your school administrator or the app developer via the Google Play listing."
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun PolicySection(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = EduTheme.colors.mutedText
        )
    }
}
