package com.example.goldenpalette

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DesignStudioScreen(
    seedHue: Float,
    onHueChange: (Float) -> Unit
) {
    var sat by remember { mutableFloatStateOf(0.55f) }
    var value by remember { mutableFloatStateOf(0.45f) }
    var selectedExample by remember { mutableStateOf("Web design") }

    val activeColor = remember(seedHue, sat, value) { hsvToColor(seedHue, sat, value) }
    val fourColorPalette = remember(activeColor) { generateFourColorPalette(activeColor) }

    val examples = listOf("Web design", "Mobile app", "Brochure", "Flyer")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        ColorPickerCard(
            hue = seedHue,
            sat = sat,
            value = value,
            activeColor = activeColor,
            onColorChanged = { newH, newS, newV ->
                onHueChange(newH)
                sat = newS
                value = newV
            }
        )

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SectionTitle("Golden-angle palette")
                Text(
                    text = "Accent: hue − 137.5° at 95% brightness · Light: S × 0.382 at 81% · Dark: V × 0.382",
                    color = AppColors.SecondaryText,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
            FourColorPaletteCard(palette = fourColorPalette)
            Text(
                text = "Tap any swatch to copy its hex",
                color = AppColors.MutedText,
                fontSize = 12.sp
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionTitle("Preview")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                examples.forEach { mode ->
                    AppFilterChip(
                        selected = selectedExample == mode,
                        onClick = { selectedExample = mode },
                        label = mode
                    )
                }
            }

            when (selectedExample) {
                "Web design" -> LiveWebDesignMockup(fourColorPalette)
                "Mobile app" -> LiveMobileAppMockup(fourColorPalette)
                "Brochure" -> LiveBrochureMockup(fourColorPalette)
                "Flyer" -> LiveFlyerMockup(fourColorPalette)
            }
        }
    }
}

@Composable
fun ColorPickerCard(
    hue: Float,
    sat: Float,
    value: Float,
    activeColor: Color,
    onColorChanged: (Float, Float, Float) -> Unit
) {
    var textInput by remember(activeColor) { mutableStateOf(activeColor.toHexString()) }
    var inputError by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.Surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .pointerInput(hue) {
                        detectTapGestures { offset ->
                            val newS = (offset.x / size.width).coerceIn(0f, 1f)
                            val newV = 1f - (offset.y / size.height).coerceIn(0f, 1f)
                            onColorChanged(hue, newS, newV)
                        }
                    }
                    .pointerInput(hue) {
                        detectDragGestures { change, _ ->
                            val newS = (change.position.x / size.width).coerceIn(0f, 1f)
                            val newV = 1f - (change.position.y / size.height).coerceIn(0f, 1f)
                            onColorChanged(hue, newS, newV)
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val pureHueColor = hsvToColor(hue, 1f, 1f)
                    drawRect(Brush.horizontalGradient(listOf(Color.White, pureHueColor)))
                    drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))

                    val selectorX = sat * size.width
                    val selectorY = (1f - value) * size.height
                    drawCircle(
                        color = Color.White,
                        radius = 10.dp.toPx(),
                        center = Offset(selectorX, selectorY),
                        style = Stroke(width = 3.dp.toPx())
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .clip(CircleShape)
                    .pointerInput(sat, value) {
                        detectTapGestures { offset ->
                            val newH = ((offset.x / size.width) * 360f).coerceIn(0f, 360f)
                            onColorChanged(newH, sat, value)
                        }
                    }
                    .pointerInput(sat, value) {
                        detectDragGestures { change, _ ->
                            val newH = ((change.position.x / size.width) * 360f).coerceIn(0f, 360f)
                            onColorChanged(newH, sat, value)
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val rainbow = listOf(
                        Color.Red, Color.Yellow, Color.Green,
                        Color.Cyan, Color.Blue, Color.Magenta, Color.Red
                    )
                    drawRect(Brush.horizontalGradient(rainbow))
                    val thumbX = (hue / 360f) * size.width
                    drawCircle(
                        color = Color.White,
                        radius = 10.dp.toPx(),
                        center = Offset(thumbX, size.height / 2f),
                        style = Stroke(width = 3.dp.toPx())
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = textInput,
                    onValueChange = {
                        textInput = it
                        inputError = false
                    },
                    label = { Text("Hex or name") },
                    singleLine = true,
                    isError = inputError,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = {
                        val parsed = parseColorInput(textInput)
                        if (parsed != null) {
                            val hsv = FloatArray(3)
                            android.graphics.Color.colorToHSV(parsed.toArgb(), hsv)
                            onColorChanged(hsv[0], hsv[1], hsv[2])
                        } else {
                            inputError = true
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    modifier = Modifier.height(52.dp)
                ) {
                    Text("Apply")
                }
            }
        }
    }
}

// --- LIVE MOCKUP 1: WEB DESIGN ---
@Composable
fun LiveWebDesignMockup(palette: FourColorPalette) {
    val bg = palette.main
    val cardBg = palette.light
    val accent = palette.accent
    val onBg = if (bg.luminance() > 0.45f) AppColors.OnColorDark else AppColors.OnColorLight
    val onCard = if (cardBg.luminance() > 0.45f) AppColors.OnColorDark else AppColors.OnColorLight
    val onAccent = if (accent.luminance() > 0.45f) AppColors.OnColorDark else AppColors.OnColorLight

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Studio.", color = onBg, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Work", color = onBg.copy(alpha = 0.75f), fontSize = 12.sp)
                Text("About", color = onBg.copy(alpha = 0.75f), fontSize = 12.sp)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(accent)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text("Hire us", color = onAccent, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Brand systems built from one color",
                color = onBg,
                fontSize = 20.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "Identity, web and editorial work for small teams",
                color = onBg.copy(alpha = 0.8f),
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text("Start a project", color = onAccent, fontWeight = FontWeight.Medium, fontSize = 13.sp)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            listOf("Color systems", "Web design", "Brand guides").forEach { item ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(cardBg)
                        .padding(12.dp)
                ) {
                    Text(item, color = onCard, fontWeight = FontWeight.Medium, fontSize = 12.sp)
                }
            }
        }
    }
}

