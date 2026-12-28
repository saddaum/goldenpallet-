package com.example.goldenpalette

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.goldenpalette.mannequin.drawBottomAndShoes
import com.example.goldenpalette.mannequin.drawMannequinBase
import com.example.goldenpalette.mannequin.drawTopAndAccessories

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
    val topMid = palette.dominant.color
    val topLight = topMid.adjustBrightness(1.24f)
    val topShadow = topMid.adjustBrightness(0.68f)

    val botMid = palette.secondary.color
    val botShadow = botMid.adjustBrightness(0.74f)

    val accMid = palette.accent.color
    val accLight = accMid.adjustBrightness(1.28f)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.Surface),
        border = BorderStroke(1.dp, AppColors.Hairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = style,
                    color = AppColors.PrimaryText,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp
                )
                OutlinedButton(
                    onClick = onToggleSave,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (isSaved) AppColors.Accent else AppColors.PrimaryText
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(
                        text = if (isSaved) "Saved" else "Save look",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(AppColors.Raised, AppColors.Surface)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.width(220.dp).height(304.dp)) {
                    drawMannequinBase()
                    drawBottomAndShoes(
                        style = style,
                        botMid = botMid,
                        botShadow = botShadow,
                        accMid = accMid,
                        accLight = accLight
                    )
                    drawTopAndAccessories(
                        style = style,
                        topMid = topMid,
                        topLight = topLight,
                        topShadow = topShadow,
                        accMid = accMid,
                        accLight = accLight
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    Triple("Top · 61.8%", palette.dominant.colorName, topMid),
                    Triple("Bottom · 23.6%", palette.secondary.colorName, botMid),
                    Triple("Accent · 14.6%", palette.accent.colorName, accMid)
                ).forEach { (label, name, swatchColor) ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(AppColors.Raised)
                            .border(1.dp, AppColors.Hairline, RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(swatchColor)
                                .border(1.dp, AppColors.HairlineStrong, CircleShape)
                        )
                        Text(
                            text = name,
                            color = AppColors.PrimaryText,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = label,
                            color = AppColors.SecondaryText,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
