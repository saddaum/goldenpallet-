package com.example.goldenpalette

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.graphics.Color as AndroidColor

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    GoldenPaletteScreen()
                }
            }
        }
    }
}

data class PaletteResult(
    val mainHex: String, val mainName: String, val mainColor: Color,
    val accentHex: String, val accentName: String, val accentColor: Color,
    val lightHex: String, val lightName: String, val lightColor: Color,
    val darkHex: String, val darkName: String, val darkColor: Color
)

@Composable
fun GoldenPaletteScreen() {
    var input by remember { mutableStateOf("#2E8B57") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var palette by remember { mutableStateOf(generateGoldenPalette("#2E8B57")) }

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

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("Color Name or HEX") },
                placeholder = { Text("e.g. #FF5733 or Coral") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            Button(
                onClick = {
                    val result = generateGoldenPalette(input.trim())
                    if (result != null) {
                        palette = result
                        errorMsg = null
                    } else {
                        errorMsg = "Enter a valid HEX (#RRGGBB) or color name."
                    }
                },
                modifier = Modifier.height(56.dp)
            ) {
                Text("Generate")
            }
        }

        errorMsg?.let {
            Text(text = it, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
        }

        palette?.let { p ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ColorRow("MAIN", p.mainName, p.mainHex, p.mainColor)
                    ColorRow("ACCENT", p.accentName, p.accentHex, p.accentColor)
                    ColorRow("LIGHT", p.lightName, p.lightHex, p.lightColor)
                    ColorRow("DARK", p.darkName, p.darkHex, p.darkColor)
                }
            }

            Text(
                text = "Website Preview",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(p.lightColor)
                    .border(1.dp, Color.LightGray, RoundedCornerShape(12.dp))
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(p.accentColor)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "NEW FEATURE • HIGHLIGHT",
                            color = if (isColorDark(p.accentColor)) Color.White else Color.Black,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "Built with the Golden Ratio",
                        color = p.darkColor,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "This preview uses LIGHT for the background, DARK for readable typography, MAIN for primary actions, and ACCENT for visual highlights.",
                        color = p.darkColor.copy(alpha = 0.85f),
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = { },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = p.mainColor,
                            contentColor = if (isColorDark(p.mainColor)) Color.White else Color.Black
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Primary Action (MAIN)", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun ColorRow(label: String, name: String, hex: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(color)
                .border(1.dp, Color.Gray.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
        )
        Column {
            Text(text = "$label: $name + $hex", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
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
