package app.krishna.anime.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val KrishnaColors = darkColorScheme(
    primary = Color(0xFFFF9F1C),
    onPrimary = Color(0xFF1A1207),
    secondary = Color(0xFF36C2B4),
    background = Color(0xFF090D13),
    surface = Color(0xFF141B24),
    surfaceVariant = Color(0xFF202A36),
    onBackground = Color(0xFFF4F5F7),
    onSurface = Color(0xFFF4F5F7)
)

@Composable
fun KrishnaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = KrishnaColors, content = content)
}
