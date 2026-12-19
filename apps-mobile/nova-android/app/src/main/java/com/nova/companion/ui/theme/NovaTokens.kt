package com.nova.companion.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Phase 73 Design System Tokens
 *
 * Deep obsidian dark surfaces with controlled electric-indigo and cyan accents.
 * Designed for calm clarity, accessible contrast, and minimal clutter.
 */
object NovaColors {
    // Surfaces
    val Void = Color(0xFF07080D)
    val Background = Color(0xFF0B0E16)
    val Surface = Color(0xFF111622)
    val SurfaceElevated = Color(0xFF171D2D)
    val SurfaceGlass = Color(0xCC141A29)
    val BorderSubtle = Color(0xFF232B3E)
    val BorderFocused = Color(0xFF3A4A6B)

    // Controlled Accents
    val AccentPrimary = Color(0xFF6366F1)   // Electric Indigo
    val AccentSecondary = Color(0xFF38BDF8) // Calm Sky Cyan
    val AccentSoft = Color(0x266366F1)
    val CyanSoft = Color(0x2238BDF8)

    // Typography
    val TextPrimary = Color(0xFFF1F5F9)
    val TextSecondary = Color(0xFFCBD5E1)
    val TextMuted = Color(0xFF8B98B0)

    // Semantic
    val Success = Color(0xFF34D399)
    val SuccessSoft = Color(0x2034D399)
    val Warning = Color(0xFFFBBF24)
    val WarningSoft = Color(0x20FBBF24)
    val Error = Color(0xFFF87171)
    val ErrorSoft = Color(0x20F87171)
}

object NovaSpacing {
    val Xs = 4.dp
    val Sm = 8.dp
    val Md = 12.dp
    val Lg = 16.dp
    val Xl = 20.dp
    val Xxl = 24.dp
    val Section = 28.dp
    val MinTouchTarget = 48.dp
}

object NovaShapes {
    val Sm = RoundedCornerShape(10.dp)
    val Md = RoundedCornerShape(16.dp)
    val Lg = RoundedCornerShape(22.dp)
    val Xl = RoundedCornerShape(28.dp)
    val Pill = RoundedCornerShape(999.dp)
}
