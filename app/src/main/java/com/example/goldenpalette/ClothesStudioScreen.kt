package com.example.goldenpalette

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class OutfitPreset(
    val title: String,
    val occasion: String,
    val topHex: String,
    val topName: String,
    val bottomHex: String,
    val bottomName: String,
    val accentHex: String,
    val accentName: String
)

fun getCuratedOutfits(undertone: String, occasion: String): List<OutfitPreset> {
    val all = when (undertone) {
        "Warm" -> listOf(
            OutfitPreset("Olive & Cream", "Casual", "#4A5D23", "Olive Green", "#EFECE6", "Warm Cream", "#8B4513", "Saddle Tan"),
            OutfitPreset("Terracotta Walk", "Casual", "#A04020", "Terracotta", "#2B2D2F", "Charcoal", "#D4AF37", "Antique Gold"),
            OutfitPreset("Mustard & Navy", "Casual", "#B8860B", "Mustard", "#1B263B", "Deep Navy", "#6F4E37", "Coffee Brown"),
            OutfitPreset("Sand & Espresso", "Casual", "#C2B280", "Warm Sand", "#3B2F2F", "Espresso", "#800020", "Burgundy"),
            OutfitPreset("Forest & Khaki", "Casual", "#2E5A36", "Forest Green", "#D8CAB8", "Khaki Chino", "#9E472A", "Rust Leather"),
            OutfitPreset("Rust & Denim", "Casual", "#8B3A2B", "Rust Red", "#243447", "Raw Denim", "#C8A951", "Brass"),

            OutfitPreset("Warm Navy Suit", "Office", "#1D2D44", "Warm Navy", "#E8E4D9", "Ivory Trouser", "#8B4513", "Cognac Belt"),
            OutfitPreset("Espresso Blazer", "Office", "#3E2723", "Espresso", "#D7CCC8", "Taupe", "#B8860B", "Gold Watch"),
            OutfitPreset("Olive Tailored", "Office", "#3B4D2B", "Dark Olive", "#262626", "Charcoal", "#A0522D", "Sienna"),
            OutfitPreset("Camel & Slate", "Office", "#A67B5B", "Camel", "#2F3640", "Slate Grey", "#5C2C16", "Chestnut"),
            OutfitPreset("Teal Executive", "Office", "#1E565C", "Warm Teal", "#EAE6DF", "Off-White", "#8D5524", "Tan Leather"),
            OutfitPreset("Maroon & Cream", "Office", "#6A1B21", "Warm Maroon", "#F2EFE9", "Cream", "#C59B27", "Gold"),

            OutfitPreset("Saffron Royal", "Ethnic", "#C66B19", "Saffron", "#F5F0E6", "Raw Silk", "#6A1B21", "Maroon Mojari"),
            OutfitPreset("Emerald Kurta", "Ethnic", "#245C36", "Warm Emerald", "#EFECE6", "Off-White", "#C59B27", "Zari Gold"),
            OutfitPreset("Rust Festive", "Ethnic", "#9A3324", "Brick Rust", "#EAE0D5", "Beige", "#4A3728", "Dark Tan"),
            OutfitPreset("Mustard Silk", "Ethnic", "#C49102", "Haldi Gold", "#222222", "Black", "#7A2021", "Crimson"),
            OutfitPreset("Teal & Ivory", "Ethnic", "#1B5E63", "Peacock Teal", "#F7F4EB", "Ivory", "#B5651D", "Copper"),
            OutfitPreset("Wine & Gold", "Ethnic", "#5E1924", "Deep Wine", "#E6DFD3", "Sand", "#D4AF37", "Gold"),

            OutfitPreset("Midnight Bronze", "Party", "#1A2238", "Midnight", "#2B2B2B", "Jet Black", "#B87333", "Bronze"),
            OutfitPreset("Burgundy Night", "Party", "#5C1625", "Burgundy", "#1F2421", "Onyx", "#D4AF37", "Gold"),
            OutfitPreset("Deep Forest", "Party", "#1B3B2B", "Pine", "#2C2C2C", "Charcoal", "#9E472A", "Cognac"),
            OutfitPreset("Chocolate Luxe", "Party", "#362218", "Dark Cocoa", "#E5DFD5", "Cream", "#C59B27", "Gold"),
            OutfitPreset("Copper & Black", "Party", "#8C3B2B", "Copper", "#181818", "Black", "#D9B382", "Champagne"),
            OutfitPreset("Indigo Evening", "Party", "#23395D", "Indigo", "#242424", "Slate", "#A0522D", "Tan")
        )
        "Cool" -> listOf(
            OutfitPreset("Emerald & Crisp", "Casual", "#1B6B4A", "Emerald", "#F4F6F8", "Crisp White", "#5A1832", "Oxblood"),
            OutfitPreset("Royal & Grey", "Casual", "#1D4ED8", "Royal Blue", "#4B5563", "Cool Grey", "#1F2937", "Obsidian"),
            OutfitPreset("Burgundy & Ice", "Casual", "#6D1A36", "Burgundy", "#E5E7EB", "Ice Grey", "#1E3A8A", "Cobalt"),
            OutfitPreset("Charcoal & White", "Casual", "#2D3138", "Charcoal", "#F8FAFC", "Pure White", "#7F1D1D", "Crimson"),
            OutfitPreset("Plum & Slate", "Casual", "#4C1D57", "Deep Plum", "#334155", "Slate", "#94A3B8", "Silver"),
            OutfitPreset("Cobalt & Denim", "Casual", "#1E40AF", "Cobalt", "#1E293B", "Dark Denim", "#64748B", "Steel"),

            OutfitPreset("Charcoal Suit", "Office", "#272A30", "Charcoal", "#F1F5F9", "Crisp White", "#6D1A36", "Burgundy Tie"),
            OutfitPreset("Navy & Silver", "Office", "#172554", "True Navy", "#CBD5E1", "Silver Grey", "#1E293B", "Black Leather"),
            OutfitPreset("Slate & Ice", "Office", "#334155", "Cool Slate", "#F8FAFC", "Snow White", "#1D4ED8", "Sapphire"),
            OutfitPreset("Burgundy Blazer", "Office", "#58182C", "Wine", "#374151", "Graphite", "#9CA3AF", "Platinum"),
            OutfitPreset("Pine & Grey", "Office", "#14533C", "Cool Pine", "#D1D5DB", "Ash Grey", "#111827", "Onyx"),
            OutfitPreset("Steel Blue", "Office", "#2B4C7E", "Steel Blue", "#E2E8F0", "Mist Grey", "#4C1D57", "Plum"),

            OutfitPreset("Royal Sapphire", "Ethnic", "#1E3A8A", "Sapphire", "#F8FAFC", "Pure White", "#94A3B8", "Silver"),
            OutfitPreset("Wine & Silver", "Ethnic", "#5B162C", "Cool Wine", "#E2E8F0", "Ice Silk", "#475569", "Pewter"),
            OutfitPreset("Emerald & Ash", "Ethnic", "#145A41", "Jewel Green", "#F1F5F9", "White", "#1E293B", "Charcoal"),
            OutfitPreset("Plum & White", "Ethnic", "#4A154B", "Royal Plum", "#F8FAFC", "Crisp White", "#94A3B8", "Silver"),
            OutfitPreset("Midnight & Ice", "Ethnic", "#0F172A", "Midnight", "#E2E8F0", "Silver White", "#1D4ED8", "Cobalt"),
            OutfitPreset("Berry Festive", "Ethnic", "#701A3C", "Deep Berry", "#F3F4F6", "Pearl White", "#334155", "Slate"),

            OutfitPreset("Obsidian & Ruby", "Party", "#16181D", "Obsidian", "#272A30", "Graphite", "#881337", "Ruby"),
            OutfitPreset("Sapphire Night", "Party", "#172554", "Deep Sapphire", "#1E293B", "Midnight", "#CBD5E1", "Silver"),
            OutfitPreset("Velvet Plum", "Party", "#3B0764", "Velvet Plum", "#18181B", "Jet Black", "#94A3B8", "Steel"),
            OutfitPreset("Emerald Noir", "Party", "#064E3B", "Dark Emerald", "#1F2937", "Charcoal", "#E2E8F0", "Platinum"),
            OutfitPreset("Graphite & Blue", "Party", "#27272A", "Graphite", "#111827", "Black", "#2563EB", "Electric Blue"),
            OutfitPreset("Crimson Noir", "Party", "#651024", "Cool Crimson", "#18181B", "Black", "#9CA3AF", "Silver")
        )
        else -> listOf( // Neutral
            OutfitPreset("Sage & Off-White", "Casual", "#4D6B53", "Sage Green", "#F3F1EC", "Off-White", "#7C4D34", "Cognac"),
            OutfitPreset("Teal & Taupe", "Casual", "#1F5E63", "Deep Teal", "#D6CFC7", "Soft Taupe", "#2C2C2C", "Charcoal"),
            OutfitPreset("Slate & Sand", "Casual", "#3B4D61", "Slate Blue", "#EAE5DC", "Sand", "#6E352C", "Chestnut"),
            OutfitPreset("Dusty Rose", "Casual", "#8E4A50", "Dusty Rose", "#2B2D2F", "Charcoal", "#C8B8A6", "Stone"),
            OutfitPreset("Navy & Stone", "Casual", "#1E324A", "Classic Navy", "#E5E0D8", "Stone", "#8B5A2B", "Walnut"),
            OutfitPreset("Charcoal & Sage", "Casual", "#323639", "Charcoal", "#D8E0D9", "Pale Sage", "#5C3A21", "Espresso"),

            OutfitPreset("Slate Executive", "Office", "#2F4156", "Slate Navy", "#F2EFE9", "Alabaster", "#7C4D34", "Cognac"),
            OutfitPreset("Taupe & Black", "Office", "#6E6359", "Warm Taupe", "#1E1E1E", "Jet Black", "#A89F91", "Brushed Steel"),
            OutfitPreset("Deep Teal Suit", "Office", "#184E54", "Teal", "#E6E2DA", "Off-White", "#5C3A21", "Walnut"),
            OutfitPreset("Sage Blazer", "Office", "#465E4C", "Muted Sage", "#2A2D30", "Charcoal", "#8C583A", "Tan"),
            OutfitPreset("Navy & Grey", "Office", "#1B2E46", "Navy", "#D1D5DB", "Dove Grey", "#6A2E35", "Bordeaux"),
            OutfitPreset("Graphite Minimal", "Office", "#2C3034", "Graphite", "#F5F5F4", "Warm White", "#78553A", "Leather"),

            OutfitPreset("Jade & Ivory", "Ethnic", "#2A6356", "Jade Green", "#F5F2EB", "Ivory", "#9E7B3C", "Muted Gold"),
            OutfitPreset("Dusty Plum", "Ethnic", "#5B3246", "Dusty Plum", "#EFECE6", "Cream", "#7C4D34", "Tan"),
            OutfitPreset("Peacock & Sand", "Ethnic", "#1B525E", "Peacock", "#E8E1D5", "Sand", "#8C6239", "Bronze"),
            OutfitPreset("Sage Festive", "Ethnic", "#4E6E58", "Festive Sage", "#F7F5F0", "Off-White", "#6A2E35", "Maroon"),
            OutfitPreset("Indigo & Cream", "Ethnic", "#253B56", "Muted Indigo", "#F3EFE6", "Cream", "#9E7B3C", "Antique Gold"),
            OutfitPreset("Rosewood Kurta", "Ethnic", "#6E353B", "Rosewood", "#EAE5DC", "Alabaster", "#4A3C31", "Espresso"),

            OutfitPreset("Teal Noir", "Party", "#143D42", "Dark Teal", "#1C1C1E", "Black", "#9E7B3C", "Champagne"),
            OutfitPreset("Bordeaux Night", "Party", "#541E2B", "Bordeaux", "#232528", "Charcoal", "#A89F91", "Steel"),
            OutfitPreset("Midnight Sage", "Party", "#263B30", "Deep Sage", "#18181B", "Onyx", "#8C583A", "Cognac"),
            OutfitPreset("Slate & Black", "Party", "#293845", "Dark Slate", "#141414", "Black", "#C8B8A6", "Stone"),
            OutfitPreset("Espresso Noir", "Party", "#362822", "Espresso", "#1E1E1E", "Black", "#B08D57", "Muted Gold"),
            OutfitPreset("Indigo Dusk", "Party", "#1D2D44", "Dusk Indigo", "#262626", "Graphite", "#7C4D34", "Tan")
        )
    }
    return all.filter { it.occasion == occasion }
}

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
    var scanStatus by remember { mutableStateOf("Scan face/wrist or pick undertone below") }

    var activePreset by remember { mutableStateOf<OutfitPreset?>(null) }

    val activeColor = remember(hue, sat, value) { hsvToColor(hue, sat, value) }
    val outfitPalette = remember(activeColor, useWearableNeutrals, activePreset) {
        val preset = activePreset
        if (preset != null) {
            val topC = parseColorInput(preset.topHex) ?: activeColor
            val botC = parseColorInput(preset.bottomHex) ?: Color(0xFFEFECE6)
            val accC = parseColorInput(preset.accentHex) ?: Color(0xFF8B4513)
            GoldenPalette(
                dominant = GoldenColorSlot("61.8%", "Shirt / Kurta (Dominant)", preset.topName, topC, 0.618f),
                secondary = GoldenColorSlot("23.6%", "Trousers / Chinos", preset.bottomName, botC, 0.236f),
                accent = GoldenColorSlot("14.6%", "Shoes / Watch / Accent", preset.accentName, accC, 0.146f)
            )
        } else {
            generateGoldenPaletteFromColor(
                baseColor = activeColor,
                isClothesMode = true,
                useWearableNeutrals = useWearableNeutrals
            )
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val cx = bitmap.width / 2
            val cy = bitmap.height / 2
            var rSum = 0L; var gSum = 0L; var bSum = 0L; var count = 0
            for (dx in -4..4 step 2) {
                for (dy in -4..4 step 2) {
                    val px = bitmap.getPixel((cx + dx).coerceIn(0, bitmap.width - 1), (cy + dy).coerceIn(0, bitmap.height - 1))
                    rSum += android.graphics.Color.red(px)
                    gSum += android.graphics.Color.green(px)
                    bSum += android.graphics.Color.blue(px)
                    count++
                }
            }
            val r = (rSum / count).toFloat()
            val g = (gSum / count).toFloat()
            val b = (bSum / count).toFloat()
            val warmth = (r * 0.5f + g * 0.5f) - b
            detectedUndertone = when {
                warmth > 28f -> "Warm"
                warmth < 14f -> "Cool"
                else -> "Neutral"
            }
            scanStatus = "Detected: $detectedUndertone Undertone - 24 looks ready"
            activePreset = getCuratedOutfits(detectedUndertone, selectedOccasion).firstOrNull()
        }
    }

    val recommendedList = remember(detectedUndertone, selectedOccasion) {
        getCuratedOutfits(detectedUndertone, selectedOccasion)
    }

    val outfitStyles = listOf("Casual Shirt", "Kurta Ethnic", "Formal Blazer", "Hoodie Street")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Skin Undertone Stylist", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(scanStatus, color = Color.LightGray, fontSize = 12.sp)
                    }
                    Button(onClick = { cameraLauncher.launch(null) }) {
                        Icon(Icons.Default.Add, contentDescription = "Scan", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Scan")
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Warm", "Cool", "Neutral").forEach { tone ->
                        FilterChip(
                            selected = detectedUndertone == tone,
                            onClick = {
                                detectedUndertone = tone
                                scanStatus = "$tone Undertone - 24 curated combinations"
                                activePreset = getCuratedOutfits(tone, selectedOccasion).firstOrNull()
                            },
                            label = { Text("$tone Tone") }
                        )
                    }
                }
            }
        }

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
                        activePreset = getCuratedOutfits(detectedUndertone, occ).firstOrNull()
                    },
                    label = { Text(occ) }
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
                        .clickable { activePreset = preset }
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

        Text("Live 3D Outfit Studio", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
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

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Golden Ratio Outfit", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            FilterChip(
                selected = useWearableNeutrals,
                onClick = {
                    activePreset = null
                    useWearableNeutrals = !useWearableNeutrals
                },
                label = { Text("Wearable Neutrals") }
            )
        }
        GoldenRatioProportionCard(palette = outfitPalette)

        Text("Or Test Your Own Shirt Color", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        ColorPickerCard(
            hue = hue,
            sat = sat,
            value = value,
            activeColor = activeColor,
            onColorChanged = { newH, newS, newV ->
                activePreset = null
                hue = newH
                sat = newS
                value = newV
            }
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}
fun Color.adjustBrightness(factor: Float): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(this.toArgb(), hsv)
    hsv[2] = (hsv[2] * factor).coerceIn(0.05f, 1f)
    if (factor > 1f) hsv[1] = (hsv[1] * 0.85f).coerceIn(0f, 1f)
    return Color(android.graphics.Color.HSVToColor(hsv))
}

