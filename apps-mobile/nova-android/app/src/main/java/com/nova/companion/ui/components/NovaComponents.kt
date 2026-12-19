package com.nova.companion.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MicOff
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nova.companion.ui.theme.NovaColors
import com.nova.companion.ui.theme.NovaShapes
import com.nova.companion.ui.theme.NovaSpacing
import com.nova.companion.voice.VoiceLifecycleState

@Composable
fun NovaGlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = NovaColors.BorderSubtle,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val clickableMod = if (onClick != null) modifier.clickable(onClick = onClick) else modifier
    Surface(
        modifier = clickableMod,
        shape = NovaShapes.Lg,
        color = NovaColors.SurfaceGlass,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.03f),
                            Color.Transparent
                        )
                    )
                )
                .padding(NovaSpacing.Lg),
            content = content
        )
    }
}

@Composable
fun NovaStatusPill(
    label: String,
    accentColor: Color,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = NovaShapes.Pill,
        color = backgroundColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = NovaSpacing.Md, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = accentColor
            )
        }
    }
}

@Composable
fun NovaSectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = NovaColors.TextMuted
        )
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = NovaColors.AccentSecondary
                )
            }
        }
    }
}

@Composable
fun NovaQuickActionChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = NovaSpacing.MinTouchTarget)
            .clickable(onClick = onClick),
        shape = NovaShapes.Md,
        color = NovaColors.SurfaceElevated,
        border = BorderStroke(1.dp, NovaColors.BorderSubtle)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = NovaSpacing.Md, vertical = NovaSpacing.Sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = NovaColors.AccentSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(NovaSpacing.Sm))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = NovaColors.TextPrimary
            )
        }
    }
}

@Composable
fun NovaEmptyState(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(NovaSpacing.Xxl),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = NovaColors.TextMuted,
            modifier = Modifier.size(36.dp)
        )
        Spacer(modifier = Modifier.height(NovaSpacing.Md))
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(NovaSpacing.Xs))
        Text(text = description, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun NovaLoadingState(label: String = "Processing...", modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.padding(NovaSpacing.Lg),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            strokeWidth = 2.dp,
            color = NovaColors.AccentSecondary
        )
        Spacer(modifier = Modifier.width(NovaSpacing.Md))
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = NovaColors.TextSecondary)
    }
}

@Composable
fun NovaErrorState(message: String, onRetry: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    NovaGlassCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = NovaColors.Error.copy(alpha = 0.4f)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.WarningAmber,
                contentDescription = "Error",
                tint = NovaColors.Error,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(NovaSpacing.Sm))
            Text(text = message, style = MaterialTheme.typography.bodyLarge, color = NovaColors.TextPrimary)
        }
        if (onRetry != null) {
            Spacer(modifier = Modifier.height(NovaSpacing.Sm))
            TextButton(onClick = onRetry) {
                Text("Retry", color = NovaColors.AccentSecondary)
            }
        }
    }
}

/**
 * Real state-driven voice assistant orb reacting to [VoiceLifecycleState].
 */
@Composable
fun NovaVoiceOrb(
    state: VoiceLifecycleState,
    size: Dp = 112.dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isActive = state == VoiceLifecycleState.LISTENING ||
        state == VoiceLifecycleState.PROCESSING ||
        state == VoiceLifecycleState.RESPONDING

    val infiniteTransition = rememberInfiniteTransition(label = "nova_orb_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isActive) 1.12f else 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActive) 800 else 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_scale"
    )

    val (primaryColor, secondaryColor, icon, stateLabel) = when (state) {
        VoiceLifecycleState.IDLE -> Quad(
            NovaColors.AccentPrimary, NovaColors.AccentSecondary,
            Icons.Outlined.Mic, "Tap to speak"
        )
        VoiceLifecycleState.LISTENING -> Quad(
            NovaColors.AccentSecondary, NovaColors.AccentPrimary,
            Icons.Outlined.GraphicEq, "Listening..."
        )
        VoiceLifecycleState.PROCESSING -> Quad(
            NovaColors.AccentPrimary, NovaColors.Warning,
            Icons.Outlined.Psychology, "Thinking..."
        )
        VoiceLifecycleState.RESPONDING -> Quad(
            NovaColors.Success, NovaColors.AccentSecondary,
            Icons.Outlined.GraphicEq, "Speaking..."
        )
        VoiceLifecycleState.INTERRUPTED -> Quad(
            NovaColors.Warning, NovaColors.AccentSecondary,
            Icons.Outlined.Stop, "Interrupted"
        )
        VoiceLifecycleState.WAITING_FOR_INPUT -> Quad(
            NovaColors.AccentSecondary, NovaColors.AccentPrimary,
            Icons.Outlined.Mic, "Waiting for reply..."
        )
        VoiceLifecycleState.ERROR -> Quad(
            NovaColors.Error, NovaColors.AccentPrimary,
            Icons.Outlined.MicOff, "Tap to retry"
        )
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size + 32.dp)
                .semantics { contentDescription = "NOVA voice assistant: $stateLabel" }
        ) {
            // Outer subtle halo
            Box(
                modifier = Modifier
                    .size(size + 16.dp)
                    .scale(pulseScale)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                primaryColor.copy(alpha = if (isActive) 0.30f else 0.14f),
                                Color.Transparent
                            )
                        )
                    )
            )
            // Interactive orb core
            Surface(
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .clickable(onClick = onClick),
                shape = CircleShape,
                color = NovaColors.SurfaceElevated,
                border = BorderStroke(
                    width = if (isActive) 2.dp else 1.2.dp,
                    brush = Brush.linearGradient(listOf(primaryColor, secondaryColor))
                )
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.background(
                        Brush.radialGradient(
                            listOf(
                                primaryColor.copy(alpha = 0.25f),
                                NovaColors.Surface
                            )
                        )
                    )
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = NovaColors.TextPrimary,
                        modifier = Modifier.size(size * 0.36f)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(NovaSpacing.Sm))
        Text(
            text = stateLabel,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
            color = if (state == VoiceLifecycleState.ERROR) NovaColors.Error else NovaColors.TextSecondary
        )
    }
}

private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
