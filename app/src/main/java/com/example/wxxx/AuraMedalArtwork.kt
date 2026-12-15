package com.example.wxxx

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 动态流光勋章标识统一外框壳（外层投影/白环 + 内环渐变边框 + 45° 双道扫光 + 锁章）。
 * 各勋章内部绘制已拆分为独立单勋章渲染器，避免单方法字节码过大触发 VerifyError。
 */
@Composable
internal fun AuraDynamicMedalBadge(
    medalId: String,
    size: Dp,
    sheenProgressProvider: () -> Float,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(size * 0.28f),
    outerBorderWidth: Dp = 0.dp,
    outerBorderColor: Color = Color.Transparent,
    outerShadowElevation: Dp = 0.dp,
    isUnlocked: Boolean = true,
    boxLidOpenProgress: Float = 0f
) {
    val isMysteryBox = medalId == "mystery_box"
    val latestUnlocked by rememberUpdatedState(isUnlocked)

    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .then(
                    if (outerShadowElevation > 0.dp) {
                        Modifier.shadow(
                            elevation = outerShadowElevation,
                            shape = shape,
                            clip = false,
                            ambientColor = Color.Black.copy(alpha = 0.35f),
                            spotColor = Color.Black.copy(alpha = 0.45f)
                        )
                    } else {
                        Modifier
                    }
                )
                .then(
                    if (outerBorderWidth > 0.dp) {
                        Modifier.border(outerBorderWidth, outerBorderColor, shape)
                    } else {
                        Modifier
                    }
                )
                .clip(shape)
        ) {
            when (medalId) {
                "developer" -> DeveloperMedalArtwork()
                "open_source_pioneer" -> OpenSourcePioneerMedalArtwork(size = size)
                "thanksgiving_2026" -> Thanksgiving2026MedalArtwork()
                "christmas_eve_2026" -> ChristmasEve2026MedalArtwork()
                "christmas_2026" -> Christmas2026MedalArtwork()
                "new_years_eve_2026" -> NewYearsEve2026MedalArtwork()
                "new_years_day_2027" -> NewYearsDay2027MedalArtwork()
                "year_2026" -> Year2026MedalArtwork()
                "year_2027" -> Year2027MedalArtwork()
                "mystery_box" -> MysteryBoxMedalArtwork(boxLidOpenProgress = boxLidOpenProgress)
                "blind_box_1" -> BlindBoxGeminiMedalArtwork(size = size)
                "blind_box_2" -> BlindBoxAntigravityMedalArtwork(size = size)
                "blind_box_3" -> BlindBoxAndroidStudioMedalArtwork()
                else -> OpenSourcePioneerMedalArtwork(size = size)
            }

            MedalShellOverlay(
                medalId = medalId,
                size = size,
                outerBorderWidth = outerBorderWidth,
                isMysteryBox = isMysteryBox,
                isUnlockedProvider = { latestUnlocked },
                sheenProgressProvider = sheenProgressProvider
            )
        }

        if (!latestUnlocked && !isMysteryBox) {
            MedalLockedPadlockOverlay()
        }
    }
}

@Composable
private fun MedalShellOverlay(
    medalId: String,
    size: Dp,
    outerBorderWidth: Dp,
    isMysteryBox: Boolean,
    isUnlockedProvider: () -> Boolean,
    sheenProgressProvider: () -> Float
) {
    val drawInnerBorder = outerBorderWidth <= 0.dp
    Spacer(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                if (this.size.width <= 0f || this.size.height <= 0f) {
                    return@drawWithCache onDrawBehind {}
                }
                val w = this.size.width
                val h = this.size.height
                val badgeCenter = Offset(w * 0.5f, h * 0.5f)
                val cornerRadiusPx = (size * 0.28f).toPx()
                val borderStrokePx = 1.dp.toPx()
                val halfStrokePx = borderStrokePx * 0.5f
                val borderStroke = Stroke(width = borderStrokePx)
                val borderCorner = CornerRadius(
                    (cornerRadiusPx - halfStrokePx).coerceAtLeast(0f),
                    (cornerRadiusPx - halfStrokePx).coerceAtLeast(0f)
                )
                val borderTopLeft = Offset(halfStrokePx, halfStrokePx)
                val borderSize = Size(
                    (w - borderStrokePx).coerceAtLeast(0f),
                    (h - borderStrokePx).coerceAtLeast(0f)
                )
                val borderBrush = Brush.linearGradient(
                    colors = resolveMedalInnerBorderColors(medalId),
                    start = Offset.Zero,
                    end = Offset(w, h)
                )

                val halfDiag = w * 0.70710677f
                val bandThickness = (w * 0.78f).coerceAtLeast(1f)
                val startTop = -halfDiag - bandThickness
                val totalTravel = halfDiag * 2f + bandThickness
                val sheenRectTopLeft = Offset(-halfDiag * 1.5f, 0f)
                val sheenRectSize = Size(halfDiag * 3f, bandThickness)
                val cachedDiagonalSheenBrush = Brush.verticalGradient(
                    0.00f to Color.Transparent,
                    0.16f to Color.Transparent,
                    0.35f to Color.White.copy(alpha = 0.64f),
                    0.50f to Color.White.copy(alpha = 0.10f),
                    0.63f to Color.White.copy(alpha = 0.36f),
                    0.80f to Color.Transparent,
                    1.00f to Color.Transparent,
                    startY = 0f,
                    endY = bandThickness
                )
                val lockedScrimColor = Color(0xFF0B1020).copy(alpha = 0.56f)

                onDrawBehind {
                    if (!isUnlockedProvider() && !isMysteryBox) {
                        drawRect(color = lockedScrimColor)
                    } else {
                        val progress = sheenProgressProvider().coerceIn(0f, 1f)
                        if (progress > 0f && progress < 1f) {
                            withTransform({
                                rotate(degrees = -45f, pivot = badgeCenter)
                                translate(
                                    left = badgeCenter.x,
                                    top = badgeCenter.y + startTop + totalTravel * progress
                                )
                            }) {
                                drawRect(
                                    brush = cachedDiagonalSheenBrush,
                                    topLeft = sheenRectTopLeft,
                                    size = sheenRectSize
                                )
                            }
                        }
                    }

                    if (drawInnerBorder) {
                        drawRoundRect(
                            brush = borderBrush,
                            topLeft = borderTopLeft,
                            size = borderSize,
                            cornerRadius = borderCorner,
                            style = borderStroke
                        )
                    }
                }
            }
    )
}

@Composable
private fun MedalLockedPadlockOverlay() {
    Spacer(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                if (this.size.width <= 0f || this.size.height <= 0f) {
                    return@drawWithCache onDrawBehind {}
                }
                val w = this.size.width
                val h = this.size.height
                val lockRadius = w * 0.14f
                val lockCenter = Offset(w * 0.82f, h * 0.82f)
                val lockShadowCenter = Offset(lockCenter.x, lockCenter.y + h * 0.012f)
                val lockShadowColor = Color.Black.copy(alpha = 0.38f)
                val lockFrostedFill = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1E293B).copy(alpha = 0.90f),
                        Color(0xFF0B1020).copy(alpha = 0.94f)
                    ),
                    center = Offset(
                        lockCenter.x - lockRadius * 0.25f,
                        lockCenter.y - lockRadius * 0.30f
                    ),
                    radius = (lockRadius * 1.4f).coerceAtLeast(1f)
                )
                val lockBorderWidthPx = 1.5.dp.toPx()
                val lockBorderStroke = Stroke(width = lockBorderWidthPx)
                val lockBorderColor = Color.White.copy(alpha = 0.42f)
                val lockBorderRadius = (lockRadius - lockBorderWidthPx * 0.5f).coerceAtLeast(0f)

                val bodyW = lockRadius * 0.86f
                val bodyH = lockRadius * 0.64f
                val bodyTopLeft = Offset(
                    lockCenter.x - bodyW * 0.5f,
                    lockCenter.y - lockRadius * 0.04f
                )
                val bodySize = Size(bodyW, bodyH)
                val bodyCorner = CornerRadius(lockRadius * 0.16f, lockRadius * 0.16f)

                val shackleHalfW = lockRadius * 0.24f
                val shackleBottomY = bodyTopLeft.y + lockRadius * 0.06f
                val shackleArchRadius = shackleHalfW
                val shacklePath = Path().apply {
                    moveTo(lockCenter.x - shackleHalfW, shackleBottomY)
                    lineTo(lockCenter.x - shackleHalfW, bodyTopLeft.y - shackleArchRadius * 0.45f)
                    arcTo(
                        rect = Rect(
                            lockCenter.x - shackleArchRadius,
                            bodyTopLeft.y - shackleArchRadius * 1.45f,
                            lockCenter.x + shackleArchRadius,
                            bodyTopLeft.y + shackleArchRadius * 0.55f
                        ),
                        startAngleDegrees = 180f,
                        sweepAngleDegrees = 180f,
                        forceMoveTo = false
                    )
                    lineTo(lockCenter.x + shackleHalfW, shackleBottomY)
                }
                val shackleStroke = Stroke(
                    width = (lockRadius * 0.16f).coerceAtLeast(1.5f),
                    cap = StrokeCap.Round
                )

                onDrawBehind {
                    drawCircle(color = lockShadowColor, radius = lockRadius, center = lockShadowCenter)
                    drawCircle(brush = lockFrostedFill, radius = lockRadius, center = lockCenter)
                    drawCircle(
                        color = lockBorderColor,
                        radius = lockBorderRadius,
                        center = lockCenter,
                        style = lockBorderStroke
                    )
                    drawPath(path = shacklePath, color = Color.White, style = shackleStroke)
                    drawRoundRect(
                        color = Color.White,
                        topLeft = bodyTopLeft,
                        size = bodySize,
                        cornerRadius = bodyCorner
                    )
                }
            }
    )
}

internal fun resolveMedalInnerBorderColors(medalId: String): List<Color> = when (medalId) {
    "developer" -> listOf(
        Color(0xFF38BDF8).copy(alpha = 0.45f),
        Color(0xFF10B981).copy(alpha = 0.26f),
        Color.White.copy(alpha = 0.16f)
    )
    "thanksgiving_2026" -> listOf(
        Color(0xFFFFE082).copy(alpha = 0.55f),
        Color(0xFFFF8F00).copy(alpha = 0.36f),
        Color.White.copy(alpha = 0.18f)
    )
    "christmas_eve_2026" -> listOf(
        Color(0xFFBAE6FD).copy(alpha = 0.58f),
        Color(0xFF38BDF8).copy(alpha = 0.36f),
        Color.White.copy(alpha = 0.20f)
    )
    "christmas_2026" -> listOf(
        Color(0xFFFDE047).copy(alpha = 0.58f),
        Color(0xFFF59E0B).copy(alpha = 0.36f),
        Color.White.copy(alpha = 0.20f)
    )
    "new_years_eve_2026" -> listOf(
        Color(0xFFFDE68A),
        Color(0xFFA78BFA),
        Color(0xFFF59E0B)
    )
    "new_years_day_2027" -> listOf(
        Color(0xFFFEF08A),
        Color(0xFFFB7185),
        Color(0xFFF59E0B)
    )
    "year_2026" -> listOf(
        Color(0xFFFDE68A),
        Color(0xFFF59E0B),
        Color(0xFFFB7185)
    )
    "year_2027" -> listOf(
        Color(0xFF38BDF8),
        Color(0xFFC084FC),
        Color(0xFFF472B6)
    )
    "mystery_box" -> listOf(
        Color(0xFFA78BFA).copy(alpha = 0.50f),
        Color(0xFF38BDF8).copy(alpha = 0.34f),
        Color.White.copy(alpha = 0.18f)
    )
    "blind_box_1" -> listOf(
        Color(0xFF4285F4).copy(alpha = 0.52f),
        Color(0xFF9B72CB).copy(alpha = 0.36f),
        Color(0xFFD96570).copy(alpha = 0.24f)
    )
    "blind_box_2" -> listOf(
        Color(0xFF38BDF8).copy(alpha = 0.52f),
        Color(0xFF818CF8).copy(alpha = 0.34f),
        Color.White.copy(alpha = 0.18f)
    )
    "blind_box_3" -> listOf(
        Color(0xFF3DDC84).copy(alpha = 0.55f),
        Color(0xFF4285F4).copy(alpha = 0.36f),
        Color.White.copy(alpha = 0.20f)
    )
    else -> listOf(
        Color.White.copy(alpha = 0.30f),
        Color(0xFF8B949E).copy(alpha = 0.18f),
        Color.White.copy(alpha = 0.08f)
    )
}

private fun Path.addFourPointStar(cx: Float, cy: Float, outerR: Float, innerR: Float) {
    moveTo(cx, cy - outerR)
    lineTo(cx + innerR, cy - innerR)
    lineTo(cx + outerR, cy)
    lineTo(cx + innerR, cy + innerR)
    lineTo(cx, cy + outerR)
    lineTo(cx - innerR, cy + innerR)
    lineTo(cx - outerR, cy)
    lineTo(cx - innerR, cy - innerR)
    close()
}

