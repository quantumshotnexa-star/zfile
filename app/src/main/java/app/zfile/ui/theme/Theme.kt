package app.zfile.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Fallback palette taken from the reference screenshots: lime folders, mint accents.
private val DarkColors = darkColorScheme(
    primary = Color(0xFFDCE48B),
    onPrimary = Color(0xFF1C1D10),
    primaryContainer = Color(0xFF3A3D1E),
    onPrimaryContainer = Color(0xFFE9F0A2),
    secondary = Color(0xFF9FD8C0),
    onSecondary = Color(0xFF0A2A20),
    secondaryContainer = Color(0xFF1F3A31),
    onSecondaryContainer = Color(0xFFC6F0DE),
    background = Color(0xFF111211),
    onBackground = Color(0xFFE5E6DF),
    surface = Color(0xFF1B1C1A),
    onSurface = Color(0xFFE5E6DF),
    surfaceVariant = Color(0xFF2A2B28),
    onSurfaceVariant = Color(0xFFC8CAC0),
    outline = Color(0xFF8E9186),
    error = Color(0xFFFFB4AB),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF5D6122),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE2E7A0),
    onPrimaryContainer = Color(0xFF1C1D10),
    secondary = Color(0xFF3C6B5B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFBFEBD8),
    onSecondaryContainer = Color(0xFF0A2A20),
    background = Color(0xFFFAFAF4),
    surface = Color(0xFFF3F3EC),
    surfaceVariant = Color(0xFFE4E4DA),
)

private val ZTypography = Typography().run {
    copy(
        titleLarge = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.SemiBold),
        titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
        bodyMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal),
        labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium),
    )
}

@Composable
fun ZFileTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colors = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> DarkColors
        else -> LightColors
    }
    MaterialTheme(colorScheme = colors, typography = ZTypography, content = content)
}
