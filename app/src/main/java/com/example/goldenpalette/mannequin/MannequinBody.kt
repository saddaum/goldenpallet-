package com.example.goldenpalette.mannequin

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

fun DrawScope.drawMannequinBase(
    inkColor: Color = Color(0xFF141518),
    skinBase: Color = Color(0xFFE5B898),
    skinShadow: Color = Color(0xFFC5916E)
) {
    val w = size.width
    val h = size.height
    val stroke = Stroke(width = 2.dp.toPx())

    // 1. Ground Contact Shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.42f),
        topLeft = Offset(w * 0.25f, h * 0.925f),
        size = Size(w * 0.50f, h * 0.045f)
    )

    // 2. V-Tapered Neck & Collarbone Shadow
    val neckPath = Path().apply {
        moveTo(w * 0.44f, h * 0.115f)
        lineTo(w * 0.56f, h * 0.115f)
        lineTo(w * 0.575f, h * 0.175f)
        lineTo(w * 0.50f, h * 0.215f)
        lineTo(w * 0.425f, h * 0.175f)
        close()
    }
    drawPath(neckPath, skinBase)
    // Chin Shadow under Jaw
    val chinShadow = Path().apply {
        moveTo(w * 0.44f, h * 0.125f)
        quadraticBezierTo(w * 0.50f, h * 0.155f, w * 0.56f, h * 0.125f)
        lineTo(w * 0.56f, h * 0.145f)
        quadraticBezierTo(w * 0.50f, h * 0.175f, w * 0.44f, h * 0.145f)
        close()
    }
    drawPath(chinShadow, skinShadow)
    drawPath(neckPath, inkColor, style = stroke)

    // 3. Sculpted Faceless Head (Jawline + Cranium)
    val headPath = Path().apply {
        moveTo(w * 0.43f, h * 0.065f)
        cubicTo(w * 0.43f, h * 0.015f, w * 0.57f, h * 0.015f, w * 0.57f, h * 0.065f)
        cubicTo(w * 0.57f, h * 0.105f, w * 0.535f, h * 0.135f, w * 0.50f, h * 0.138f)
        cubicTo(w * 0.465f, h * 0.135f, w * 0.43f, h * 0.105f, w * 0.43f, h * 0.065f)
        close()
    }
    drawPath(headPath, skinBase)
    // Right-Side Jaw/Temple Cel-Shade
    val headShade = Path().apply {
        moveTo(w * 0.525f, h * 0.025f)
        cubicTo(w * 0.565f, h * 0.035f, w * 0.57f, h * 0.10f, w * 0.50f, h * 0.138f)
        cubicTo(w * 0.535f, h * 0.115f, w * 0.545f, h * 0.065f, w * 0.525f, h * 0.025f)
        close()
    }
    drawPath(headShade, skinShadow)
    drawPath(headPath, inkColor, style = stroke)

    // 4. Left & Right Forearms + Hands (For Rolled-Up Sleeves)
    // Left Forearm & Hand
    val leftArm = Path().apply {
        moveTo(w * 0.215f, h * 0.345f)
        lineTo(w * 0.275f, h * 0.350f)
        lineTo(w * 0.260f, h * 0.455f)
        // Hand + Thumb
        cubicTo(w * 0.275f, h * 0.475f, w * 0.265f, h * 0.515f, w * 0.240f, h * 0.520f)
        cubicTo(w * 0.215f, h * 0.515f, w * 0.205f, h * 0.485f, w * 0.215f, h * 0.455f)
        close()
    }
    drawPath(leftArm, skinBase)
    drawPath(leftArm, inkColor, style = stroke)

    // Right Forearm & Hand
    val rightArm = Path().apply {
        moveTo(w * 0.725f, h * 0.350f)
        lineTo(w * 0.785f, h * 0.345f)
        lineTo(w * 0.785f, h * 0.455f)
        cubicTo(w * 0.795f, h * 0.485f, w * 0.785f, h * 0.515f, w * 0.760f, h * 0.520f)
        cubicTo(w * 0.735f, h * 0.515f, w * 0.725f, h * 0.475f, w * 0.740f, h * 0.455f)
        close()
    }
    drawPath(rightArm, skinBase)
    drawPath(rightArm, inkColor, style = stroke)
}