private fun Path.addFivePointStar(cx: Float, cy: Float, outerR: Float, innerR: Float) {
    for (i in 0 until 10) {
        val angleRad = (-90.0 + i * 36.0) * PI / 180.0
        val r = if (i % 2 == 0) outerR else innerR
        val x = cx + (cos(angleRad) * r).toFloat()
        val y = cy + (sin(angleRad) * r).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private fun Path.addOrbitalArcs(
    center: Offset,
    r1: Float,
    r2: Float,
    startDeg1: Float,
    sweepDeg1: Float,
    startDeg2: Float,
    sweepDeg2: Float
) {
    addArc(
        oval = Rect(center.x - r1, center.y - r1, center.x + r1, center.y + r1),
        startAngleDegrees = startDeg1,
        sweepAngleDegrees = sweepDeg1
    )
    addArc(
        oval = Rect(center.x - r1, center.y - r1, center.x + r1, center.y + r1),
        startAngleDegrees = startDeg1 + 180f,
        sweepAngleDegrees = sweepDeg1
    )
    addArc(
        oval = Rect(center.x - r2, center.y - r2, center.x + r2, center.y + r2),
        startAngleDegrees = startDeg2,
        sweepAngleDegrees = sweepDeg2
    )
    addArc(
        oval = Rect(center.x - r2, center.y - r2, center.x + r2, center.y + r2),
        startAngleDegrees = startDeg2 + 180f,
        sweepAngleDegrees = sweepDeg2
    )
}

private fun createBlindBoxTopGlowBrush(w: Float, h: Float): Brush = Brush.radialGradient(
    colors = listOf(Color.White.copy(alpha = 0.26f), Color.Transparent),
    center = Offset(w * 0.5f, h * 0.14f),
    radius = (w * 0.48f).coerceAtLeast(1f)
)

private fun createBlindBoxSparklePath(w: Float, h: Float): Path = Path().apply {
    addFourPointStar(w * 0.20f, h * 0.24f, w * 0.048f, w * 0.015f)
    addFourPointStar(w * 0.80f, h * 0.22f, w * 0.056f, w * 0.018f)
    addFourPointStar(w * 0.77f, h * 0.76f, w * 0.040f, w * 0.012f)
}

/**
 * 1. 开发者（`developer` / `0000`）：极光星芒 + 微倾 -5° 3D 终端模切贴纸
 */
@Composable
private fun DeveloperMedalArtwork() {
    Spacer(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                if (this.size.width <= 0f || this.size.height <= 0f) {
                    return@drawWithCache onDrawBehind {}
                }
                val w = size.width
                val h = size.height
                val badgeCenter = Offset(w * 0.5f, h * 0.5f)
                val bgBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFF38BDF8), Color(0xFF6366F1), Color(0xFF1E1B4B)),
                    center = Offset(w * 0.5f, h * 0.38f),
                    radius = (w * 0.72f).coerceAtLeast(1f)
                )
                val topGlowBrush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.14f),
                    radius = (w * 0.48f).coerceAtLeast(1f)
                )
                val sparklePath = Path().apply {
                    addFourPointStar(w * 0.20f, h * 0.24f, w * 0.048f, w * 0.015f)
                    addFourPointStar(w * 0.80f, h * 0.22f, w * 0.056f, w * 0.018f)
                    addFourPointStar(w * 0.77f, h * 0.76f, w * 0.040f, w * 0.012f)
                }
                val sparkleColor = Color.White.copy(alpha = 0.75f)

                val cardW = w * 0.62f
                val cardH = h * 0.46f
                val cardLeft = (w - cardW) * 0.5f
                val cardTop = (h - cardH) * 0.5f
                val cardRadius = w * 0.11f
                val outlineW = w * 0.068f
                val halfOutline = outlineW * 0.5f
                val cardTopLeft = Offset(cardLeft, cardTop)
                val cardSize = Size(cardW, cardH)
                val cardCorner = CornerRadius(cardRadius, cardRadius)
                val shadowTopLeft = Offset(cardLeft - halfOutline, cardTop - halfOutline + h * 0.035f)
                val shadowSize = Size(cardW + outlineW, cardH + outlineW)
                val shadowCorner = CornerRadius(cardRadius + halfOutline, cardRadius + halfOutline)
                val shadowColor = Color.Black.copy(alpha = 0.36f)
                val outlineStroke = Stroke(width = outlineW, join = StrokeJoin.Round)
                val cardFillBrush = Brush.linearGradient(
                    colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B)),
                    start = Offset(cardLeft, cardTop),
                    end = Offset(cardLeft + cardW, cardTop + cardH)
                )

                val inset = (w * 0.010f).coerceAtLeast(1f)
                val topR = (cardRadius - inset).coerceAtLeast(1f)
                val innerHighlightPath = Path().apply {
                    moveTo(cardLeft + inset, cardTop + inset + topR)
                    quadraticTo(cardLeft + inset, cardTop + inset, cardLeft + inset + topR, cardTop + inset)
                    lineTo(cardLeft + cardW - inset - topR, cardTop + inset)
                    quadraticTo(cardLeft + cardW - inset, cardTop + inset, cardLeft + cardW - inset, cardTop + inset + topR)
                }
                val innerHighlightStroke = Stroke(width = (w * 0.012f).coerceAtLeast(1f), cap = StrokeCap.Round)
                val innerHighlightColor = Color.White.copy(alpha = 0.22f)

                val dotY = cardTop + cardH * 0.20f
                val dotRadius = w * 0.022f
                val dot1 = Offset(cardLeft + cardW * 0.15f, dotY)
                val dot2 = Offset(cardLeft + cardW * 0.25f, dotY)
                val dot3 = Offset(cardLeft + cardW * 0.35f, dotY)
                val dotRed = Color(0xFFFB7185)
                val dotAmber = Color(0xFFFBBF24)
                val dotGreen = Color(0xFF34D399)

                val codeCy = cardTop + cardH * 0.59f
                val arrowW = cardW * 0.145f
                val arrowH = cardH * 0.19f
                val codePath = Path().apply {
                    moveTo(cardLeft + cardW * 0.35f, codeCy - arrowH)
                    lineTo(cardLeft + cardW * 0.35f - arrowW, codeCy)
                    lineTo(cardLeft + cardW * 0.35f, codeCy + arrowH)
                    moveTo(cardLeft + cardW * 0.65f, codeCy - arrowH)
                    lineTo(cardLeft + cardW * 0.65f + arrowW, codeCy)
                    lineTo(cardLeft + cardW * 0.65f, codeCy + arrowH)
                    moveTo(cardLeft + cardW * 0.545f, codeCy - arrowH * 1.24f)
                    lineTo(cardLeft + cardW * 0.455f, codeCy + arrowH * 1.24f)
                }
                val dy = h * 0.018f
                val codeShadowPath = Path().apply { addPath(codePath, Offset(0f, dy)) }
                val codeStroke = Stroke(
                    width = (w * 0.055f).coerceAtLeast(1.5f),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
                val codeShadowColor = Color.Black.copy(alpha = 0.45f)
                val codeBrush = Brush.linearGradient(
                    colors = listOf(Color(0xFF22D3EE), Color(0xFF34D399)),
                    start = Offset(cardLeft + cardW * 0.18f, codeCy - arrowH),
                    end = Offset(cardLeft + cardW * 0.82f, codeCy + arrowH)
                )

                onDrawBehind {
                    drawRect(brush = bgBrush)
                    drawRect(brush = topGlowBrush)
                    drawPath(path = sparklePath, color = sparkleColor)
                    withTransform({ rotate(degrees = -5f, pivot = badgeCenter) }) {
                        drawRoundRect(color = shadowColor, topLeft = shadowTopLeft, size = shadowSize, cornerRadius = shadowCorner)
                        drawRoundRect(color = Color.White, topLeft = cardTopLeft, size = cardSize, cornerRadius = cardCorner, style = outlineStroke)
                        drawRoundRect(brush = cardFillBrush, topLeft = cardTopLeft, size = cardSize, cornerRadius = cardCorner)
                        drawPath(path = innerHighlightPath, color = innerHighlightColor, style = innerHighlightStroke)
                        drawCircle(color = dotRed, radius = dotRadius, center = dot1)
                        drawCircle(color = dotAmber, radius = dotRadius, center = dot2)
                        drawCircle(color = dotGreen, radius = dotRadius, center = dot3)
                        drawPath(path = codeShadowPath, color = codeShadowColor, style = codeStroke)
                        drawPath(path = codePath, brush = codeBrush, style = codeStroke)
                    }
                }
            }
    )
}

/**
 * 2. 开源先锋（`open_source_pioneer` / `0001`）：海洋波纹 + 纯白模切圆环 + 午夜靛蓝圆芯 + 荣耀金星
 */
@Composable
private fun OpenSourcePioneerMedalArtwork(size: Dp) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                if (this.size.width <= 0f || this.size.height <= 0f) {
                    return@drawWithCache onDrawWithContent { drawContent() }
                }
                val w = this.size.width
                val h = this.size.height
                val badgeCenter = Offset(w * 0.5f, h * 0.5f)
                val bgBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFF7DD3FC), Color(0xFF2563EB), Color(0xFF0F296D)),
                    center = Offset(w * 0.5f, h * 0.36f),
                    radius = (w * 0.74f).coerceAtLeast(1f)
                )
                val ripplePath = Path().apply {
                    addOrbitalArcs(badgeCenter, w * 0.39f, w * 0.445f, -155f, 110f, -135f, 70f)
                }
                val rippleStroke = Stroke(width = (w * 0.012f).coerceAtLeast(1f), cap = StrokeCap.Round)
                val rippleColor = Color.White.copy(alpha = 0.20f)
                val bubble1 = Offset(w * 0.18f, h * 0.27f)
                val bubble2 = Offset(w * 0.14f, h * 0.62f)
                val bubble3 = Offset(w * 0.82f, h * 0.68f)
                val bubble4 = Offset(w * 0.30f, h * 0.17f)
                val bubbleColor1 = Color.White.copy(alpha = 0.32f)
                val bubbleColor2 = Color.White.copy(alpha = 0.24f)
                val bubbleR1 = w * 0.024f
                val bubbleR2 = w * 0.017f
                val bubbleR3 = w * 0.026f
                val bubbleR4 = w * 0.014f

                val outerRadius = w * 0.33f
                val coreRadius = w * 0.285f
                val shadowCenter = Offset(badgeCenter.x, badgeCenter.y + h * 0.032f)
                val shadowColor = Color.Black.copy(alpha = 0.32f)
                val coreBrush = Brush.linearGradient(
                    colors = listOf(Color(0xFF1E1B4B), Color(0xFF090D16)),
                    start = Offset(w * 0.30f, h * 0.24f),
                    end = Offset(w * 0.70f, h * 0.76f)
                )
                val specR = w * 0.262f
                val coreSpecPath = Path().apply {
                    addArc(
                        oval = Rect(badgeCenter.x - specR, badgeCenter.y - specR, badgeCenter.x + specR, badgeCenter.y + specR),
                        startAngleDegrees = -162f,
                        sweepAngleDegrees = 144f
                    )
                }
                val coreSpecBrush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.28f), Color.Transparent),
                    startY = badgeCenter.y - w * 0.27f,
                    endY = badgeCenter.y
                )
                val coreSpecStroke = Stroke(width = (w * 0.016f).coerceAtLeast(1f), cap = StrokeCap.Round)

                val starCenter = badgeCenter + Offset(w * 0.24f, -h * 0.22f)
                val starOuterR = w * 0.095f
                val starPath = Path().apply { addFivePointStar(starCenter.x, starCenter.y, starOuterR, w * 0.044f) }
                val starOutlineStroke = Stroke(width = (w * 0.036f).coerceAtLeast(1.5f), join = StrokeJoin.Round)
                val starBrush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFDE047), Color(0xFFF59E0B)),
                    start = Offset(starCenter.x, starCenter.y - starOuterR),
                    end = Offset(starCenter.x, starCenter.y + starOuterR)
                )

                onDrawWithContent {
                    drawRect(brush = bgBrush)
                    drawPath(path = ripplePath, color = rippleColor, style = rippleStroke)
                    drawCircle(color = bubbleColor1, radius = bubbleR1, center = bubble1)
                    drawCircle(color = bubbleColor2, radius = bubbleR2, center = bubble2)
                    drawCircle(color = bubbleColor1, radius = bubbleR3, center = bubble3)
                    drawCircle(color = bubbleColor2, radius = bubbleR4, center = bubble4)
                    drawCircle(color = shadowColor, radius = outerRadius, center = shadowCenter)
                    drawCircle(color = Color.White, radius = outerRadius, center = badgeCenter)
                    drawCircle(brush = coreBrush, radius = coreRadius, center = badgeCenter)
                    drawPath(path = coreSpecPath, brush = coreSpecBrush, style = coreSpecStroke)
                    drawContent()
                    drawPath(path = starPath, color = Color.White, style = starOutlineStroke)
                    drawPath(path = starPath, brush = starBrush)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_particle_github),
            contentDescription = null,
            colorFilter = ColorFilter.tint(Color(0xFF060913).copy(alpha = 0.65f)),
            modifier = Modifier
                .offset(y = size * 0.018f)
                .size(size * 0.48f)
        )
        Image(
            painter = painterResource(id = R.drawable.ic_particle_github),
            contentDescription = null,
            colorFilter = ColorFilter.tint(Color.White),
            modifier = Modifier.size(size * 0.48f)
        )
    }
}

