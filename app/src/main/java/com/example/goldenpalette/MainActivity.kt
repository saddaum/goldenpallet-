package com.example.goldenpalette

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.graphics.Color as AndroidColor

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFF8F9FA)) {
                    GoldenPaletteApp()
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

data class SkinToneOption(val label: String, val color: Color)

@Composable
fun GoldenPaletteApp() {
    var hue by remember { mutableStateOf(146f) }
    var saturation by remember { mutableStateOf(0.67f) }
    var brightness by remember { mutableStateOf(0.55f) }
    var textInput by remember { mutableStateOf("#2E8B57") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val skinTones = listOf(
        SkinToneOption("Fair", Color(0xFFFBE5D6)),
        SkinToneOption("Light", Color(0xFFF3C6A5)),
        SkinToneOption("Medium", Color(0xFFD89E73)),
        SkinToneOption("Tan", Color(0xFFB5784A)),
        SkinToneOption("Deep", Color(0xFF7D4927)),
        SkinToneOption("Rich", Color(0xFF4A2814))
    )
    var selectedSkinIndex by remember { mutableStateOf(2) }

    val undertones = listOf("Cool", "Neutral", "Warm")
    var selectedUndertone by remember { mutableStateOf("Warm") }

    var selectedTab by remember { mutableStateOf(0) }
    var outfitSwapMode by remember { mutableStateOf(0) }

    val palette = remember(hue, saturation, brightness) {
        computeGoldenPalette(hue, saturation, brightness)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Golden Ratio Color Studio",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A)
        )

        // 1. PHOTOSHOP-STYLE HSB COLOR PICKER
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SaturationBrightnessBox(
                    hue = hue,
                    saturation = saturation,
                    brightness = brightness,
                    onSatBrightChanged = { s, b ->
                        saturation = s
                        brightness = b
                        val cInt = AndroidColor.HSVToColor(floatArrayOf(hue, s, b))
                        textInput = toHex(cInt)
                        errorMsg = null
                    }
                )

                HueSliderBar(
                    hue = hue,
                    onHueChanged = { h ->
                        hue = h
                        val cInt = AndroidColor.HSVToColor(floatArrayOf(h, saturation, brightness))
                        textInput = toHex(cInt)
                        errorMsg = null
                    }
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(palette.mainColor)
                            .border(1.dp, Color.Gray.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                    )
                    OutlinedTextField(
                        value = textInput,
                        onValueChange = { textInput = it },
                        label = { Text("HEX or Color Name") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val parsed = parseColorInput(textInput.trim())
                            if (parsed != null) {
                                val hsv = FloatArray(3)
                                AndroidColor.colorToHSV(parsed, hsv)
                                hue = hsv[0]
                                saturation = hsv[1]
                                brightness = hsv[2]
                                textInput = toHex(parsed)
                                errorMsg = null
                            } else {
                                errorMsg = "Invalid HEX or color name"
                            }
                        },
                        modifier = Modifier.height(54.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Apply")
                    }
                }

                errorMsg?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }
            }
        }

        // 2. SKIN TONE & UNDERTONE PICKERS WITH SELECTION MARKERS
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Skin Tone (${skinTones[selectedSkinIndex].label}) & Undertone",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    skinTones.forEachIndexed { index, tone ->
                        val isSelected = index == selectedSkinIndex
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(tone.color)
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) Color(0xFF1A73E8) else Color.Gray.copy(alpha = 0.4f),
                                    shape = CircleShape
                                )
                                .clickable { selectedSkinIndex = index }
                        ) {
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(if (index >= 4) Color.White else Color.Black)
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    undertones.forEach { u ->
                        val isSelected = u == selectedUndertone
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedUndertone = u },
                            label = { Text(u, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                val tip = getStylingTip(hue, selectedSkinIndex, selectedUndertone)
                Text(
                    text = tip,
                                        fontSize = 12.sp,
                    color = Color(0xFF4A4A4A),
                    lineHeight = 16.sp
                )
            }
        }

        // 3. TAB SWITCHER: PALETTE TAB vs CLOTHES TAB
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White,
            modifier = Modifier.clip(RoundedCornerShape(10.dp))
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Palette", fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Clothes", fontWeight = FontWeight.Bold) }
            )
        }

        if (selectedTab == 0) {
            // PALETTE TAB: MAIN, ACCENT, LIGHT, DARK CARDS
            PaletteTabContent(palette)
        } else {
            // CLOTHES TAB: 61.8% / 23.6% / 14.6% PROPORTIONAL OUTFIT BLOCKS
            ClothesTabContent(
                palette = palette,
                swapMode = outfitSwapMode,
                onSwapClick = { outfitSwapMode = (outfitSwapMode + 1) % 3 }
            )
        }
    }
}