@Composable
fun LiveOutfitCanvas(palette: GoldenPalette, style: String) {
    val topMid = palette.dominant.color
    val topLight = topMid.adjustBrightness(1.28f)
    val topShadow = topMid.adjustBrightness(0.65f)

    val botMid = palette.secondary.color
    val botLight = botMid.adjustBrightness(1.18f)
    val botShadow = botMid.adjustBrightness(0.72f)

    val accMid = palette.accent.color
    val accLight = accMid.adjustBrightness(1.30f)
    val accShadow = accMid.adjustBrightness(0.65f)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF18191C)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "$style - Studio Lighting",
                color = Color(0xFFD4AF37),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFF2B2E36), Color(0xFF121316)),
                            radius = 420f
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.width(210.dp).height(275.dp)) {
                    val w = size.width
                    val h = size.height

                    // Ground Contact Shadow
                    drawOval(
                        color = Color.Black.copy(alpha = 0.55f),
                        topLeft = Offset(w * 0.18f, h * 0.91f),
                        size = Size(w * 0.64f, h * 0.06f)
                    )

                    val topBottomY = when (style) {
                        "Kurta Ethnic" -> h * 0.57f
                        "Formal Blazer" -> h * 0.51f
                        else -> h * 0.47f
                    }

                    // Trousers / Chinos with Left-to-Right Cylindrical Shading
                    val pantsTop = topBottomY - 4f
                    val pantsBottom = h * 0.87f
                    val legBrush = Brush.horizontalGradient(listOf(botShadow, botLight, botMid, botShadow))

                    drawRoundRect(
                        brush = legBrush,
                        topLeft = Offset(w * 0.29f, pantsTop),
                        size = Size(w * 0.19f, pantsBottom - pantsTop),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                    drawRoundRect(
                        brush = legBrush,
                        topLeft = Offset(w * 0.52f, pantsTop),
                        size = Size(w * 0.19f, pantsBottom - pantsTop),
                        cornerRadius = CornerRadius(14f, 14f)
                    )

                    // Center Inseam Shadow
                    drawLine(
                        color = botShadow.copy(alpha = 0.7f),
                        start = Offset(w * 0.50f, pantsTop + 12f),
                        end = Offset(w * 0.50f, pantsBottom - 8f),
                        strokeWidth = 3f
                    )

                    // Top Garment Torso + Sleeves with 3D Studio Shading
                    val garmentPath = Path().apply {
                        moveTo(w * 0.28f, h * 0.08f)
                        lineTo(w * 0.72f, h * 0.08f)
                        lineTo(w * 0.89f, h * 0.37f)
                        lineTo(w * 0.77f, h * 0.40f)
                        lineTo(w * 0.72f, h * 0.23f)
                        lineTo(w * 0.72f, topBottomY)
                        lineTo(w * 0.28f, topBottomY)
                        lineTo(w * 0.28f, h * 0.23f)
                        lineTo(w * 0.23f, h * 0.40f)
                        lineTo(w * 0.11f, h * 0.37f)
                        close()
                    }
                    drawPath(
                        path = garmentPath,
                        brush = Brush.linearGradient(
                            colors = listOf(topLight, topMid, topShadow),
                            start = Offset(w * 0.25f, h * 0.08f),
                            end = Offset(w * 0.82f, topBottomY)
                        )
                    )

                    // Underarm Crease Shadows
                    drawLine(topShadow, Offset(w * 0.28f, h * 0.21f), Offset(w * 0.32f, h * 0.31f), 4f)
                    drawLine(topShadow, Offset(w * 0.72f, h * 0.21f), Offset(w * 0.68f, h * 0.31f), 4f)

                    // Collar, Placket & Style Details
                    when (style) {
                        "Formal Blazer" -> {
                            val shirtV = Path().apply {
                                moveTo(w * 0.41f, h * 0.08f)
                                lineTo(w * 0.59f, h * 0.08f)
                                lineTo(w * 0.50f, h * 0.30f)
                                close()
                            }
                            drawPath(shirtV, Color(0xFFF4F4F6))
                            drawLine(topShadow, Offset(w * 0.38f, h * 0.09f), Offset(w * 0.50f, h * 0.31f), 5f)
                            drawLine(topShadow, Offset(w * 0.62f, h * 0.09f), Offset(w * 0.50f, h * 0.31f), 5f)
                            drawRect(accLight, Offset(w * 0.58f, h * 0.19f), Size(w * 0.08f, h * 0.028f))
                        }
                        "Hoodie Street" -> {
                            drawOval(
                                brush = Brush.verticalGradient(listOf(topShadow, topMid)),
                                topLeft = Offset(w * 0.36f, h * 0.04f),
                                size = Size(w * 0.28f, h * 0.10f)
                            )
                            drawRoundRect(
                                color = topShadow.copy(alpha = 0.45f),
                                topLeft = Offset(w * 0.35f, h * 0.32f),
                                size = Size(w * 0.30f, h * 0.11f),
                                cornerRadius = CornerRadius(16f, 16f)
                            )
                        }
                        else -> {
                            // Shirt / Kurta Collar + Button Placket
                            drawOval(topShadow, Offset(w * 0.40f, h * 0.065f), Size(w * 0.20f, h * 0.05f))
                            drawLine(topShadow.copy(alpha = 0.6f), Offset(w * 0.50f, h * 0.11f), Offset(w * 0.50f, h * 0.30f), 3f)
                        }
                    }

                    // Belt + Metallic Buckle (14.6% Accent)
                    if (style != "Kurta Ethnic" && style != "Hoodie Street") {
                        drawRoundRect(
                            brush = Brush.horizontalGradient(listOf(accShadow, accLight, accShadow)),
                            topLeft = Offset(w * 0.28f, topBottomY - 5f),
                            size = Size(w * 0.44f, 11f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                        drawRoundRect(
                            color = Color(0xFFE5E7EB),
                            topLeft = Offset(w * 0.47f, topBottomY - 6f),
                            size = Size(w * 0.06f, 13f),
                            cornerRadius = CornerRadius(3f, 3f)
                        )
                    }

                    // Wristwatch with Dial Highlight
                    drawCircle(accShadow, radius = 10.dp.toPx(), center = Offset(w * 0.83f, h * 0.39f))
                    drawCircle(accLight, radius = 7.dp.toPx(), center = Offset(w * 0.83f, h * 0.39f))

                    // Sculpted 3D Shoes + Sole Shadow
                    val shoeTop = pantsBottom + 3f
                    val shoeBrush = Brush.verticalGradient(listOf(accLight, accMid, accShadow))
                    drawRoundRect(shoeBrush, Offset(w * 0.24f, shoeTop), Size(w * 0.24f, h * 0.065f), CornerRadius(16f, 16f))
                    drawRoundRect(shoeBrush, Offset(w * 0.52f, shoeTop), Size(w * 0.24f, h * 0.065f), CornerRadius(16f, 16f))
                    drawRect(Color(0xFF0E0E10), Offset(w * 0.24f, shoeTop + h * 0.052f), Size(w * 0.24f, 4f))
                    drawRect(Color(0xFF0E0E10), Offset(w * 0.52f, shoeTop + h * 0.052f), Size(w * 0.24f, 4f))
                }
            }

            // Clean 3-Column Swatch Legend (Fixes cramped text wrapping!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Triple("TOP 61.8%", palette.dominant.colorName, topMid),
                    Triple("BOTTOM 23.6%", palette.secondary.colorName, botMid),
                    Triple("ACCENT 14.6%", palette.accent.colorName, accMid)
                ).forEach { (label, name, swatchColor) ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF23252A))
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(swatchColor)
                                .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                        )
                        Text(label, color = Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = name,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
