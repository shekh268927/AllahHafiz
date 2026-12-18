package com.allahhafiz.quran.ui.theme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
val DeepEmerald = Color(0xFF0B4D3C)
val WarmCream = Color(0xFFFDF8F0)
val CreamSurface = Color(0xFFF5EDE0)
val GoldAccent = Color(0xFFC59D47)
val DeepNight = Color(0xFF0A1F1A)
val NightSurface = Color(0xFF122C25)
val InkDark = Color(0xFF1B2421)
val InkLight = Color(0xFFF1ECE4)
private val LightColorScheme = lightColorScheme(primary = DeepEmerald, onPrimary = Color.White, secondary = GoldAccent, onSecondary = InkDark, background = WarmCream, onBackground = InkDark, surface = CreamSurface, onSurface = InkDark)
private val DarkColorScheme = darkColorScheme(primary = Color(0xFF4CA88B), onPrimary = DeepNight, secondary = GoldAccent, onSecondary = DeepNight, background = DeepNight, onBackground = InkLight, surface = NightSurface, onSurface = InkLight)
@Composable
fun AllahHafizTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme, content = content)
}