/**
 * 3. 感恩节2026（`thanksgiving_2026` / `1126`）：暖琥珀光弧 + 微倾 -8° 秋日金枫叶 3D 模切贴纸 + 右上暖金星芒
 */
@Composable
private fun Thanksgiving2026MedalArtwork() {
    Spacer(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                if (this.size.width <= 0f || this.size.height <= 0f) {
                    return@drawWithCache onDrawBehind {}
                }
                val w = size.width
                val h = size.height
                val badgeCenter = Offset(w * 0.5f, h * 0.5f)
                val bgBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFB74D), Color(0xFFE65100), Color(0xFF8D2800)),
                    center = Offset(w * 0.5f, h * 0.38f),
                    radius = (w * 0.74f).coerceAtLeast(1f)
                )
                val orbitPath = Path().apply {
                    addOrbitalArcs(badgeCenter, w * 0.39f, w * 0.445f, -152f, 104f, -130f, 66f)
                }
                val orbitStroke = Stroke(width = (w * 0.012f).coerceAtLeast(1f), cap = StrokeCap.Round)
                val orbitColor = Color(0xFFFFF3E0).copy(alpha = 0.24f)
                val sparklePath = Path().apply {
                    addFourPointStar(w * 0.19f, h * 0.24f, w * 0.046f, w * 0.014f)
                    addFourPointStar(w * 0.21f, h * 0.75f, w * 0.038f, w * 0.012f)
                    addFourPointStar(w * 0.79f, h * 0.72f, w * 0.044f, w * 0.013f)
                }
                val sparkleColor = Color(0xFFFFF8E1).copy(alpha = 0.80f)

                val cx = badgeCenter.x
                val cy = badgeCenter.y + h * 0.02f
                val s = w * 0.295f
                val maplePath = Path().apply {
                    moveTo(cx, cy - 0.98f * s)
                    lineTo(cx + 0.18f * s, cy - 0.56f * s)
                    lineTo(cx + 0.44f * s, cy - 0.66f * s)
                    lineTo(cx + 0.36f * s, cy - 0.34f * s)
                    lineTo(cx + 0.88f * s, cy - 0.36f * s)
                    lineTo(cx + 0.66f * s, cy - 0.10f * s)
                    lineTo(cx + 0.84f * s, cy + 0.10f * s)
                    lineTo(cx + 0.42f * s, cy + 0.18f * s)
                    lineTo(cx + 0.54f * s, cy + 0.44f * s)
                    lineTo(cx + 0.16f * s, cy + 0.38f * s)
                    lineTo(cx + 0.055f * s, cy + 0.44f * s)
                    lineTo(cx + 0.065f * s, cy + 0.88f * s)
                    lineTo(cx - 0.065f * s, cy + 0.88f * s)
                    lineTo(cx - 0.055f * s, cy + 0.44f * s)
                    lineTo(cx - 0.16f * s, cy + 0.38f * s)
                    lineTo(cx - 0.54f * s, cy + 0.44f * s)
                    lineTo(cx - 0.42f * s, cy + 0.18f * s)
                    lineTo(cx - 0.84f * s, cy + 0.10f * s)
                    lineTo(cx - 0.66f * s, cy - 0.10f * s)
                    lineTo(cx - 0.88f * s, cy - 0.36f * s)
                    lineTo(cx - 0.36f * s, cy - 0.34f * s)
                    lineTo(cx - 0.44f * s, cy - 0.66f * s)
                    lineTo(cx - 0.18f * s, cy - 0.56f * s)
                    close()
                }
                val mapleShadowPath = Path().apply { addPath(maplePath, Offset(0f, h * 0.032f)) }
                val shadowColor = Color.Black.copy(alpha = 0.34f)
                val outlineStroke = Stroke(width = (w * 0.064f).coerceAtLeast(2f), join = StrokeJoin.Round, cap = StrokeCap.Round)
                val mapleBrush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFE082), Color(0xFFFF8F00), Color(0xFFD84315)),
                    start = Offset(badgeCenter.x - w * 0.22f, badgeCenter.y - h * 0.26f),
                    end = Offset(badgeCenter.x + w * 0.22f, badgeCenter.y + h * 0.28f)
                )
                val veinPath = Path().apply {
                    moveTo(cx, cy + 0.42f * s)
                    lineTo(cx, cy - 0.72f * s)
                    moveTo(cx, cy + 0.16f * s)
                    lineTo(cx + 0.58f * s, cy - 0.20f * s)
                    moveTo(cx, cy + 0.16f * s)
                    lineTo(cx - 0.58f * s, cy - 0.20f * s)
                    moveTo(cx, cy + 0.30f * s)
                    lineTo(cx + 0.34f * s, cy + 0.28f * s)
                    moveTo(cx, cy + 0.30f * s)
                    lineTo(cx - 0.34f * s, cy + 0.28f * s)
                }
                val veinStroke = Stroke(width = (w * 0.018f).coerceAtLeast(1f), cap = StrokeCap.Round, join = StrokeJoin.Round)
                val veinColor = Color(0xFFFFF8E1).copy(alpha = 0.85f)

                val starCenter = badgeCenter + Offset(w * 0.24f, -h * 0.22f)
                val starOuterR = w * 0.095f
                val badgeStarPath = Path().apply { addFourPointStar(starCenter.x, starCenter.y, starOuterR, w * 0.036f) }
                val badgeStarOutlineStroke = Stroke(width = (w * 0.036f).coerceAtLeast(1.5f), join = StrokeJoin.Round)
                val badgeStarBrush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFF59D), Color(0xFFFFB300)),
                    start = Offset(starCenter.x, starCenter.y - starOuterR),
                    end = Offset(starCenter.x, starCenter.y + starOuterR)
                )

                onDrawBehind {
                    drawRect(brush = bgBrush)
                    drawPath(path = orbitPath, color = orbitColor, style = orbitStroke)
                    drawPath(path = sparklePath, color = sparkleColor)
                    withTransform({ rotate(degrees = -8f, pivot = badgeCenter) }) {
                        drawPath(path = mapleShadowPath, color = shadowColor, style = outlineStroke)
                        drawPath(path = mapleShadowPath, color = shadowColor)
                        drawPath(path = maplePath, color = Color.White, style = outlineStroke)
                        drawPath(path = maplePath, brush = mapleBrush)
                        drawPath(path = veinPath, color = veinColor, style = veinStroke)
                    }
                    drawPath(path = badgeStarPath, color = Color.White, style = badgeStarOutlineStroke)
                    drawPath(path = badgeStarPath, brush = badgeStarBrush)
                }
            }
    )
}

/**
 * 4. 平安夜2026（`christmas_eve_2026` / `1224`）：星轨光弧 + 鎏金弯月小铃铛贴纸 + 右上冰晶雪花
 */
@Composable
private fun ChristmasEve2026MedalArtwork() {
    Spacer(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                if (this.size.width <= 0f || this.size.height <= 0f) {
                    return@drawWithCache onDrawBehind {}
                }
                val w = size.width
                val h = size.height
                val badgeCenter = Offset(w * 0.5f, h * 0.5f)
                val bgBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFF1E4E79), Color(0xFF0D2847), Color(0xFF061326)),
                    center = Offset(w * 0.5f, h * 0.38f),
                    radius = (w * 0.74f).coerceAtLeast(1f)
                )
                val orbitPath = Path().apply {
                    addOrbitalArcs(badgeCenter, w * 0.39f, w * 0.445f, -152f, 104f, -130f, 66f)
                }
                val orbitStroke = Stroke(width = (w * 0.012f).coerceAtLeast(1f), cap = StrokeCap.Round)
                val orbitColor = Color(0xFFE0F2FE).copy(alpha = 0.24f)
                val sparklePath = Path().apply {
                    addFourPointStar(w * 0.19f, h * 0.25f, w * 0.044f, w * 0.014f)
                    addFourPointStar(w * 0.34f, h * 0.17f, w * 0.028f, w * 0.009f)
                    addFourPointStar(w * 0.21f, h * 0.74f, w * 0.036f, w * 0.011f)
                    addFourPointStar(w * 0.79f, h * 0.72f, w * 0.042f, w * 0.013f)
                }
                val sparkleColor = Color(0xFFE0F2FE).copy(alpha = 0.85f)

                val mx = badgeCenter.x - w * 0.03f
                val my = badgeCenter.y
                val mr = w * 0.255f
                val moonPath = Path().apply {
                    moveTo(mx + 0.18f * mr, my - 0.96f * mr)
                    cubicTo(mx - 0.72f * mr, my - 0.84f * mr, mx - 0.86f * mr, my + 0.42f * mr, mx + 0.26f * mr, my + 0.90f * mr)
                    cubicTo(mx + 0.46f * mr, my + 0.98f * mr, mx + 0.62f * mr, my + 0.84f * mr, mx + 0.42f * mr, my + 0.72f * mr)
                    cubicTo(mx - 0.32f * mr, my + 0.44f * mr, mx - 0.36f * mr, my - 0.48f * mr, mx + 0.24f * mr, my - 0.78f * mr)
                    cubicTo(mx + 0.36f * mr, my - 0.84f * mr, mx + 0.32f * mr, my - 0.98f * mr, mx + 0.18f * mr, my - 0.96f * mr)
                    close()
                }
                val bx = badgeCenter.x + w * 0.11f
                val by = badgeCenter.y + h * 0.05f
                val bs = w * 0.125f
                val bellPath = Path().apply {
                    moveTo(bx, by - 0.92f * bs)
                    cubicTo(bx + 0.56f * bs, by - 0.86f * bs, bx + 0.72f * bs, by - 0.05f * bs, bx + 0.92f * bs, by + 0.56f * bs)
                    lineTo(bx - 0.92f * bs, by + 0.56f * bs)
                    cubicTo(bx - 0.72f * bs, by - 0.05f * bs, bx - 0.56f * bs, by - 0.86f * bs, bx, by - 0.92f * bs)
                    close()
                }
                val clapperCenter = Offset(badgeCenter.x + w * 0.11f, badgeCenter.y + h * 0.145f)
                val clapperRadius = w * 0.028f
                val clapperColor = Color(0xFFE65100)
                val moonShadowPath = Path().apply { addPath(moonPath, Offset(0f, h * 0.032f)) }
                val bellShadowPath = Path().apply { addPath(bellPath, Offset(0f, h * 0.032f)) }
                val shadowColor = Color.Black.copy(alpha = 0.34f)
                val outlineStroke = Stroke(width = (w * 0.062f).coerceAtLeast(2f), join = StrokeJoin.Round, cap = StrokeCap.Round)
                val goldBrush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFF59D), Color(0xFFFFB300), Color(0xFFF57F17)),
                    start = Offset(badgeCenter.x - w * 0.22f, badgeCenter.y - h * 0.24f),
                    end = Offset(badgeCenter.x + w * 0.20f, badgeCenter.y + h * 0.26f)
                )
                val bellBrush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFFDE7), Color(0xFFFFD54F), Color(0xFFFF8F00)),
                    start = Offset(badgeCenter.x + w * 0.02f, badgeCenter.y - h * 0.08f),
                    end = Offset(badgeCenter.x + w * 0.20f, badgeCenter.y + h * 0.16f)
                )

                val snowCenter = badgeCenter + Offset(w * 0.24f, -h * 0.22f)
                val snowR = w * 0.092f
                val branchDist = snowR * 0.58f
                val branchLen = snowR * 0.34f
                val snowflakePath = Path().apply {
                    for (i in 0 until 6) {
                        val angle = (i * 60.0) * PI / 180.0
                        val cosA = cos(angle).toFloat()
                        val sinA = sin(angle).toFloat()
                        moveTo(snowCenter.x, snowCenter.y)
                        lineTo(snowCenter.x + cosA * snowR, snowCenter.y + sinA * snowR)
                        val sx = snowCenter.x + cosA * branchDist
                        val sy = snowCenter.y + sinA * branchDist
                        val leftAngle = ((i * 60.0) - 42.0) * PI / 180.0
                        val rightAngle = ((i * 60.0) + 42.0) * PI / 180.0
                        moveTo(sx, sy)
                        lineTo(sx + cos(leftAngle).toFloat() * branchLen, sy + sin(leftAngle).toFloat() * branchLen)
                        moveTo(sx, sy)
                        lineTo(sx + cos(rightAngle).toFloat() * branchLen, sy + sin(rightAngle).toFloat() * branchLen)
                    }
                }
                val snowOutlineStroke = Stroke(width = (w * 0.042f).coerceAtLeast(1.8f), cap = StrokeCap.Round, join = StrokeJoin.Round)
                val snowInnerStroke = Stroke(width = (w * 0.016f).coerceAtLeast(1f), cap = StrokeCap.Round, join = StrokeJoin.Round)
                val snowBrush = Brush.linearGradient(
                    colors = listOf(Color(0xFFBAE6FD), Color(0xFF38BDF8)),
                    start = Offset(snowCenter.x, snowCenter.y - snowR),
                    end = Offset(snowCenter.x, snowCenter.y + snowR)
                )

                onDrawBehind {
                    drawRect(brush = bgBrush)
                    drawPath(path = orbitPath, color = orbitColor, style = orbitStroke)
                    drawPath(path = sparklePath, color = sparkleColor)
                    drawPath(path = moonShadowPath, color = shadowColor, style = outlineStroke)
                    drawPath(path = moonShadowPath, color = shadowColor)
                    drawPath(path = bellShadowPath, color = shadowColor, style = outlineStroke)
                    drawPath(path = bellShadowPath, color = shadowColor)
                    drawPath(path = moonPath, color = Color.White, style = outlineStroke)
                    drawPath(path = bellPath, color = Color.White, style = outlineStroke)
                    drawPath(path = moonPath, brush = goldBrush)
                    drawCircle(color = clapperColor, radius = clapperRadius, center = clapperCenter)
                    drawPath(path = bellPath, brush = bellBrush)
                    drawPath(path = snowflakePath, color = Color.White, style = snowOutlineStroke)
                    drawPath(path = snowflakePath, brush = snowBrush, style = snowInnerStroke)
                }
            }
    )
}

