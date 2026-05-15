package com.fitscan.app.ui.theme

import androidx.compose.ui.graphics.Color

// ─── FitScan — Neo-Dark Design System ─────────────────────────────────────────
// Inspired by the bold neon + dark aesthetic with electric green, yellow & lavender

// Backgrounds
val FitScanBackground        = Color(0xFF0F0F17)   // near-black with cool undertone
val FitScanSurface           = Color(0xFF18182A)   // dark navy surface
val FitScanSurfaceVariant    = Color(0xFF222236)   // card / elevated surface
val FitScanSurfaceHigh       = Color(0xFF2C2C44)   // highest elevation

// Primary — Electric Neon Green (the dominant CTA)
val FitScanPrimary           = Color(0xFF39FF82)   // neon green
val FitScanPrimaryDim        = Color(0xFF1FCC5E)   // pressed state
val FitScanOnPrimary         = Color(0xFF041210)   // text on green button

// Secondary — Neon Yellow (accent / highlights)
val FitScanSecondary         = Color(0xFFE8FF3D)   // neon yellow
val FitScanOnSecondary       = Color(0xFF1A1A00)   // text on yellow

// Tertiary — Soft Lavender/Purple (card accents)
val FitScanTertiary          = Color(0xFFB09EFF)   // lavender purple
val FitScanOnTertiary        = Color(0xFF0D0022)   // text on purple

// Purple card bg (like the PayPal card)
val FitScanCardPurple        = Color(0xFF7B6FD4)   // muted purple card
val FitScanCardGreen         = Color(0xFF2AE870)   // green card bg
val FitScanCardYellow        = Color(0xFFE8FF3D)   // yellow card bg

// Text
val FitScanOnBackground      = Color(0xFFFFFFFF)   // pure white headlines
val FitScanOnSurface         = Color(0xFFF0F0FF)   // off-white body text
val FitScanOnSurfaceVar      = Color(0xFF9898BC)   // muted label text
val FitScanOutline           = Color(0xFF383856)   // border / divider

// Semantic
val FitScanError             = Color(0xFFFF5C5C)
val FitScanWarning           = Color(0xFFFFB340)
val FitScanSuccess           = Color(0xFF39FF82)

// Gradient pairs
val GradientStart            = Color(0xFFB09EFF)   // purple → green for cards
val GradientEnd              = Color(0xFF39FF82)
val GradientDarkStart        = Color(0xFF7B6FD4)
val GradientDarkEnd          = Color(0xFF2AE870)

// Legacy aliases kept for backward compat — mapped to new palette
val FitScanDarkBackground    = FitScanBackground
val FitScanDarkSurface       = FitScanSurface
val FitScanDarkSurfaceVariant = FitScanSurfaceVariant
val FitScanDarkOnBackground  = FitScanOnBackground
val FitScanDarkOnSurface     = FitScanOnSurface
val FitScanDarkOnSurfaceVar  = FitScanOnSurfaceVar
val FitScanDarkOutline       = FitScanOutline
val FitScanPrimaryDark       = FitScanPrimary
val FitScanSecondaryDark     = FitScanSecondary
