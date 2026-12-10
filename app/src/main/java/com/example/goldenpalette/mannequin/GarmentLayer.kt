package com.example.goldenpalette.mannequin

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

fun DrawScope.drawBottomAndShoes(
    style: String,
    botMid: Color,
    botShadow: Color,
    accMid: Color,
    accLight: Color,
    inkColor: Color = Color(0xFF141518)
) {
    val w = size.width
    val h = size.height
    val stroke = Stroke(width = 2.dp.toPx())

    val waistY = when (style) {
        "Kurta Ethnic" -> h * 0.56f
        "Formal Blazer" -> h * 0.50f
        else -> h * 0.455f
    }
    val ankleY = h * 0.875f

    // 1. Tapered Trousers / Chinos (Unified Hips + Left & Right Legs)
    val pantsPath = Path().apply {
        moveTo(w * 0.345f, waistY)
        lineTo(w * 0.655f, waistY)
        // Outer Right Hip to Ankle Break
        cubicTo(w * 0.685f, h * 0.56f, w * 0.675f, h * 0.72f, w * 0.650f, ankleY)
        lineTo(w * 0.545f, ankleY)
        // Inner Right Leg up to Crotch
        lineTo(w * 0.50f, h * 0.585f)
        // Inner Left Leg down to Ankle
        lineTo(w * 0.455f, ankleY)
        lineTo(w * 0.350f, ankleY)
        // Outer Left Ankle to Hip
        cubicTo(w * 0.325f, h * 0.72f, w * 0.315f, h * 0.56f, w * 0.345f, waistY)
        close()
    }
    drawPath(pantsPath, botMid)

    // Cel-Shaded Inner-Leg & Right-Hip Shadow Bands
    val pantsShade = Path().apply {
        moveTo(w * 0.59f, waistY + 10f)
        cubicTo(w * 0.675f, h * 0.56f, w * 0.675f, h * 0.72f, w * 0.650f, ankleY)
        lineTo(w * 0.605f, ankleY)
        lineTo(w * 0.59f, waistY + 10f)
        close()
    }
    drawPath(pantsShade, botShadow)
    drawPath(pantsPath, inkColor, style = stroke)

    // Center Fly, Pocket Slants & Knee Crease Ink Lines
    drawLine(inkColor, Offset(w * 0.50f, waistY + 4f), Offset(w * 0.50f, h * 0.56f), 1.6.dp.toPx())
    drawLine(inkColor.copy(alpha = 0.65f), Offset(w * 0.35f, waistY + 12f), Offset(w * 0.39f, waistY + 34f), 1.5.dp.toPx())
    drawLine(inkColor.copy(alpha = 0.65f), Offset(w * 0.65f, waistY + 12f), Offset(w * 0.61f, waistY + 34f), 1.5.dp.toPx())
    // Knee & Ankle Folds
    drawLine(inkColor.copy(alpha = 0.5f), Offset(w * 0.38f, h * 0.68f), Offset(w * 0.43f, h * 0.69f), 1.4.dp.toPx())
    drawLine(inkColor.copy(alpha = 0.5f), Offset(w * 0.57f, h * 0.69f), Offset(w * 0.62f, h * 0.68f), 1.4.dp.toPx())
    drawLine(inkColor.copy(alpha = 0.6f), Offset(w * 0.36f, ankleY - 10f), Offset(w * 0.44f, ankleY - 7f), 1.5.dp.toPx())
    drawLine(inkColor.copy(alpha = 0.6f), Offset(w * 0.56f, ankleY - 7f), Offset(w * 0.64f, ankleY - 10f), 1.5.dp.toPx())

    // 2. Angled 3/4 Dress Shoes with Soles & Highlight
    val shoeTop = ankleY - 2f
    // Left Shoe
    val leftShoe = Path().apply {
        moveTo(w * 0.365f, shoeTop)
        lineTo(w * 0.445f, shoeTop)
        cubicTo(w * 0.455f, h * 0.91f, w * 0.37f, h * 0.945f, w * 0.285f, h * 0.935f)
        cubicTo(w * 0.265f, h * 0.92f, w * 0.31f, h * 0.89f, w * 0.365f, shoeTop)
        close()
    }
    drawPath(leftShoe, accMid)
    drawOval(accLight, Offset(w * 0.31f, h * 0.905f), Size(w * 0.08f, h * 0.015f))
    drawPath(leftShoe, inkColor, style = stroke)

    // Right Shoe
    val rightShoe = Path().apply {
        moveTo(w * 0.555f, shoeTop)
        lineTo(w * 0.635f, shoeTop)
        cubicTo(w * 0.69f, h * 0.89f, w * 0.735f, h * 0.92f, w * 0.715f, h * 0.935f)
        cubicTo(w * 0.63f, h * 0.945f, w * 0.545f, h * 0.91f, w * 0.555f, shoeTop)
        close()
    }
    drawPath(rightShoe, accMid)
    drawOval(accLight, Offset(w * 0.61f, h * 0.905f), Size(w * 0.08f, h * 0.015f))
    drawPath(rightShoe, inkColor, style = stroke)
}
fun DrawScope.drawTopAndAccessories(
    style: String,
    topMid: Color,
    topLight: Color,
    topShadow: Color,
    accMid: Color,
    accLight: Color,
    inkColor: Color = Color(0xFF141518)
) {
    val w = size.width
    val h = size.height
    val stroke = Stroke(width = 2.dp.toPx())

    val waistY = when (style) {
        "Kurta Ethnic" -> h * 0.56f
        "Formal Blazer" -> h * 0.50f
        else -> h * 0.455f
    }

    // 1. Unified Shirt / Top Silhouette (Sloped Shoulders + Rolled-Up Sleeves)
    val shirtPath = Path().apply {
        moveTo(w * 0.43f, h * 0.165f)
        // Left Trapezius Slope & Shoulder Curve
        cubicTo(w * 0.34f, h * 0.175f, w * 0.27f, h * 0.195f, w * 0.25f, h * 0.24f)
        lineTo(w * 0.21f, h * 0.345f)
        lineTo(w * 0.28f, h * 0.355f)
        // Left Underarm to Tapered Waist
        lineTo(w * 0.33f, h * 0.265f)
        cubicTo(w * 0.34f, h * 0.34f, w * 0.335f, h * 0.41f, w * 0.345f, waistY)
        lineTo(w * 0.655f, waistY)
        // Right Tapered Waist up to Underarm
        cubicTo(w * 0.665f, h * 0.41f, w * 0.66f, h * 0.34f, w * 0.67f, h * 0.265f)
        lineTo(w * 0.72f, h * 0.355f)
        lineTo(w * 0.79f, h * 0.345f)
        lineTo(w * 0.75f, h * 0.24f)
        // Right Shoulder & Trapezius Slope
        cubicTo(w * 0.73f, h * 0.195f, w * 0.66f, h * 0.175f, w * 0.57f, h * 0.165f)
        lineTo(w * 0.50f, h * 0.215f)
        close()
    }
    drawPath(shirtPath, topMid)

    // Cel-Shaded Right-Side Torso & Sleeve Shadow Band
    val rightShade = Path().apply {
        moveTo(w * 0.57f, h * 0.165f)
        cubicTo(w * 0.73f, h * 0.195f, w * 0.75f, h * 0.24f, w * 0.79f, h * 0.345f)
        lineTo(w * 0.72f, h * 0.355f)
        lineTo(w * 0.67f, h * 0.265f)
        lineTo(w * 0.655f, waistY)
        lineTo(w * 0.58f, waistY)
        lineTo(w * 0.59f, h * 0.22f)
        close()
    }
    drawPath(rightShade, topShadow)
    drawPath(shirtPath, inkColor, style = stroke)

    // Armhole & Elbow Fold Ink Lines
    drawLine(inkColor.copy(alpha = 0.55f), Offset(w * 0.34f, h * 0.20f), Offset(w * 0.33f, h * 0.265f), 1.5.dp.toPx())
    drawLine(inkColor.copy(alpha = 0.55f), Offset(w * 0.66f, h * 0.20f), Offset(w * 0.67f, h * 0.265f), 1.5.dp.toPx())
    drawLine(inkColor.copy(alpha = 0.45f), Offset(w * 0.35f, h * 0.38f), Offset(w * 0.43f, h * 0.40f), 1.3.dp.toPx())
    drawLine(inkColor.copy(alpha = 0.45f), Offset(w * 0.65f, h * 0.38f), Offset(w * 0.57f, h * 0.40f), 1.3.dp.toPx())

    // 2. Rolled-Up Forearm Cuffs (Like Reference Illustration!)
    drawRoundRect(topLight, Offset(w * 0.205f, h * 0.335f), Size(w * 0.08f, h * 0.025f), CornerRadius(6f, 6f))
    drawRoundRect(inkColor, Offset(w * 0.205f, h * 0.335f), Size(w * 0.08f, h * 0.025f), CornerRadius(6f, 6f), style = stroke)

    drawRoundRect(topLight, Offset(w * 0.715f, h * 0.335f), Size(w * 0.08f, h * 0.025f), CornerRadius(6f, 6f))
    drawRoundRect(inkColor, Offset(w * 0.715f, h * 0.335f), Size(w * 0.08f, h * 0.025f), CornerRadius(6f, 6f), style = stroke)

    // 3. Collar, Placket, Lapels or Hoodie Details
    when (style) {
        "Formal Blazer" -> {
            val shirtV = Path().apply {
                moveTo(w * 0.43f, h * 0.165f); lineTo(w * 0.57f, h * 0.165f); lineTo(w * 0.50f, h * 0.33f); close()
            }
            drawPath(shirtV, Color(0xFFF5F6F8))
            drawPath(shirtV, inkColor, style = stroke)
            drawLine(inkColor, Offset(w * 0.40f, h * 0.175f), Offset(w * 0.50f, h * 0.34f), 2.dp.toPx())
            drawLine(inkColor, Offset(w * 0.60f, h * 0.175f), Offset(w * 0.50f, h * 0.34f), 2.dp.toPx())
            drawRect(accMid, Offset(w * 0.56f, h * 0.24f), Size(w * 0.07f, h * 0.024f))
            drawRect(inkColor, Offset(w * 0.56f, h * 0.24f), Size(w * 0.07f, h * 0.024f), style = stroke)
        }
        "Hoodie Street" -> {
            drawOval(topShadow, Offset(w * 0.38f, h * 0.135f), Size(w * 0.24f, h * 0.075f))
            drawOval(inkColor, Offset(w * 0.38f, h * 0.135f), Size(w * 0.24f, h * 0.075f), style = stroke)
            drawRoundRect(topShadow, Offset(w * 0.38f, h * 0.33f), Size(w * 0.24f, h * 0.09f), CornerRadius(12f, 12f))
            drawRoundRect(inkColor, Offset(w * 0.38f, h * 0.33f), Size(w * 0.24f, h * 0.09f), CornerRadius(12f, 12f), style = stroke)
        }
        else -> {
            val leftCollar = Path().apply {
                moveTo(w * 0.43f, h * 0.165f); lineTo(w * 0.50f, h * 0.215f); lineTo(w * 0.44f, h * 0.235f); close()
            }
            val rightCollar = Path().apply {
                moveTo(w * 0.57f, h * 0.165f); lineTo(w * 0.50f, h * 0.215f); lineTo(w * 0.56f, h * 0.235f); close()
            }
            drawPath(leftCollar, topLight); drawPath(leftCollar, inkColor, style = stroke)
            drawPath(rightCollar, topLight); drawPath(rightCollar, inkColor, style = stroke)
            drawLine(inkColor, Offset(w * 0.50f, h * 0.215f), Offset(w * 0.50f, waistY - 4f), 1.6.dp.toPx())
            listOf(0.26f, 0.31f, 0.36f, 0.41f).forEach { by ->
                if (h * by < waistY - 8f) drawCircle(inkColor, 1.8.dp.toPx(), Offset(w * 0.50f, h * by))
            }
        }
    }

    // 4. Belt with Silver Buckle & Loops (14.6% Accent)
    if (style != "Kurta Ethnic" && style != "Hoodie Street") {
        drawRoundRect(accMid, Offset(w * 0.345f, waistY - 4f), Size(w * 0.31f, 11f), CornerRadius(3f, 3f))
        drawRoundRect(inkColor, Offset(w * 0.345f, waistY - 4f), Size(w * 0.31f, 11f), CornerRadius(3f, 3f), style = stroke)
        drawRoundRect(Color(0xFFE5E7EB), Offset(w * 0.475f, waistY - 5f), Size(w * 0.05f, 13f), CornerRadius(2f, 2f))
        drawRoundRect(inkColor, Offset(w * 0.475f, waistY - 5f), Size(w * 0.05f, 13f), CornerRadius(2f, 2f), style = stroke)
    }

    // 5. Wristwatch on Exposed Right Wrist (14.6% Accent)
    drawRoundRect(accMid, Offset(w * 0.733f, h * 0.432f), Size(w * 0.054f, h * 0.022f), CornerRadius(4f, 4f))
    drawRoundRect(inkColor, Offset(w * 0.733f, h * 0.432f), Size(w * 0.054f, h * 0.022f), CornerRadius(4f, 4f), style = stroke)
    drawCircle(Color(0xFFF3F4F6), 3.8.dp.toPx(), Offset(w * 0.76f, h * 0.443f))
    drawCircle(inkColor, 3.8.dp.toPx(), Offset(w * 0.76f, h * 0.443f), style = stroke)
}