/**
 * 5. 圣诞节2026（`christmas_2026` / `1225`）：冬日飘雪光弧 + 三层翡翠圣诞树贴纸 + 右上红白拐杖糖
 */
@Composable
private fun Christmas2026MedalArtwork() {
    Spacer(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                if (this.size.width <= 0f || this.size.height <= 0f) {
                    return@drawWithCache onDrawBehind {}
                }
                val w = size.width
                val h = size.height
                val badgeCenter = Offset(w * 0.5f, h * 0.5f)
                val bgBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFFE53935), Color(0xFFB71C1C), Color(0xFF6D0D0D)),
                    center = Offset(w * 0.5f, h * 0.38f),
                    radius = (w * 0.74f).coerceAtLeast(1f)
                )
                val orbitPath = Path().apply {
                    addOrbitalArcs(badgeCenter, w * 0.39f, w * 0.445f, -152f, 104f, -130f, 66f)
                }
                val orbitStroke = Stroke(width = (w * 0.012f).coerceAtLeast(1f), cap = StrokeCap.Round)
                val orbitColor = Color.White.copy(alpha = 0.22f)
                val snowDot1 = Offset(w * 0.18f, h * 0.27f)
                val snowDot2 = Offset(w * 0.15f, h * 0.64f)
                val snowDot3 = Offset(w * 0.82f, h * 0.68f)
                val snowDot4 = Offset(w * 0.30f, h * 0.17f)
                val snowColor1 = Color.White.copy(alpha = 0.38f)
                val snowColor2 = Color.White.copy(alpha = 0.26f)
                val snowR1 = w * 0.022f
                val snowR2 = w * 0.015f
                val snowR3 = w * 0.024f
                val snowR4 = w * 0.013f

                val cx = badgeCenter.x
                val cy = badgeCenter.y
                val s = w * 0.28f
                val crownPath = Path().apply {
                    moveTo(cx, cy - 0.88f * s)
                    lineTo(cx + 0.44f * s, cy - 0.28f * s)
                    lineTo(cx + 0.20f * s, cy - 0.28f * s)
                    lineTo(cx + 0.66f * s, cy + 0.16f * s)
                    lineTo(cx + 0.34f * s, cy + 0.16f * s)
                    lineTo(cx + 0.88f * s, cy + 0.64f * s)
                    lineTo(cx - 0.88f * s, cy + 0.64f * s)
                    lineTo(cx - 0.34f * s, cy + 0.16f * s)
                    lineTo(cx - 0.66f * s, cy + 0.16f * s)
                    lineTo(cx - 0.20f * s, cy - 0.28f * s)
                    lineTo(cx - 0.44f * s, cy - 0.28f * s)
                    close()
                }
                val trunkPath = Path().apply {
                    moveTo(cx - 0.16f * s, cy + 0.60f * s)
                    lineTo(cx + 0.16f * s, cy + 0.60f * s)
                    lineTo(cx + 0.18f * s, cy + 0.94f * s)
                    lineTo(cx - 0.18f * s, cy + 0.94f * s)
                    close()
                }
                val shadowCrownPath = Path().apply { addPath(crownPath, Offset(0f, h * 0.032f)) }
                val shadowTrunkPath = Path().apply { addPath(trunkPath, Offset(0f, h * 0.032f)) }
                val shadowColor = Color.Black.copy(alpha = 0.34f)
                val outlineStroke = Stroke(width = (w * 0.060f).coerceAtLeast(2f), join = StrokeJoin.Round, cap = StrokeCap.Round)
                val crownBrush = Brush.linearGradient(
                    colors = listOf(Color(0xFF66BB6A), Color(0xFF2E7D32), Color(0xFF1B5E20)),
                    start = Offset(cx, cy - h * 0.24f),
                    end = Offset(cx, cy + h * 0.20f)
                )
                val trunkBrush = Brush.linearGradient(
                    colors = listOf(Color(0xFF8D6E63), Color(0xFF4E342E)),
                    start = Offset(cx - w * 0.05f, cy + h * 0.16f),
                    end = Offset(cx + w * 0.05f, cy + h * 0.27f)
                )
                val garlandPath = Path().apply {
                    moveTo(cx - 0.30f * s, cy - 0.24f * s)
                    quadraticTo(cx, cy - 0.06f * s, cx + 0.34f * s, cy - 0.18f * s)
                    moveTo(cx - 0.50f * s, cy + 0.22f * s)
                    quadraticTo(cx, cy + 0.42f * s, cx + 0.54f * s, cy + 0.26f * s)
                }
                val garlandStroke = Stroke(width = (w * 0.016f).coerceAtLeast(1f), cap = StrokeCap.Round)
                val garlandColor = Color(0xFFFFE082).copy(alpha = 0.88f)
                val topStarPath = Path().apply { addFivePointStar(cx, cy - w * 0.255f, w * 0.058f, w * 0.025f) }
                val goldStarBrush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFF59D), Color(0xFFFFB300)),
                    start = Offset(cx, cy - w * 0.31f),
                    end = Offset(cx, cy - w * 0.20f)
                )
                val bauble1 = Offset(cx - w * 0.055f, cy - h * 0.05f)
                val bauble2 = Offset(cx + w * 0.075f, cy + h * 0.02f)
                val bauble3 = Offset(cx - w * 0.11f, cy + h * 0.105f)
                val bauble4 = Offset(cx + w * 0.095f, cy + h * 0.115f)
                val baubleRadius = w * 0.024f
                val baubleRed = Color(0xFFFF5252)
                val baubleGold = Color(0xFFFFD54F)

                val caneCenter = badgeCenter + Offset(w * 0.24f, -h * 0.22f)
                val cs = w * 0.085f
                val canePath = Path().apply {
                    moveTo(caneCenter.x - 0.45f * cs, caneCenter.y - 0.18f * cs)
                    cubicTo(
                        caneCenter.x - 0.45f * cs, caneCenter.y - 1.05f * cs,
                        caneCenter.x + 0.52f * cs, caneCenter.y - 1.05f * cs,
                        caneCenter.x + 0.52f * cs, caneCenter.y - 0.18f * cs
                    )
                    lineTo(caneCenter.x + 0.52f * cs, caneCenter.y + 0.96f * cs)
                }
                val caneOutlineStroke = Stroke(width = (w * 0.068f).coerceAtLeast(2f), cap = StrokeCap.Round, join = StrokeJoin.Round)
                val caneBaseStroke = Stroke(width = (w * 0.034f).coerceAtLeast(1.5f), cap = StrokeCap.Round, join = StrokeJoin.Round)
                val caneBaseColor = Color(0xFFEF4444)
                val caneStripePath = Path().apply {
                    moveTo(caneCenter.x + 0.02f * cs, caneCenter.y - 0.84f * cs)
                    lineTo(caneCenter.x + 0.18f * cs, caneCenter.y - 0.80f * cs)
                    moveTo(caneCenter.x + 0.45f * cs, caneCenter.y - 0.40f * cs)
                    lineTo(caneCenter.x + 0.56f * cs, caneCenter.y - 0.28f * cs)
                    moveTo(caneCenter.x + 0.46f * cs, caneCenter.y + 0.12f * cs)
                    lineTo(caneCenter.x + 0.58f * cs, caneCenter.y + 0.24f * cs)
                    moveTo(caneCenter.x + 0.46f * cs, caneCenter.y + 0.58f * cs)
                    lineTo(caneCenter.x + 0.58f * cs, caneCenter.y + 0.70f * cs)
                }
                val caneStripeStroke = Stroke(width = (w * 0.020f).coerceAtLeast(1f), cap = StrokeCap.Round)

                onDrawBehind {
                    drawRect(brush = bgBrush)
                    drawPath(path = orbitPath, color = orbitColor, style = orbitStroke)
                    drawCircle(color = snowColor1, radius = snowR1, center = snowDot1)
                    drawCircle(color = snowColor2, radius = snowR2, center = snowDot2)
                    drawCircle(color = snowColor1, radius = snowR3, center = snowDot3)
                    drawCircle(color = snowColor2, radius = snowR4, center = snowDot4)
                    drawPath(path = shadowTrunkPath, color = shadowColor, style = outlineStroke)
                    drawPath(path = shadowTrunkPath, color = shadowColor)
                    drawPath(path = shadowCrownPath, color = shadowColor, style = outlineStroke)
                    drawPath(path = shadowCrownPath, color = shadowColor)
                    drawPath(path = trunkPath, color = Color.White, style = outlineStroke)
                    drawPath(path = crownPath, color = Color.White, style = outlineStroke)
                    drawPath(path = trunkPath, brush = trunkBrush)
                    drawPath(path = crownPath, brush = crownBrush)
                    drawPath(path = garlandPath, color = garlandColor, style = garlandStroke)
                    drawCircle(color = baubleRed, radius = baubleRadius, center = bauble1)
                    drawCircle(color = baubleGold, radius = baubleRadius, center = bauble2)
                    drawCircle(color = baubleGold, radius = baubleRadius, center = bauble3)
                    drawCircle(color = baubleRed, radius = baubleRadius, center = bauble4)
                    drawPath(path = topStarPath, brush = goldStarBrush)
                    drawPath(path = canePath, color = Color.White, style = caneOutlineStroke)
                    drawPath(path = canePath, color = caneBaseColor, style = caneBaseStroke)
                    drawPath(path = caneStripePath, color = Color.White, style = caneStripeStroke)
                }
            }
    )
}

/**
 * 5.5 跨年夜2026（`new_years_eve_2026` / `1231`）：深邃夜空 + 香槟金与珊瑚粉烟花 + 立体零点时钟徽章 + 四角星芒
 */
