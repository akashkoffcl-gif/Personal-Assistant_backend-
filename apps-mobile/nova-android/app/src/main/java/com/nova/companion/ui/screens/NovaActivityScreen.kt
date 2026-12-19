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
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nova.companion.memory.PersonalMemoryEngine
import com.nova.companion.ui.components.NovaEmptyState
import com.nova.companion.ui.components.NovaGlassCard
import com.nova.companion.ui.components.NovaStatusPill
import com.nova.companion.ui.theme.NovaColors
import com.nova.companion.ui.theme.NovaSpacing
import com.nova.companion.workflow.template.WorkflowTemplateRegistry

private enum class ActivityTab(val label: String) {
    WORKFLOWS("Workflows"),
    MEMORY("Memory"),
    NOTIFICATIONS("Notifications")
}

@Composable
fun NovaActivityScreen(
    onRunTemplate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(ActivityTab.WORKFLOWS) }
    val templates = remember { WorkflowTemplateRegistry.getAllTemplates() }
    val memories = remember(activeTab) { PersonalMemoryEngine.findMemory("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = NovaSpacing.Lg)
            .padding(top = NovaSpacing.Lg)
    ) {
        Text(text = "Activity", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(NovaSpacing.Md))

        Row(horizontalArrangement = Arrangement.spacedBy(NovaSpacing.Sm)) {
            ActivityTab.entries.forEach { tab ->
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
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(NovaSpacing.Md)
        ) {
            when (activeTab) {
                ActivityTab.WORKFLOWS -> {
                    if (templates.isEmpty()) {
                        item {
                            NovaEmptyState(
                                icon = Icons.Outlined.AccountTree,
                                title = "No workflow templates",
                                description = "Workflow templates will appear here once registered."
                            )
                        }
                    } else {
                        items(templates, key = { it.templateId }) { template ->
                            NovaGlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { onRunTemplate("Prepare workflow: ${template.name}") }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = template.name, style = MaterialTheme.typography.titleMedium)
                                    NovaStatusPill(
                                        label = "${template.stepTemplates.size} steps",
                                        accentColor = NovaColors.AccentSecondary,
                                        backgroundColor = NovaColors.CyanSoft
                                    )
                                }
                                Spacer(modifier = Modifier.height(NovaSpacing.Xs))
                                Text(text = template.description, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }

                ActivityTab.MEMORY -> {
                    if (memories.isEmpty()) {
                        item {
                            NovaEmptyState(
                                icon = Icons.Outlined.Memory,
                                title = "Memory is clear",
                                description = "NOVA stores only non-sensitive facts and preferences you approve."
                            )
                        }
                    } else {
                        items(memories, key = { it.id }) { entry ->
                            NovaGlassCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = entry.category.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NovaColors.AccentSecondary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = entry.key, style = MaterialTheme.typography.titleSmall)
                                Text(text = entry.value, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }

                ActivityTab.NOTIFICATIONS -> {
                    item {
                        NovaEmptyState(
                            icon = Icons.Outlined.NotificationsNone,
                            title = "Live notification filter active",
                            description = "Incoming messages from approved apps are classified and announced naturally without duplicates."
                        )
                    }
                }
            }
        }
    }
}
