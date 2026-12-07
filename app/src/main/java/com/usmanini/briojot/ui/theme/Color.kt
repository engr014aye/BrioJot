package com.usmanini.briojot.ui.theme

import androidx.compose.ui.graphics.Color
import com.usmanini.briojot.domain.model.NoteColor

object BrioColors {
    val Background = Color(0xFFF8F9FA)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceSubtle = Color(0xFFF3F4F6)
    val HairlineBorder = Color(0xFFE5E7EB)
    val TextPrimary = Color(0xFF111827)
    val TextSecondary = Color(0xFF6B7280)
    val AccentTeal = Color(0xFF0F766E)
    val AccentTealLight = Color(0xFFCCFBF1)
    val AccentTealSubtle = Color(0xFFF0FDFA)
    val DangerRed = Color(0xFFDC2626)
    val DangerRedBg = Color(0xFFFEF2F2)
    val ArchiveTintBg = Color(0xFFECFDF5)

    // Note tints
    val NoteDefault = Color(0xFFFFFFFF)
    val NoteMint = Color(0xFFECFDF5)
    val NoteSand = Color(0xFFFFFBEB)
    val NoteSky = Color(0xFFF0F9FF)
    val NoteBlush = Color(0xFFFFF1F2)
}

fun NoteColor.toComposeColor(): Color = when (this) {
    NoteColor.DEFAULT -> BrioColors.NoteDefault
    NoteColor.MINT -> BrioColors.NoteMint
    NoteColor.SAND -> BrioColors.NoteSand
    NoteColor.SKY -> BrioColors.NoteSky
    NoteColor.BLUSH -> BrioColors.NoteBlush
}