@Composable
private fun NewYearsEve2026MedalArtwork() {
    Spacer(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                if (this.size.width <= 0f || this.size.height <= 0f) {
                    return@drawWithCache onDrawBehind {}
                }
                val w = size.width
                val h = size.height
                val badgeCenter = Offset(w * 0.5f, h * 0.5f)
                val bgBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFF2B1D63), Color(0xFF141136)),
                    center = Offset(w * 0.5f, h * 0.40f),
                    radius = (w * 0.74f).coerceAtLeast(1f)
                )
                val orbitPath = Path().apply {
                    addOrbitalArcs(badgeCenter, w * 0.39f, w * 0.445f, -148f, 96f, -124f, 62f)
                }
                val orbitStroke = Stroke(width = (w * 0.012f).coerceAtLeast(1f), cap = StrokeCap.Round)
                val orbitColor = Color(0xFFFDE68A).copy(alpha = 0.22f)

                val fw1Center = Offset(w * 0.24f, h * 0.26f)
                val fw1Radius = w * 0.125f
                val fw1Path = Path().apply {
                    for (i in 0 until 8) {
                        val angle = (i * 45.0) * PI / 180.0
                        val cosA = cos(angle).toFloat()
                        val sinA = sin(angle).toFloat()
                        moveTo(fw1Center.x + cosA * fw1Radius * 0.28f, fw1Center.y + sinA * fw1Radius * 0.28f)
                        lineTo(fw1Center.x + cosA * fw1Radius, fw1Center.y + sinA * fw1Radius)
                    }
                }
                val fw1Stroke = Stroke(width = (w * 0.015f).coerceAtLeast(1f), cap = StrokeCap.Round)
                val fw1Color = Color(0xFFFDE68A).copy(alpha = 0.85f)
                val fw1DotRadius = (w * 0.014f).coerceAtLeast(1f)
                val fw1Dot1 = Offset(fw1Center.x + fw1Radius * 1.15f, fw1Center.y - fw1Radius * 0.35f)
                val fw1Dot2 = Offset(fw1Center.x - fw1Radius * 1.10f, fw1Center.y + fw1Radius * 0.40f)

                val fw2Center = Offset(w * 0.77f, h * 0.29f)
                val fw2Radius = w * 0.105f
                val fw2Path = Path().apply {
                    for (i in 0 until 8) {
                        val angle = (i * 45.0 + 22.5) * PI / 180.0
                        val cosA = cos(angle).toFloat()
                        val sinA = sin(angle).toFloat()
                        moveTo(fw2Center.x + cosA * fw2Radius * 0.26f, fw2Center.y + sinA * fw2Radius * 0.26f)
                        lineTo(fw2Center.x + cosA * fw2Radius, fw2Center.y + sinA * fw2Radius)
                    }
                }
                val fw2Stroke = Stroke(width = (w * 0.014f).coerceAtLeast(1f), cap = StrokeCap.Round)
                val fw2Color = Color(0xFFFB7185).copy(alpha = 0.82f)
                val fw2DotRadius = (w * 0.012f).coerceAtLeast(1f)
                val fw2Dot1 = Offset(fw2Center.x + fw2Radius * 1.10f, fw2Center.y + fw2Radius * 0.35f)
                val fw2Dot2 = Offset(fw2Center.x - fw2Radius * 0.45f, fw2Center.y - fw2Radius * 1.12f)

                val sparklePath = Path().apply {
                    addFourPointStar(w * 0.19f, h * 0.72f, w * 0.044f, w * 0.013f)
                    addFourPointStar(w * 0.80f, h * 0.71f, w * 0.048f, w * 0.014f)
                    addFourPointStar(w * 0.50f, h * 0.17f, w * 0.038f, w * 0.011f)
                }
                val sparkleColor = Color(0xFFFEF3C7).copy(alpha = 0.88f)

                val clockCenter = Offset(badgeCenter.x, badgeCenter.y + h * 0.03f)
                val clockRadius = w * 0.235f
                val clockShadowCenter = Offset(clockCenter.x, clockCenter.y + h * 0.030f)
                val clockShadowRadius = clockRadius + w * 0.028f
                val shadowColor = Color.Black.copy(alpha = 0.36f)
                val dialColor = Color(0xFF1E164B).copy(alpha = 0.90f)
                val outerWhiteStroke = Stroke(width = (w * 0.056f).coerceAtLeast(2f))
                val goldRingBrush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFEF08A), Color(0xFFF59E0B), Color(0xFFFDE68A)),
                    start = Offset(clockCenter.x - clockRadius, clockCenter.y - clockRadius),
                    end = Offset(clockCenter.x + clockRadius, clockCenter.y + clockRadius)
                )
                val goldRingStroke = Stroke(width = (w * 0.030f).coerceAtLeast(1.5f))
                val ticksPath = Path().apply {
                    val innerR = clockRadius * 0.74f
                    val outerR = clockRadius * 0.88f
                    moveTo(clockCenter.x, clockCenter.y - outerR)
                    lineTo(clockCenter.x, clockCenter.y - innerR)
                    moveTo(clockCenter.x + outerR, clockCenter.y)
                    lineTo(clockCenter.x + innerR, clockCenter.y)
                    moveTo(clockCenter.x, clockCenter.y + outerR)
                    lineTo(clockCenter.x, clockCenter.y + innerR)
                    moveTo(clockCenter.x - outerR, clockCenter.y)
                    lineTo(clockCenter.x - innerR, clockCenter.y)
                }
                val ticksStroke = Stroke(width = (w * 0.020f).coerceAtLeast(1f), cap = StrokeCap.Round)
                val ticksColor = Color(0xFFFDE68A).copy(alpha = 0.92f)
                val handsPath = Path().apply {
                    moveTo(clockCenter.x, clockCenter.y)
                    lineTo(clockCenter.x, clockCenter.y - clockRadius * 0.58f)
                    moveTo(clockCenter.x, clockCenter.y)
                    lineTo(clockCenter.x - clockRadius * 0.04f, clockCenter.y - clockRadius * 0.42f)
                }
                val handsStroke = Stroke(width = (w * 0.024f).coerceAtLeast(1.2f), cap = StrokeCap.Round, join = StrokeJoin.Round)
                val handsColor = Color.White
                val pivotRadius = (w * 0.022f).coerceAtLeast(1.5f)
                val pivotColor = Color(0xFFF59E0B)

                onDrawBehind {
                    drawRect(brush = bgBrush)
                    drawPath(path = orbitPath, color = orbitColor, style = orbitStroke)
                    drawPath(path = fw1Path, color = fw1Color, style = fw1Stroke)
                    drawCircle(color = fw1Color, radius = fw1DotRadius, center = fw1Dot1)
                    drawCircle(color = fw1Color, radius = fw1DotRadius, center = fw1Dot2)
                    drawPath(path = fw2Path, color = fw2Color, style = fw2Stroke)
                    drawCircle(color = fw2Color, radius = fw2DotRadius, center = fw2Dot1)
                    drawCircle(color = fw2Color, radius = fw2DotRadius, center = fw2Dot2)
                    drawPath(path = sparklePath, color = sparkleColor)
                    drawCircle(color = shadowColor, radius = clockShadowRadius, center = clockShadowCenter)
                    drawCircle(color = Color.White, radius = clockRadius, center = clockCenter, style = outerWhiteStroke)
                    drawCircle(color = dialColor, radius = clockRadius, center = clockCenter)
                    drawCircle(brush = goldRingBrush, radius = clockRadius, center = clockCenter, style = goldRingStroke)
                    drawPath(path = ticksPath, color = ticksColor, style = ticksStroke)
                    drawPath(path = handsPath, color = handsColor, style = handsStroke)
                    drawCircle(color = pivotColor, radius = pivotRadius, center = clockCenter)
                }
            }
    )
}

/**
 * 5.6 元旦2027（`new_years_day_2027` / `2711`）：破晓霞光 + 初升旭日 + 双层雪顶山峦 + 晨星点缀
 */
@Composable
private fun NewYearsDay2027MedalArtwork() {
    Spacer(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                if (this.size.width <= 0f || this.size.height <= 0f) {
                    return@drawWithCache onDrawBehind {}
                }
                val w = size.width
                val h = size.height
                val badgeCenter = Offset(w * 0.5f, h * 0.5f)
                val bgBrush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF361533), Color(0xFF8A263C), Color(0xFFF59E0B)),
                    startY = 0f,
                    endY = h * 0.86f
                )
                val horizonGlowBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFEF08A).copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.52f),
                    radius = (w * 0.56f).coerceAtLeast(1f)
                )
                val orbitPath = Path().apply {
                    addOrbitalArcs(badgeCenter, w * 0.39f, w * 0.445f, -155f, 110f, -135f, 70f)
                }
                val orbitStroke = Stroke(width = (w * 0.012f).coerceAtLeast(1f), cap = StrokeCap.Round)
                val orbitColor = Color(0xFFFEF08A).copy(alpha = 0.24f)

                val sunCenter = Offset(w * 0.5f, h * 0.44f)
                val sunRadius = w * 0.165f
                val sunHaloRadius = w * 0.235f
                val sunHaloColor = Color(0xFFFEF08A).copy(alpha = 0.26f)
                val sunBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFEF08A), Color(0xFFF59E0B)),
                    center = Offset(sunCenter.x, sunCenter.y - sunRadius * 0.22f),
                    radius = (sunRadius * 1.25f).coerceAtLeast(1f)
                )

                val backMountainPath = Path().apply {
                    moveTo(0f, h * 0.72f)
                    lineTo(w * 0.24f, h * 0.52f)
                    lineTo(w * 0.48f, h * 0.66f)
                    lineTo(w * 0.76f, h * 0.49f)
                    lineTo(w, h * 0.68f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                val backMountainColor = Color(0xFF4A183B)

                val frontMountainPath = Path().apply {
                    moveTo(0f, h * 0.78f)
                    lineTo(w * 0.32f, h * 0.58f)
                    lineTo(w * 0.56f, h * 0.72f)
                    lineTo(w * 0.80f, h * 0.57f)
                    lineTo(w, h * 0.74f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                val frontMountainColor = Color(0xFF2B0E24)

                val snowHighlightPath = Path().apply {
                    moveTo(w * 0.21f, h * 0.65f)
                    lineTo(w * 0.32f, h * 0.58f)
                    lineTo(w * 0.41f, h * 0.635f)
                    moveTo(w * 0.71f, h * 0.63f)
                    lineTo(w * 0.80f, h * 0.57f)
                    lineTo(w * 0.89f, h * 0.64f)
                }
                val snowHighlightStroke = Stroke(
                    width = (w * 0.020f).coerceAtLeast(1.2f),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
                val snowHighlightColor = Color(0xFFFFFBEB).copy(alpha = 0.88f)

                val sparklePath = Path().apply {
                    addFourPointStar(w * 0.22f, h * 0.26f, w * 0.044f, w * 0.013f)
                    addFourPointStar(w * 0.78f, h * 0.24f, w * 0.048f, w * 0.014f)
                    addFourPointStar(w * 0.50f, h * 0.17f, w * 0.036f, w * 0.011f)
                }
                val sparkleColor = Color(0xFFFEF9C3).copy(alpha = 0.90f)

                onDrawBehind {
                    drawRect(brush = bgBrush)
                    drawRect(brush = horizonGlowBrush)
                    drawPath(path = orbitPath, color = orbitColor, style = orbitStroke)
                    drawCircle(color = sunHaloColor, radius = sunHaloRadius, center = sunCenter)
                    drawCircle(brush = sunBrush, radius = sunRadius, center = sunCenter)
                    drawPath(path = backMountainPath, color = backMountainColor)
                    drawPath(path = frontMountainPath, color = frontMountainColor)
                    drawPath(path = snowHighlightPath, color = snowHighlightColor, style = snowHighlightStroke)
                    drawPath(path = sparklePath, color = sparkleColor)
                }
            }
    )
}

/**
 * 5.6.5 2026（`year_2026` / `2026`）：黑曜琥珀 · 鎏金年轮（黑曜琥珀底盘 + 鎏金年轮双轨与12月刻度 + 「2026」曜金棱镜字标）
 */
@Composable
private fun Year2026MedalArtwork() {
    Spacer(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                if (this.size.width <= 0f || this.size.height <= 0f) {
                    return@drawWithCache onDrawBehind {}
                }
                val w = size.width
                val h = size.height
                val badgeCenter = Offset(w * 0.5f, h * 0.5f)
                val bgBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFF3B2314), Color(0xFF120B08)),
                    center = badgeCenter,
                    radius = (w * 0.62f).coerceAtLeast(1f)
                )

                val auroraBandPath = Path().apply {
                    moveTo(-w * 0.10f, h * 0.64f)
                    cubicTo(w * 0.25f, h * 0.32f, w * 0.65f, h * 0.56f, w * 1.10f, h * 0.22f)
                    lineTo(w * 1.10f, h * 0.42f)
                    cubicTo(w * 0.65f, h * 0.74f, w * 0.25f, h * 0.50f, -w * 0.10f, h * 0.82f)
                    close()
                }
                val auroraBrush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFFDE68A).copy(alpha = 0.24f),
                        Color(0xFFF59E0B).copy(alpha = 0.22f),
                        Color(0xFFFB7185).copy(alpha = 0.20f)
                    ),
                    start = Offset(0f, h * 0.72f),
                    end = Offset(w, h * 0.24f)
                )

                val ringRadius1 = w * 0.355f
                val ringRadius2 = w * 0.400f
                val ringStroke = Stroke(width = (w * 0.010f).coerceAtLeast(1f), cap = StrokeCap.Round)
                val ringColor1 = Color(0xFFFDE68A).copy(alpha = 0.30f)
                val ringColor2 = Color(0xFFF59E0B).copy(alpha = 0.24f)

                val ticksPath = Path().apply {
                    val innerR = w * 0.422f
                    val outerR = w * 0.456f
                    for (i in 0 until 12) {
                        val angle = (i * 30.0) * PI / 180.0
                        val cosA = cos(angle).toFloat()
                        val sinA = sin(angle).toFloat()
                        moveTo(badgeCenter.x + cosA * innerR, badgeCenter.y + sinA * innerR)
                        lineTo(badgeCenter.x + cosA * outerR, badgeCenter.y + sinA * outerR)
                    }
                }
                val ticksStroke = Stroke(width = (w * 0.013f).coerceAtLeast(1f), cap = StrokeCap.Round)
                val ticksColor = Color(0xFFFDE68A).copy(alpha = 0.36f)

                val dw = w * 0.112f
                val dh = h * 0.175f
                val gap = w * 0.036f
                val totalSpan = dw * 4f + gap * 3f
                val startX = badgeCenter.x - totalSpan * 0.5f
                val topY = badgeCenter.y - dh * 0.56f
                val botY = topY + dh
                val midY = (topY + botY) * 0.5f

                val wordmarkPath = Path().apply {
                    // '2'
                    val x0 = startX
                    moveTo(x0, topY + dh * 0.16f)
                    lineTo(x0 + dw * 0.20f, topY)
                    lineTo(x0 + dw * 0.82f, topY)
                    lineTo(x0 + dw, topY + dh * 0.20f)
                    lineTo(x0 + dw, midY - dh * 0.03f)
                    lineTo(x0, botY)
                    lineTo(x0 + dw, botY)

                    // '0'
                    val x1 = x0 + dw + gap
                    moveTo(x1 + dw * 0.20f, topY)
                    lineTo(x1 + dw * 0.80f, topY)
                    lineTo(x1 + dw, topY + dh * 0.18f)
                    lineTo(x1 + dw, botY - dh * 0.18f)
                    lineTo(x1 + dw * 0.80f, botY)
                    lineTo(x1 + dw * 0.20f, botY)
                    lineTo(x1, botY - dh * 0.18f)
                    lineTo(x1, topY + dh * 0.18f)
                    close()

                    // '2'
                    val x2 = x1 + dw + gap
                    moveTo(x2, topY + dh * 0.16f)
                    lineTo(x2 + dw * 0.20f, topY)
                    lineTo(x2 + dw * 0.82f, topY)
                    lineTo(x2 + dw, topY + dh * 0.20f)
                    lineTo(x2 + dw, midY - dh * 0.03f)
                    lineTo(x2, botY)
                    lineTo(x2 + dw, botY)

                    // '6'
                    val x3 = x2 + dw + gap
                    moveTo(x3 + dw * 0.90f, topY + dh * 0.14f)
                    lineTo(x3 + dw * 0.72f, topY)
                    lineTo(x3 + dw * 0.22f, topY)
                    lineTo(x3, topY + dh * 0.20f)
                    lineTo(x3, botY - dh * 0.18f)
                    lineTo(x3 + dw * 0.22f, botY)
                    lineTo(x3 + dw * 0.80f, botY)
                    lineTo(x3 + dw, botY - dh * 0.18f)
                    lineTo(x3 + dw, midY + dh * 0.02f)
                    lineTo(x3 + dw * 0.80f, midY - dh * 0.06f)
                    lineTo(x3 + dw * 0.18f, midY - dh * 0.06f)
                    lineTo(x3, midY + dh * 0.06f)

                    // 底部流光横线
                    val lineY = botY + h * 0.058f
                    moveTo(startX + w * 0.05f, lineY)
                    lineTo(startX + totalSpan - w * 0.05f, lineY)
                }

                val glowStroke = Stroke(
                    width = (w * 0.052f).coerceAtLeast(2.2f),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
                val glowColor = Color(0x66F59E0B)
                val mainStroke = Stroke(
                    width = (w * 0.023f).coerceAtLeast(1.3f),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
                val mainBrush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFFDE68A)),
                    start = Offset(startX, topY),
                    end = Offset(startX + totalSpan, botY)
                )

                val goldStarPath = Path().apply {
                    addFourPointStar(w * 0.21f, h * 0.24f, w * 0.044f, w * 0.013f)
                    addFourPointStar(w * 0.79f, h * 0.73f, w * 0.048f, w * 0.014f)
                }
                val goldStarColor = Color(0xFFFDE68A).copy(alpha = 0.92f)
                val warmWhiteStarPath = Path().apply {
                    addFourPointStar(w * 0.78f, h * 0.25f, w * 0.040f, w * 0.012f)
                    addFourPointStar(w * 0.21f, h * 0.72f, w * 0.036f, w * 0.011f)
                }
                val warmWhiteStarColor = Color(0xFFFFFBEB).copy(alpha = 0.88f)
                val dustColor = Color(0xFFFDE68A).copy(alpha = 0.52f)
                val dustR1 = (w * 0.010f).coerceAtLeast(1f)
                val dustR2 = (w * 0.008f).coerceAtLeast(1f)
                val dust1 = Offset(w * 0.37f, h * 0.19f)
                val dust2 = Offset(w * 0.63f, h * 0.80f)
                val dust3 = Offset(w * 0.15f, h * 0.49f)
                val dust4 = Offset(w * 0.85f, h * 0.51f)

                onDrawBehind {
                    drawRect(brush = bgBrush)
                    drawPath(path = auroraBandPath, brush = auroraBrush)
                    drawCircle(color = ringColor1, radius = ringRadius1, center = badgeCenter, style = ringStroke)
                    drawCircle(color = ringColor2, radius = ringRadius2, center = badgeCenter, style = ringStroke)
                    drawPath(path = ticksPath, color = ticksColor, style = ticksStroke)
                    drawPath(path = wordmarkPath, color = glowColor, style = glowStroke)
                    drawPath(path = wordmarkPath, brush = mainBrush, style = mainStroke)
                    drawPath(path = goldStarPath, color = goldStarColor)
                    drawPath(path = warmWhiteStarPath, color = warmWhiteStarColor)
                    drawCircle(color = dustColor, radius = dustR1, center = dust1)
                    drawCircle(color = dustColor, radius = dustR2, center = dust2)
                    drawCircle(color = dustColor, radius = dustR2, center = dust3)
                    drawCircle(color = dustColor, radius = dustR1, center = dust4)
                }
            }
    )
}

