package com.nova.companion.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nova.companion.orchestration.assistant.AssistantInputMode
import com.nova.companion.orchestration.assistant.AssistantRequest
import com.nova.companion.orchestration.assistant.NovaAssistantOrchestrator
import com.nova.companion.ui.components.NovaGlassCard
import com.nova.companion.ui.components.NovaLoadingState
import com.nova.companion.ui.components.NovaVoiceOrb
import com.nova.companion.ui.theme.NovaColors
import com.nova.companion.ui.theme.NovaShapes
import com.nova.companion.ui.theme.NovaSpacing
import com.nova.companion.voice.BargeInInterruptionManager
import com.nova.companion.voice.VoiceLifecycleState
import com.nova.companion.voice.VoiceStateMachine
import com.nova.companion.voice.arbitration.UtterancePriority
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class ChatBubbleMessage(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val approvalToken: String? = null
)

@Composable
fun NovaAssistantScreen(
    voiceState: VoiceLifecycleState,
    onVoiceStateChange: (VoiceLifecycleState) -> Unit,
    initialPrompt: String? = null,
    onInitialPromptConsumed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var isVoiceMode by remember { mutableStateOf(false) }
    var inputText by remember { mutableStateOf("") }
    var isProcessing by remember { mutableStateOf(false) }
    var liveTranscript by remember { mutableStateOf("") }
    val messages = remember {
        mutableStateListOf(
            ChatBubbleMessage(
                text = "I'm NOVA. Ask me to plan your day, check your meetings, recall a commitment, or prepare a reply.",
                isUser = false
            )
        )
    }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val timeFormat = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

    fun submitQuery(query: String, mode: AssistantInputMode, approvalToken: String? = null) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return
        messages.add(ChatBubbleMessage(text = trimmed, isUser = true))
        isProcessing = true
        VoiceStateMachine.transitionTo(VoiceLifecycleState.PROCESSING, "Orchestrator request")
        onVoiceStateChange(VoiceStateMachine.getState())

        scope.launch {
            val response = NovaAssistantOrchestrator.handleRequest(
                AssistantRequest(
                    input = trimmed,
                    inputMode = mode,
                    conversationId = "ui-main-session",
                    approvalToken = approvalToken
                )
            )
            messages.add(
                ChatBubbleMessage(
                    text = response.responseText,
                    isUser = false,
                    approvalToken = if (response.requiresApproval) response.approvalToken else null
                )
            )
            liveTranscript = response.responseText
            isProcessing = false
            VoiceStateMachine.transitionTo(VoiceLifecycleState.RESPONDING, "Response ready")
            onVoiceStateChange(VoiceStateMachine.getState())
            delay(1500)
            VoiceStateMachine.transitionTo(VoiceLifecycleState.IDLE, "Turn complete")
            onVoiceStateChange(VoiceStateMachine.getState())
        }
    }

    LaunchedEffect(initialPrompt) {
        if (!initialPrompt.isNullOrBlank()) {
            isVoiceMode = false
            submitQuery(initialPrompt, AssistantInputMode.TEXT)
            onInitialPromptConsumed()
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
            .padding(horizontal = NovaSpacing.Lg)
            .padding(top = NovaSpacing.Lg, bottom = 100.dp)
    ) {
        // Header + Mode Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Assistant", style = MaterialTheme.typography.headlineMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = NovaShapes.Pill,
                    color = NovaColors.SurfaceElevated,
                    border = BorderStroke(1.dp, NovaColors.BorderSubtle)
                ) {
                    Row(modifier = Modifier.padding(4.dp)) {
                        ModeChip("Chat", selected = !isVoiceMode) { isVoiceMode = false }
                        ModeChip("Voice", selected = isVoiceMode) { isVoiceMode = true }
                    }
                }
                if (!isVoiceMode) {
                    IconButton(onClick = {
                        messages.clear()
                        messages.add(
                            ChatBubbleMessage(
                                text = "Conversation cleared. How can I help you?",
                                isUser = false
                            )
                        )
                    }) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Clear conversation",
                            tint = NovaColors.TextMuted
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(NovaSpacing.Lg))

        if (isVoiceMode) {
            // Dedicated Immersive Voice Interface
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                NovaVoiceOrb(
                    state = voiceState,
                    size = 152.dp,
                    onClick = {
                        when (voiceState) {
                            VoiceLifecycleState.IDLE, VoiceLifecycleState.ERROR -> {
                                VoiceStateMachine.transitionTo(VoiceLifecycleState.LISTENING, "User tapped orb")
                                onVoiceStateChange(VoiceStateMachine.getState())
                                liveTranscript = "Listening for your request..."
                            }
                            VoiceLifecycleState.LISTENING -> {
                                VoiceStateMachine.transitionTo(VoiceLifecycleState.IDLE, "User stopped listening")
                                onVoiceStateChange(VoiceStateMachine.getState())
                            }
                            VoiceLifecycleState.RESPONDING -> {
                                BargeInInterruptionManager.handleUserSpeechDetected(
                                    activePriority = UtterancePriority.COMMAND_RESPONSE
                                )
                                onVoiceStateChange(VoiceStateMachine.getState())
                            }
                            else -> Unit
                        }
                    }
                )

                // Live Waveform Visualization
                NovaWaveformBars(isActive = voiceState == VoiceLifecycleState.LISTENING || voiceState == VoiceLifecycleState.RESPONDING)

                // Live Transcription / Response Card
                NovaGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (voiceState == VoiceLifecycleState.LISTENING) "TRANSCRIPTION" else "NOVA RESPONSE",
                        style = MaterialTheme.typography.labelSmall,
                        color = NovaColors.AccentSecondary
                    )
                    Spacer(modifier = Modifier.height(NovaSpacing.Sm))
                    Text(
                        text = liveTranscript.ifBlank { "Tap the orb above to start speaking with NOVA." },
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                // Stop / Interrupt Controls
                Row(horizontalArrangement = Arrangement.spacedBy(NovaSpacing.Md)) {
                    OutlinedButton(
                        onClick = {
                            VoiceStateMachine.transitionTo(VoiceLifecycleState.INTERRUPTED, "User interrupted")
                            VoiceStateMachine.transitionTo(VoiceLifecycleState.IDLE, "Returned to idle")
                            onVoiceStateChange(VoiceStateMachine.getState())
                        },
                        border = BorderStroke(1.dp, NovaColors.BorderFocused),
                        shape = NovaShapes.Pill
                    ) {
                        Icon(Icons.Outlined.Stop, contentDescription = null, modifier = Modifier.size(18.dp), tint = NovaColors.TextPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Stop", color = NovaColors.TextPrimary)
                    }
                }
            }
        } else {
            // Conversation Screen
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(NovaSpacing.Md),
                contentPadding = PaddingValues(vertical = NovaSpacing.Sm)
            ) {
                items(messages, key = { it.id }) { msg ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (msg.isUser) Alignment.End else Alignment.Start
                    ) {
                        Surface(
                            modifier = Modifier.widthIn(max = 300.dp),
                            shape = NovaShapes.Lg,
                            color = if (msg.isUser) NovaColors.AccentSoft else NovaColors.SurfaceGlass,
                            border = BorderStroke(
                                1.dp,
                                if (msg.isUser) NovaColors.AccentPrimary.copy(alpha = 0.45f) else NovaColors.BorderSubtle
                            )
                        ) {
                            Column(modifier = Modifier.padding(NovaSpacing.Md)) {
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = NovaColors.TextPrimary
                                )
                                if (msg.approvalToken != null) {
                                    Spacer(modifier = Modifier.height(NovaSpacing.Sm))
                                    Button(
                                        onClick = {
                                            submitQuery(
                                                "Send approved action",
                                                AssistantInputMode.TEXT,
                                                approvalToken = msg.approvalToken
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = NovaColors.AccentPrimary),
                                        shape = NovaShapes.Pill
                                    ) {
                                        Text("Approve Action")
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = timeFormat.format(Date(msg.timestamp)),
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp),
                            color = NovaColors.TextMuted
                        )
                    }
                }
                if (isProcessing) {
                    item { NovaLoadingState("Thinking...") }
                }
            }

            Spacer(modifier = Modifier.height(NovaSpacing.Sm))

            // Input Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(NovaSpacing.Sm)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Ask NOVA anything...", color = NovaColors.TextMuted) },
                    modifier = Modifier.weight(1f),
                    shape = NovaShapes.Xl,
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NovaColors.AccentSecondary,
                        unfocusedBorderColor = NovaColors.BorderSubtle,
                        focusedContainerColor = NovaColors.Surface,
                        unfocusedContainerColor = NovaColors.Surface,
                        focusedTextColor = NovaColors.TextPrimary,
                        unfocusedTextColor = NovaColors.TextPrimary
                    )
                )
                IconButton(
                    onClick = { isVoiceMode = true },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(NovaColors.SurfaceElevated)
                ) {
                    Icon(Icons.Outlined.Mic, contentDescription = "Voice input", tint = NovaColors.AccentSecondary)
                }
                IconButton(
                    onClick = {
                        if (inputText.isNotBlank()) {
                            val q = inputText
                            inputText = ""
                            submitQuery(q, AssistantInputMode.TEXT)
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(NovaColors.AccentPrimary)
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = "Send", tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun ModeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .clip(NovaShapes.Pill)
            .clickable(onClick = onClick),
        shape = NovaShapes.Pill,
        color = if (selected) NovaColors.AccentPrimary else Color.Transparent
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else NovaColors.TextMuted,
            modifier = Modifier.padding(horizontal = NovaSpacing.Md, vertical = 6.dp)
        )
    }
}

@Composable
private fun NovaWaveformBars(isActive: Boolean) {
    val transition = rememberInfiniteTransition(label = "waveform")
    val bars = listOf(0.4f, 0.8f, 0.55f, 1.0f, 0.65f, 0.9f, 0.45f)
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.height(44.dp)
    ) {
        bars.forEachIndexed { idx, base ->
            val anim by transition.animateFloat(
                initialValue = 0.25f,
                targetValue = if (isActive) base else 0.22f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 450 + idx * 70, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "bar_$idx"
            )
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height((40 * anim).dp.coerceAtLeast(8.dp))
                    .clip(NovaShapes.Pill)
                    .background(if (isActive) NovaColors.AccentSecondary else NovaColors.BorderFocused)
            )
        }
    }
}
