package com.example.goldenpalette

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

fun Color.adjustBrightness(factor: Float): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(this.toArgb(), hsv)
    hsv[2] = (hsv[2] * factor).coerceIn(0.05f, 1f)
    if (factor > 1f) hsv[1] = (hsv[1] * 0.85f).coerceIn(0f, 1f)
    return Color(android.graphics.Color.HSVToColor(hsv))
}

@Composable
fun LiveOutfitCanvas(
    palette: GoldenPalette,
    style: String,
    isSaved: Boolean,
    onToggleSave: () -> Unit
) {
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$style - Studio Lighting",
                    color = Color(0xFFD4AF37),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                OutlinedButton(
                    onClick = onToggleSave,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    modifier = Modifier.height(30.dp)
                ) {
                    Text(
                        text = if (isSaved) "Saved" else "Save Look",
                        fontSize = 11.sp,
                        color = if (isSaved) Color(0xFFD4AF37) else Color.White
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFF2B2E36), Color(0xFF121316)),
                            radius = 420f
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.width(210.dp).height(265.dp)) {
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

                    // Trousers / Chinos with 3D Cylindrical Shading
                    val pantsTop = topBottomY - 4f
                    val pantsBottom = h * 0.87f
                    val legBrush = Brush.horizontalGradient(listOf(botShadow, botLight, botMid, botShadow))

                    drawRoundRect(legBrush, Offset(w * 0.29f, pantsTop), Size(w * 0.19f, pantsBottom - pantsTop), CornerRadius(14f, 14f))
                    drawRoundRect(legBrush, Offset(w * 0.52f, pantsTop), Size(w * 0.19f, pantsBottom - pantsTop), CornerRadius(14f, 14f))
                    drawLine(botShadow.copy(alpha = 0.7f), Offset(w * 0.50f, pantsTop + 12f), Offset(w * 0.50f, pantsBottom - 8f), 3f)

                    // Top Garment Torso + Sleeves with Studio Highlight & Shadow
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

                    // Collar, Lapels, Hood & Placket Details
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
                            drawOval(Brush.verticalGradient(listOf(topShadow, topMid)), Offset(w * 0.36f, h * 0.04f), Size(w * 0.28f, h * 0.10f))
                            drawRoundRect(topShadow.copy(alpha = 0.45f), Offset(w * 0.35f, h * 0.32f), Size(w * 0.30f, h * 0.11f), CornerRadius(16f, 16f))
                        }
                        else -> {
                            drawOval(topShadow, Offset(w * 0.40f, h * 0.065f), Size(w * 0.20f, h * 0.05f))
                            drawLine(topShadow.copy(alpha = 0.6f), Offset(w * 0.50f, h * 0.11f), Offset(w * 0.50f, h * 0.30f), 3f)
                        }
                    }

                    // Belt + Metallic Buckle
                    if (style != "Kurta Ethnic" && style != "Hoodie Street") {
                        drawRoundRect(Brush.horizontalGradient(listOf(accShadow, accLight, accShadow)), Offset(w * 0.28f, topBottomY - 5f), Size(w * 0.44f, 11f), CornerRadius(4f, 4f))
                        drawRoundRect(Color(0xFFE5E7EB), Offset(w * 0.47f, topBottomY - 6f), Size(w * 0.06f, 13f), CornerRadius(3f, 3f))
                    }

                    // Wristwatch & Sculpted Shoes
                    drawCircle(accShadow, 10.dp.toPx(), Offset(w * 0.83f, h * 0.39f))
                    drawCircle(accLight, 7.dp.toPx(), Offset(w * 0.83f, h * 0.39f))

                    val shoeTop = pantsBottom + 3f
                    val shoeBrush = Brush.verticalGradient(listOf(accLight, accMid, accShadow))
                    drawRoundRect(shoeBrush, Offset(w * 0.24f, shoeTop), Size(w * 0.24f, h * 0.065f), CornerRadius(16f, 16f))
                    drawRoundRect(shoeBrush, Offset(w * 0.52f, shoeTop), Size(w * 0.24f, h * 0.065f), CornerRadius(16f, 16f))
                    drawRect(Color(0xFF0E0E10), Offset(w * 0.24f, shoeTop + h * 0.052f), Size(w * 0.24f, 4f))
                    drawRect(Color(0xFF0E0E10), Offset(w * 0.52f, shoeTop + h * 0.052f), Size(w * 0.24f, 4f))
                }
            }

            // Clean 3-Column Swatch Legend
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    Triple("TOP 61.8%", palette.dominant.colorName, topMid),
                    Triple("BOTTOM 23.6%", palette.secondary.colorName, botMid),
                    Triple("ACCENT 14.6%", palette.accent.colorName, accMid)
                ).forEach { (label, name, swatchColor) ->
                    Column(
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(Color(0xFF23252A)).padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(modifier = Modifier.size(18.dp).clip(CircleShape).background(swatchColor).border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape))
                        Text(label, color = Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text(name, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}