/**
 * 5.7 2027（`year_2027` / `2027`）：暗夜棱镜 · 流光极光（深空曜石底盘 + 霓虹极光带 + 双轨星环 + 「2027」棱镜字标）
 */
@Composable
private fun Year2027MedalArtwork() {
    Spacer(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                if (this.size.width <= 0f || this.size.height <= 0f) {
                    return@drawWithCache onDrawBehind {}
                }
                val w = size.width
                val h = size.height
                val badgeCenter = Offset(w * 0.5f, h * 0.5f)
                val bgBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFF162552), Color(0xFF070B19)),
                    center = badgeCenter,
                    radius = (w * 0.62f).coerceAtLeast(1f)
                )

                val auroraBandPath = Path().apply {
                    moveTo(-w * 0.10f, h * 0.62f)
                    cubicTo(w * 0.25f, h * 0.30f, w * 0.65f, h * 0.58f, w * 1.10f, h * 0.24f)
                    lineTo(w * 1.10f, h * 0.44f)
                    cubicTo(w * 0.65f, h * 0.76f, w * 0.25f, h * 0.48f, -w * 0.10f, h * 0.80f)
                    close()
                }
                val auroraBrush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF38BDF8).copy(alpha = 0.26f),
                        Color(0xFFA855F7).copy(alpha = 0.24f),
                        Color(0xFFF472B6).copy(alpha = 0.22f)
                    ),
                    start = Offset(0f, h * 0.72f),
                    end = Offset(w, h * 0.26f)
                )

                val orbitRect = Rect(
                    left = badgeCenter.x - w * 0.40f,
                    top = badgeCenter.y - h * 0.16f,
                    right = badgeCenter.x + w * 0.40f,
                    bottom = badgeCenter.y + h * 0.16f
                )
                val orbitRingPath = Path().apply { addOval(orbitRect) }
                val orbitStroke = Stroke(width = (w * 0.011f).coerceAtLeast(1f), cap = StrokeCap.Round)
                val orbitColor1 = Color(0xFF38BDF8).copy(alpha = 0.34f)
                val orbitColor2 = Color(0xFFC084FC).copy(alpha = 0.28f)

                val ticksPath = Path().apply {
                    val innerR = w * 0.425f
                    val outerR = w * 0.455f
                    for (i in 0 until 24) {
                        val angle = (i * 15.0) * PI / 180.0
                        val cosA = cos(angle).toFloat()
                        val sinA = sin(angle).toFloat()
                        moveTo(badgeCenter.x + cosA * innerR, badgeCenter.y + sinA * innerR)
                        lineTo(badgeCenter.x + cosA * outerR, badgeCenter.y + sinA * outerR)
                    }
                }
                val ticksStroke = Stroke(width = (w * 0.009f).coerceAtLeast(1f), cap = StrokeCap.Round)
                val ticksColor = Color(0xFF7DD3FC).copy(alpha = 0.24f)

                val dw = w * 0.112f
                val dh = h * 0.175f
                val gap = w * 0.036f
                val totalSpan = dw * 4f + gap * 3f
                val startX = badgeCenter.x - totalSpan * 0.5f
                val topY = badgeCenter.y - dh * 0.56f
                val botY = topY + dh
                val midY = (topY + botY) * 0.5f

                val wordmarkPath = Path().apply {
                    // '2'
                    val x0 = startX
                    moveTo(x0, topY + dh * 0.16f)
                    lineTo(x0 + dw * 0.20f, topY)
                    lineTo(x0 + dw * 0.82f, topY)
                    lineTo(x0 + dw, topY + dh * 0.20f)
                    lineTo(x0 + dw, midY - dh * 0.03f)
                    lineTo(x0, botY)
                    lineTo(x0 + dw, botY)

                    // '0'
                    val x1 = x0 + dw + gap
                    moveTo(x1 + dw * 0.20f, topY)
                    lineTo(x1 + dw * 0.80f, topY)
                    lineTo(x1 + dw, topY + dh * 0.18f)
                    lineTo(x1 + dw, botY - dh * 0.18f)
                    lineTo(x1 + dw * 0.80f, botY)
                    lineTo(x1 + dw * 0.20f, botY)
                    lineTo(x1, botY - dh * 0.18f)
                    lineTo(x1, topY + dh * 0.18f)
                    close()

                    // '2'
                    val x2 = x1 + dw + gap
                    moveTo(x2, topY + dh * 0.16f)
                    lineTo(x2 + dw * 0.20f, topY)
                    lineTo(x2 + dw * 0.82f, topY)
                    lineTo(x2 + dw, topY + dh * 0.20f)
                    lineTo(x2 + dw, midY - dh * 0.03f)
                    lineTo(x2, botY)
                    lineTo(x2 + dw, botY)

                    // '7'
                    val x3 = x2 + dw + gap
                    moveTo(x3, topY)
                    lineTo(x3 + dw, topY)
                    lineTo(x3 + dw * 0.34f, botY)

                    // 底部流光横线
                    val lineY = botY + h * 0.058f
                    moveTo(startX + w * 0.05f, lineY)
                    lineTo(startX + totalSpan - w * 0.05f, lineY)
                }

                val glowStroke = Stroke(
                    width = (w * 0.052f).coerceAtLeast(2.2f),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
                val glowColor = Color(0x6638BDF8)
                val mainStroke = Stroke(
                    width = (w * 0.023f).coerceAtLeast(1.3f),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
                val mainBrush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFF7DD3FC)),
                    start = Offset(startX, topY),
                    end = Offset(startX + totalSpan, botY)
                )

                val iceStarPath = Path().apply {
                    addFourPointStar(w * 0.20f, h * 0.25f, w * 0.044f, w * 0.013f)
                    addFourPointStar(w * 0.79f, h * 0.72f, w * 0.048f, w * 0.014f)
                }
                val iceStarColor = Color(0xFF7DD3FC).copy(alpha = 0.90f)
                val goldStarPath = Path().apply {
                    addFourPointStar(w * 0.78f, h * 0.24f, w * 0.040f, w * 0.012f)
                    addFourPointStar(w * 0.22f, h * 0.73f, w * 0.036f, w * 0.011f)
                }
                val goldStarColor = Color(0xFFFDE68A).copy(alpha = 0.88f)
                val dustColor = Color.White.copy(alpha = 0.55f)
                val dustR1 = (w * 0.010f).coerceAtLeast(1f)
                val dustR2 = (w * 0.008f).coerceAtLeast(1f)
                val dust1 = Offset(w * 0.36f, h * 0.20f)
                val dust2 = Offset(w * 0.64f, h * 0.79f)
                val dust3 = Offset(w * 0.16f, h * 0.48f)
                val dust4 = Offset(w * 0.84f, h * 0.50f)

                onDrawBehind {
                    drawRect(brush = bgBrush)
                    drawPath(path = auroraBandPath, brush = auroraBrush)
                    drawPath(path = ticksPath, color = ticksColor, style = ticksStroke)
                    withTransform({ rotate(degrees = -22f, pivot = badgeCenter) }) {
                        drawPath(path = orbitRingPath, color = orbitColor1, style = orbitStroke)
                    }
                    withTransform({ rotate(degrees = 24f, pivot = badgeCenter) }) {
                        drawPath(path = orbitRingPath, color = orbitColor2, style = orbitStroke)
                    }
                    drawPath(path = wordmarkPath, color = glowColor, style = glowStroke)
                    drawPath(path = wordmarkPath, brush = mainBrush, style = mainStroke)
                    drawPath(path = iceStarPath, color = iceStarColor)
                    drawPath(path = goldStarPath, color = goldStarColor)
                    drawCircle(color = dustColor, radius = dustR1, center = dust1)
                    drawCircle(color = dustColor, radius = dustR2, center = dust2)
                    drawCircle(color = dustColor, radius = dustR2, center = dust3)
                    drawCircle(color = dustColor, radius = dustR1, center = dust4)
                }
            }
    )
}

/**
 * 6. 勋章盲盒（`mystery_box`）：3D 立体透视箱体、半透明玻璃视窗、5 枚彩色发光剪影与掀盖
 */
