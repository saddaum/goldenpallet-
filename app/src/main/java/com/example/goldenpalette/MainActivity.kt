package com.example.goldenpalette

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    GoldenPaletteScreen()
                }
            }
        }
    }
}

data class PaletteResult(
    val mainHex: String,
    val mainName: String,
    val mainColor: Color,
    val accentHex: String,
    val accentName: String,
    val accentColor: Color,
    val lightHex: String,
    val lightName: String,
    val lightColor: Color,
    val darkHex: String,
    val darkName: String,
    val darkColor: Color
)

@Composable
fun GoldenPaletteScreen() {
    var input by remember { mutableStateOf("#FF5733") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var palette by remember { mutableStateOf<PaletteResult?>(generateGoldenPalette("#FF5733")) }

    val startHsv = FloatArray(3)
    AndroidColor.colorToHSV(AndroidColor.parseColor("#FF5733"), startHsv)
    var hue by remember { mutableStateOf(startHsv[0]) }
    var sat by remember { mutableStateOf(startHsv[1]) }
    var bri by remember { mutableStateOf(startHsv[2]) }

    val applyHsv = { h: Float, s: Float, v: Float ->
        hue = h
        sat = s
        bri = v
        val colorInt = AndroidColor.HSVToColor(floatArrayOf(h, s, v))
        input = toHex(colorInt)
        palette = generateGoldenPalette(input)
        errorMsg = null
    }

    val chartHues = listOf(0f, 30f, 60f, 90f, 120f, 150f, 180f, 210f, 240f, 270f, 300f, 330f)
    val chartRows = listOf(
        Pair(0.30f, 1.0f),
        Pair(0.60f, 1.0f),
        Pair(1.00f, 1.0f),
        Pair(1.00f, 0.75f),
        Pair(1.00f, 0.50f),
        Pair(0.60f, 0.35f)
    )
    val rainbow = (0..360 step 30).map {
        Color(AndroidColor.HSVToColor(floatArrayOf(it.toFloat(), 1f, 1f)))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Golden Ratio Palette",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Text(text = "Pick a colour from the chart", fontSize = 14.sp, fontWeight = FontWeight.Medium)

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            chartRows.forEach { row ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    chartHues.forEach { h ->
                        val c = Color(AndroidColor.HSVToColor(floatArrayOf(h, row.first, row.second)))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(1.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(c)
                                .clickable { applyHsv(h, row.first, row.second) }
                        )
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                for (i in 0 until 12) {
                    val v = 1f - (i / 11f)
                    val c = Color(AndroidColor.HSVToColor(floatArrayOf(0f, 0f, v)))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .padding(1.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(c)
                            .border(0.5.dp, Color.LightGray, RoundedCornerShape(6.dp))
                            .clickable { applyHsv(hue, 0f, v) }
                    )
                }
            }
        }

        Text(text = "Fine tune", fontSize = 14.sp, fontWeight = FontWeight.Medium)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Brush.horizontalGradient(rainbow))
        )
        Text(text = "Hue", fontSize = 12.sp)
        Slider(
            value = hue,
            onValueChange = { applyHsv(it, sat, bri) },
            valueRange = 0f..360f
        )
        Text(text = "Saturation", fontSize = 12.sp)
        Slider(
            value = sat,
            onValueChange = { applyHsv(hue, it, bri) },
            valueRange = 0f..1f
        )
        Text(text = "Brightness", fontSize = 12.sp)
        Slider(
            value = bri,
            onValueChange = { applyHsv(hue, sat, it) },
            valueRange = 0f..1f
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("Or type Color Name / HEX") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            Button(
                onClick = {
                    val parsed = parseColorInput(input.trim())
                    val result = generateGoldenPalette(input.trim())
                    if (parsed != null && result != null) {
                        val hsv = FloatArray(3)
                        AndroidColor.colorToHSV(parsed, hsv)
                        hue = hsv[0]
                        sat = hsv[1]
                        bri = hsv[2]
                        palette = result
                        errorMsg = null
                    } else {
                        errorMsg = "Enter a valid HEX (#RRGGBB) or color name."
                    }
                }
            ) {
                Text("Generate")
            }
        }

        errorMsg?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp
            )
        }

        palette?.let { p ->
            ColorCard("MAIN", p.mainName, p.mainHex, p.mainColor)
            ColorCard("ACCENT (137.5° golden angle)", p.accentName, p.accentHex, p.accentColor)
            ColorCard("LIGHT", p.lightName, p.lightHex, p.lightColor)
            ColorCard("DARK", p.darkName, p.darkHex, p.darkColor)
        }
    }
}