@Composable
fun SaturationBrightnessBox(
    hue: Float,
    saturation: Float,
    brightness: Float,
    onSatBrightChanged: (Float, Float) -> Unit
) {
    val pureHueColor = remember(hue) {
        Color(AndroidColor.HSVToColor(floatArrayOf(hue, 1f, 1f)))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp)
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
            .pointerInput(hue) {
                detectTapGestures { offset ->
                    val s = (offset.x / size.width).coerceIn(0f, 1f)
                    val b = 1f - (offset.y / size.height).coerceIn(0f, 1f)
                    onSatBrightChanged(s, b)
                }
            }
            .pointerInput(hue) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val s = (change.position.x / size.width).coerceIn(0f, 1f)
                    val b = 1f - (change.position.y / size.height).coerceIn(0f, 1f)
                    onSatBrightChanged(s, b)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.White, pureHueColor)
                )
            )
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color.Black)
                )
            )
            val markerX = saturation * size.width
            val markerY = (1f - brightness) * size.height
            val markerColor = if (brightness < 0.55f) Color.White else Color.Black

            drawCircle(
                color = markerColor,
                radius = 10.dp.toPx(),
                center = Offset(markerX, markerY),
                style = Stroke(width = 2.5.dp.toPx())
            )
        }
    }
}

@Composable
fun HueSliderBar(
    hue: Float,
    onHueChanged: (Float) -> Unit
) {
    val rainbowColors = listOf(
        Color.Red, Color.Yellow, Color.Green,
        Color.Cyan, Color.Blue, Color.Magenta, Color.Red
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, Color.LightGray, RoundedCornerShape(14.dp))
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val newHue = ((offset.x / size.width) * 360f).coerceIn(0f, 359.9f)
                    onHueChanged(newHue)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val newHue = ((change.position.x / size.width) * 360f).coerceIn(0f, 359.9f)
                    onHueChanged(newHue)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(brush = Brush.horizontalGradient(colors = rainbowColors))
            val markerX = (hue / 360f) * size.width
            drawCircle(
                color = Color.White,
                radius = 11.dp.toPx(),
                center = Offset(markerX, size.height / 2f),
                style = Stroke(width = 3.dp.toPx())
            )
            drawCircle(
                color = Color.Black,
                radius = 12.5.dp.toPx(),
                center = Offset(markerX, size.height / 2f),
                style = Stroke(width = 1.dp.toPx())
            )
        }
    }
}

@Composable
fun PaletteTabContent(p: PaletteResult) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PaletteCard("MAIN", p.mainName, p.mainHex, p.mainColor) {
            clipboard.setText(AnnotatedString(p.mainHex))
            Toast.makeText(context, "Copied ${p.mainHex}", Toast.LENGTH_SHORT).show()
        }
        PaletteCard("ACCENT", p.accentName, p.accentHex, p.accentColor) {
            clipboard.setText(AnnotatedString(p.accentHex))
            Toast.makeText(context, "Copied ${p.accentHex}", Toast.LENGTH_SHORT).show()
        }
        PaletteCard("LIGHT", p.lightName, p.lightHex, p.lightColor) {
            clipboard.setText(AnnotatedString(p.lightHex))
            Toast.makeText(context, "Copied ${p.lightHex}", Toast.LENGTH_SHORT).show()
        }
        PaletteCard("DARK", p.darkName, p.darkHex, p.darkColor) {
            clipboard.setText(AnnotatedString(p.darkHex))
            Toast.makeText(context, "Copied ${p.darkHex}", Toast.LENGTH_SHORT).show()
        }
    }
}

@Composable
fun PaletteCard(role: String, name: String, hex: String, color: Color, onCopy: () -> Unit) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCopy() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color)
                    .border(1.dp, Color.Gray.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = role, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Text(text = name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A))
                Text(text = hex, fontSize = 13.sp, color = Color(0xFF555555))
            }
            Text(text = "TAP TO COPY", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A73E8))
        }
    }
}

