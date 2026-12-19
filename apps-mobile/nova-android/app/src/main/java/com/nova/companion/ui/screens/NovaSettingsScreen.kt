package com.nova.companion.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.nova.companion.data.local.AppApprovalRegistry
import com.nova.companion.memory.PersonalMemoryEngine
import com.nova.companion.notification.NotificationAlertPreferences
import com.nova.companion.ui.components.NovaGlassCard
import com.nova.companion.ui.components.NovaSectionHeader
import com.nova.companion.ui.components.NovaStatusPill
import com.nova.companion.ui.theme.NovaColors
import com.nova.companion.ui.theme.NovaSpacing
import com.nova.companion.voice.identity.VoiceIdentityManager

@Composable
fun NovaSettingsScreen(
    onRequestMicPermission: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var alertsEnabled by remember { mutableStateOf(NotificationAlertPreferences.isAlertsEnabled(context)) }
    var voiceEnabled by remember { mutableStateOf(NotificationAlertPreferences.isVoiceAnnouncementEnabled(context)) }
    var soundEnabled by remember { mutableStateOf(NotificationAlertPreferences.isSoundEnabled(context)) }
    val approvedPackages = remember { AppApprovalRegistry.getApprovedPackages(context) }
    val ownerName = remember { VoiceIdentityManager.getOwnerName(context) }

    val hasMicPermission = ContextCompat.checkSelfPermission(
        context, Manifest.permission.RECORD_AUDIO
    ) == PackageManager.PERMISSION_GRANTED

    val hasNotificationPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
            context, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    } else true

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = NovaSpacing.Lg,
            end = NovaSpacing.Lg,
            top = NovaSpacing.Lg,
            bottom = 112.dp
        ),
        verticalArrangement = Arrangement.spacedBy(NovaSpacing.Lg)
    ) {
        item {
            Text(text = "Settings", style = MaterialTheme.typography.headlineMedium)
        }

        // Voice Preferences
        item {
            NovaSectionHeader(title = "Voice & Announcements")
            Spacer(modifier = Modifier.height(NovaSpacing.Sm))
            NovaGlassCard(modifier = Modifier.fillMaxWidth()) {
                SettingToggleRow(
                    title = "Voice announcements",
                    subtitle = "Speak verified incoming messages naturally",
                    checked = voiceEnabled,
                    onCheckedChange = {
                        voiceEnabled = it
                        NotificationAlertPreferences.setVoiceAnnouncementEnabled(context, it)
                    }
                )
                Spacer(modifier = Modifier.height(NovaSpacing.Sm))
                SettingToggleRow(
                    title = "Notification alerts",
                    subtitle = "Display companion notifications for approved apps",
                    checked = alertsEnabled,
                    onCheckedChange = {
                        alertsEnabled = it
                        NotificationAlertPreferences.setAlertsEnabled(context, it)
                    }
                )
                Spacer(modifier = Modifier.height(NovaSpacing.Sm))
                SettingToggleRow(
                    title = "Alert sound",
                    subtitle = "Play notification chime for high-priority events",
                    checked = soundEnabled,
                    onCheckedChange = {
                        soundEnabled = it
                        NotificationAlertPreferences.setSoundEnabled(context, it)
                    }
                )
            }
        }

        // Permissions & System Status
        item {
            NovaSectionHeader(title = "Permissions & Services")
            Spacer(modifier = Modifier.height(NovaSpacing.Sm))
            NovaGlassCard(modifier = Modifier.fillMaxWidth()) {
                PermissionRow(
                    title = "Microphone",
                    granted = hasMicPermission,
                    onAction = onRequestMicPermission
                )
                Spacer(modifier = Modifier.height(NovaSpacing.Md))
                PermissionRow(
                    title = "Notifications",
                    granted = hasNotificationPermission,
                    onAction = onRequestNotificationPermission
                )
                Spacer(modifier = Modifier.height(NovaSpacing.Md))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Notification Listener", style = MaterialTheme.typography.titleSmall)
                        Text("Manage Android notification access", style = MaterialTheme.typography.bodyMedium)
                    }
                    TextButton(onClick = {
                        context.startActivity(
                            Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                        )
                    }) {
                        Text("Open", color = NovaColors.AccentSecondary)
                    }
                }
            }
        }

        // Approved Applications
        item {
            NovaSectionHeader(title = "Approved Applications")
            Spacer(modifier = Modifier.height(NovaSpacing.Sm))
            NovaGlassCard(modifier = Modifier.fillMaxWidth()) {
                if (approvedPackages.isEmpty()) {
                    Text("No apps approved yet.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(NovaSpacing.Xs)) {
                        approvedPackages.sorted().forEach { pkg ->
                            Text(text = pkg, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }

        // Privacy & Identity
        item {
            NovaSectionHeader(title = "Identity & Privacy")
            Spacer(modifier = Modifier.height(NovaSpacing.Sm))
            NovaGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Spoken Name", style = MaterialTheme.typography.titleSmall)
                        Text(ownerName, style = MaterialTheme.typography.bodyMedium)
                    }
                    TextButton(onClick = { PersonalMemoryEngine.clearAll() }) {
                        Text("Clear Memory", color = NovaColors.Error)
                    }
                }
            }
        }

        // Device & Build Info
        item {
            NovaSectionHeader(title = "Device")
            Spacer(modifier = Modifier.height(NovaSpacing.Sm))
            NovaGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("${Build.MANUFACTURER} ${Build.MODEL}", style = MaterialTheme.typography.titleSmall)
                Text("Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})", style = MaterialTheme.typography.bodyMedium)
                Text("NOVA 2.0 • Phase 73 Native UI", style = MaterialTheme.typography.bodyMedium, color = NovaColors.AccentSecondary)
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = NovaSpacing.Md)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = NovaColors.Void,
                checkedTrackColor = NovaColors.AccentSecondary
            )
        )
    }
}

@Composable
private fun PermissionRow(
    title: String,
    granted: Boolean,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, style = MaterialTheme.typography.titleSmall)
        if (granted) {
            NovaStatusPill("Granted", NovaColors.Success, NovaColors.SuccessSoft)
        } else {
            TextButton(onClick = onAction) {
                Text("Grant", color = NovaColors.AccentSecondary)
            }
        }
    }
}
