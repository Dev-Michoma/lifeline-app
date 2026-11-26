package com.lifeline.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Bg = Color(0xFF0E1B17)
val Surface2 = Color(0xFF16271F)
val Line = Color(0xFF2A4136)
val TextMain = Color(0xFFEAF3EE)
val Muted = Color(0xFFA8BDB0)
val Amber = Color(0xFFE9B872)
val Teal = Color(0xFF7FD1B9)
val Lilac = Color(0xFFB7A6F0)
val Coral = Color(0xFFF29E8A)
val Sage = Color(0xFFA8D58A)
val Quiet = Color(0xFF6F8A7C)
val Trunk = Color(0xFFC9A66B)
val OnAmber = Color(0xFF1A1409)
val NavBg = Color(0xFF12221C)

val Palette = listOf(Amber, Teal, Lilac, Coral, Sage)

@Composable
fun LifelineTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Amber,
            onPrimary = OnAmber,
            background = Bg,
            onBackground = TextMain,
            surface = Surface2,
            onSurface = TextMain
        ),
        content = content
    )
}