@Composable
fun ClothesTabContent(
    palette: PaletteResult,
    swapMode: Int,
    onSwapClick: () -> Unit
) {
    val triple = when (swapMode) {
        0 -> Triple(
            Triple("61.8% • Dominant (Top / Base)", palette.mainName, Pair(palette.mainHex, palette.mainColor)),
            Triple("23.6% • Secondary (Bottom / Layer)", palette.lightName, Pair(palette.lightHex, palette.lightColor)),
            Triple("14.6% • Accent (Shoes / Accessory)", palette.accentName, Pair(palette.accentHex, palette.accentColor))
        )
        1 -> Triple(
            Triple("61.8% • Dominant (Top / Base)", palette.lightName, Pair(palette.lightHex, palette.lightColor)),
            Triple("23.6% • Secondary (Bottom / Layer)", palette.darkName, Pair(palette.darkHex, palette.darkColor)),
            Triple("14.6% • Accent (Shoes / Accessory)", palette.mainName, Pair(palette.mainHex, palette.mainColor))
        )
        else -> Triple(
            Triple("61.8% • Dominant (Top / Base)", palette.darkName, Pair(palette.darkHex, palette.darkColor)),
            Triple("23.6% • Secondary (Bottom / Layer)", palette.mainName, Pair(palette.mainHex, palette.mainColor)),
            Triple("14.6% • Accent (Shoes / Accessory)", palette.accentName, Pair(palette.accentHex, palette.accentColor))
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Golden Ratio Outfit Proportions",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            OutlinedButton(onClick = onSwapClick, shape = RoundedCornerShape(8.dp)) {
                Text("Swap Layout", fontSize = 12.sp)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, Color.Gray.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
        ) {
            OutfitBlock(
                role = triple.first.first,
                name = triple.first.second,
                hex = triple.first.third.first,
                color = triple.first.third.second,
                modifier = Modifier.weight(0.618f)
            )
            OutfitBlock(
                role = triple.second.first,
                name = triple.second.second,
                hex = triple.second.third.first,
                color = triple.second.third.second,
                modifier = Modifier.weight(0.236f)
            )
            OutfitBlock(
                role = triple.third.first,
                name = triple.third.second,
                hex = triple.third.third.first,
                color = triple.third.third.second,
                modifier = Modifier.weight(0.146f)
            )
        }
    }
}

@Composable
fun OutfitBlock(
    role: String,
    name: String,
    hex: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val textColor = if (isColorDark(color)) Color.White else Color.Black

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(color)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = role,
                    color = textColor.copy(alpha = 0.8f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = name,
                    color = textColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = hex,
                color = textColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

fun getStylingTip(hue: Float, skinIndex: Int, undertone: String): String {
    val isWarmHue = (hue < 65f || hue >= 330f)
    val isCoolHue = (hue in 150f..290f)
    val matchText = when {
        undertone == "Warm" && isWarmHue -> "Great harmony: this warm hue naturally flatters your Warm undertone."
        undertone == "Cool" && isCoolHue -> "Great harmony: this cool hue naturally flatters your Cool undertone."
        undertone == "Neutral" -> "Balanced match: Neutral undertones wear both warm and cool hues effortlessly."
        else -> "High contrast: pair this shade near your face with your LIGHT or DARK neutral for balance."
    }
    val contrastText = if (skinIndex <= 1 || skinIndex >= 4) {
        " Try the Dark/Light swap in the Clothes tab for sharp silhouette contrast."
    } else {
        " Medium-tan complexions shine in rich MAIN + soft LIGHT pairings."
    }
    return matchText + contrastText
}

fun computeGoldenPalette(mainH: Float, mainS: Float, mainB: Float): PaletteResult {
    val mainInt = AndroidColor.HSVToColor(floatArrayOf(mainH, mainS, mainB))
    val mainColor = Color(mainInt)
    val mainHex = toHex(mainInt)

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
        h < 195f -> "Cyan"
        h < 255f -> "Blue"
        h < 290f -> "Purple"
        else -> "Magenta"
    }
    return "$prefix$base"
}

fun isColorDark(color: Color): Boolean {
    val darkness = 1 - (0.299 * color.red + 0.587 * color.green + 0.114 * color.blue)
    return darkness >= 0.5
}

