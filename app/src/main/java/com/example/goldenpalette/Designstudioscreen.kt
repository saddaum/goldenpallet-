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

// Bridge helper so MainActivity.kt compiles directly without changes
fun generateGoldenPalette(seedHue: Float): GoldenPalette {
    val base = hsvToColor(seedHue, 0.55f, 0.45f)
    return generateGoldenPaletteFromColor(baseColor = base, isClothesMode = false)
}

@Composable
fun DesignStudioScreen(
    palette: GoldenPalette,
    seedHue: Float,
    onHueChange: (Float) -> Unit
) {
    var sat by remember { mutableFloatStateOf(0.55f) }
    var value by remember { mutableFloatStateOf(0.45f) }
    var selectedExample by remember { mutableStateOf("Web Design") }

    val activeColor = remember(seedHue, sat, value) { hsvToColor(seedHue, sat, value) }
    val fourColorPalette = remember(activeColor) { generateFourColorPalette(activeColor) }

    val examples = listOf("Web Design", "Mobile App", "Brochure", "Flyer")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Color Picker Card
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

        // 2. Golden-Angle 4-Colour Swatches
        Text(
            text = "Four-Colour Golden Angle Palette",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = "Accent = hue − 137.5° at 95% brightness • Light = S × 0.382 at 81% • Dark = V × 0.382. Accent only on clickable things.",
            fontSize = 11.sp,
            color = Color.Gray
        )
        FourColorPaletteCard(palette = fourColorPalette)

        // 3. Live Examples Switcher
        Text(
            text = "Live Design Preview",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            examples.forEach { mode ->
                FilterChip(
                    selected = selectedExample == mode,
                    onClick = { selectedExample = mode },
                    label = { Text(mode) }
                )
            }
        }

        // 4. Live Interactive Mockup Canvas
        when (selectedExample) {
            "Web Design" -> LiveWebDesignMockup(fourColorPalette)
            "Mobile App" -> LiveMobileAppMockup(fourColorPalette)
            "Brochure" -> LiveBrochureMockup(fourColorPalette)
            "Flyer" -> LiveFlyerMockup(fourColorPalette)
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// Reusable 2D Saturation/Value + Hue Slider + HEX/Name Input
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
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // 2D Saturation / Value Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(12.dp))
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

            // Rainbow Hue Slider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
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
                        radius = 11.dp.toPx(),
                        center = Offset(thumbX, size.height / 2f),
                        style = Stroke(width = 3.dp.toPx())
                    )
                }
            }

            // Preview Swatch + HEX/Name TextField + Apply Button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(activeColor)
                        .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                )

                OutlinedTextField(
                    value = textInput,
                    onValueChange = {
                        textInput = it
                        inputError = false
                    },
                    label = { Text("HEX or Color Name", fontSize = 11.sp) },
                    singleLine = true,
                    isError = inputError,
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
                    shape = RoundedCornerShape(10.dp),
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
    val dark = palette.dark
    val onBg = if (bg.luminance() > 0.45f) Color(0xFF141414) else Color.White
    val onCard = if (cardBg.luminance() > 0.45f) Color(0xFF141414) else Color.White

    val onAccent = if (accent.luminance() > 0.45f) Color(0xFF141414) else Color.White

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Navbar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("STUDIO.IO", color = onBg, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Work", color = onBg.copy(alpha = 0.75f), fontSize = 12.sp)
                Text("About", color = onBg.copy(alpha = 0.75f), fontSize = 12.sp)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(accent)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text("Hire Us", color = onAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Hero Section
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Craft Bold Digital Experiences",
                color = onBg,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "One base colour, a golden-angle accent, plus light and dark shades. Accent lives only on actions.",
                color = onBg.copy(alpha = 0.8f),
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text("Get Started ->", color = onAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        // Secondary Feature Cards (23.6%)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            listOf("Fast UI", "Balanced", "Scalable").forEach { item ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(cardBg)
                        .padding(10.dp)
                ) {
                    Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(dark))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(item, color = onCard, fontWeight = FontWeight.Bold, fontSize = 12.sp)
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
    val onBg = if (bg.luminance() > 0.45f) Color(0xFF141414) else Color.White
    val onSurface = if (surface.luminance() > 0.45f) Color(0xFF141414) else Color.White
    val onAccent = if (accent.luminance() > 0.45f) Color(0xFF141414) else Color.White

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .width(240.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(3.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                .background(bg)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Welcome Back", color = onBg.copy(alpha = 0.75f), fontSize = 11.sp)
            Text("Dashboard", color = onBg, fontSize = 18.sp, fontWeight = FontWeight.Bold)

            // Secondary Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(surface)
                    .padding(12.dp)
            ) {
                Text("Total Balance", color = onSurface.copy(alpha = 0.7f), fontSize = 11.sp)
                Text("$12,480.00", color = onSurface, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            }

            // Accent CTA
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent)
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("+ New Transfer", color = onAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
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
    val onP1 = if (p1.luminance() > 0.45f) Color(0xFF141414) else Color.White
    val onP2 = if (p2.luminance() > 0.45f) Color(0xFF141414) else Color.White
    val onAccent = if (accent.luminance() > 0.45f) Color(0xFF141414) else Color.White
    val onDark = if (dark.luminance() > 0.45f) Color(0xFF141414) else Color.White

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .clip(RoundedCornerShape(14.dp)),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        // Left Flap (Secondary)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(p2)
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text("01 / SERVICES", color = onP2, fontWeight = FontWeight.Bold, fontSize = 10.sp)
            Text("Editorial layouts with balanced visual hierarchy.", color = onP2.copy(alpha = 0.8f), fontSize = 10.sp)
            Box(modifier = Modifier.fillMaxWidth().height(6.dp).background(dark))
        }

        // Center Panel (Dominant)
        Column(
            modifier = Modifier
                .weight(1.2f)
                .fillMaxHeight()
                .background(p1)
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text("OUR VISION", color = onP1, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            Text("Designed around the 1.618 Golden Ratio for effortless readability.", color = onP1.copy(alpha = 0.85f), fontSize = 10.sp)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(accent)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text("BOOK NOW", color = onAccent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Cover Flap (Dominant + Accent Header)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(p1)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .background(dark)
                    .padding(8.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                Text("2026 GUIDE", color = onDark, fontWeight = FontWeight.Bold, fontSize = 10.sp)
            }
            Column(modifier = Modifier.padding(10.dp)) {
                Text("BRAND\nBROCHURE", color = onP1, fontWeight = FontWeight.Black, fontSize = 12.sp)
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
    val onBg = if (bg.luminance() > 0.45f) Color(0xFF141414) else Color.White
    val onBand = if (band.luminance() > 0.45f) Color(0xFF141414) else Color.White
    val onAccent = if (accent.luminance() > 0.45f) Color(0xFF141414) else Color.White
    val onDark = if (dark.luminance() > 0.45f) Color(0xFF141414) else Color.White

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .width(230.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(bg)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(dark)
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text("LIMITED EDITION", color = onDark, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
            }

            Text(
                text = "SUMMER\nDESIGN FEST",
                color = onBg,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                lineHeight = 24.sp
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(band)
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("SAT - 24 AUG - MUMBAI", color = onBand, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent)
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("CLAIM PASS", color = onAccent, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
            }
        }
    }
}
