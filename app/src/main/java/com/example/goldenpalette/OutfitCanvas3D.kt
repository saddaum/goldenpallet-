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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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

private data class OutfitLegendItem(
    val role: String,
    val pct: String,
    val name: String,
    val color: Color
)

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
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = style,
                    color = Color(0xFFD4AF37),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = onToggleSave,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Text(
                        text = if (isSaved) "Saved" else "Save",
                        fontSize = 12.sp,
                        maxLines = 1,
                        softWrap = false,
                        color = if (isSaved) Color(0xFFD4AF37) else Color.White
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(330.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF282A30), Color(0xFF16171B))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.width(220.dp).height(310.dp)) {
                    val w = size.width
                    val h = size.height
                    val inkStroke = Stroke(
                        width = 2.4.dp.toPx(),
                        join = StrokeJoin.Round,
                        cap = StrokeCap.Round
                    )

                    fun o(x: Float, y: Float) = Offset(w * x, h * y)
                    fun sz(a: Float, b: Float) = Size(w * a, h * b)
                    fun mx(x: Float, m: Boolean) = if (m) 1f - x else x

                    fun inked(path: Path, fill: Color) {
                        drawPath(path, fill)
                        drawPath(path, inkColor, style = inkStroke)
                    }

                    fun shaded(path: Path, base: Color, shade: Color, sx: Float, sw: Float) {
                        drawPath(path, base)
                        clipPath(path) {
                            drawRect(shade, Offset(w * sx, 0f), Size(w * sw, h))
                        }
                        drawPath(path, inkColor, style = inkStroke)
                    }

                    val hemY = when (style) {
                        "Kurta Ethnic" -> 0.63f
                        "Formal Blazer" -> 0.55f
                        "Hoodie Street" -> 0.54f
                        else -> 0.50f
                    }
                    val flare = when (style) {
                        "Kurta Ethnic" -> 0.025f
                        "Hoodie Street" -> 0.015f
                        "Formal Blazer" -> 0.005f
                        else -> 0f
                    }
                    val pt = hemY - 0.012f
                    val ankleY = 0.865f
                    val crotchY = pt + (ankleY - pt) * 0.22f
                    fun ly(t: Float) = pt + (ankleY - pt) * t

                    // ---------- Floor shadow ----------
                    drawOval(
                        color = Color.Black.copy(alpha = 0.45f),
                        topLeft = o(0.22f, 0.925f),
                        size = sz(0.56f, 0.04f)
                    )

                    // ---------- Neck ----------
                    drawRoundRect(skinShadow, o(0.45f, 0.135f), sz(0.10f, 0.07f), CornerRadius(8f, 8f))
                    drawRoundRect(inkColor, o(0.45f, 0.135f), sz(0.10f, 0.07f), CornerRadius(8f, 8f), style = inkStroke)

                    // ---------- Trousers (tapered, curved) ----------
                    val pants = Path().apply {
                        moveTo(w * 0.335f, h * pt)
                        lineTo(w * 0.665f, h * pt)
                        cubicTo(w * 0.675f, h * ly(0.30f), w * 0.645f, h * ly(0.70f), w * 0.640f, h * ankleY)
                        lineTo(w * 0.525f, h * ankleY)
                        cubicTo(w * 0.520f, h * ly(0.70f), w * 0.505f, h * ly(0.40f), w * 0.500f, h * crotchY)
                        cubicTo(w * 0.495f, h * ly(0.40f), w * 0.480f, h * ly(0.70f), w * 0.475f, h * ankleY)
                        lineTo(w * 0.360f, h * ankleY)
                        cubicTo(w * 0.355f, h * ly(0.70f), w * 0.325f, h * ly(0.30f), w * 0.335f, h * pt)
                        close()
                    }
                    drawPath(pants, botMid)
                    clipPath(pants) {
                        drawRect(botShadow, o(0.585f, 0f), sz(0.12f, 1f))
                        drawRect(botShadow, o(0.445f, 0f), sz(0.055f, 1f))
                    }
                    drawPath(pants, inkColor, style = inkStroke)

                    // Creases
                    drawLine(inkColor.copy(alpha = 0.4f), o(0.41f, pt + 0.04f), o(0.405f, ankleY - 0.05f), 1.4.dp.toPx())
                    drawLine(inkColor.copy(alpha = 0.4f), o(0.595f, pt + 0.04f), o(0.60f, ankleY - 0.05f), 1.4.dp.toPx())
                    // Ankle folds
                    drawLine(inkColor.copy(alpha = 0.6f), o(0.375f, ankleY - 0.035f), o(0.46f, ankleY - 0.030f), 1.6.dp.toPx())
                    drawLine(inkColor.copy(alpha = 0.6f), o(0.385f, ankleY - 0.018f), o(0.455f, ankleY - 0.015f), 1.3.dp.toPx())
                    drawLine(inkColor.copy(alpha = 0.6f), o(0.540f, ankleY - 0.030f), o(0.625f, ankleY - 0.035f), 1.6.dp.toPx())
                    drawLine(inkColor.copy(alpha = 0.6f), o(0.545f, ankleY - 0.015f), o(0.615f, ankleY - 0.018f), 1.3.dp.toPx())

                    // ---------- Shoes ----------
                    fun shoe(m: Boolean) {
                        val sy = ankleY - 0.012f
                        val p = Path().apply {
                            moveTo(w * mx(0.365f, m), h * sy)
                            lineTo(w * mx(0.475f, m), h * sy)
                            quadraticBezierTo(w * mx(0.505f, m), h * (sy + 0.030f), w * mx(0.490f, m), h * (sy + 0.052f))
                            lineTo(w * mx(0.300f, m), h * (sy + 0.052f))
                            quadraticBezierTo(w * mx(0.285f, m), h * (sy + 0.020f), w * mx(0.365f, m), h * sy)
                            close()
                        }
                        drawPath(p, accMid)
                        clipPath(p) {
                            drawRect(accShadow, Offset(0f, h * (sy + 0.032f)), Size(w, h * 0.05f))
                        }
                        drawPath(p, inkColor, style = inkStroke)
                        val soleLeft = minOf(mx(0.295f, m), mx(0.490f, m))
                        drawRoundRect(Color(0xFF2B2B30), o(soleLeft, sy + 0.044f), sz(0.195f, 0.012f), CornerRadius(4f, 4f))
                        val hiLeft = minOf(mx(0.340f, m), mx(0.440f, m))
                        drawRoundRect(accLight, o(hiLeft, sy + 0.008f), sz(0.10f, 0.012f), CornerRadius(5f, 5f))
                    }
                    shoe(false)
                    shoe(true)

                    // ---------- Hands ----------
                    fun hand(m: Boolean) {
                        val a = mx(0.185f, m)
                        val b = mx(0.245f, m)
                        val p = Path().apply {
                            addOval(Rect(w * minOf(a, b), h * 0.465f, w * maxOf(a, b), h * 0.518f))
                        }
                        shaded(p, skinBase, skinShadow, if (m) 0.76f else 0.22f, 0.06f)
                    }
                    hand(false)
                    hand(true)

                    // ---------- Hood (behind neck) ----------
                    if (style == "Hoodie Street") {
                        val hood = Path().apply {
                            addOval(Rect(w * 0.36f, h * 0.115f, w * 0.64f, h * 0.235f))
                        }
                        inked(hood, topShadow)
                    }

                    // ---------- Sleeves (bent, curved) ----------
                    fun sleevePath(m: Boolean) = Path().apply {
                        moveTo(w * mx(0.31f, m), h * 0.19f)
                        cubicTo(w * mx(0.24f, m), h * 0.19f, w * mx(0.20f, m), h * 0.26f, w * mx(0.19f, m), h * 0.33f)
                        quadraticBezierTo(w * mx(0.175f, m), h * 0.40f, w * mx(0.17f, m), h * 0.46f)
                        lineTo(w * mx(0.265f, m), h * 0.475f)
                        quadraticBezierTo(w * mx(0.27f, m), h * 0.40f, w * mx(0.285f, m), h * 0.34f)
                        quadraticBezierTo(w * mx(0.30f, m), h * 0.30f, w * mx(0.325f, m), h * 0.27f)
                        close()
                    }
                    shaded(sleevePath(false), topMid, topShadow, 0.25f, 0.10f)
                    shaded(sleevePath(true), topMid, topShadow, 0.70f, 0.30f)

                    // Cuffs
                    fun cuffPath(m: Boolean) = Path().apply {
                        moveTo(w * mx(0.172f, m), h * 0.440f)
                        lineTo(w * mx(0.270f, m), h * 0.455f)
                        lineTo(w * mx(0.265f, m), h * 0.475f)
                        lineTo(w * mx(0.170f, m), h * 0.460f)
                        close()
                    }
                    inked(cuffPath(false), topLight)
                    inked(cuffPath(true), topMid)

                    // ---------- Torso ----------
                    val torso = Path().apply {
                        moveTo(w * 0.43f, h * 0.175f)
                        cubicTo(w * 0.37f, h * 0.18f, w * 0.33f, h * 0.20f, w * 0.325f, h * 0.25f)
                        lineTo(w * (0.335f - flare), h * hemY)
                        quadraticBezierTo(w * 0.5f, h * (hemY + 0.014f), w * (0.665f + flare), h * hemY)
                        lineTo(w * 0.675f, h * 0.25f)
                        cubicTo(w * 0.67f, h * 0.20f, w * 0.63f, h * 0.18f, w * 0.57f, h * 0.175f)
                        quadraticBezierTo(w * 0.5f, h * 0.20f, w * 0.43f, h * 0.175f)
                        close()
                    }
                    drawPath(torso, topMid)
                    clipPath(torso) {
                        drawRect(topShadow, o(0.58f, 0f), sz(0.20f, 1f))
                        drawRect(topLight.copy(alpha = 0.45f), o(0.32f, 0.17f), sz(0.07f, 0.14f))
                    }
                    drawPath(torso, inkColor, style = inkStroke)

                    // Fabric fold lines
                    drawPath(
                        Path().apply {
                            moveTo(w * 0.40f, h * 0.30f)
                            quadraticBezierTo(w * 0.43f, h * 0.33f, w * 0.41f, h * 0.38f)
                        },
                        inkColor.copy(alpha = 0.45f), style = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawPath(
                        Path().apply {
                            moveTo(w * 0.60f, h * (hemY - 0.14f))
                            quadraticBezierTo(w * 0.57f, h * (hemY - 0.10f), w * 0.59f, h * (hemY - 0.05f))
                        },
                        inkColor.copy(alpha = 0.45f), style = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // ---------- Style details ----------
                    when (style) {
                        "Formal Blazer" -> {
                            val shirtV = Path().apply {
                                moveTo(w * 0.43f, h * 0.175f)
                                lineTo(w * 0.57f, h * 0.175f)
                                lineTo(w * 0.50f, h * 0.385f)
                                close()
                            }
                            inked(shirtV, Color(0xFFF5F6F8))
                            fun lapel(m: Boolean) = Path().apply {
                                moveTo(w * mx(0.42f, m), h * 0.175f)
                                lineTo(w * mx(0.50f, m), h * 0.385f)
                                lineTo(w * mx(0.41f, m), h * 0.31f)
                                lineTo(w * mx(0.385f, m), h * 0.235f)
                                close()
                            }
                            inked(lapel(false), topLight)
                            inked(lapel(true), topMid)
                            drawLine(inkColor, o(0.50f, 0.385f), o(0.50f, hemY + 0.005f), 1.8.dp.toPx())
                            drawCircle(inkColor, 2.2.dp.toPx(), o(0.48f, 0.43f))
                            drawCircle(inkColor, 2.2.dp.toPx(), o(0.48f, 0.48f))
                            // Pocket square (accent)
                            val square = Path().apply {
                                moveTo(w * 0.575f, h * 0.275f)
                                lineTo(w * 0.650f, h * 0.268f)
                                lineTo(w * 0.645f, h * 0.300f)
                                lineTo(w * 0.578f, h * 0.302f)
                                close()
                            }
                            inked(square, accMid)
                        }

                        "Hoodie Street" -> {
                            // Neck opening
                            drawOval(inkColor.copy(alpha = 0.6f), o(0.42f, 0.17f), sz(0.16f, 0.05f))
                            // Drawstrings
                            drawLine(Color.White, o(0.46f, 0.205f), o(0.455f, 0.285f), 2.dp.toPx(), cap = StrokeCap.Round)
                            drawLine(Color.White, o(0.54f, 0.205f), o(0.545f, 0.285f), 2.dp.toPx(), cap = StrokeCap.Round)
                            // Kangaroo pocket
                            val pocket = Path().apply {
                                moveTo(w * 0.37f, h * 0.38f)
                                quadraticBezierTo(w * 0.50f, h * 0.36f, w * 0.63f, h * 0.38f)
                                lineTo(w * 0.65f, h * (hemY - 0.035f))
                                lineTo(w * 0.35f, h * (hemY - 0.035f))
                                close()
                            }
                            inked(pocket, topShadow)
                            // Rib band at hem
                            clipPath(torso) {
                                drawRect(topShadow, o(0f, hemY - 0.03f), sz(1f, 0.05f))
                            }
                            drawLine(inkColor, o(0.33f, hemY - 0.03f), o(0.67f, hemY - 0.03f), 1.8.dp.toPx())
                        }

                        "Kurta Ethnic" -> {
                            // Mandarin collar
                            val collar = Path().apply {
                                moveTo(w * 0.44f, h * 0.165f)
                                lineTo(w * 0.56f, h * 0.165f)
                                lineTo(w * 0.555f, h * 0.200f)
                                lineTo(w * 0.445f, h * 0.200f)
                                close()
                            }
                            inked(collar, topLight)
                            // Placket
                            drawLine(inkColor, o(0.50f, 0.20f), o(0.50f, 0.36f), 1.8.dp.toPx())
                            listOf(0.23f, 0.28f, 0.33f).forEach { by ->
                                drawCircle(accMid, 2.4.dp.toPx(), o(0.50f, by))
                                drawCircle(inkColor, 2.4.dp.toPx(), o(0.50f, by), style = Stroke(1.2.dp.toPx()))
                            }
                            // Embroidered hem trim (accent)
                            clipPath(torso) {
                                drawRect(accMid, o(0f, hemY - 0.045f), sz(1f, 0.024f))
                            }
                            drawLine(inkColor, o(0.31f, hemY - 0.045f), o(0.69f, hemY - 0.045f), 1.6.dp.toPx())
                            drawLine(inkColor, o(0.31f, hemY - 0.021f), o(0.69f, hemY - 0.021f), 1.6.dp.toPx())
                        }

                        else -> {
                            // Casual shirt: collar + placket + buttons + pocket
                            fun collar(m: Boolean) = Path().apply {
                                moveTo(w * mx(0.43f, m), h * 0.172f)
                                lineTo(w * mx(0.50f, m), h * 0.215f)
                                lineTo(w * mx(0.435f, m), h * 0.245f)
                                close()
                            }
                            inked(collar(false), topLight)
                            inked(collar(true), topMid)
                            drawLine(inkColor, o(0.50f, 0.215f), o(0.50f, hemY - 0.01f), 1.8.dp.toPx())
                            listOf(0.27f, 0.34f, 0.41f).forEach { by ->
                                drawCircle(inkColor, 2.2.dp.toPx(), o(0.50f, by))
                            }
                            drawRoundRect(inkColor.copy(alpha = 0.5f), o(0.375f, 0.285f), sz(0.075f, 0.065f), CornerRadius(4f, 4f),style = Stroke(1.4.dp.toPx()))
                                                       drawRoundRect(inkColor.copy(alpha = 0.5f), o(0.375f, 0.285f), sz(0.075f, 0.065f), CornerRadius(4f, 4f), style = Stroke(1.4.dp.toPx()))
                        }
                    }

                    // ---------- Belt + buckle ----------
                    if (style != "Kurta Ethnic" && style != "Hoodie Street") {
                        val beltTop = hemY - 0.018f
                        drawRoundRect(accMid, o(0.335f, beltTop), sz(0.33f, 0.026f), CornerRadius(4f, 4f))
                        drawRoundRect(inkColor, o(0.335f, beltTop), sz(0.33f, 0.026f), CornerRadius(4f, 4f), style = inkStroke)
                        drawRoundRect(Color(0xFFE5E7EB), o(0.465f, beltTop - 0.004f), sz(0.07f, 0.034f), CornerRadius(3f, 3f))
                        drawRoundRect(inkColor, o(0.465f, beltTop - 0.004f), sz(0.07f, 0.034f), CornerRadius(3f, 3f), style = inkStroke)
                    }

                    // ---------- Wristwatch (on right wrist) ----------
                    drawRoundRect(accShadow, o(0.745f, 0.448f), sz(0.065f, 0.026f), CornerRadius(5f, 5f))
                    drawRoundRect(inkColor, o(0.745f, 0.448f), sz(0.065f, 0.026f), CornerRadius(5f, 5f), style = inkStroke)
                    drawCircle(accMid, 6.dp.toPx(), o(0.778f, 0.461f))
                    drawCircle(inkColor, 6.dp.toPx(), o(0.778f, 0.461f), style = inkStroke)
                    drawCircle(accLight, 3.2.dp.toPx(), o(0.778f, 0.461f))

                    // ---------- Ears + Head ----------
                    drawCircle(skinShadow, 3.6.dp.toPx(), o(0.412f, 0.092f))
                    drawCircle(inkColor, 3.6.dp.toPx(), o(0.412f, 0.092f), style = Stroke(1.8.dp.toPx()))
                    drawCircle(skinShadow, 3.6.dp.toPx(), o(0.588f, 0.092f))
                    drawCircle(inkColor, 3.6.dp.toPx(), o(0.588f, 0.092f), style = Stroke(1.8.dp.toPx()))

                    val head = Path().apply {
                        addOval(Rect(w * 0.415f, h * 0.015f, w * 0.585f, h * 0.155f))
                    }
                    shaded(head, skinBase, skinShadow, 0.53f, 0.10f)
                }
            }

            // ---------- Aligned 3-column legend ----------
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    OutfitLegendItem("TOP", "61.8%", palette.dominant.colorName, topMid),
                    OutfitLegendItem("BOTTOM", "23.6%", palette.secondary.colorName, botMid),
                    OutfitLegendItem("ACCENT", "14.6%", palette.accent.colorName, accMid)
                ).forEach { item ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF23252A))
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(item.color)
                                .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                        )
                        Text(item.role, color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(item.pct, color = Color(0xFFD4AF37), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(
                            item.name,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
                                          }
