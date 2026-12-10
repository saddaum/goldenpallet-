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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

fun Color.adjustBrightness(factor: Float): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(this.toArgb(), hsv)
    hsv[2] = (hsv[2] * factor).coerceIn(0.06f, 1f)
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
    val inkColor = Color(0xFF111215)
    val skinBase = Color(0xFFE0B494)
    val skinShadow = Color(0xFFC49270)

    val topMid = palette.dominant.color
    val topLight = topMid.adjustBrightness(1.24f)
    val topShadow = topMid.adjustBrightness(0.68f)

    val botMid = palette.secondary.color
    val botLight = botMid.adjustBrightness(1.16f)
    val botShadow = botMid.adjustBrightness(0.74f)

    val accMid = palette.accent.color
    val accLight = accMid.adjustBrightness(1.28f)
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
                    text = "$style - Cell-Shaded Look",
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
                    .height(315.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF282A30), Color(0xFF16171B))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.width(210.dp).height(295.dp)) {
                    val w = size.width
                    val h = size.height
                    val inkStroke = Stroke(width = 2.2.dp.toPx())

                    // Floor Shadow Oval
                    drawOval(
                        color = Color.Black.copy(alpha = 0.45f),
                        topLeft = Offset(w * 0.24f, h * 0.92f),
                        size = Size(w * 0.52f, h * 0.045f)
                    )

                    // Mannequin Neck & Head (Cell-Shaded)
                    drawRect(skinShadow, Offset(w * 0.45f, h * 0.13f), Size(w * 0.10f, h * 0.06f))
                    drawRect(inkColor, Offset(w * 0.45f, h * 0.13f), Size(w * 0.10f, h * 0.06f), style = inkStroke)

                    drawOval(skinBase, Offset(w * 0.415f, h * 0.02f), Size(w * 0.17f, h * 0.13f))
                    drawOval(inkColor, Offset(w * 0.415f, h * 0.02f), Size(w * 0.17f, h * 0.13f), style = inkStroke)

                    // Hands at Sleeve Ends
                    drawCircle(skinBase, 6.5.dp.toPx(), Offset(w * 0.20f, h * 0.48f))
                    drawCircle(inkColor, 6.5.dp.toPx(), Offset(w * 0.20f, h * 0.48f), style = inkStroke)
                    drawCircle(skinBase, 6.5.dp.toPx(), Offset(w * 0.80f, h * 0.48f))
                    drawCircle(inkColor, 6.5.dp.toPx(), Offset(w * 0.80f, h * 0.48f), style = inkStroke)

                    val topBottomY = when (style) {
                        "Kurta Ethnic" -> h * 0.59f
                        "Formal Blazer" -> h * 0.52f
                        else -> h * 0.48f
                    }

                    // Trousers / Chinos (23.6%) with Hard Cel-Shaded Shadow Split
                    val pantsTop = topBottomY - 2f
                    val pantsBottom = h * 0.87f
                    val legH = pantsBottom - pantsTop

                    // Left Leg
                    drawRoundRect(botMid, Offset(w * 0.31f, pantsTop), Size(w * 0.17f, legH), CornerRadius(10f, 10f))
                    drawRect(botShadow, Offset(w * 0.41f, pantsTop + 8f), Size(w * 0.07f, legH - 12f))
                    drawRoundRect(inkColor, Offset(w * 0.31f, pantsTop), Size(w * 0.17f, legH), CornerRadius(10f, 10f), style = inkStroke)

                    // Right Leg
                    drawRoundRect(botMid, Offset(w * 0.52f, pantsTop), Size(w * 0.17f, legH), CornerRadius(10f, 10f))
                    drawRect(botShadow, Offset(w * 0.62f, pantsTop + 8f), Size(w * 0.07f, legH - 12f))
                    drawRoundRect(inkColor, Offset(w * 0.52f, pantsTop), Size(w * 0.17f, legH), CornerRadius(10f, 10f), style = inkStroke)

                    // Pleat / Crease Ink Lines
                    drawLine(inkColor.copy(alpha = 0.55f), Offset(w * 0.38f, pantsTop + 14f), Offset(w * 0.38f, pantsBottom - 14f), 1.5.dp.toPx())
                    drawLine(inkColor.copy(alpha = 0.55f), Offset(w * 0.59f, pantsTop + 14f), Offset(w * 0.59f, pantsBottom - 14f), 1.5.dp.toPx())
                    // Top Garment Path (61.8% Dominant Color)
                    val garmentPath = Path().apply {
                        moveTo(w * 0.30f, h * 0.17f)
                        lineTo(w * 0.70f, h * 0.17f)
                        lineTo(w * 0.84f, h * 0.45f)
                        lineTo(w * 0.75f, h * 0.47f)
                        lineTo(w * 0.69f, h * 0.28f)
                        lineTo(w * 0.69f, topBottomY)
                        lineTo(w * 0.31f, topBottomY)
                        lineTo(w * 0.31f, h * 0.28f)
                        lineTo(w * 0.25f, h * 0.47f)
                        lineTo(w * 0.16f, h * 0.45f)
                        close()
                    }
                    // Base Midtone Fill
                    drawPath(path = garmentPath, color = topMid)

                    // Cel-Shaded Left Shoulder Highlight & Right Side Shadow Block
                    val shadowBand = Path().apply {
                        moveTo(w * 0.58f, h * 0.17f)
                        lineTo(w * 0.70f, h * 0.17f)
                        lineTo(w * 0.84f, h * 0.45f)
                        lineTo(w * 0.75f, h * 0.47f)
                        lineTo(w * 0.69f, h * 0.28f)
                        lineTo(w * 0.69f, topBottomY)
                        lineTo(w * 0.58f, topBottomY)
                        close()
                    }
                    drawPath(path = shadowBand, color = topShadow)

                    // Crisp Comic Ink Outline around Garment
                    drawPath(path = garmentPath, color = inkColor, style = inkStroke)

                    // Sleeve Cuffs + Ink Lines
                    drawLine(inkColor, Offset(w * 0.17f, h * 0.42f), Offset(w * 0.26f, h * 0.44f), 2.dp.toPx())
                    drawLine(inkColor, Offset(w * 0.83f, h * 0.42f), Offset(w * 0.74f, h * 0.44f), 2.dp.toPx())

                    // Style-Specific Collars, Plackets, Lapels & Buttons
                    when (style) {
                        "Formal Blazer" -> {
                            val shirtV = Path().apply {
                                moveTo(w * 0.42f, h * 0.17f)
                                lineTo(w * 0.58f, h * 0.17f)
                                lineTo(w * 0.50f, h * 0.36f)
                                close()
                            }
                            drawPath(shirtV, Color(0xFFF5F6F8))
                            drawPath(shirtV, inkColor, style = inkStroke)
                            drawLine(inkColor, Offset(w * 0.39f, h * 0.18f), Offset(w * 0.50f, h * 0.37f), 2.2.dp.toPx())
                            drawLine(inkColor, Offset(w * 0.61f, h * 0.18f), Offset(w * 0.50f, h * 0.37f), 2.2.dp.toPx())
                            // Pocket Square (14.6% Accent)
                            drawRect(accMid, Offset(w * 0.57f, h * 0.26f), Size(w * 0.08f, h * 0.028f))
                            drawRect(inkColor, Offset(w * 0.57f, h * 0.26f), Size(w * 0.08f, h * 0.028f), style = inkStroke)
                        }
                        "Hoodie Street" -> {
                            drawOval(topShadow, Offset(w * 0.37f, h * 0.13f), Size(w * 0.26f, h * 0.08f))
                            drawOval(inkColor, Offset(w * 0.37f, h * 0.13f), Size(w * 0.26f, h * 0.08f), style = inkStroke)
                            // Drawstrings & Kangaroo Pocket
                            drawLine(Color.White, Offset(w * 0.46f, h * 0.20f), Offset(w * 0.46f, h * 0.28f), 2.dp.toPx())
                            drawLine(Color.White, Offset(w * 0.54f, h * 0.20f), Offset(w * 0.54f, h * 0.28f), 2.dp.toPx())
                            drawRoundRect(topShadow, Offset(w * 0.37f, h * 0.35f), Size(w * 0.26f, h * 0.10f), CornerRadius(12f, 12f))
                            drawRoundRect(inkColor, Offset(w * 0.37f, h * 0.35f), Size(w * 0.26f, h * 0.10f), CornerRadius(12f, 12f), style = inkStroke)
                        }
                        else -> {
                            // Shirt / Kurta Collar + Button Placket
                            val leftCollar = Path().apply {
                                moveTo(w * 0.42f, h * 0.17f); lineTo(w * 0.50f, h * 0.21f); lineTo(w * 0.44f, h * 0.24f); close()
                            }
                            val rightCollar = Path().apply {
                                moveTo(w * 0.58f, h * 0.17f); lineTo(w * 0.50f, h * 0.21f); lineTo(w * 0.56f, h * 0.24f); close()
                            }
                            drawPath(leftCollar, topLight); drawPath(leftCollar, inkColor, style = inkStroke)
                            drawPath(rightCollar, topLight); drawPath(rightCollar, inkColor, style = inkStroke)
                            drawLine(inkColor, Offset(w * 0.50f, h * 0.21f), Offset(w * 0.50f, topBottomY - 6f), 1.8.dp.toPx())
                            // Buttons
                            listOf(0.26f, 0.32f, 0.38f).forEach { by ->
                                drawCircle(inkColor, 2.dp.toPx(), Offset(w * 0.50f, h * by))
                            }
                        }
                    }

                    // Belt + Metallic Buckle (14.6% Accent)
                    if (style != "Kurta Ethnic" && style != "Hoodie Street") {
                        drawRoundRect(accMid, Offset(w * 0.31f, topBottomY - 4f), Size(w * 0.38f, 10f), CornerRadius(3f, 3f))
                        drawRoundRect(inkColor, Offset(w * 0.31f, topBottomY - 4f), Size(w * 0.38f, 10f), CornerRadius(3f, 3f), style = inkStroke)
                        drawRoundRect(Color(0xFFE5E7EB), Offset(w * 0.47f, topBottomY - 5f), Size(w * 0.06f, 12f), CornerRadius(2f, 2f))
                        drawRoundRect(inkColor, Offset(w * 0.47f, topBottomY - 5f), Size(w * 0.06f, 12f), CornerRadius(2f, 2f), style = inkStroke)
                    }

                    // Wristwatch with Ink Outline
                    drawCircle(accMid, 7.5.dp.toPx(), Offset(w * 0.80f, h * 0.45f))
                    drawCircle(inkColor, 7.5.dp.toPx(), Offset(w * 0.80f, h * 0.45f), style = inkStroke)
                    drawCircle(accLight, 4.dp.toPx(), Offset(w * 0.80f, h * 0.45f))

                    // Cell-Shaded Shoes with Highlight & Ink Outline
                    val shoeTop = pantsBottom + 2f
                    drawRoundRect(accMid, Offset(w * 0.27f, shoeTop), Size(w * 0.21f, h * 0.06f), CornerRadius(14f, 14f))
                    drawRoundRect(accLight, Offset(w * 0.29f, shoeTop + 2f), Size(w * 0.12f, h * 0.02f), CornerRadius(6f, 6f))
                    drawRoundRect(inkColor, Offset(w * 0.27f, shoeTop), Size(w * 0.21f, h * 0.06f), CornerRadius(14f, 14f), style = inkStroke)

                    drawRoundRect(accMid, Offset(w * 0.52f, shoeTop), Size(w * 0.21f, h * 0.06f), CornerRadius(14f, 14f))
                    drawRoundRect(accLight, Offset(w * 0.54f, shoeTop + 2f), Size(w * 0.12f, h * 0.02f), CornerRadius(6f, 6f))
                    drawRoundRect(inkColor, Offset(w * 0.52f, shoeTop), Size(w * 0.21f, h * 0.06f), CornerRadius(14f, 14f), style = inkStroke)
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
