package com.nova.companion.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.MarkChatUnread
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.nova.companion.calendar.PersonalCalendarEngine
import com.nova.companion.task.commitment.CommitmentLedgerManager
import com.nova.companion.task.orchestration.PersonalTaskOrchestrator
import com.nova.companion.ui.components.NovaGlassCard
import com.nova.companion.ui.components.NovaQuickActionChip
import com.nova.companion.ui.components.NovaSectionHeader
import com.nova.companion.ui.components.NovaStatusPill
import com.nova.companion.ui.components.NovaVoiceOrb
import com.nova.companion.ui.navigation.NovaDestination
import com.nova.companion.ui.theme.NovaColors
import com.nova.companion.ui.theme.NovaSpacing
import com.nova.companion.voice.VoiceLifecycleState
import com.nova.companion.voice.identity.VoiceIdentityManager
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun NovaHomeScreen(
    voiceState: VoiceLifecycleState,
    onVoiceOrbClick: () -> Unit,
    onQuickPrompt: (String) -> Unit,
    onNavigate: (NovaDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ownerName = remember { VoiceIdentityManager.getOwnerName(context) }
    val pendingTasks = remember { PersonalTaskOrchestrator.getPendingTasks() }
    val commitments = remember { CommitmentLedgerManager.getPendingCommitments() }
    val upcomingEvents = remember { PersonalCalendarEngine.getUpcomingEvents() }

    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    val quickActions = remember {
        listOf(
            "Plan my day" to Icons.Outlined.AutoAwesome,
            "Check meetings" to Icons.Outlined.CalendarMonth,
            "My promises" to Icons.Outlined.Handshake,
            "Read messages" to Icons.Outlined.MarkChatUnread
        )
    }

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
        verticalArrangement = Arrangement.spacedBy(NovaSpacing.Xl)
    ) {
        // Identity & Status Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "NOVA",
                        style = MaterialTheme.typography.labelSmall,
                        color = NovaColors.AccentSecondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$greeting, $ownerName",
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
                NovaStatusPill(
                    label = if (voiceState == VoiceLifecycleState.ERROR) "Attention" else "Ready",
                    accentColor = if (voiceState == VoiceLifecycleState.ERROR) NovaColors.Error else NovaColors.Success,
                    backgroundColor = if (voiceState == VoiceLifecycleState.ERROR) NovaColors.ErrorSoft else NovaColors.SuccessSoft
                )
            }
        }

        // Central Voice Orb Card
        item {
            NovaGlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = NovaColors.BorderFocused
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    NovaVoiceOrb(
                        state = voiceState,
                        size = 116.dp,
                        onClick = onVoiceOrbClick
                    )
                    Spacer(modifier = Modifier.height(NovaSpacing.Sm))
                    Text(
                        text = "Ask about tasks, meetings, commitments, or messages",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        // Quick Assistant Actions
        item {
            NovaSectionHeader(title = "Quick Actions")
            Spacer(modifier = Modifier.height(NovaSpacing.Sm))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(NovaSpacing.Sm)) {
                items(quickActions) { (label, icon) ->
                    NovaQuickActionChip(
                        label = label,
                        icon = icon,
                        onClick = { onQuickPrompt(label) }
                    )
                }
            }
        }

        // Personal Overview Stats
        item {
            NovaSectionHeader(title = "Overview")
            Spacer(modifier = Modifier.height(NovaSpacing.Sm))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(NovaSpacing.Md)
            ) {
                OverviewMetricCard(
                    label = "Tasks",
                    value = pendingTasks.size.toString(),
                    icon = Icons.Outlined.CheckCircle,
                    onClick = { onNavigate(NovaDestination.TASKS) },
                    modifier = Modifier.weight(1f)
                )
                OverviewMetricCard(
                    label = "Promises",
                    value = commitments.size.toString(),
                    icon = Icons.Outlined.Handshake,
                    onClick = { onNavigate(NovaDestination.TASKS) },
                    modifier = Modifier.weight(1f)
                )
                OverviewMetricCard(
                    label = "Meetings",
                    value = upcomingEvents.size.toString(),
                    icon = Icons.Outlined.Schedule,
                    onClick = { onNavigate(NovaDestination.TASKS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Today's Tasks Preview
        item {
            NovaSectionHeader(
                title = "Today's Tasks",
                actionLabel = "View all",
                onActionClick = { onNavigate(NovaDestination.TASKS) }
            )
            Spacer(modifier = Modifier.height(NovaSpacing.Xs))
            if (pendingTasks.isEmpty()) {
                NovaGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "You're all caught up. No pending tasks right now.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(NovaSpacing.Sm)) {
                    pendingTasks.take(3).forEach { task ->
                        NovaGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onNavigate(NovaDestination.TASKS) }
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = NovaColors.AccentSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(NovaSpacing.Md))
                                Column {
                                    Text(text = task.title, style = MaterialTheme.typography.titleSmall)
                                    task.associatedContact?.let { contact ->
                                        Text(text = "With $contact", style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Upcoming Meetings Preview
        item {
            NovaSectionHeader(
                title = "Upcoming Meetings",
                actionLabel = "Calendar",
                onActionClick = { onNavigate(NovaDestination.TASKS) }
            )
            Spacer(modifier = Modifier.height(NovaSpacing.Xs))
            if (upcomingEvents.isEmpty()) {
                NovaGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No upcoming meetings scheduled.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else {
                val timeFormat = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }
                Column(verticalArrangement = Arrangement.spacedBy(NovaSpacing.Sm)) {
                    upcomingEvents.take(2).forEach { event ->
                        NovaGlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = event.title, style = MaterialTheme.typography.titleSmall)
                                    event.participant?.let {
                                        Text(text = it, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                                Text(
                                    text = timeFormat.format(Date(event.startTime)),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NovaColors.AccentSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OverviewMetricCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    NovaGlassCard(modifier = modifier, onClick = onClick) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = NovaColors.AccentSecondary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.height(NovaSpacing.Sm))
        Text(text = value, style = MaterialTheme.typography.headlineMedium)
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
    }
}
