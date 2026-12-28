package com.example.goldenpalette

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class GoldenColorSlot(
    val percentageLabel: String,
    val roleLabel: String,
    val colorName: String,
    val color: Color,
    val weight: Float
)

data class GoldenPalette(
    val dominant: GoldenColorSlot,
    val secondary: GoldenColorSlot,
    val accent: GoldenColorSlot
)

data class FourColorPalette(
    val main: Color,
    val accent: Color,
    val light: Color,
    val dark: Color
)

fun hsvToColor(hue: Float, sat: Float, value: Float): Color {
    val c = android.graphics.Color.HSVToColor(
        floatArrayOf(hue.coerceIn(0f, 360f), sat.coerceIn(0f, 1f), value.coerceIn(0f, 1f))
    )
    return Color(c)
}

// Golden-angle 4-color rule: accent = hue - 137.5 at 95% brightness,
// light = saturation x 0.382 at 81% brightness, dark = brightness x 0.382.
fun generateFourColorPalette(baseColor: Color): FourColorPalette {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(baseColor.toArgb(), hsv)
    val h = hsv[0]
    val s = hsv[1]
    val v = hsv[2]
    return FourColorPalette(
        main = baseColor,
        accent = hsvToColor((h - 137.5f + 360f) % 360f, s, 0.95f),
        light = hsvToColor(h, s * 0.382f, 0.81f),
        dark = hsvToColor(h, s, v * 0.382f)
    )
}

fun Color.toHexString(): String {
    return String.format("#%06X", (0xFFFFFF and this.toArgb()))
}

fun parseColorInput(input: String): Color? {
    val clean = input.trim().lowercase()
    val namedColors = mapOf(
        "red" to "#B71C1C", "green" to "#337348", "blue" to "#1565C0",
        "navy" to "#1A237E", "gold" to "#D4AF37", "black" to "#181818",
        "white" to "#F5F5F5", "beige" to "#E8DFCA", "olive" to "#556B2F",
        "maroon" to "#6D1B1B", "grey" to "#616161", "gray" to "#616161",
        "purple" to "#4A148C", "teal" to "#00695C", "orange" to "#E65100",
        "yellow" to "#F9A825", "pink" to "#AD1457", "brown" to "#4E342E"
    )
    val hexCandidate = namedColors[clean] ?: if (clean.startsWith("#")) clean else "#$clean"
    return try {
        Color(android.graphics.Color.parseColor(hexCandidate))
    } catch (e: Exception) {
        null
    }
}

fun getApproximateColorName(hue: Float, sat: Float, value: Float): String {
    if (value < 0.15f) return "Charcoal black"
    if (sat < 0.12f && value > 0.85f) return "Off-white"
    if (sat < 0.15f) return "Slate grey"
    return when {
        hue < 15f || hue >= 345f -> "Red"
        hue < 40f -> "Terracotta / orange"
        hue < 65f -> "Gold / mustard"
        hue < 160f -> "Green"
        hue < 200f -> "Teal"
        hue < 255f -> "Blue"
        hue < 290f -> "Purple"
        else -> "Rose / magenta"
    }
}

fun generateGoldenPaletteFromColor(
    baseColor: Color,
    isClothesMode: Boolean = false,
    useWearableNeutrals: Boolean = true
): GoldenPalette {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(baseColor.toArgb(), hsv)
    val h = hsv[0]
    val s = hsv[1]
    val v = hsv[2]

    val dominantName = getApproximateColorName(h, s, v)

    val secondaryColor: Color
    val secondaryName: String
    if (isClothesMode && useWearableNeutrals) {
        if (v < 0.55f) {
            secondaryColor = Color(0xFFEFECE6)
            secondaryName = "Off-white chino"
        } else {
            secondaryColor = Color(0xFF2B2D2F)
            secondaryName = "Charcoal trouser"
        }
    } else {
        val secHue = (h + 30f) % 360f
        secondaryColor = hsvToColor(secHue, (s * 0.25f).coerceIn(0.05f, 0.35f), 0.94f)
        secondaryName = getApproximateColorName(secHue, 0.2f, 0.94f)
    }

    val accHue = (h + 150f) % 360f
    val accentColor = hsvToColor(accHue, s.coerceAtLeast(0.45f), v.coerceIn(0.4f, 0.75f))
    val accentName = getApproximateColorName(accHue, 0.6f, 0.55f)

    return GoldenPalette(
        dominant = GoldenColorSlot(
            percentageLabel = "61.8%",
            roleLabel = if (isClothesMode) "Shirt / kurta (dominant)" else "Primary background / base",
            colorName = dominantName,
            color = baseColor,
            weight = 0.618f
        ),
        secondary = GoldenColorSlot(
            percentageLabel = "23.6%",
            roleLabel = if (isClothesMode) "Trousers / chinos" else "Cards / secondary surface",
            colorName = secondaryName,
            color = secondaryColor,
            weight = 0.236f
        ),
        accent = GoldenColorSlot(
            percentageLabel = "14.6%",
            roleLabel = if (isClothesMode) "Shoes / watch / accent" else "CTA buttons / highlights",
            colorName = accentName,
            color = accentColor,
            weight = 0.146f
        )
    )
}

@Composable
fun FourColorPaletteCard(palette: FourColorPalette) {
    val context = LocalContext.current
    val slots = listOf(
        Triple("Main", "Base / background", palette.main),
        Triple("Accent", "Clickable things only", palette.accent),
        Triple("Light", "Cards / light surfaces", palette.light),
        Triple("Dark", "Shadows / dark surfaces", palette.dark)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
    ) {
        slots.forEach { (role, usage, color) ->
            val textColor = if (color.luminance() > 0.45f) AppColors.OnColorDark else AppColors.OnColorLight
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .background(color)
                    .clickable {
                        val hex = color.toHexString()
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Color hex", hex))
                        Toast.makeText(context, "Copied $hex", Toast.LENGTH_SHORT).show()
                    }
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = role,
                        color = textColor,
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                    Text(
                        text = usage,
                        color = textColor.copy(alpha = 0.75f),
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        maxLines = 1
                    )
                }

                Text(
                    text = color.toHexString(),
                    style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum", lineHeight = 18.sp),
                    color = textColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun GoldenRatioProportionCard(palette: GoldenPalette) {
    val context = LocalContext.current
    val slots = listOf(palette.dominant, palette.secondary, palette.accent)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(360.dp)
            .clip(RoundedCornerShape(20.dp))
    ) {
        slots.forEach { slot ->
            val textColor = if (slot.color.luminance() > 0.45f) AppColors.OnColorDark else AppColors.OnColorLight
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(slot.weight)
                    .background(slot.color)
                    .clickable {
                        val hex = slot.color.toHexString()
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Color hex", hex))
                        Toast.makeText(context, "Copied $hex", Toast.LENGTH_SHORT).show()
                    }
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${slot.percentageLabel} · ${slot.roleLabel}",
                        style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum"),
                        color = textColor.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        maxLines = 1
                    )
                    Text(
                        text = slot.colorName,
                        color = textColor,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                }

                Text(
                    text = slot.color.toHexString(),
                    style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum", lineHeight = 18.sp),
                    color = textColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

