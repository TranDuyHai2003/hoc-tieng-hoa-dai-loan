package app.hoctienghoa.dailoan.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/** Màu ngữ nghĩa dùng trong app (đúng / gần đúng / sai, thanh điệu) */
@Immutable
data class AppColors(
    val ok: Color, val okSoft: Color, val warn: Color, val warnSoft: Color, val bad: Color, val badSoft: Color,
    val hv: Color, val model: Color, val user: Color,
    /** màu 4 thanh (giống quy ước Pleco/Super Chinese: 1 đỏ, 2 cam/vàng, 3 xanh lá, 4 xanh dương, nhẹ xám) */
    val tone1: Color, val tone2: Color, val tone3: Color, val tone4: Color, val tone5: Color,
)

private val LightApp = AppColors(
    ok = Color(0xFF15803D), okSoft = Color(0xFFDCFCE7), warn = Color(0xFFB45309), warnSoft = Color(0xFFFEF3C7), bad = Color(0xFFB91C1C), badSoft = Color(0xFFFEE2E2),
    hv = Color(0xFFB45309), model = Color(0xFF9CA3AF), user = Color(0xFF2563EB),
    tone1 = Color(0xFFE11D48), tone2 = Color(0xFFD97706), tone3 = Color(0xFF16A34A), tone4 = Color(0xFF2563EB), tone5 = Color(0xFF6B7280),
)
private val DarkApp = AppColors(
    ok = Color(0xFF4ADE80), okSoft = Color(0xFF14532D), warn = Color(0xFFFBBF24), warnSoft = Color(0xFF78350F), bad = Color(0xFFF87171), badSoft = Color(0xFF7F1D1D),
    hv = Color(0xFFFBBF24), model = Color(0xFF94A3B8), user = Color(0xFF60A5FA),
    tone1 = Color(0xFFFB7185), tone2 = Color(0xFFFBBF24), tone3 = Color(0xFF4ADE80), tone4 = Color(0xFF60A5FA), tone5 = Color(0xFF9CA3AF),
)
val LocalAppColors = staticCompositionLocalOf { LightApp }

private val LightScheme = lightColorScheme(primary = Color(0xFF1D4ED8), secondary = Color(0xFFB45309), tertiary = Color(0xFF15803D))
private val DarkScheme = darkColorScheme(primary = Color(0xFF60A5FA), secondary = Color(0xFFFBBF24), tertiary = Color(0xFF4ADE80))

@Composable
fun AppTheme(mode: String = "system", content: @Composable () -> Unit) {
    val dark = when (mode) { "dark" -> true; "light" -> false; else -> isSystemInDarkTheme() }
    val ctx = LocalContext.current
    val scheme = when {
        Build.VERSION.SDK_INT >= 31 -> if (dark) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        dark -> DarkScheme
        else -> LightScheme
    }
    androidx.compose.runtime.CompositionLocalProvider(LocalAppColors provides if (dark) DarkApp else LightApp) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}

object AppTheme {
    val colors: AppColors @Composable get() = LocalAppColors.current
}
