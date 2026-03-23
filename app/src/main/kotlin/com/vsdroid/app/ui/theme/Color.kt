package com.vsdroid.app.ui.theme

import androidx.compose.ui.graphics.Color

// ─── Brand palette ──────────────────────────────────────────────────────────
val VSDroidBlue       = Color(0xFF007ACC)
val VSDroidBlueBright = Color(0xFF1BA1E2)
val VSDroidPurple     = Color(0xFF7C3AED)
val VSDroidGreen      = Color(0xFF4EC9B0)
val VSDroidOrange     = Color(0xFFCE9178)
val VSDroidRed        = Color(0xFFF44747)
val VSDroidCyan       = Color(0xFF9CDCFE)
val VSDroidYellow     = Color(0xFFDCDCAA)

// ─── Dark surface palette  (inspired by VS Code Dark+) ──────────────────────
val SurfaceDark       = Color(0xFF1E1E1E)
val SurfaceDarkMid    = Color(0xFF252526)
val SurfaceDarkPanel  = Color(0xFF333333)
val SurfaceDarkBorder = Color(0xFF404040)
val OnSurfaceDark     = Color(0xFFD4D4D4)
val OnSurfaceDimDark  = Color(0xFF858585)

// ─── Light surface palette ───────────────────────────────────────────────────
val SurfaceLight       = Color(0xFFF3F3F3)
val SurfaceLightMid    = Color(0xFFFFFFFF)
val SurfaceLightPanel  = Color(0xFFEAEAEA)
val SurfaceLightBorder = Color(0xFFCCCCCC)
val OnSurfaceLight     = Color(0xFF1E1E1E)
val OnSurfaceDimLight  = Color(0xFF6C6C6C)

// ─── Syntax highlight token colours ─────────────────────────────────────────
object SyntaxColors {
    val keyword    = Color(0xFF569CD6)
    val string     = Color(0xFFCE9178)
    val comment    = Color(0xFF6A9955)
    val number     = Color(0xFFB5CEA8)
    val type       = Color(0xFF4EC9B0)
    val function   = Color(0xFFDCDCAA)
    val variable   = Color(0xFF9CDCFE)
    val operator   = Color(0xFFD4D4D4)
    val annotation = Color(0xFFD7BA7D)
    val property   = Color(0xFF9CDCFE)
    val constant   = Color(0xFF4FC1FF)
}
