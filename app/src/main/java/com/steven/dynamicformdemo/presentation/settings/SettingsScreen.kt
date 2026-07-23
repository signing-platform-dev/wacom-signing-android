package com.steven.dynamicformdemo.presentation.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.steven.dynamicformdemo.BuildConfig
import com.steven.dynamicformdemo.data.connection.ConnectionState
import com.steven.dynamicformdemo.presentation.common.SigningCard
import com.steven.dynamicformdemo.presentation.common.SigningHeaderCard
import com.steven.dynamicformdemo.presentation.common.SigningInfoRow
import com.steven.dynamicformdemo.presentation.common.SigningMetric
import com.steven.dynamicformdemo.presentation.common.SigningSectionHeader
import com.steven.dynamicformdemo.presentation.common.SigningSpacing
import com.steven.dynamicformdemo.presentation.common.SigningStatusPill
import com.steven.dynamicformdemo.presentation.common.SigningStatusTone

@Composable
fun SettingsScreen(
    displayName: String,
    role: String,
    connectionState: ConnectionState,
    onRequestSync: () -> Unit,
    onOpenPendingSync: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(SigningSpacing.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(SigningSpacing.SectionGap)
    ) {
        item {
            SigningHeaderCard(
                label = "Device Settings",
                title = "Settings",
                subtitle = "View app, offline cache, sync, and backend connection information for this tablet.",
                metrics = listOf(
                    SigningMetric(
                        label = "App Version",
                        value = BuildConfig.VERSION_NAME
                    ),
                    SigningMetric(
                        label = "Storage",
                        value = "Room"
                    )
                )
            )
        }

        item {
            AppInfoCard()
        }

        item {
            UserSessionCard(
                displayName = displayName,
                role = role
            )
        }

        item {
            BackendStatusCard(
                connectionState = connectionState
            )
        }

        item {
            SyncSettingsCard(
                onRequestSync = onRequestSync,
                onOpenPendingSync = onOpenPendingSync
            )
        }

        item {
            FutureSettingsCard()
        }
    }
}

@Composable
private fun AppInfoCard() {
    SigningCard {
        SigningSectionHeader(
            title = "App Information",
            subtitle = "Basic installation and local storage details."
        )

        SigningInfoRow(
            label = "Application ID",
            value = BuildConfig.APPLICATION_ID
        )

        SigningInfoRow(
            label = "Version",
            value = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
        )

        SigningInfoRow(
            label = "Offline Database",
            value = "signing_app.db"
        )

        SigningInfoRow(
            label = "Database Type",
            value = "Room SQLite"
        )
    }
}

@Composable
private fun UserSessionCard(
    displayName: String,
    role: String
) {
    SigningCard {
        SigningSectionHeader(
            title = "Current Session",
            subtitle = "The currently logged-in mobile user."
        )

        SigningInfoRow(
            label = "User",
            value = displayName
        )

        SigningInfoRow(
            label = "Role",
            value = role
        )

        SigningInfoRow(
            label = "Session",
            value = "Active"
        )
    }
}

@Composable
private fun BackendStatusCard(
    connectionState: ConnectionState
) {
    SigningCard {
        SigningSectionHeader(
            title = "Backend Connection",
            subtitle = "This checks whether the app can actually reach the API."
        )

        SigningStatusPill(
            text = connectionState.status.displayText,
            tone = connectionStatusTone(connectionState.status.displayText)
        )

        SigningInfoRow(
            label = "Message",
            value = connectionState.message
        )

        SigningInfoRow(
            label = "Last Updated",
            value = formatDateForCard(connectionState.lastUpdatedUtc.orEmpty())
        )
    }
}

@Composable
private fun SyncSettingsCard(
    onRequestSync: () -> Unit,
    onOpenPendingSync: () -> Unit
) {
    SigningCard {
        SigningSectionHeader(
            title = "Offline Sync",
            subtitle = "Controls for saved offline submissions."
        )

        SigningInfoRow(
            label = "Manual Sync",
            value = "Available from Pending Sync screen"
        )

        SigningInfoRow(
            label = "Background Sync",
            value = "Scheduled with WorkManager"
        )

        SigningInfoRow(
            label = "Network Rule",
            value = "Runs only when network is connected"
        )

        SigningInfoRow(
            label = "Interval",
            value = "Android decides timing, usually 15+ minutes"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onRequestSync,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Request Sync",
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onOpenPendingSync,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Open Pending Sync",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun FutureSettingsCard() {
    SigningCard {
        SigningSectionHeader(
            title = "Enterprise Settings Coming Later",
            subtitle = "These should be added carefully because they affect deployment and offline behavior."
        )

        DisabledSettingsRow(
            label = "Device Registration",
            value = "Later"
        )

        DisabledSettingsRow(
            label = "Reset Detection",
            value = "Later"
        )

        DisabledSettingsRow(
            label = "MDM Policy Status",
            value = "Later"
        )

        DisabledSettingsRow(
            label = "Editable API Base URL",
            value = "Admin only"
        )

        DisabledSettingsRow(
            label = "Certificate / Security Info",
            value = "Later"
        )
    }
}

@Composable
private fun DisabledSettingsRow(
    label: String,
    value: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        color = Color(0xFFF0F3F7) // fixed light gray; parent SigningCard is always white regardless of theme
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = label,
                modifier = Modifier
                    .weight(0.70f)
                    .then(Modifier),
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF5B6472), // nested inside always-white SigningCard; avoid theme colors that flip in dark mode
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = value,
                modifier = Modifier.weight(0.30f),
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF5B6472)
            )
        }
    }
}

private fun connectionStatusTone(status: String): SigningStatusTone {
    return when {
        status.equals("Online", ignoreCase = true) -> SigningStatusTone.Success
        status.equals("Offline Cache", ignoreCase = true) -> SigningStatusTone.Warning
        status.equals("Offline No Cache", ignoreCase = true) -> SigningStatusTone.Error
        status.equals("Syncing", ignoreCase = true) -> SigningStatusTone.Info
        else -> SigningStatusTone.Neutral
    }
}

private fun formatDateForCard(value: String): String {
    if (value.isBlank()) {
        return "Not yet"
    }

    return value.take(19).replace("T", " ")
}