@Composable
private fun MysteryBoxMedalArtwork(boxLidOpenProgress: Float) {
    val latestBoxLidOpen by rememberUpdatedState(boxLidOpenProgress)
    Spacer(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                if (this.size.width <= 0f || this.size.height <= 0f) {
                    return@drawWithCache onDrawBehind {}
                }
                val w = size.width
                val h = size.height
                val bgBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFF818CF8), Color(0xFF4C1D95), Color(0xFF170F2E)),
                    center = Offset(w * 0.5f, h * 0.36f),
                    radius = (w * 0.74f).coerceAtLeast(1f)
                )
                val boxGlowBrush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFA78BFA).copy(alpha = 0.34f),
                        Color(0xFF38BDF8).copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.50f, h * 0.42f),
                    radius = (w * 0.54f).coerceAtLeast(1f)
                )
                val shadowTopLeft = Offset(w * 0.23f, h * 0.74f)
                val shadowSize = Size(w * 0.56f, h * 0.095f)
                val shadowColor = Color.Black.copy(alpha = 0.38f)

                val frontLeft = w * 0.25f
                val frontRight = w * 0.67f
                val frontTop = h * 0.44f
                val frontBottom = h * 0.77f
                val sideRight = w * 0.80f
                val backTop = h * 0.35f
                val backBottom = h * 0.67f
                val backLeft = w * 0.38f

                val cavityPath = Path().apply {
                    moveTo(frontLeft, frontTop)
                    lineTo(backLeft, backTop)
                    lineTo(sideRight, backTop)
                    lineTo(frontRight, frontTop)
                    close()
                }
                val cavityBrush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF120A2A), Color(0xFF3B1D7A)),
                    startY = backTop,
                    endY = frontTop
                )
                val silhouetteCenters = arrayOf(
                    Offset(w * 0.35f, h * 0.36f),
                    Offset(w * 0.47f, h * 0.30f),
                    Offset(w * 0.60f, h * 0.34f),
                    Offset(w * 0.42f, h * 0.56f),
                    Offset(w * 0.55f, h * 0.60f)
                )
                val silhouetteRadii = floatArrayOf(w * 0.064f, w * 0.074f, w * 0.060f, w * 0.056f, w * 0.052f)
                val highlightCenters = Array(3) { i ->
                    val c = silhouetteCenters[i]
                    val r = silhouetteRadii[i]
                    Offset(c.x - r * 0.22f, c.y - r * 0.22f)
                }
                val jumpMultipliers = floatArrayOf(1.05f, 1.35f, 1.15f, 0.55f, 0.65f)
                val silhouetteGlowColors = arrayOf(
                    Color(0xFF38BDF8).copy(alpha = 0.28f),
                    Color(0xFFFBBF24).copy(alpha = 0.28f),
                    Color(0xFFF472B6).copy(alpha = 0.28f),
                    Color(0xFF34D399).copy(alpha = 0.30f),
                    Color(0xFFA78BFA).copy(alpha = 0.30f)
                )
                val silhouetteCoreColors = arrayOf(
                    Color(0xFF38BDF8).copy(alpha = 0.92f),
                    Color(0xFFFBBF24).copy(alpha = 0.92f),
                    Color(0xFFF472B6).copy(alpha = 0.92f),
                    Color(0xFF34D399).copy(alpha = 0.85f),
                    Color(0xFFA78BFA).copy(alpha = 0.85f)
                )
                val silhouetteSpecColor = Color.White.copy(alpha = 0.65f)

                val frontRectTopLeft = Offset(frontLeft, frontTop)
                val frontRectSize = Size(frontRight - frontLeft, frontBottom - frontTop)
                val frontBrush = Brush.linearGradient(
                    colors = listOf(Color(0xFF6D28D9), Color(0xFF4338CA), Color(0xFF312E81)),
                    start = Offset(frontLeft, frontTop),
                    end = Offset(frontRight, frontBottom)
                )
                val sidePath = Path().apply {
                    moveTo(frontRight, frontTop)
                    lineTo(sideRight, backTop)
                    lineTo(sideRight, backBottom)
                    lineTo(frontRight, frontBottom)
                    close()
                }
                val sideBrush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF4C1D95), Color(0xFF1E1B4B)),
                    startY = backTop,
                    endY = frontBottom
                )
                val glassTopLeft = Offset(frontLeft + w * 0.055f, frontTop + h * 0.060f)
                val glassSize = Size(frontRectSize.width - w * 0.11f, frontRectSize.height - h * 0.12f)
                val glassCorner = CornerRadius(w * 0.045f, w * 0.045f)
                val glassBrush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.28f),
                        Color(0xFF38BDF8).copy(alpha = 0.14f),
                        Color.White.copy(alpha = 0.08f)
                    ),
                    start = glassTopLeft,
                    end = Offset(glassTopLeft.x + glassSize.width, glassTopLeft.y + glassSize.height)
                )
                val glassBorderStroke = Stroke(width = 1.2.dp.toPx())
                val glassBorderColor = Color.White.copy(alpha = 0.45f)

                val bevelPath = Path().apply {
                    moveTo(frontLeft, frontTop)
                    lineTo(frontRight, frontTop)
                    lineTo(frontRight, frontBottom)
                    moveTo(frontRight, frontTop)
                    lineTo(sideRight, backTop)
                }
                val bevelStroke = Stroke(width = (w * 0.015f).coerceAtLeast(1.5f), cap = StrokeCap.Round, join = StrokeJoin.Round)
                val bevelColor = Color.White.copy(alpha = 0.58f)

                val lidPivot = Offset(backLeft, backTop)
                val lidTopPath = Path().apply {
                    moveTo(frontLeft - w * 0.025f, frontTop + h * 0.006f)
                    lineTo(backLeft - w * 0.015f, backTop - h * 0.012f)
                    lineTo(sideRight + w * 0.025f, backTop - h * 0.012f)
                    lineTo(frontRight + w * 0.020f, frontTop + h * 0.006f)
                    close()
                }
                val lidTopBrush = Brush.linearGradient(
                    colors = listOf(Color(0xFFA78BFA), Color(0xFF7C3AED), Color(0xFF5B21B6)),
                    start = Offset(frontLeft, backTop),
                    end = Offset(sideRight, frontTop)
                )
                val lidFrontLipTopLeft = Offset(frontLeft - w * 0.025f, frontTop - h * 0.004f)
                val lidFrontLipSize = Size((frontRight - frontLeft) + w * 0.045f, h * 0.068f)
                val lidFrontLipBrush = Brush.horizontalGradient(colors = listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9)))
                val lidSideLipPath = Path().apply {
                    moveTo(frontRight + w * 0.020f, frontTop - h * 0.004f)
                    lineTo(sideRight + w * 0.025f, backTop - h * 0.012f)
                    lineTo(sideRight + w * 0.025f, backTop + h * 0.056f)
                    lineTo(frontRight + w * 0.020f, frontTop + h * 0.064f)
                    close()
                }
                val lidSideLipColor = Color(0xFF4C1D95)
                val lidRibbonPath = Path().apply {
                    moveTo(w * 0.42f, frontTop + h * 0.004f)
                    lineTo(w * 0.55f, backTop - h * 0.012f)
                    lineTo(w * 0.62f, backTop - h * 0.012f)
                    lineTo(w * 0.49f, frontTop + h * 0.004f)
                    close()
                }
                val lidRibbonColor = Color(0xFFFDE047).copy(alpha = 0.90f)

                onDrawBehind {
                    val lidOpen = latestBoxLidOpen.coerceIn(0f, 1f)
                    drawRect(brush = bgBrush)
                    drawRect(brush = boxGlowBrush)
                    drawOval(color = shadowColor, topLeft = shadowTopLeft, size = shadowSize)
                    drawPath(path = cavityPath, brush = cavityBrush)
                    for (i in 0..2) {
                        val c = silhouetteCenters[i]
                        val r = silhouetteRadii[i]
                        val dy = -h * 0.13f * lidOpen * jumpMultipliers[i]
                        withTransform({ translate(left = 0f, top = dy) }) {
                            drawCircle(color = silhouetteGlowColors[i], radius = r * 1.55f, center = c)
                            drawCircle(color = silhouetteCoreColors[i], radius = r, center = c)
                            drawCircle(color = silhouetteSpecColor, radius = r * 0.42f, center = highlightCenters[i])
                        }
                    }
                    drawRect(brush = frontBrush, topLeft = frontRectTopLeft, size = frontRectSize)
                    for (i in 3..4) {
                        val c = silhouetteCenters[i]
                        val r = silhouetteRadii[i]
                        val dy = -h * 0.08f * lidOpen * jumpMultipliers[i]
                        withTransform({ translate(left = 0f, top = dy) }) {
                            drawCircle(color = silhouetteGlowColors[i], radius = r * 1.5f, center = c)
                            drawCircle(color = silhouetteCoreColors[i], radius = r, center = c)
                        }
                    }
                    drawRoundRect(brush = glassBrush, topLeft = glassTopLeft, size = glassSize, cornerRadius = glassCorner)
                    drawRoundRect(color = glassBorderColor, topLeft = glassTopLeft, size = glassSize, cornerRadius = glassCorner, style = glassBorderStroke)
                    drawPath(path = sidePath, brush = sideBrush)
                    drawPath(path = bevelPath, color = bevelColor, style = bevelStroke)
                    withTransform({
                        translate(left = 0f, top = -h * 0.14f * lidOpen)
                        rotate(degrees = -22f * lidOpen, pivot = lidPivot)
                    }) {
                        drawPath(path = lidTopPath, brush = lidTopBrush)
                        drawRect(brush = lidFrontLipBrush, topLeft = lidFrontLipTopLeft, size = lidFrontLipSize)
                        drawPath(path = lidSideLipPath, color = lidSideLipColor)
                        drawPath(path = lidRibbonPath, color = lidRibbonColor)
                    }
                }
            }
    )
}

/**
 * 7. 盲盒 1「Gemini」（`blind_box_1` / `0002`）：蓝紫双色背光晕 + -24° 星轨 + 四色流光内环 + Gemini 图标
 */
@Composable
private fun BlindBoxGeminiMedalArtwork(size: Dp) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                if (this.size.width <= 0f || this.size.height <= 0f) {
                    return@drawWithCache onDrawBehind {}
                }
                val w = this.size.width
                val h = this.size.height
                val badgeCenter = Offset(w * 0.5f, h * 0.5f)
                val bgBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFF60A5FA), Color(0xFF4338CA), Color(0xFF1E1B4B)),
                    center = Offset(w * 0.5f, h * 0.38f),
                    radius = (w * 0.72f).coerceAtLeast(1f)
                )
                val topGlowBrush = createBlindBoxTopGlowBrush(w, h)
                val sparklePath = createBlindBoxSparklePath(w, h)
                val sparkleColor = Color.White.copy(alpha = 0.72f)
                val blueBacklight = Brush.radialGradient(
                    colors = listOf(Color(0xFF4285F4).copy(alpha = 0.26f), Color.Transparent),
                    center = Offset(w * 0.44f, h * 0.46f),
                    radius = (w * 0.46f).coerceAtLeast(1f)
                )
                val violetBacklight = Brush.radialGradient(
                    colors = listOf(Color(0xFF9B72CB).copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(w * 0.58f, h * 0.56f),
                    radius = (w * 0.44f).coerceAtLeast(1f)
                )
                val orbitPath = Path().apply {
                    addOval(Rect(badgeCenter.x - w * 0.41f, badgeCenter.y - h * 0.16f, badgeCenter.x + w * 0.41f, badgeCenter.y + h * 0.16f))
                }
                val orbitBrush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF4285F4).copy(alpha = 0.26f),
                        Color(0xFF9B72CB).copy(alpha = 0.26f),
                        Color(0xFF4285F4).copy(alpha = 0.26f)
                    )
                )
                val orbitStroke = Stroke(width = 1.2.dp.toPx())
                val innerRingRadius = (w * 0.5f - 2.2.dp.toPx()).coerceAtLeast(0f)
                val innerRingBrush = Brush.sweepGradient(
                    colors = listOf(
                        Color(0xFF4285F4).copy(alpha = 0.36f),
                        Color(0xFF9B72CB).copy(alpha = 0.36f),
                        Color(0xFFD96570).copy(alpha = 0.36f),
                        Color(0xFFF4B400).copy(alpha = 0.36f),
                        Color(0xFF34A853).copy(alpha = 0.36f),
                        Color(0xFF4285F4).copy(alpha = 0.36f)
                    ),
                    center = badgeCenter
                )
                val innerRingStroke = Stroke(width = 1.5.dp.toPx())

                onDrawBehind {
                    drawRect(brush = bgBrush)
                    drawRect(brush = topGlowBrush)
                    drawRect(brush = blueBacklight)
                    drawRect(brush = violetBacklight)
                    withTransform({ rotate(degrees = -24f, pivot = badgeCenter) }) {
                        drawPath(path = orbitPath, brush = orbitBrush, style = orbitStroke)
                    }
                    drawPath(path = sparklePath, color = sparkleColor)
                    drawCircle(brush = innerRingBrush, radius = innerRingRadius, center = badgeCenter, style = innerRingStroke)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        BlindBoxCenterIcon(
            iconRes = R.drawable.ic_gemini_color,
            glowColor = Color(0xFF4285F4).copy(alpha = 0.28f),
            iconSize = size * 0.54f
        )
    }
}

/**
 * 8. 盲盒 2「Antigravity」（`blind_box_2` / `0003`）：冰川青背光晕 + 同心引力刻度环 + 反重力粒子尾迹 + Antigravity 图标
 */