// --- LIVE MOCKUP 2: MOBILE APP UI ---
@Composable
fun LiveMobileAppMockup(palette: FourColorPalette) {
    val bg = palette.main
    val surface = palette.light
    val accent = palette.accent
    val onBg = if (bg.luminance() > 0.45f) AppColors.OnColorDark else AppColors.OnColorLight
    val onSurface = if (surface.luminance() > 0.45f) AppColors.OnColorDark else AppColors.OnColorLight
    val onAccent = if (accent.luminance() > 0.45f) AppColors.OnColorDark else AppColors.OnColorLight

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .width(240.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, AppColors.Outline, RoundedCornerShape(20.dp))
                .background(bg)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Personal", color = onBg.copy(alpha = 0.7f), fontSize = 12.sp)
            Text("Overview", color = onBg, fontSize = 18.sp, fontWeight = FontWeight.Medium)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(surface)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("Total balance", color = onSurface.copy(alpha = 0.7f), fontSize = 12.sp)
                Text(
                    text = "\$12,480.00",
                    style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum"),
                    color = onSurface,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent)
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("New transfer", color = onAccent, fontWeight = FontWeight.Medium, fontSize = 13.sp)
            }
        }
    }
}

// --- LIVE MOCKUP 3: TRI-FOLD BROCHURE ---
@Composable
fun LiveBrochureMockup(palette: FourColorPalette) {
    val p1 = palette.main
    val p2 = palette.light
    val accent = palette.accent
    val dark = palette.dark
    val onP1 = if (p1.luminance() > 0.45f) AppColors.OnColorDark else AppColors.OnColorLight
    val onP2 = if (p2.luminance() > 0.45f) AppColors.OnColorDark else AppColors.OnColorLight
    val onAccent = if (accent.luminance() > 0.45f) AppColors.OnColorDark else AppColors.OnColorLight
    val onDark = if (dark.luminance() > 0.45f) AppColors.OnColorDark else AppColors.OnColorLight

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(208.dp)
            .clip(RoundedCornerShape(20.dp)),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(p2)
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Services", color = onP2, fontWeight = FontWeight.Medium, fontSize = 11.sp)
            Text(
                text = "Editorial layouts with balanced hierarchy",
                color = onP2.copy(alpha = 0.8f),
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
            Box(modifier = Modifier.fillMaxWidth().height(4.dp).background(dark))
        }

        Column(
            modifier = Modifier
                .weight(1.2f)
                .fillMaxHeight()
                .background(p1)
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Our vision", color = onP1, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Text(
                text = "Built on a 1.618 golden ratio for easy reading",
                color = onP1.copy(alpha = 0.85f),
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(accent)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text("Book now", color = onAccent, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(p1)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(dark)
                    .padding(12.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                Text("2026 guide", color = onDark, fontWeight = FontWeight.Medium, fontSize = 11.sp)
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Brand\nbrochure",
                    color = onP1,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

// --- LIVE MOCKUP 4: PROMO FLYER ---
@Composable
fun LiveFlyerMockup(palette: FourColorPalette) {
    val bg = palette.main
    val band = palette.light
    val accent = palette.accent
    val dark = palette.dark
    val onBg = if (bg.luminance() > 0.45f) AppColors.OnColorDark else AppColors.OnColorLight
    val onBand = if (band.luminance() > 0.45f) AppColors.OnColorDark else AppColors.OnColorLight
    val onAccent = if (accent.luminance() > 0.45f) AppColors.OnColorDark else AppColors.OnColorLight
    val onDark = if (dark.luminance() > 0.45f) AppColors.OnColorDark else AppColors.OnColorLight

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .width(240.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(bg)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(dark)
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text("Limited edition", color = onDark, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }

            Text(
                text = "Summer\ndesign fest",
                color = onBg,
                fontSize = 24.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.Medium
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(band)
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Sat, 24 Aug · Mumbai", color = onBand, fontWeight = FontWeight.Medium, fontSize = 12.sp)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent)
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Claim pass", color = onAccent, fontWeight = FontWeight.Medium, fontSize = 13.sp)
            }
        }
    }
}
