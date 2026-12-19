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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nova.companion.calendar.PersonalCalendarEngine
import com.nova.companion.task.commitment.CommitmentLedgerManager
import com.nova.companion.task.orchestration.PersonalTask
import com.nova.companion.task.orchestration.PersonalTaskOrchestrator
import com.nova.companion.task.orchestration.TaskCategory
import com.nova.companion.ui.components.NovaEmptyState
import com.nova.companion.ui.components.NovaGlassCard
import com.nova.companion.ui.components.NovaStatusPill
import com.nova.companion.ui.theme.NovaColors
import com.nova.companion.ui.theme.NovaSpacing
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private enum class DashboardTab(val label: String) {
    TASKS("Tasks"),
    COMMITMENTS("Commitments"),
    CALENDAR("Calendar")
}

@Composable
fun NovaTasksScreen(modifier: Modifier = Modifier) {
    var activeTab by remember { mutableStateOf(DashboardTab.TASKS) }
    var refreshTick by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }
    var newTaskTitle by remember { mutableStateOf("") }
    var newTaskContact by remember { mutableStateOf("") }

    val tasks = remember(refreshTick) { PersonalTaskOrchestrator.getPendingTasks() }
    val commitments = remember(refreshTick) { CommitmentLedgerManager.getPendingCommitments() }
    val events = remember(refreshTick) { PersonalCalendarEngine.getUpcomingEvents() }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        floatingActionButton = {
            if (activeTab == DashboardTab.TASKS) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = NovaColors.AccentPrimary,
                    contentColor = Color.White,
                    modifier = Modifier.padding(bottom = 84.dp)
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "Add task")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(innerPadding)
                .padding(horizontal = NovaSpacing.Lg)
                .padding(top = NovaSpacing.Lg)
        ) {
            Text(text = "Tasks & Plan", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(NovaSpacing.Md))

            Row(horizontalArrangement = Arrangement.spacedBy(NovaSpacing.Sm)) {
                DashboardTab.entries.forEach { tab ->
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        label = { Text(tab.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NovaColors.AccentSoft,
                            selectedLabelColor = NovaColors.AccentSecondary,
                            containerColor = NovaColors.Surface,
                            labelColor = NovaColors.TextMuted
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(NovaSpacing.Md))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(NovaSpacing.Md)
            ) {
                when (activeTab) {
                    DashboardTab.TASKS -> {
                        if (tasks.isEmpty()) {
                            item {
                                NovaEmptyState(
                                    icon = Icons.Outlined.CheckCircle,
                                    title = "No pending tasks",
                                    description = "Tap + to add a task or ask NOVA by voice."
                                )
                            }
                        } else {
                            items(tasks, key = { it.id }) { task ->
                                NovaGlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = task.title, style = MaterialTheme.typography.titleMedium)
                                            val subtitle = listOfNotNull(
                                                task.associatedContact?.let { "For $it" },
                                                task.dueHint
                                            ).joinToString(" • ")
                                            if (subtitle.isNotBlank()) {
                                                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium)
                                            }
                                        }
                                        IconButton(onClick = {
                                            PersonalTaskOrchestrator.completeTask(task.id)
                                            refreshTick++
                                        }) {
                                            Icon(
                                                imageVector = Icons.Outlined.CheckCircle,
                                                contentDescription = "Complete task",
                                                tint = NovaColors.Success
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    DashboardTab.COMMITMENTS -> {
                        if (commitments.isEmpty()) {
                            item {
                                NovaEmptyState(
                                    icon = Icons.Outlined.Handshake,
                                    title = "No active commitments",
                                    description = "Promises detected from conversations appear here for confirmation."
                                )
                            }
                        } else {
                            items(commitments, key = { it.id }) { item ->
                                NovaGlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = item.description, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                text = "${item.owner.name} • ${item.contactName}",
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                        NovaStatusPill(
                                            label = item.status.name.replace("_", " "),
                                            accentColor = NovaColors.Warning,
                                            backgroundColor = NovaColors.WarningSoft
                                        )
                                    }
                                }
                            }
                        }
                    }

                    DashboardTab.CALENDAR -> {
                        if (events.isEmpty()) {
                            item {
                                NovaEmptyState(
                                    icon = Icons.Outlined.CalendarMonth,
                                    title = "No upcoming events",
                                    description = "Calendar events linked to your tasks and contacts will show up here."
                                )
                            }
                        } else {
                            val fmt = SimpleDateFormat("EEE, MMM d • hh:mm a", Locale.getDefault())
                            items(events, key = { it.id }) { ev ->
                                NovaGlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Text(text = ev.title, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = fmt.format(Date(ev.startTime)),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = NovaColors.AccentSecondary
                                    )
                                    ev.participant?.let {
                                        Text(text = "With $it", style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = NovaColors.SurfaceElevated,
            title = { Text("New Task", color = NovaColors.TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(NovaSpacing.Sm)) {
                    OutlinedTextField(
                        value = newTaskTitle,
                        onValueChange = { newTaskTitle = it },
                        label = { Text("Task title") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newTaskContact,
                        onValueChange = { newTaskContact = it },
                        label = { Text("Contact (optional)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newTaskTitle.isNotBlank()) {
                        PersonalTaskOrchestrator.addTask(
                            PersonalTask(
                                id = UUID.randomUUID().toString(),
                                title = newTaskTitle.trim(),
                                category = TaskCategory.PERSONAL,
                                associatedContact = newTaskContact.trim().ifBlank { null }
                            )
                        )
                        newTaskTitle = ""
                        newTaskContact = ""
                        refreshTick++
                    }
                    showAddDialog = false
                }) {
                    Text("Save", color = NovaColors.AccentSecondary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel", color = NovaColors.TextMuted)
                }
            }
        )
    }
}
