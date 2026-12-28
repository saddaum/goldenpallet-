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
fun ClothesStudioScreen() {
    var hue by remember { mutableFloatStateOf(145f) }
    var sat by remember { mutableFloatStateOf(0.55f) }
    var value by remember { mutableFloatStateOf(0.45f) }
    var selectedStyle by remember { mutableStateOf("Casual shirt") }
    var detectedUndertone by remember { mutableStateOf("Warm") }
    var selectedOccasion by remember { mutableStateOf("Casual") }
    var scanStatus by remember { mutableStateOf("Scan or pick an undertone") }

    var activePreset by remember { mutableStateOf<OutfitPreset?>(null) }
    var bottomOverrideIndex by remember { mutableIntStateOf(-1) }
    var savedLooks by remember { mutableStateOf(listOf<String>()) }

    val bottomOptions = listOf(
        Pair("Off-white chino", Color(0xFFEFECE6)),
        Pair("Charcoal trouser", Color(0xFF2B2D2F)),
        Pair("Raw navy denim", Color(0xFF1E2D42)),
        Pair("Warm khaki", Color(0xFFD5C4A1))
    )

    val activeColor = remember(hue, sat, value) { hsvToColor(hue, sat, value) }
    val outfitPalette = remember(activeColor, activePreset, bottomOverrideIndex) {
        val base = activePreset?.let { preset ->
            val topC = parseColorInput(preset.topHex) ?: activeColor
            val botC = parseColorInput(preset.bottomHex) ?: Color(0xFFEFECE6)
            val accC = parseColorInput(preset.accentHex) ?: Color(0xFF8B4513)
            GoldenPalette(
                dominant = GoldenColorSlot("61.8%", "Shirt / kurta", preset.topName, topC, 0.618f),
                secondary = GoldenColorSlot("23.6%", "Trousers / chinos", preset.bottomName, botC, 0.236f),
                accent = GoldenColorSlot("14.6%", "Shoes / watch", preset.accentName, accC, 0.146f)
            )
        } ?: generateGoldenPaletteFromColor(activeColor, isClothesMode = true, useWearableNeutrals = true)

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
            scanStatus = "Detected: $tone undertone"
            activePreset = getCuratedOutfits(tone, selectedOccasion).firstOrNull()
        }
    }

    val recommendedList = remember(detectedUndertone, selectedOccasion) { getCuratedOutfits(detectedUndertone, selectedOccasion) }
    val outfitStyles = listOf("Casual shirt", "Kurta ethnic", "Formal blazer", "Hoodie street")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.Surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text("Skin undertone", color = AppColors.PrimaryText, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                        Text(scanStatus, color = AppColors.SecondaryText, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Button(
                        onClick = { cameraLauncher.launch(null) },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Text("Scan", fontSize = 13.sp, maxLines = 1)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Warm", "Cool", "Neutral").forEach { tone ->
                        val selected = detectedUndertone == tone
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) AppColors.Raised else Color.Transparent)
                                .border(
                                    1.dp,
                                    if (selected) AppColors.HairlineStrong else AppColors.Hairline,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    detectedUndertone = tone
                                    bottomOverrideIndex = -1
                                    scanStatus = "$tone undertone selected"
                                    activePreset = getCuratedOutfits(tone, selectedOccasion).firstOrNull()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tone,
                                color = if (selected) AppColors.PrimaryText else AppColors.SecondaryText,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                maxLines = 1,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionTitle("Recommended looks · $detectedUndertone")

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Casual", "Office", "Ethnic", "Party").forEach { occ ->
                    AppFilterChip(
                        selected = selectedOccasion == occ,
                        onClick = {
                            selectedOccasion = occ
                            bottomOverrideIndex = -1
                            activePreset = getCuratedOutfits(detectedUndertone, occ).firstOrNull()
                        },
                        label = occ
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                recommendedList.forEach { preset ->
                    val isSelected = activePreset?.title == preset.title
                    val c1 = parseColorInput(preset.topHex) ?: Color.Gray
                    val c2 = parseColorInput(preset.bottomHex) ?: Color.LightGray
                    val c3 = parseColorInput(preset.accentHex) ?: Color.DarkGray

                    Column(
                        modifier = Modifier
                            .width(160.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) AppColors.Raised else AppColors.Surface)
                            .border(
                                1.dp,
                                if (isSelected) AppColors.HairlineStrong else AppColors.Hairline,
                                RoundedCornerShape(16.dp)
                            )
                            .clickable {
                                bottomOverrideIndex = -1
                                activePreset = preset
                            }
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().height(32.dp).clip(RoundedCornerShape(4.dp))) {
                            Box(modifier = Modifier.weight(0.618f).fillMaxHeight().background(c1))
                            Box(modifier = Modifier.weight(0.236f).fillMaxHeight().background(c2))
                            Box(modifier = Modifier.weight(0.146f).fillMaxHeight().background(c3))
                        }
                        Text(
                            text = preset.title,
                            color = AppColors.PrimaryText,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${preset.topName} + ${preset.bottomName}",
                            color = AppColors.SecondaryText,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionTitle(
                    text = "Outfit preview",
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                OutlinedButton(
                    onClick = { bottomOverrideIndex = (bottomOverrideIndex + 1) % bottomOptions.size },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AppColors.PrimaryText),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text("Swap bottom", fontSize = 12.sp, maxLines = 1)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                outfitStyles.forEach { style ->
                    AppFilterChip(
                        selected = selectedStyle == style,
                        onClick = { selectedStyle = style },
                        label = style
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
                Text(
                    text = "Saved outfits (${savedLooks.size}): ${savedLooks.joinToString(" · ")}",
                    color = AppColors.SecondaryText,
                    fontSize = 12.sp
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionTitle("Outfit breakdown")
            GoldenRatioProportionCard(palette = outfitPalette)
            Text(
                text = "Tap any swatch to copy its hex",
                color = AppColors.MutedText,
                fontSize = 12.sp
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionTitle("Or test a shirt color")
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
        }
    }
}
