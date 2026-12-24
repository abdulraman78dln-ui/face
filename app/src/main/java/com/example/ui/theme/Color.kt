package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Core Obsidian & Indigo Surface Hierarchy
val ObsidianBg = Color(0xFF090B14)
val ObsidianSurface = Color(0xFF101423)
val ObsidianSurfaceHigh = Color(0xFF171C31)
val ObsidianSurfaceHighest = Color(0xFF202744)
val GlassBorder = Color(0xFF2A3358)
val GlassBorderBright = Color(0xFF425086)

// Brand Electric Purple & Luminous Blue Accents
val ElectricViolet = Color(0xFF8B5CF6)
val SoftViolet = Color(0xFFC4B5FD)
val DeepViolet = Color(0xFF5B21B6)
val LuminousBlue = Color(0xFF3B82F6)
val SoftBlue = Color(0xFF93C5FD)
val CyanGlint = Color(0xFF06B6D4)
val MagentaSpark = Color(0xFFEC4899)

// Text & Neutrals
val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)
val TextMuted = Color(0xFF64748B)

// Semantic Status
val EmeraldSuccess = Color(0xFF10B981)
val AmberWarning = Color(0xFFF59E0B)
val RoseError = Color(0xFFF43F5E)

// Reusable Brushes
val PrimaryGradientBrush = Brush.horizontalGradient(
    colors = listOf(ElectricViolet, LuminousBlue)
)

val DiagonalBrandBrush = Brush.linearGradient(
    colors = listOf(ElectricViolet, Color(0xFF6366F1), LuminousBlue)
)

val AuraCardBrush = Brush.linearGradient(
    colors = listOf(Color(0xFF1D1840), Color(0xFF121830))
)