@Composable
private fun BlindBoxAntigravityMedalArtwork(size: Dp) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                if (this.size.width <= 0f || this.size.height <= 0f) {
                    return@drawWithCache onDrawBehind {}
                }
                val w = this.size.width
                val h = this.size.height
                val badgeCenter = Offset(w * 0.5f, h * 0.5f)
                val bgBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFF172554)),
                    center = Offset(w * 0.5f, h * 0.38f),
                    radius = (w * 0.72f).coerceAtLeast(1f)
                )
                val topGlowBrush = createBlindBoxTopGlowBrush(w, h)
                val sparklePath = createBlindBoxSparklePath(w, h)
                val sparkleColor = Color.White.copy(alpha = 0.72f)
                val cyanBacklight = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF00B4D8).copy(alpha = 0.28f),
                        Color(0xFF38BDF8).copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.50f, h * 0.48f),
                    radius = (w * 0.48f).coerceAtLeast(1f)
                )
                val ringColor = Color(0xFF38BDF8).copy(alpha = 0.16f)
                val dashedRingRadius = w * 0.5f * 0.63f
                val solidRingRadius = w * 0.5f * 0.78f
                val solidRingStroke = Stroke(width = 1.dp.toPx())
                val dashedRingStroke = Stroke(
                    width = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 10f), 0f)
                )
                val trailStrokeW = 1.4.dp.toPx()
                val heads = arrayOf(
                    Offset(w * 0.20f, h * 0.62f),
                    Offset(w * 0.24f, h * 0.40f),
                    Offset(w * 0.17f, h * 0.50f),
                    Offset(w * 0.80f, h * 0.60f),
                    Offset(w * 0.76f, h * 0.37f),
                    Offset(w * 0.83f, h * 0.48f)
                )
                val t1 = 12.dp.toPx()
                val t2 = 9.dp.toPx()
                val tails = arrayOf(
                    Offset(w * 0.20f, h * 0.62f + t1),
                    Offset(w * 0.24f, h * 0.40f + t2),
                    Offset(w * 0.17f, h * 0.50f + t2),
                    Offset(w * 0.80f, h * 0.60f + t1),
                    Offset(w * 0.76f, h * 0.37f + t2),
                    Offset(w * 0.83f, h * 0.48f + t2)
                )
                val radii = floatArrayOf(2.0.dp.toPx(), 1.6.dp.toPx(), 1.3.dp.toPx(), 2.1.dp.toPx(), 1.5.dp.toPx(), 1.4.dp.toPx())
                val headColors = arrayOf(
                    Color(0xFF38BDF8).copy(alpha = 0.78f),
                    Color(0xFF818CF8).copy(alpha = 0.70f),
                    Color(0xFF22D3EE).copy(alpha = 0.65f),
                    Color(0xFF38BDF8).copy(alpha = 0.76f),
                    Color(0xFF818CF8).copy(alpha = 0.70f),
                    Color(0xFFE0F2FE).copy(alpha = 0.68f)
                )
                val trailColors = arrayOf(
                    Color(0xFF38BDF8).copy(alpha = 0.30f),
                    Color(0xFF818CF8).copy(alpha = 0.26f),
                    Color(0xFF22D3EE).copy(alpha = 0.24f),
                    Color(0xFF38BDF8).copy(alpha = 0.30f),
                    Color(0xFF818CF8).copy(alpha = 0.26f),
                    Color(0xFFE0F2FE).copy(alpha = 0.24f)
                )
                val innerRingRadius = (w * 0.5f - 2.2.dp.toPx()).coerceAtLeast(0f)
                val innerRingBrush = Brush.sweepGradient(
                    colors = listOf(
                        Color(0xFF38BDF8).copy(alpha = 0.34f),
                        Color(0xFF818CF8).copy(alpha = 0.34f),
                        Color(0xFF22D3EE).copy(alpha = 0.34f),
                        Color(0xFF38BDF8).copy(alpha = 0.34f)
                    ),
                    center = badgeCenter
                )
                val innerRingStroke = Stroke(width = 1.5.dp.toPx())

                onDrawBehind {
                    drawRect(brush = bgBrush)
                    drawRect(brush = topGlowBrush)
                    drawRect(brush = cyanBacklight)
                    drawCircle(color = ringColor, radius = dashedRingRadius, center = badgeCenter, style = dashedRingStroke)
                    drawCircle(color = ringColor, radius = solidRingRadius, center = badgeCenter, style = solidRingStroke)
                    for (i in heads.indices) {
                        drawLine(color = trailColors[i], start = tails[i], end = heads[i], strokeWidth = trailStrokeW, cap = StrokeCap.Round)
                        drawCircle(color = headColors[i], radius = radii[i], center = heads[i])
                    }
                    drawPath(path = sparklePath, color = sparkleColor)
                    drawCircle(brush = innerRingBrush, radius = innerRingRadius, center = badgeCenter, style = innerRingStroke)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        BlindBoxCenterIcon(
            iconRes = R.drawable.ic_antigravity,
            glowColor = Color(0xFF00B4D8).copy(alpha = 0.28f),
            iconSize = size * 0.54f
        )
    }
}

@Composable
private fun BlindBoxCenterIcon(
    iconRes: Int,
    glowColor: Color,
    iconSize: Dp
) {
    val iconPainter = painterResource(id = iconRes)
    Icon(
        painter = iconPainter,
        contentDescription = null,
        tint = Color.Black.copy(alpha = 0.38f),
        modifier = Modifier
            .offset(x = 2.5.dp, y = 5.dp)
            .size(iconSize)
            .graphicsLayer {
                scaleX = 1.03f
                scaleY = 1.03f
            }
    )
    Icon(
        painter = iconPainter,
        contentDescription = null,
        tint = glowColor,
        modifier = Modifier
            .size(iconSize)
            .graphicsLayer {
                scaleX = 1.06f
                scaleY = 1.06f
            }
    )
    Icon(
        painter = iconPainter,
        contentDescription = null,
        tint = Color.Unspecified,
        modifier = Modifier.size(iconSize)
    )
}

/**
 * 9. 盲盒 3「Android Studio」（`blind_box_3` / `0004`）：同心工程刻度环 + Android 绿机器人弧顶 + 立体圆规 A 字
 */
@Composable
private fun BlindBoxAndroidStudioMedalArtwork() {
    Spacer(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                if (this.size.width <= 0f || this.size.height <= 0f) {
                    return@drawWithCache onDrawBehind {}
                }
                val w = size.width
                val h = size.height
                val badgeCenter = Offset(w * 0.5f, h * 0.5f)
                val bgBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFF34D399), Color(0xFF0D9488), Color(0xFF113537)),
                    center = Offset(w * 0.5f, h * 0.38f),
                    radius = (w * 0.72f).coerceAtLeast(1f)
                )
                val topGlowBrush = createBlindBoxTopGlowBrush(w, h)
                val sparklePath = createBlindBoxSparklePath(w, h)
                val sparkleColor = Color.White.copy(alpha = 0.72f)
                val ringRadii = floatArrayOf(w * 0.31f, w * 0.39f, w * 0.45f)
                val ringStroke = Stroke(width = (w * 0.008f).coerceAtLeast(1f))
                val ringColor = Color.White.copy(alpha = 0.13f)
                val tickPath = Path().apply {
                    val rIn = w * 0.37f
                    val rOut = w * 0.42f
                    moveTo(badgeCenter.x, badgeCenter.y - rOut)
                    lineTo(badgeCenter.x, badgeCenter.y - rIn)
                    moveTo(badgeCenter.x, badgeCenter.y + rIn)
                    lineTo(badgeCenter.x, badgeCenter.y + rOut)
                    moveTo(badgeCenter.x - rOut, badgeCenter.y)
                    lineTo(badgeCenter.x - rIn, badgeCenter.y)
                    moveTo(badgeCenter.x + rIn, badgeCenter.y)
                    lineTo(badgeCenter.x + rOut, badgeCenter.y)
                }
                val tickStroke = Stroke(width = (w * 0.012f).coerceAtLeast(1.2f), cap = StrokeCap.Round)
                val tickColor = Color(0xFF3DDC84).copy(alpha = 0.34f)
                val glowBrush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF3DDC84).copy(alpha = 0.20f),
                        Color(0xFF4285F4).copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = badgeCenter,
                    radius = (w * 0.42f).coerceAtLeast(1f)
                )

                val domeR = w * 0.19f
                val domeCy = h * 0.61f
                val domePath = Path().apply {
                    arcTo(
                        rect = Rect(badgeCenter.x - domeR, domeCy - domeR, badgeCenter.x + domeR, domeCy + domeR),
                        startAngleDegrees = 180f,
                        sweepAngleDegrees = 180f,
                        forceMoveTo = true
                    )
                    close()
                }
                val domeBrush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF6EE7B7), Color(0xFF3DDC84), Color(0xFF00C853)),
                    startY = h * 0.42f,
                    endY = h * 0.61f
                )
                val antennaPath = Path().apply {
                    moveTo(badgeCenter.x - w * 0.085f, h * 0.45f)
                    lineTo(badgeCenter.x - w * 0.135f, h * 0.37f)
                    moveTo(badgeCenter.x + w * 0.085f, h * 0.45f)
                    lineTo(badgeCenter.x + w * 0.135f, h * 0.37f)
                }
                val antennaStroke = Stroke(width = (w * 0.022f).coerceAtLeast(1.8f), cap = StrokeCap.Round)
                val antennaColor = Color(0xFF3DDC84)
                val eyeLeft = Offset(badgeCenter.x - w * 0.072f, h * 0.535f)
                val eyeRight = Offset(badgeCenter.x + w * 0.072f, h * 0.535f)
                val eyeRadius = w * 0.020f
                val eyeColor = Color(0xFF113537)

                val arcR = w * 0.24f
                val arcCy = h * 0.46f
                val compassArcPath = Path().apply {
                    addArc(
                        oval = Rect(badgeCenter.x - arcR, arcCy - arcR, badgeCenter.x + arcR, arcCy + arcR),
                        startAngleDegrees = 32f,
                        sweepAngleDegrees = 116f
                    )
                }
                val compassArcStroke = Stroke(width = (w * 0.036f).coerceAtLeast(3f), cap = StrokeCap.Round)
                val compassArcBrush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF4285F4), Color(0xFF60A5FA), Color(0xFF3DDC84)),
                    startX = w * 0.28f,
                    endX = w * 0.72f
                )

                val sy = h * 0.022f
                val legShadowPath = Path().apply {
                    moveTo(badgeCenter.x - w * 0.028f, h * 0.31f + sy)
                    lineTo(w * 0.31f, h * 0.75f + sy)
                    moveTo(badgeCenter.x + w * 0.028f, h * 0.31f + sy)
                    lineTo(w * 0.69f, h * 0.75f + sy)
                }
                val legPath = Path().apply {
                    moveTo(badgeCenter.x - w * 0.028f, h * 0.31f)
                    lineTo(w * 0.31f, h * 0.75f)
                    moveTo(badgeCenter.x + w * 0.028f, h * 0.31f)
                    lineTo(w * 0.69f, h * 0.75f)
                }
                val legStroke = Stroke(width = (w * 0.068f).coerceAtLeast(4.5f), cap = StrokeCap.Round, join = StrokeJoin.Round)
                val legShadowColor = Color.Black.copy(alpha = 0.34f)
                val legBrush = Brush.verticalGradient(
                    colors = listOf(Color.White, Color(0xFFE2E8F0)),
                    startY = h * 0.28f,
                    endY = h * 0.76f
                )
                val legBlueEdgePath = Path().apply {
                    moveTo(badgeCenter.x + w * 0.032f, h * 0.32f)
                    lineTo(w * 0.695f, h * 0.74f)
                }
                val legBlueEdgeStroke = Stroke(width = (w * 0.016f).coerceAtLeast(1.5f), cap = StrokeCap.Round)
                val legBlueEdgeColor = Color(0xFF4285F4).copy(alpha = 0.72f)
                val hingeCenter = Offset(badgeCenter.x, h * 0.265f)
                val hingeOuterR = w * 0.068f
                val hingeInnerR = w * 0.028f
                val hingeStroke = Stroke(width = (w * 0.032f).coerceAtLeast(2.5f))
                val hingeBlue = Color(0xFF4285F4)

                onDrawBehind {
                    drawRect(brush = bgBrush)
                    drawRect(brush = topGlowBrush)
                    for (r in ringRadii) {
                        drawCircle(color = ringColor, radius = r, center = badgeCenter, style = ringStroke)
                    }
                    drawPath(path = tickPath, color = tickColor, style = tickStroke)
                    drawRect(brush = glowBrush)
                    drawPath(path = antennaPath, color = antennaColor, style = antennaStroke)
                    drawPath(path = domePath, brush = domeBrush)
                    drawCircle(color = eyeColor, radius = eyeRadius, center = eyeLeft)
                    drawCircle(color = eyeColor, radius = eyeRadius, center = eyeRight)
                    drawPath(path = compassArcPath, brush = compassArcBrush, style = compassArcStroke)
                    drawPath(path = legShadowPath, color = legShadowColor, style = legStroke)
                    drawPath(path = legPath, brush = legBrush, style = legStroke)
                    drawPath(path = legBlueEdgePath, color = legBlueEdgeColor, style = legBlueEdgeStroke)
                    drawCircle(color = eyeColor, radius = hingeOuterR, center = hingeCenter)
                    drawCircle(color = Color.White, radius = hingeOuterR * 0.82f, center = hingeCenter, style = hingeStroke)
                    drawCircle(color = hingeBlue, radius = hingeInnerR, center = hingeCenter)
                    drawPath(path = sparklePath, color = sparkleColor)
                }
            }
    )
}
