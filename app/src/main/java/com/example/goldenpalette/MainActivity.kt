package com.example.goldenpalette

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max
import kotlin.math.min
import android.graphics.Color as AndroidColor

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFF5F6F8)) {
                    GoldenStudioRoot()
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
data class SwatchSuggestion(val name: String, val hex: String)
data class SavedItem(val label: String, val mainHex: String, val secondaryHex: String, val accentHex: String)

@Composable
fun GoldenStudioRoot() {
    var appMode by remember { mutableStateOf<String?>(null) } // null = Home, "WEB", "CLOTHES"

    when (appMode) {
        null -> ModeSelectionScreen(onSelectMode = { appMode = it })
        "WEB" -> WebDesignScreen(
            onSwitchMode = { appMode = "CLOTHES" },
            onHome = { appMode = null }
        )
        "CLOTHES" -> ClothesStylingScreen(
            onSwitchMode = { appMode = "WEB" },
            onHome = { appMode = null }
        )
    }
}

@Composable
fun ModeSelectionScreen(onSelectMode: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Golden Ratio Studio",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Choose what you are styling today",
            fontSize = 15.sp,
            color = Color(0xFF5F6368)
        )
        Spacer(modifier = Modifier.height(32.dp))

        ModeCard(
            title = "Web Design Mode",
            subtitle = "Photoshop color picker, Golden Ratio UI palette, tap-to-copy HEX codes & live website contrast preview.",
            accentColor = Color(0xFF1A73E8),
            onClick = { onSelectMode("WEB") }
        )

        Spacer(modifier = Modifier.height(16.dp))

        ModeCard(
            title = "Clothes Mode",
            subtitle = "Scan skin tone via camera, get tailored base colors & build 61.8% / 23.6% / 14.6% menswear outfits.",
            accentColor = Color(0xFF2E8B57),
            onClick = { onSelectMode("CLOTHES") }
        )
    }
}

