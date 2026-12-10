package com.example.goldenpalette

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ClothesStudioScreen(
    palette: GoldenPalette,
    onSkinToneDetected: (Float) -> Unit
) {
    var hue by remember { mutableFloatStateOf(145f) }
    var sat by remember { mutableFloatStateOf(0.55f) }
    var value by remember { mutableFloatStateOf(0.45f) }
    var useWearableNeutrals by remember { mutableStateOf(true) }
    var selectedStyle by remember { mutableStateOf("Casual Shirt") }
    var skinToneLabel by remember { mutableStateOf("Tap camera to scan skin undertone") }

    val activeColor = remember(hue, sat, value) { hsvToColor(hue, sat, value) }
    val outfitPalette = remember(activeColor, useWearableNeutrals) {
        generateGoldenPaletteFromColor(
            baseColor = activeColor,
            isClothesMode = true,
            useWearableNeutrals = useWearableNeutrals
        )
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val centerPixel = bitmap.getPixel(bitmap.width / 2, bitmap.height / 2)
            val hsv = FloatArray(3)
            android.graphics.Color.colorToHSV(centerPixel, hsv)
            val recommendedHue = if (hsv[0] in 15f..45f && hsv[2] > 0.55f) 215f else 150f
            hue = recommendedHue
            sat = 0.58f
            value = 0.48f
            onSkinToneDetected(recommendedHue)
            skinToneLabel = if (recommendedHue == 215f) "Warm Undertone -> Royal Navy Suggested" else "Neutral/Cool -> Emerald Suggested"
        }
    }

    val outfitStyles = listOf("Casual Shirt", "Kurta Ethnic", "Formal Blazer", "Hoodie Street")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Skin-Tone Camera Scanner Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Skin-Tone Outfit Match", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(skinToneLabel, color = Color.LightGray, fontSize = 12.sp)
                }
                Button(onClick = { cameraLauncher.launch(null) }) {
                    Icon(Icons.Default.CameraAlt, contentDescription = "Scan", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Scan")
                }
            }
        }

        // Color Picker
        ColorPickerCard(
            hue = hue,
            sat = sat,
            value = value,
            activeColor = activeColor,
            onColorChanged = { newH, newS, newV ->
                hue = newH
                sat = newS
                value = newV
            }
        )

        // Header + Wearable Neutrals Toggle (Matching your screenshot!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Golden Ratio Outfit", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            FilterChip(
                selected = useWearableNeutrals,
                onClick = { useWearableNeutrals = !useWearableNeutrals },
                label = { Text("Wearable Neutrals") }
            )
        }

        GoldenRatioProportionCard(palette = outfitPalette)

        // Live Outfit Preview Switcher
        Text("Live Outfit Preview", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            outfitStyles.forEach { style ->
                FilterChip(
                    selected = selectedStyle == style,
                    onClick = { selectedStyle = style },
                    label = { Text(style) }
                )
            }
        }

        LiveOutfitCanvas(palette = outfitPalette, style = selectedStyle)
        Spacer(modifier = Modifier.height(24.dp))
    }
}
@Composable
fun LiveOutfitCanvas(palette: GoldenPalette, style: String) {
    val topColor = palette.dominant.color      // 61.8% Shirt / Kurta / Blazer / Hoodie
    val bottomColor = palette.secondary.color  // 23.6% Trousers / Chinos
    val accentColor = palette.accent.color     // 14.6% Watch / Pocket Square / Shoes

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "$style • Live Look",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )

            // Custom Vector Outfit Silhouette
            Canvas(
                modifier = Modifier
                    .width(200.dp)
                    .height(270.dp)
            ) {
                val w = size.width
                val h = size.height

                // 1. Top Garment (61.8% Dominant Color)
                val topHeight = when (style) {
                    "Kurta Ethnic" -> h * 0.56f
                    "Formal Blazer" -> h * 0.50f
                    else -> h * 0.46f
                }

                // Torso + Sleeves Path
                val garmentPath = Path().apply {
                    moveTo(w * 0.28f, h * 0.08f)
                    lineTo(w * 0.72f, h * 0.08f)
                    lineTo(w * 0.90f, h * 0.36f)
                    lineTo(w * 0.78f, h * 0.39f)
                    lineTo(w * 0.72f, h * 0.22f)
                    lineTo(w * 0.72f, topHeight)
                    lineTo(w * 0.28f, topHeight)
                    lineTo(w * 0.28f, h * 0.22f)
                    lineTo(w * 0.22f, h * 0.39f)
                    lineTo(w * 0.10f, h * 0.36f)
                    close()
                }
                drawPath(path = garmentPath, color = topColor)

                // Style-specific details (Collar / Hoodie / Blazer Lapel)
                if (style == "Hoodie Street") {
                    drawCircle(
                        color = topColor.copy(alpha = 0.85f),
                        radius = w * 0.14f,
                        center = Offset(w * 0.50f, h * 0.08f)
                    )
                } else if (style == "Formal Blazer") {
                    // Inner white shirt V-neck + Accent Pocket Square
                    val shirtV = Path().apply {
                        moveTo(w * 0.42f, h * 0.08f)
                        lineTo(w * 0.58f, h * 0.08f)
                        lineTo(w * 0.50f, h * 0.28f)
                        close()
                    }
                    drawPath(path = shirtV, color = Color(0xFFF5F5F5))
                    drawRect(
                        color = accentColor,
                        topLeft = Offset(w * 0.58f, h * 0.18f),
                        size = Size(w * 0.08f, h * 0.03f)
                    )
                }

                // 2. Accent Wristwatch / Belt (14.6% Accent Color)
                drawRoundRect(
                    color = accentColor,
                    topLeft = Offset(w * 0.28f, topHeight - h * 0.025f),
                    size = Size(w * 0.44f, h * 0.025f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawCircle(
                    color = accentColor,
                    radius = 9.dp.toPx(),
                    center = Offset(w * 0.84f, h * 0.38f)
                )

                // 3. Trousers / Chinos (23.6% Secondary Color)
                val pantsTop = topHeight + 2f
                val pantsBottom = h * 0.88f
                // Left Leg
                drawRoundRect(
                    color = bottomColor,
                    topLeft = Offset(w * 0.29f, pantsTop),
                    size = Size(w * 0.19f, pantsBottom - pantsTop),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                // Right Leg
                drawRoundRect(
                    color = bottomColor,
                    topLeft = Offset(w * 0.52f, pantsTop),
                    size = Size(w * 0.19f, pantsBottom - pantsTop),
                    cornerRadius = CornerRadius(12f, 12f)
                )

                // 4. Shoes (14.6% Accent Color)
                val shoeTop = pantsBottom + 6f
                drawRoundRect(
                    color = accentColor,
                    topLeft = Offset(w * 0.25f, shoeTop),
                    size = Size(w * 0.23f, h * 0.06f),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                drawRoundRect(
                    color = accentColor,
                    topLeft = Offset(w * 0.52f, shoeTop),
                    size = Size(w * 0.23f, h * 0.06f),
                    cornerRadius = CornerRadius(14f, 14f)
                )
            }

            // Legend Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Text("Top: ${palette.dominant.colorName}", color = Color.LightGray, fontSize = 11.sp)
                Text("Bottom: ${palette.secondary.colorName}", color = Color.LightGray, fontSize = 11.sp)
                Text("Accent: ${palette.accent.colorName}", color = Color.LightGray, fontSize = 11.sp)
            }
        }
    }
}
