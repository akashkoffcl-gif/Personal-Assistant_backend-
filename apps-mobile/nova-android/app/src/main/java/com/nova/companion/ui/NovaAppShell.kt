package com.nova.companion.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import com.nova.companion.ui.navigation.NovaBottomBar
import com.nova.companion.ui.navigation.NovaDestination
import com.nova.companion.ui.screens.NovaActivityScreen
import com.nova.companion.ui.screens.NovaAssistantScreen
import com.nova.companion.ui.screens.NovaHomeScreen
import com.nova.companion.ui.screens.NovaSettingsScreen
import com.nova.companion.ui.screens.NovaTasksScreen
import com.nova.companion.ui.theme.NovaColors
import com.nova.companion.voice.VoiceLifecycleState
import com.nova.companion.voice.VoiceStateMachine

/**
 * NovaAppShell
 *
 * Root Phase 73 native Compose experience with 5 top-level destinations:
 * Home, Assistant, Activity, Tasks, Settings.
 */
@Composable
fun NovaAppShell(
    onRequestMicPermission: () -> Unit,
    onRequestNotificationPermission: () -> Unit
) {
    var currentDestination by remember { mutableStateOf(NovaDestination.HOME) }
    var voiceState by remember { mutableStateOf(VoiceStateMachine.getState()) }
    var pendingPrompt by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        NovaColors.Void,
                        NovaColors.Background,
                        NovaColors.Void
                    )
                )
            )
    ) {
        when (currentDestination) {
            NovaDestination.HOME -> NovaHomeScreen(
                voiceState = voiceState,
                onVoiceOrbClick = {
                    currentDestination = NovaDestination.ASSISTANT
                },
                onQuickPrompt = { prompt ->
                    pendingPrompt = prompt
                    currentDestination = NovaDestination.ASSISTANT
                },
                onNavigate = { dest -> currentDestination = dest }
            )

            NovaDestination.ASSISTANT -> NovaAssistantScreen(
                voiceState = voiceState,
                onVoiceStateChange = { newState -> voiceState = newState },
                initialPrompt = pendingPrompt,
                onInitialPromptConsumed = { pendingPrompt = null }
            )

            NovaDestination.ACTIVITY -> NovaActivityScreen(
                onRunTemplate = { prompt ->
                    pendingPrompt = prompt
                    currentDestination = NovaDestination.ASSISTANT
                }
            )

            NovaDestination.TASKS -> NovaTasksScreen()

            NovaDestination.SETTINGS -> NovaSettingsScreen(
                onRequestMicPermission = onRequestMicPermission,
                onRequestNotificationPermission = onRequestNotificationPermission
            )
        }

        NovaBottomBar(
            current = currentDestination,
            onSelect = { dest -> currentDestination = dest },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