@Composable
fun ColorCard(label: String, name: String, hex: String, color: Color) {
    val textColor = if (color.luminance() > 0.5f) Color.Black else Color.White
    val shape = RoundedCornerShape(12.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(color)
            .border(1.dp, Color.LightGray, shape)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, color = textColor, fontSize = 12.sp)
            Text(
                text = name,
                color = textColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = hex,
            color = textColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

fun generateGoldenPalette(rawInput: String): PaletteResult? {
    val parsedInt = parseColorInput(rawInput) ?: return null

    val hsv = FloatArray(3)
    AndroidColor.colorToHSV(parsedInt, hsv)

    val mainH = hsv[0]
    val mainS = hsv[1]
    val mainB = hsv[2]

    val mainColor = Color(parsedInt)
    val mainHex = toHex(parsedInt)

    var accentH = mainH - 137.5f
    if (accentH < 0f) accentH += 360f
    val accentInt = AndroidColor.HSVToColor(floatArrayOf(accentH, mainS, mainB))
    val accentColor = Color(accentInt)
    val accentHex = toHex(accentInt)

    val lightS = (mainS - 0.618f).coerceIn(0f, 1f)
    val lightB = (mainB + 0.30f).coerceIn(0f, 1f)
    val lightInt = AndroidColor.HSVToColor(floatArrayOf(mainH, lightS, lightB))
    val lightColor = Color(lightInt)
    val lightHex = toHex(lightInt)

    val darkB = (mainB * 0.382f).coerceIn(0f, 1f)
    val darkInt = AndroidColor.HSVToColor(floatArrayOf(mainH, mainS, darkB))
    val darkColor = Color(darkInt)
    val darkHex = toHex(darkInt)

    return PaletteResult(
        mainHex = mainHex, mainName = getColorName(mainH, mainS, mainB), mainColor = mainColor,
        accentHex = accentHex, accentName = getColorName(accentH, mainS, mainB), accentColor = accentColor,
        lightHex = lightHex, lightName = getColorName(mainH, lightS, lightB), lightColor = lightColor,
        darkHex = darkHex, darkName = getColorName(mainH, mainS, darkB), darkColor = darkColor
    )
}

fun parseColorInput(input: String): Int? {
    val clean = input.lowercase().replace(" ", "")
    val namedColors = mapOf(
        "red" to "#FF0000", "crimson" to "#DC143C", "coral" to "#FF7F50",
        "orange" to "#FFA500", "gold" to "#FFD700", "yellow" to "#FFFF00",
        "olive" to "#808000", "green" to "#008000", "emerald" to "#50C878",
        "teal" to "#008080", "cyan" to "#00FFFF", "skyblue" to "#87CEEB",
        "blue" to "#0000FF", "navy" to "#000080", "indigo" to "#4B0082",
        "purple" to "#800080", "violet" to "#EE82EE", "magenta" to "#FF00FF",
        "pink" to "#FFC0CB", "brown" to "#A52A2A", "beige" to "#F5F5DC",
        "white" to "#FFFFFF", "grey" to "#808080", "gray" to "#808080",
        "black" to "#000000"
    )
    val hexString = namedColors[clean] ?: if (clean.startsWith("#")) clean else "#$clean"
    return try {
        AndroidColor.parseColor(hexString)
    } catch (e: IllegalArgumentException) {
        null
    }
}

fun toHex(colorInt: Int): String {
    return String.format("#%06X", (0xFFFFFF and colorInt))
}

fun getColorName(h: Float, s: Float, b: Float): String {
    if (b < 0.12f) return "Obsidian Black"
    if (s < 0.10f && b > 0.90f) return "Pure White"
    if (s < 0.15f) return if (b > 0.5f) "Silver Grey" else "Charcoal Grey"

    val prefix = when {
        b < 0.35f -> "Deep "
        s < 0.35f && b > 0.75f -> "Soft "
        s > 0.80f && b > 0.80f -> "Vibrant "
        else -> ""
    }

    val base = when {
        h < 15f || h >= 345f -> "Red"
        h < 40f -> "Orange"
        h < 65f -> "Yellow"
        h < 150f -> "Green"
        h < 190f -> "Emerald"
        h < 210f -> "Teal"
        h < 255f -> "Blue"
        h < 285f -> "Indigo"
        h < 315f -> "Purple"
        else -> "Magenta"
    }

    return prefix + base
}
