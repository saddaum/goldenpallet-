package com.example.goldenpalette

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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

// Golden-angle 4-colour rule: accent = hue - 137.5 at 95% brightness,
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
    if (value < 0.15f) return "Charcoal Black"
    if (sat < 0.12f && value > 0.85f) return "Off-White"
    if (sat < 0.15f) return "Slate Grey"
    return when {
        hue < 15f || hue >= 345f -> "Red"
        hue < 40f -> "Terracotta / Orange"
        hue < 65f -> "Gold / Mustard"
        hue < 160f -> "Green"
        hue < 200f -> "Teal"
        hue < 255f -> "Blue"
        hue < 290f -> "Purple"
        else -> "Rose / Magenta"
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
            secondaryName = "Off-White Chino"
        } else {
            secondaryColor = Color(0xFF2B2D2F)
            secondaryName = "Charcoal Trouser"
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
            roleLabel = if (isClothesMode) "Shirt / Kurta (Dominant)" else "Primary Background / Base",
            colorName = dominantName,
            color = baseColor,
            weight = 0.618f
        ),
        secondary = GoldenColorSlot(
            percentageLabel = "23.6%",
            roleLabel = if (isClothesMode) "Trousers / Chinos" else "Cards / Secondary Surface",
            colorName = secondaryName,
            color = secondaryColor,
            weight = 0.236f
        ),
        accent = GoldenColorSlot(
            percentageLabel = "14.6%",
            roleLabel = if (isClothesMode) "Shoes / Watch / Accent" else "CTA Buttons / Highlights",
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
        Triple("MAIN", "Base / background", palette.main),
        Triple("ACCENT", "Clickable things only", palette.accent),
        Triple("LIGHT", "Cards / soft surfaces", palette.light),
        Triple("DARK", "Shadows / dark surfaces", palette.dark)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
    ) {
        slots.forEach { (role, usage, color) ->
            val textColor = if (color.luminance() > 0.45f) Color(0xFF181818) else Color.White
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .background(color)
                    .clickable {
                        val hex = color.toHexString()
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Color HEX", hex))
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
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = usage,
                        color = textColor.copy(alpha = 0.75f),
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = color.toHexString(),
                        color = textColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "TAP TO COPY",
                        color = textColor.copy(alpha = 0.7f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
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
            .clip(RoundedCornerShape(16.dp))
    ) {
        slots.forEach { slot ->
            val textColor = if (slot.color.luminance() > 0.45f) Color(0xFF181818) else Color.White
            val blockHeight = when (slot.percentageLabel) {
                "61.8%" -> 175.dp
                "23.6%" -> 92.dp
                else -> 74.dp
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(blockHeight)
                    .background(slot.color)
                    .clickable {
                        val hex = slot.color.toHexString()
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Color HEX", hex))
                        Toast.makeText(context, "Copied $hex", Toast.LENGTH_SHORT).show()
                    }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${slot.percentageLabel} • ${slot.roleLabel}",
                        color = textColor.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = slot.colorName,
                        color = textColor,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = slot.color.toHexString(),
                        color = textColor,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "TAP TO COPY",
                        color = textColor.copy(alpha = 0.7f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