@Composable
fun ModeCard(title: String, subtitle: String, accentColor: Color, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(8.dp)
                    .height(68.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(accentColor)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A))
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = subtitle, fontSize = 13.sp, color = Color(0xFF555555), lineHeight = 18.sp)
            }
        }
    }
}
@Composable
fun WebDesignScreen(onSwitchMode: () -> Unit, onHome: () -> Unit) {
    val context = LocalContext.current
    var hue by remember { mutableStateOf(215f) }
    var saturation by remember { mutableStateOf(0.75f) }
    var brightness by remember { mutableStateOf(0.75f) }
    var textInput by remember { mutableStateOf("#3069BF") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var savedList by remember { mutableStateOf(loadSavedItems(context, "WEB_SAVED")) }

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
        TopModeHeader(
            title = "Web Design Studio",
            switchLabel = "Switch to Clothes",
            onHome = onHome,
            onSwitch = onSwitchMode
        )

        // Saved Favorites Strip
        SavedFavoritesStrip(
            items = savedList,
            onSaveCurrent = {
                val item = SavedItem(palette.mainName, palette.mainHex, palette.lightHex, palette.accentHex)
                savedList = saveNewItem(context, "WEB_SAVED", item)
                Toast.makeText(context, "Saved palette!", Toast.LENGTH_SHORT).show()
            },
            onSelectSaved = { item ->
                parseColorInput(item.mainHex)?.let { parsed ->
                    val hsv = FloatArray(3)
                    AndroidColor.colorToHSV(parsed, hsv)
                    hue = hsv[0]; saturation = hsv[1]; brightness = hsv[2]
                    textInput = item.mainHex
                }
            }
        )

        // Photoshop Color Picker
        PhotoshopPickerCard(
            hue = hue,
            saturation = saturation,
            brightness = brightness,
            textInput = textInput,
            errorMsg = errorMsg,
            previewColor = palette.mainColor,
            onHueChange = { h ->
                hue = h
                textInput = toHex(AndroidColor.HSVToColor(floatArrayOf(h, saturation, brightness)))
                errorMsg = null
            },
            onSatBrightChange = { s, b ->
                saturation = s
                brightness = b
                textInput = toHex(AndroidColor.HSVToColor(floatArrayOf(hue, s, b)))
                errorMsg = null
            },
            onTextChange = { textInput = it },
            onApplyText = {
                val parsed = parseColorInput(textInput.trim())
                if (parsed != null) {
                    val hsv = FloatArray(3)
                    AndroidColor.colorToHSV(parsed, hsv)
                    hue = hsv[0]; saturation = hsv[1]; brightness = hsv[2]
                    textInput = toHex(parsed)
                    errorMsg = null
                } else {
                    errorMsg = "Invalid HEX or color name"
                }
            }
        )

        // Palette Cards (MAIN, ACCENT, LIGHT, DARK)
        PaletteTabContent(palette)

        // Live Website Preview with Contrast Ratio Badge
        val contrastRatio = calculateContrastRatio(palette.lightColor, palette.darkColor)
        val badgeText = when {
            contrastRatio >= 7.0 -> "AAA PASS (${String.format("%.1f", contrastRatio)}:1)"
            contrastRatio >= 4.5 -> "AA PASS (${String.format("%.1f", contrastRatio)}:1)"
            else -> "LOW CONTRAST (${String.format("%.1f", contrastRatio)}:1)"
        }
        val badgeBg = if (contrastRatio >= 4.5) Color(0xFF1E8E3E) else Color(0xFFD93025)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Live Website Preview", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(badgeBg)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(badgeText, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.lightColor)
                .border(1.dp, Color.Gray.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(palette.accentColor)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "HIGHLIGHT • ACCENT",
                        color = if (isColorDark(palette.accentColor)) Color.White else Color.Black,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "Balanced UI with Golden Ratio",
                    color = palette.darkColor,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Background uses LIGHT, readable text uses DARK, primary button uses MAIN, and badge uses ACCENT.",
                    color = palette.darkColor.copy(alpha = 0.85f),
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )

                Button(
                    onClick = { },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.mainColor,
                        contentColor = if (isColorDark(palette.mainColor)) Color.White else Color.Black
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Primary Action (MAIN)", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun TopModeHeader(title: String, switchLabel: String, onHome: () -> Unit, onSwitch: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onHome,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Home", fontSize = 12.sp)
            }
            Text(text = title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A))
        }
        TextButton(onClick = onSwitch) {
            Text(text = switchLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SavedFavoritesStrip(
    items: List<SavedItem>,
    onSaveCurrent: () -> Unit,
    onSelectSaved: (SavedItem) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = onSaveCurrent,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            shape = RoundedCornerShape(20.dp)
        ) {
            Text("+ Save", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        items.forEach { item ->
            val c1 = parseColorInput(item.mainHex)?.let { Color(it) } ?: Color.Gray
            val c2 = parseColorInput(item.secondaryHex)?.let { Color(it) } ?: Color.LightGray
            val c3 = parseColorInput(item.accentHex)?.let { Color(it) } ?: Color.DarkGray

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .border(1.dp, Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                    .clickable { onSelectSaved(item) }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Box(Modifier.size(14.dp).clip(CircleShape).background(c1))
                Box(Modifier.size(14.dp).clip(CircleShape).background(c2))
                Box(Modifier.size(14.dp).clip(CircleShape).background(c3))
                Spacer(Modifier.width(4.dp))
                Text(item.label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun PhotoshopPickerCard(
    hue: Float,
    saturation: Float,
    brightness: Float,
    textInput: String,
    errorMsg: String?,
    previewColor: Color,
    onHueChange: (Float) -> Unit,
    onSatBrightChange: (Float, Float) -> Unit,
    onTextChange: (String) -> Unit,
    onApplyText: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SaturationBrightnessBox(hue, saturation, brightness, onSatBrightChange)
            HueSliderBar(hue, onHueChange)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(previewColor)
                        .border(1.dp, Color.Gray.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                )
                OutlinedTextField(
                    value = textInput,
                    onValueChange = onTextChange,
                    label = { Text("HEX or Color Name") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = onApplyText, modifier = Modifier.height(54.dp), shape = RoundedCornerShape(8.dp)) {
                    Text("Apply")
                }
            }
            errorMsg?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }
        }
    }
}
@Composable
fun ClothesStylingScreen(onSwitchMode: () -> Unit, onHome: () -> Unit) {
    val context = LocalContext.current
    var hue by remember { mutableStateOf(140f) }
    var saturation by remember { mutableStateOf(0.55f) }
    var brightness by remember { mutableStateOf(0.45f) }
    var textInput by remember { mutableStateOf("#337348") }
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

    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var samplePointNorm by remember { mutableStateOf(Offset(0.5f, 0.5f)) }
    var sampledSkinColor by remember { mutableStateOf<Color?>(null) }

    var wearableNeutrals by remember { mutableStateOf(true) }
    var outfitSwapMode by remember { mutableStateOf(0) }
    var savedOutfits by remember { mutableStateOf(loadSavedItems(context, "CLOTHES_SAVED")) }

    fun applySampleFromBitmap(bmp: Bitmap, normX: Float, normY: Float) {
        val px = (normX * (bmp.width - 1)).toInt().coerceIn(0, bmp.width - 1)
        val py = (normY * (bmp.height - 1)).toInt().coerceIn(0, bmp.height - 1)
        val pixel = bmp.getPixel(px, py)
        sampledSkinColor = Color(pixel)
        val detected = detectSkinFromPixel(pixel)
        selectedSkinIndex = detected.first
        selectedUndertone = detected.second
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) {
            capturedBitmap = bmp
            samplePointNorm = Offset(0.5f, 0.5f)
            applySampleFromBitmap(bmp, 0.5f, 0.5f)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            val bmp = loadBitmapFromUri(context, it)
            if (bmp != null) {
                capturedBitmap = bmp
                samplePointNorm = Offset(0.5f, 0.5f)
                applySampleFromBitmap(bmp, 0.5f, 0.5f)
            }
        }
    }

    val palette = remember(hue, saturation, brightness) {
        computeGoldenPalette(hue, saturation, brightness)
    }
    val recommendedBaseColors = remember(selectedSkinIndex, selectedUndertone) {
        getRecommendedBaseSwatches(selectedSkinIndex, selectedUndertone)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TopModeHeader(
            title = "Clothes Studio",
            switchLabel = "Switch to Web",
            onHome = onHome,
            onSwitch = onSwitchMode
        )

        SavedFavoritesStrip(
            items = savedOutfits,
            onSaveCurrent = {
                val item = SavedItem(palette.mainName, palette.mainHex, palette.lightHex, palette.accentHex)
                savedOutfits = saveNewItem(context, "CLOTHES_SAVED", item)
                Toast.makeText(context, "Saved outfit!", Toast.LENGTH_SHORT).show()
            },
            onSelectSaved = { item ->
                parseColorInput(item.mainHex)?.let { parsed ->
                    val hsv = FloatArray(3)
                    AndroidColor.colorToHSV(parsed, hsv)
                    hue = hsv[0]; saturation = hsv[1]; brightness = hsv[2]
                    textInput = item.mainHex
                }
            }
        )

        // STEP 1: SKIN TONE SCANNER & PICKERS
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("1. Your Skin Tone & Undertone", fontWeight = FontWeight.Bold, fontSize = 15.sp)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { cameraLauncher.launch() },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Camera Scan", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { galleryLauncher.launch("image/*") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Upload Photo", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                capturedBitmap?.let { bmp ->
                    Text(
                        text = "Tap directly on your skin in the photo to adjust sample point:",
                        fontSize = 11.sp,
                        color = Color(0xFF555555)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, Color.LightGray, RoundedCornerShape(10.dp))
                            .pointerInput(bmp) {
                                detectTapGestures { offset ->
                                    val nx = (offset.x / size.width).coerceIn(0f, 1f)
                                    val ny = (offset.y / size.height).coerceIn(0f, 1f)
                                    samplePointNorm = Offset(nx, ny)
                                    applySampleFromBitmap(bmp, nx, ny)
                                }
                            }
                    ) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Skin Sample",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = samplePointNorm.x * size.width
                            val cy = samplePointNorm.y * size.height
                            drawCircle(Color.White, radius = 12.dp.toPx(), center = Offset(cx, cy), style = Stroke(3.dp.toPx()))
                            drawCircle(Color.Black, radius = 13.5.dp.toPx(), center = Offset(cx, cy), style = Stroke(1.dp.toPx()))
                        }
                    }
                }

                sampledSkinColor?.let { sc ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.size(22.dp).clip(CircleShape).background(sc).border(1.dp, Color.Gray, CircleShape))
                        Text(
                            text = "Detected: ${skinTones[selectedSkinIndex].label} • $selectedUndertone Undertone",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1E8E3E)
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    skinTones.forEachIndexed { index, tone ->
                        val isSelected = index == selectedSkinIndex
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(tone.color)
                                .border(if (isSelected) 3.dp else 1.dp, if (isSelected) Color(0xFF1A73E8) else Color.Gray.copy(0.4f), CircleShape)
                                .clickable { selectedSkinIndex = index }
                        ) {
                            if (isSelected) {
                                Box(Modifier.size(9.dp).clip(CircleShape).background(if (index >= 4) Color.White else Color.Black))
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    undertones.forEach { u ->
                        FilterChip(
                            selected = u == selectedUndertone,
                            onClick = { selectedUndertone = u },
                            label = { Text(u, fontSize = 12.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // STEP 2: RECOMMENDED BASE COLOR OPTIONS FOR YOUR SKIN
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "2. Base Shirt/Garment Colors for ${skinTones[selectedSkinIndex].label} ($selectedUndertone)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    recommendedBaseColors.forEach { swatch ->
                        val swColor = parseColorInput(swatch.hex)?.let { Color(it) } ?: Color.Gray
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    parseColorInput(swatch.hex)?.let { parsed ->
                                        val hsv = FloatArray(3)
                                        AndroidColor.colorToHSV(parsed, hsv)
                                        hue = hsv[0]; saturation = hsv[1]; brightness = hsv[2]
                                        textInput = swatch.hex
                                    }
                                }
                                .padding(4.dp)
                        ) {
                            Box(
                                Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(swColor)
                                    .border(1.dp, Color.Gray.copy(0.4f), CircleShape)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(swatch.name, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Custom Fine-Tune Picker
        PhotoshopPickerCard(
            hue = hue,
            saturation = saturation,
            brightness = brightness,
            textInput = textInput,
            errorMsg = errorMsg,
            previewColor = palette.mainColor,
            onHueChange = { h ->
                hue = h
                textInput = toHex(AndroidColor.HSVToColor(floatArrayOf(h, saturation, brightness)))
                errorMsg = null
            },
            onSatBrightChange = { s, b ->
                saturation = s
                brightness = b
                textInput = toHex(AndroidColor.HSVToColor(floatArrayOf(hue, s, b)))
                errorMsg = null
            },
            onTextChange = { textInput = it },
            onApplyText = {
                val parsed = parseColorInput(textInput.trim())
                if (parsed != null) {
                    val hsv = FloatArray(3)
                    AndroidColor.colorToHSV(parsed, hsv)
                    hue = hsv[0]; saturation = hsv[1]; brightness = hsv[2]
                    textInput = toHex(parsed)
                    errorMsg = null
                } else {
                    errorMsg = "Invalid HEX or color name"
                }
            }
        )

        // STEP 3: 61.8% / 23.6% / 14.6% MENSWEAR OUTFIT BLOCKS
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("3. Golden Ratio Outfit", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = wearableNeutrals,
                    onClick = { wearableNeutrals = !wearableNeutrals },
                    label = { Text("Wearable Neutrals", fontSize = 11.sp) }
                )
                OutlinedButton(
                    onClick = { outfitSwapMode = (outfitSwapMode + 1) % 3 },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Swap", fontSize = 12.sp)
                }
            }
        }

        val secondaryCol = if (wearableNeutrals) getWearableNeutral(hue, selectedUndertone) else Triple(palette.lightName, palette.lightHex, palette.lightColor)
        val darkCol = if (wearableNeutrals) Triple("Charcoal Slate", "#2B303A", Color(0xFF2B303A)) else Triple(palette.darkName, palette.darkHex, palette.darkColor)

        val blocks = when (outfitSwapMode) {
            0 -> listOf(
                Triple("61.8% • Shirt / Kurta (Dominant)", palette.mainName, Pair(palette.mainHex, palette.mainColor)),
                Triple("23.6% • Trousers / Chinos", secondaryCol.first, Pair(secondaryCol.second, secondaryCol.third)),
                Triple("14.6% • Shoes / Watch / Accent", palette.accentName, Pair(palette.accentHex, palette.accentColor))
            )
            1 -> listOf(
                Triple("61.8% • Shirt / Kurta (Dominant)", secondaryCol.first, Pair(secondaryCol.second, secondaryCol.third)),
                Triple("23.6% • Trousers / Chinos", darkCol.first, Pair(darkCol.second, darkCol.third)),
                Triple("14.6% • Shoes / Watch / Accent", palette.mainName, Pair(palette.mainHex, palette.mainColor))
            )
            else -> listOf(
                Triple("61.8% • Shirt / Kurta (Dominant)", darkCol.first, Pair(darkCol.second, darkCol.third)),
                Triple("23.6% • Trousers / Chinos", palette.mainName, Pair(palette.mainHex, palette.mainColor)),
                Triple("14.6% • Shoes / Watch / Accent", palette.accentName, Pair(palette.accentHex, palette.accentColor))
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(350.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, Color.Gray.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
        ) {
            OutfitBlock(blocks[0].first, blocks[0].second, blocks[0].third.first, blocks[0].third.second, Modifier.weight(0.618f))
            OutfitBlock(blocks[1].first, blocks[1].second, blocks[1].third.first, blocks[1].third.second, Modifier.weight(0.236f))
            OutfitBlock(blocks[2].first, blocks[2].second, blocks[2].third.first, blocks[2].third.second, Modifier.weight(0.146f))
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
            .height(165.dp)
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
            drawRect(brush = Brush.horizontalGradient(listOf(Color.White, pureHueColor)))
            drawRect(brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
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
fun HueSliderBar(hue: Float, onHueChanged: (Float) -> Unit) {
    val rainbowColors = listOf(
        Color.Red, Color.Yellow, Color.Green,
        Color.Cyan, Color.Blue, Color.Magenta, Color.Red
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(26.dp)
            .clip(RoundedCornerShape(13.dp))
            .border(1.dp, Color.LightGray, RoundedCornerShape(13.dp))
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
            drawCircle(Color.White, radius = 11.dp.toPx(), center = Offset(markerX, size.height / 2f), style = Stroke(3.dp.toPx()))
            drawCircle(Color.Black, radius = 12.5.dp.toPx(), center = Offset(markerX, size.height / 2f), style = Stroke(1.dp.toPx()))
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
        modifier = Modifier.fillMaxWidth().clickable { onCopy() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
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
fun OutfitBlock(role: String, name: String, hex: String, color: Color, modifier: Modifier = Modifier) {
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
                Text(text = role, color = textColor.copy(alpha = 0.8f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Text(text = name, color = textColor, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
            Text(text = hex, color = textColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}
fun detectSkinFromPixel(pixel: Int): Pair<Int, String> {
    val r = AndroidColor.red(pixel)
    val g = AndroidColor.green(pixel)
    val b = AndroidColor.blue(pixel)
    val hsv = FloatArray(3)
    AndroidColor.colorToHSV(pixel, hsv)
    val brightness = hsv[2]

    val depthIndex = when {
        brightness >= 0.88f -> 0 // Fair
        brightness >= 0.78f -> 1 // Light
        brightness >= 0.65f -> 2 // Medium
        brightness >= 0.50f -> 3 // Tan
        brightness >= 0.32f -> 4 // Deep
        else -> 5 // Rich
    }

    val warmthScore = (r - b) - ((g - b) * 0.35f)
    val undertone = when {
        warmthScore > 32f -> "Warm"
        warmthScore < 14f -> "Cool"
        else -> "Neutral"
    }
    return Pair(depthIndex, undertone)
}

fun getRecommendedBaseSwatches(skinIndex: Int, undertone: String): List<SwatchSuggestion> {
    return when (undertone) {
        "Warm" -> listOf(
            SwatchSuggestion("Olive", "#556B2F"),
            SwatchSuggestion("Terracotta", "#C85A32"),
            SwatchSuggestion("Navy", "#1D3557"),
            SwatchSuggestion("Mustard", "#D4A017"),
            SwatchSuggestion("Warm Cream", "#F4EAD5")
        )
        "Cool" -> listOf(
            SwatchSuggestion("Emerald", "#1E7F5C"),
            SwatchSuggestion("Royal Blue", "#234E9E"),
            SwatchSuggestion("Burgundy", "#7A1F3D"),
            SwatchSuggestion("Charcoal", "#36454F"),
            SwatchSuggestion("Crisp White", "#F8F9FA")
        )
        else -> listOf(
            SwatchSuggestion("Deep Teal", "#1B6B73"),
            SwatchSuggestion("Forest", "#2D5A3C"),
            SwatchSuggestion("Slate Blue", "#4A6583"),
            SwatchSuggestion("Sand Beige", "#D8C3A5"),
            SwatchSuggestion("Maroon", "#6E2639")
        )
    }
}

fun getWearableNeutral(hue: Float, undertone: String): Triple<String, String, Color> {
    return when {
        hue in 180f..260f -> Triple("Sand Khaki", "#D6C5A9", Color(0xFFD6C5A9))
        undertone == "Cool" -> Triple("Stone Grey", "#C8CCD1", Color(0xFFC8CCD1))
        else -> Triple("Off-White Chino", "#EFECE6", Color(0xFFEFECE6))
    }
}

fun calculateContrastRatio(c1: Color, c2: Color): Double {
    val l1 = c1.luminance().toDouble()
    val l2 = c2.luminance().toDouble()
    val lighter = max(l1, l2)
    val darker = min(l1, l2)
    return (lighter + 0.05) / (darker + 0.05)
}

fun loadBitmapFromUri(context: Context, uri: Uri): Bitmap? {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.isMutableRequired = true
            }
        } else {
            @Suppress("DEPRECATION")
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
    } catch (e: Exception) {
        null
    }
}

fun saveNewItem(context: Context, key: String, item: SavedItem): List<SavedItem> {
    val current = loadSavedItems(context, key).toMutableList()
    current.add(0, item)
    val trimmed = current.take(8)
    val prefs = context.getSharedPreferences("golden_studio_prefs", Context.MODE_PRIVATE)
    val encoded = trimmed.joinToString(";;") { "${it.label}|${it.mainHex}|${it.secondaryHex}|${it.accentHex}" }
    prefs.edit().putString(key, encoded).apply()
    return trimmed
}

fun loadSavedItems(context: Context, key: String): List<SavedItem> {
    val prefs = context.getSharedPreferences("golden_studio_prefs", Context.MODE_PRIVATE)
    val raw = prefs.getString(key, "") ?: ""
    if (raw.isBlank()) return emptyList()
    return raw.split(";;").mapNotNull { entry ->
        val parts = entry.split("|")
        if (parts.size == 4) SavedItem(parts[0], parts[1], parts[2], parts[3]) else null
    }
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
