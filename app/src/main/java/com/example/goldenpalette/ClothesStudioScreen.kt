package com.example.goldenpalette

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
    var detectedUndertone by remember { mutableStateOf("Warm") }
    var selectedOccasion by remember { mutableStateOf("Casual") }
    var scanStatus by remember { mutableStateOf("Scan face/wrist or pick undertone") }

    var activePreset by remember { mutableStateOf<OutfitPreset?>(null) }
    var bottomOverrideIndex by remember { mutableIntStateOf(-1) }
    var savedLooks by remember { mutableStateOf(listOf<String>()) }

    val bottomOptions = listOf(
        Pair("Off-White Chino", Color(0xFFEFECE6)),
        Pair("Charcoal Trouser", Color(0xFF2B2D2F)),
        Pair("Raw Navy Denim", Color(0xFF1E2D42)),
        Pair("Warm Khaki", Color(0xFFD5C4A1))
    )

    val activeColor = remember(hue, sat, value) { hsvToColor(hue, sat, value) }
    val outfitPalette = remember(activeColor, useWearableNeutrals, activePreset, bottomOverrideIndex) {
        val base = activePreset?.let { preset ->
            val topC = parseColorInput(preset.topHex) ?: activeColor
            val botC = parseColorInput(preset.bottomHex) ?: Color(0xFFEFECE6)
            val accC = parseColorInput(preset.accentHex) ?: Color(0xFF8B4513)
            GoldenPalette(
                dominant = GoldenColorSlot("61.8%", "Shirt / Kurta", preset.topName, topC, 0.618f),
                secondary = GoldenColorSlot("23.6%", "Trousers / Chinos", preset.bottomName, botC, 0.236f),
                accent = GoldenColorSlot("14.6%", "Shoes / Watch", preset.accentName, accC, 0.146f)
            )
        } ?: generateGoldenPaletteFromColor(activeColor, isClothesMode = true, useWearableNeutrals = useWearableNeutrals)

        if (bottomOverrideIndex in bottomOptions.indices) {
            val (bName, bColor) = bottomOptions[bottomOverrideIndex]
            base.copy(secondary = base.secondary.copy(colorName = bName, color = bColor))
        } else base
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val tone = detectUndertoneFromBitmap(bitmap)
            detectedUndertone = tone
            bottomOverrideIndex = -1
            scanStatus = "Detected: $tone Undertone"
            activePreset = getCuratedOutfits(tone, selectedOccasion).firstOrNull()
        }
    }

    val recommendedList = remember(detectedUndertone, selectedOccasion) { getCuratedOutfits(detectedUndertone, selectedOccasion) }
    val outfitStyles = listOf("Casual Shirt", "Kurta Ethnic", "Formal Blazer", "Hoodie Street")

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Fixed Equal-Width Undertone Scanner Card
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text("Skin Undertone Stylist", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(scanStatus, color = Color.LightGray, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Button(onClick = { cameraLauncher.launch(null) }, contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
                        Icon(Icons.Default.Add, contentDescription = "Scan", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Scan", fontSize = 13.sp, maxLines = 1)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Warm", "Cool", "Neutral").forEach { tone ->
                        val selected = detectedUndertone == tone
                        Box(
                            modifier = Modifier.weight(1f).height(38.dp).clip(RoundedCornerShape(10.dp))
                                .background(if (selected) Color(0xFFD4AF37).copy(alpha = 0.22f) else Color(0xFF282A2E))
                                .border(if (selected) 1.5.dp else 1.dp, if (selected) Color(0xFFD4AF37) else Color.White.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                                .clickable {
                                    detectedUndertone = tone
                                    bottomOverrideIndex = -1
                                    scanStatus = "$tone Undertone Selected"
                                    activePreset = getCuratedOutfits(tone, selectedOccasion).firstOrNull()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(tone, color = if (selected) Color(0xFFD4AF37) else Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }

        // 2. Occasion Filter + Recommended Looks
        Text("Recommended Looks ($detectedUndertone)", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Casual", "Office", "Ethnic", "Party").forEach { occ ->
                FilterChip(
                    selected = selectedOccasion == occ,
                    onClick = {
                        selectedOccasion = occ
                        bottomOverrideIndex = -1
                        activePreset = getCuratedOutfits(detectedUndertone, occ).firstOrNull()
                    },
                    label = { Text(occ, maxLines = 1) }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            recommendedList.forEach { preset ->
                val isSelected = activePreset?.title == preset.title
                val c1 = parseColorInput(preset.topHex) ?: Color.Gray
                val c2 = parseColorInput(preset.bottomHex) ?: Color.LightGray
                val c3 = parseColorInput(preset.accentHex) ?: Color.DarkGray

                Column(
                    modifier = Modifier
                        .width(138.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF1E1E1E))
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) Color(0xFFD4AF37) else Color.White.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable {
                            bottomOverrideIndex = -1
                            activePreset = preset
                        }
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth().height(34.dp).clip(RoundedCornerShape(8.dp))) {
                        Box(modifier = Modifier.weight(0.618f).fillMaxHeight().background(c1))
                        Box(modifier = Modifier.weight(0.236f).fillMaxHeight().background(c2))
                        Box(modifier = Modifier.weight(0.146f).fillMaxHeight().background(c3))
                    }
                    Text(preset.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                    Text("${preset.topName} + ${preset.bottomName}", color = Color.LightGray, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        // 3. Live 3D Outfit Studio + Quick Bottom Swapper
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Live 3D Outfit Studio",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            )
            OutlinedButton(
                onClick = { bottomOverrideIndex = (bottomOverrideIndex + 1) % bottomOptions.size },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text("Swap Bottom", fontSize = 11.sp, maxLines = 1)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            outfitStyles.forEach { style ->
                FilterChip(
                    selected = selectedStyle == style,
                    onClick = { selectedStyle = style },
                    label = { Text(style, maxLines = 1) }
                )
            }
        }

        val currentLookTag = "${outfitPalette.dominant.colorName} + ${outfitPalette.secondary.colorName}"
        val isSaved = savedLooks.contains(currentLookTag)

        LiveOutfitCanvas(
            palette = outfitPalette,
            style = selectedStyle,
            isSaved = isSaved,
            onToggleSave = {
                savedLooks = if (isSaved) savedLooks - currentLookTag else savedLooks + currentLookTag
            }
        )

        if (savedLooks.isNotEmpty()) {
            Text("Saved Outfits (${savedLooks.size}): ${savedLooks.joinToString(" • ")}", color = Color(0xFFD4AF37), fontSize = 11.sp)
        }

        // 4. Golden Ratio Breakdown
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Golden Ratio Outfit",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            )
                        FilterChip(
                selected = true,
                onClick = {
                    val tones = listOf("Warm", "Cool", "Neutral")
                    val next = tones[(tones.indexOf(detectedUndertone) + 1) % tones.size]
                    detectedUndertone = next
                    bottomOverrideIndex = -1
                    scanStatus = "$next Undertone Selected"
                    activePreset = getCuratedOutfits(next, selectedOccasion).firstOrNull()
                },
                label = { Text(detectedUndertone, maxLines = 1) }
            )
        }
        GoldenRatioProportionCard(palette = outfitPalette)

        // 5. Custom Color Picker
        Text("Or Test Your Own Shirt Color", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        ColorPickerCard(
            hue = hue,
            sat = sat,
            value = value,
            activeColor = activeColor,
            onColorChanged = { newH, newS, newV ->
                activePreset = null
                bottomOverrideIndex = -1
                hue = newH
                sat = newS
                value = newV
            }
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}
