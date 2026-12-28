package com.example.goldenpalette

import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object AppColors {
    val Background = Color(0xFF161513)
    val Surface = Color(0xFF1C1A18)
    val Raised = Color(0xFF262421)
    val PrimaryText = Color(0xFFEFE9DE)
    val SecondaryText = Color(0xFFAAA398)
    val MutedText = Color(0xFF8A847A)
    val Accent = Color(0xFFD4AF37)
    val OnAccent = Color(0xFF1F1B16)
    val Hairline = Color(0x14EFE9DE)
    val HairlineStrong = Color(0x26EFE9DE)
    val Outline = Color(0xFF49443D)
    val OnColorDark = Color(0xFF1F1B16)
    val OnColorLight = Color(0xFFF5F1E8)
}

private val InstrumentSans = FontFamily(
    Font(R.font.instrument_sans_regular, FontWeight.Normal),
    Font(R.font.instrument_sans_medium, FontWeight.Medium),
    Font(R.font.instrument_sans_semibold, FontWeight.SemiBold)
)

private val DefaultTypography = Typography()
private val AppTypography = DefaultTypography.copy(
    displayLarge = DefaultTypography.displayLarge.copy(fontFamily = InstrumentSans),
    displayMedium = DefaultTypography.displayMedium.copy(fontFamily = InstrumentSans),
    displaySmall = DefaultTypography.displaySmall.copy(fontFamily = InstrumentSans),
    headlineLarge = DefaultTypography.headlineLarge.copy(fontFamily = InstrumentSans),
    headlineMedium = DefaultTypography.headlineMedium.copy(fontFamily = InstrumentSans),
    headlineSmall = DefaultTypography.headlineSmall.copy(fontFamily = InstrumentSans),
    titleLarge = DefaultTypography.titleLarge.copy(fontFamily = InstrumentSans, fontWeight = FontWeight.Medium, fontSize = 20.sp, lineHeight = 24.sp),
    titleMedium = DefaultTypography.titleMedium.copy(fontFamily = InstrumentSans, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 22.sp),
    titleSmall = DefaultTypography.titleSmall.copy(fontFamily = InstrumentSans, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = DefaultTypography.bodyLarge.copy(fontFamily = InstrumentSans, fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = DefaultTypography.bodyMedium.copy(fontFamily = InstrumentSans, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = DefaultTypography.bodySmall.copy(fontFamily = InstrumentSans, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = DefaultTypography.labelLarge.copy(fontFamily = InstrumentSans, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = DefaultTypography.labelMedium.copy(fontFamily = InstrumentSans, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = DefaultTypography.labelSmall.copy(fontFamily = InstrumentSans, fontWeight = FontWeight.Normal, fontSize = 11.sp, lineHeight = 16.sp)
)

private val AppColorScheme = darkColorScheme(
    primary = AppColors.Accent,
    onPrimary = AppColors.OnAccent,
    primaryContainer = AppColors.Raised,
    onPrimaryContainer = AppColors.PrimaryText,
    secondary = AppColors.SecondaryText,
    onSecondary = AppColors.Background,
    secondaryContainer = AppColors.Raised,
    onSecondaryContainer = AppColors.PrimaryText,
    tertiary = AppColors.Accent,
    onTertiary = AppColors.OnAccent,
    background = AppColors.Background,
    onBackground = AppColors.PrimaryText,
    surface = AppColors.Surface,
    onSurface = AppColors.PrimaryText,
    surfaceVariant = AppColors.Raised,
    onSurfaceVariant = AppColors.SecondaryText,
    outline = AppColors.Outline,
    outlineVariant = AppColors.Hairline,
    error = Color(0xFFE5484D),
    onError = AppColors.OnAccent
)

@Composable
fun GoldenPaletteTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = AppTypography,
        content = content
    )
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = AppColors.PrimaryText,
        fontSize = 18.sp,
        fontWeight = FontWeight.Medium,
        modifier = modifier
    )
}

@Composable
fun AppFilterChip(selected: Boolean, onClick: () -> Unit, label: String) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, maxLines = 1) }
    )
}
