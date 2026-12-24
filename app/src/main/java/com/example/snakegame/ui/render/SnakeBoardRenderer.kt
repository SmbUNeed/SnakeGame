package com.example.snakegame.ui.render

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.example.snakegame.modules.enums.Currency
import com.example.snakegame.modules.features.visual.skins.BodyPattern
import com.example.snakegame.modules.features.visual.skins.HeadStyle
import com.example.snakegame.modules.game.Cell
import com.example.snakegame.modules.game.SnakeGridState
import com.example.snakegame.modules.features.visual.themes.EnvironmentTheme
import com.example.snakegame.modules.features.visual.skins.SnakeSkin
import com.example.snakegame.modules.features.visual.themes.AmbientOverlay
import com.example.snakegame.modules.features.visual.themes.GridStyle
import com.example.snakegame.modules.skills.HookPhase
import com.example.snakegame.modules.skills.HookVisualState
import kotlin.Float
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

class SnakeBoardRenderer(
    private val environmentTheme: EnvironmentTheme = EnvironmentTheme(
        id = "default",
        price = 0,
        currency = Currency.Apple,
        gridLineColor = Color(0xFF1F2633),
        wallColor = Color(0xFF90A4AE),
        backgroundMusic = "bgm_default",
    ),
    private val snakeSkin: SnakeSkin = SnakeSkin()
) {
    private val segmentPath = Path()

    fun render(
        drawScope: DrawScope,
        state: SnakeGridState,
        progress: Float = 1f,
        showGridLines: Boolean = true,
        environmentTheme: EnvironmentTheme? = this@SnakeBoardRenderer.environmentTheme,
        snakeSkin: SnakeSkin? = this@SnakeBoardRenderer.snakeSkin,
        eatPulse: Float = 0f,
        hookVisual: HookVisualState? = null,
        ghostCastPulse: Float = 0f,
        slowMoCastPulse: Float = 0f,
        timeMs: Long = System.currentTimeMillis()
    ) = with(drawScope) {
        val cols = state.grid.cols
        val rows = state.grid.rows
        if (cols <= 0 || rows <= 0) return@with

        val theme = environmentTheme ?: this@SnakeBoardRenderer.environmentTheme
        val skin = snakeSkin ?: this@SnakeBoardRenderer.snakeSkin

        val cellWidth = size.width / cols
        val cellHeight = size.height / rows

        drawRect(color = theme.backgroundColor, size = size)

        clipRect(left = 0f, top = 0f, right = size.width, bottom = size.height) {
            if (showGridLines && theme.gridStyle != GridStyle.NONE && theme.gridLineColor != Color.Transparent) {
                drawGrid(cols, rows, cellWidth, cellHeight, theme.gridStyle, theme.gridLineColor)
            }

            drawWalls(state, cellWidth, cellHeight, theme.wallColor)
            drawFood(state, cellWidth, cellHeight, theme.foodColor, timeMs, hookVisual)
            if (hookVisual != null) drawHookEffect(state, hookVisual, progress, cellWidth, cellHeight, Color.Red)
            drawSmoothSnake(
                state = state,
                cellWidth = cellWidth,
                cellHeight = cellHeight,
                progress = progress.coerceIn(0f, 1f),
                skin = skin,
                eatPulse = eatPulse,
                timeMs = timeMs,
                ghostCastPulse = ghostCastPulse
            )
            drawChronoSlowMo(state, timeMs, slowMoCastPulse)
            drawAmbientOverlay(theme.ambientOverlay)
        }
    }

    private fun DrawScope.drawGrid(
        cols: Int,
        rows: Int,
        cellWidth: Float,
        cellHeight: Float,
        style: GridStyle,
        color: Color
    ) {
        when (style) {
            GridStyle.LINES -> {
                for (x in 1 until cols) {
                    val lineX = x * cellWidth
                    drawLine(color, Offset(lineX, 0f), Offset(lineX, size.height), strokeWidth = 1f)
                }
                for (y in 1 until rows) {
                    val lineY = y * cellHeight
                    drawLine(color, Offset(0f, lineY), Offset(size.width, lineY), strokeWidth = 1f)
                }
            }

            GridStyle.DOTS -> {
                val radius = (minOf(cellWidth, cellHeight) * 0.055f).coerceIn(1.5f, 4f)
                for (x in 1 until cols) {
                    for (y in 1 until rows) {
                        drawCircle(
                            color = color,
                            radius = radius,
                            center = Offset(x * cellWidth, y * cellHeight)
                        )
                    }
                }
            }

            GridStyle.CROSSES -> {
                val arm = (minOf(cellWidth, cellHeight) * 0.1f).coerceIn(2.5f, 7f)
                for (x in 1 until cols) {
                    for (y in 1 until rows) {
                        val cx = x * cellWidth
                        val cy = y * cellHeight
                        drawLine(color, Offset(cx - arm, cy), Offset(cx + arm, cy), strokeWidth = 1.2f)
                        drawLine(color, Offset(cx, cy - arm), Offset(cx, cy + arm), strokeWidth = 1.2f)
                    }
                }
            }

            GridStyle.NONE -> Unit
        }
    }

    private fun DrawScope.drawAmbientOverlay(overlay: AmbientOverlay) {
        when (overlay) {
            AmbientOverlay.NONE -> Unit

            AmbientOverlay.SCANLINES -> {
                val step = 6f
                var y = 0f
                while (y < size.height) {
                    drawLine(
                        color = Color.Black.copy(alpha = 0.16f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.5f
                    )
                    y += step
                }
            }

            AmbientOverlay.VIGNETTE -> {
                val radius = maxOf(size.width, size.height) * 0.72f
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f)),
                        center = Offset(size.width / 2f, size.height / 2f),
                        radius = radius
                    ),
                    size = size
                )
            }
        }
    }

    private fun DrawScope.drawWalls(
        state: SnakeGridState,
        cellWidth: Float,
        cellHeight: Float,
        color: Color
    ) {
        val cellMin = minOf(cellWidth, cellHeight)
        val thickness = cellMin * 0.18f
        val cornerRadius = CornerRadius(thickness * 0.5f, thickness * 0.5f)
        val inset = cellMin * 0.06f

        val borderColor = Color.White.copy(alpha = 0.14f)
        val glowColor = color.copy(alpha = 0.22f)

        for (wall in state.grid.walls) {
            val a = wall.a
            val b = wall.b
            val (topLeft, rectSize) = when {
                a.x == b.x -> {
                    val topRow = minOf(a.y, b.y) + 1
                    val tl = Offset(a.x * cellWidth + inset, topRow * cellHeight - thickness / 2f)
                    val sz = Size((cellWidth - inset * 2f).coerceAtLeast(thickness), thickness)
                    tl to sz
                }
                a.y == b.y -> {
                    val leftCol = minOf(a.x, b.x) + 1
                    val tl = Offset(leftCol * cellWidth - thickness / 2f, a.y * cellHeight + inset)
                    val sz = Size(thickness, (cellHeight - inset * 2f).coerceAtLeast(thickness))
                    tl to sz
                }
                else -> continue
            }

            drawRoundRect(
                color = glowColor,
                topLeft = Offset(topLeft.x - 1.5f, topLeft.y - 1.5f),
                size = Size(rectSize.width + 3f, rectSize.height + 3f),
                cornerRadius = cornerRadius
            )
            drawRoundRect(color = color, topLeft = topLeft, size = rectSize, cornerRadius = cornerRadius)
            drawRoundRect(
                color = borderColor,
                topLeft = topLeft,
                size = rectSize,
                cornerRadius = cornerRadius,
                style = Stroke(width = 1f)
            )
        }
    }

    private fun DrawScope.drawFood(
        state: SnakeGridState,
        cellWidth: Float,
        cellHeight: Float,
        foodColor: Color,
        timeMs: Long,
        hookVisual: HookVisualState? = null
    ) {
        state.food?.let { apple ->
            if (hookVisual != null && apple == hookVisual.target && hookVisual.phase == HookPhase.PULLING_IN) {
                return
            }

            val pulse = 1f + 0.06f * sin(timeMs / 240.0).toFloat()
            val padX = cellWidth * 0.14f
            val padY = cellHeight * 0.14f
            val w = (cellWidth - padX * 2f) * pulse
            val h = (cellHeight - padY * 2f) * pulse
            val cx = (apple.x + 0.5f) * cellWidth
            val cy = (apple.y + 0.5f) * cellHeight

            drawOval(
                color = foodColor,
                topLeft = Offset(cx - w / 2f, cy - h / 2f),
                size = Size(w, h)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.35f),
                radius = minOf(w, h) * 0.14f,
                center = Offset(cx - w * 0.18f, cy - h * 0.18f)
            )
        }
    }

    private fun shortestCellDelta(from: Int, to: Int, size: Int): Int {
        var d = to - from
        val half = size / 2
        if (d > half) d -= size
        if (d < -half) d += size
        return d
    }

    private fun DrawScope.drawSmoothSnake(
        state: SnakeGridState,
        cellWidth: Float,
        cellHeight: Float,
        progress: Float,
        skin: SnakeSkin,
        eatPulse: Float,
        timeMs: Long,
        ghostCastPulse: Float
    ) {
        val current = state.snake
        if (current.isEmpty()) return
        val prev = state.previousSnake
        val cols = state.grid.cols
        val rows = state.grid.rows

        fun cellCenter(cell: Cell): Offset = Offset(
            x = (cell.x + 0.5f) * cellWidth,
            y = (cell.y + 0.5f) * cellHeight
        )

        fun lerpOffset(a: Offset, b: Offset, t: Float): Offset = Offset(
            x = a.x + (b.x - a.x) * t,
            y = a.y + (b.y - a.y) * t
        )

        val strokeWidth = minOf(cellWidth, cellHeight) * 0.78f
        val maxSegmentDx = cellWidth * 1.5f
        val maxSegmentDy = cellHeight * 1.5f
        val bodyAlpha = skin.bodyAlpha.coerceIn(0.15f, 1f) * if (state.isGameOver) 0.78f else 1f

        data class SegmentVisual(val primary: Offset, val ghost: Offset?)

        val visuals = current.mapIndexed { index, currCell ->
            val prevCell = prev.getOrElse(index) { prev.lastOrNull() ?: currCell }
            val dxCells = currCell.x - prevCell.x
            val dyCells = currCell.y - prevCell.y
            val wrappedX = abs(dxCells) > 1
            val wrappedY = abs(dyCells) > 1

            if (!wrappedX && !wrappedY) {
                SegmentVisual(
                    primary = lerpOffset(cellCenter(prevCell), cellCenter(currCell), progress),
                    ghost = null
                )
            } else {
                val outCellX = when {
                    dxCells < -1 -> cols
                    dxCells > 1 -> -1
                    else -> prevCell.x
                }
                val inCellX = when {
                    dxCells < -1 -> -1
                    dxCells > 1 -> cols
                    else -> currCell.x
                }
                val outCellY = when {
                    dyCells < -1 -> rows
                    dyCells > 1 -> -1
                    else -> prevCell.y
                }
                val inCellY = when {
                    dyCells < -1 -> -1
                    dyCells > 1 -> rows
                    else -> currCell.y
                }

                val startCenter = cellCenter(prevCell)
                val endCenter = cellCenter(currCell)
                val outTarget = Offset((outCellX + 0.5f) * cellWidth, (outCellY + 0.5f) * cellHeight)
                val inStart = Offset((inCellX + 0.5f) * cellWidth, (inCellY + 0.5f) * cellHeight)

                SegmentVisual(
                    primary = lerpOffset(inStart, endCenter, progress),
                    ghost = if (progress < 0.999f) lerpOffset(startCenter, outTarget, progress) else null
                )
            }
        }

        fun segmentColor(index: Int, total: Int): Color {
            val t = if (total <= 1) 0f else (index.coerceAtLeast(1) - 1).toFloat() / (total - 1).coerceAtLeast(1)
            val base = if (index == 0) skin.head else lerp(skin.bodyStartColor, skin.bodyEndColor, t)
            return base.copy(alpha = base.alpha * bodyAlpha)
        }

        val primaryPoints = visuals.map { it.primary }
        val ghostPoints = visuals.map { it.ghost }

        fun drawBodySegment(
            p1: Offset,
            p2: Offset,
            segmentIndex: Int,
            total: Int,
            pulseWave: Float,
            alphaMultiplier: Float
        ) {
            if (abs(p2.x - p1.x) > maxSegmentDx || abs(p2.y - p1.y) > maxSegmentDy) return

            var segColor = segmentColor(segmentIndex, total).let {
                it.copy(alpha = it.alpha * alphaMultiplier)
            }

            when (skin.bodyPattern) {
                BodyPattern.SOLID -> Unit
                BodyPattern.STRIPES -> {
                    if (segmentIndex % 2 == 0) {
                        segColor = lerp(
                            segColor,
                            skin.accentColor.copy(alpha = bodyAlpha * alphaMultiplier),
                            0.45f
                        )
                    }
                }
                BodyPattern.PULSE -> {
                    val dist = abs(segmentIndex - pulseWave)
                    if (dist < 1.3f) {
                        val boost = (1f - dist / 1.3f) * 0.55f
                        segColor = lerp(
                            segColor,
                            skin.accentColor.copy(alpha = bodyAlpha * alphaMultiplier),
                            boost
                        )
                    }
                }
                BodyPattern.DOTS -> Unit
            }

            segmentPath.reset()
            segmentPath.moveTo(p1.x, p1.y)
            segmentPath.lineTo(p2.x, p2.y)
            drawPath(
                path = segmentPath,
                color = segColor,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            if (skin.bodyPattern == BodyPattern.DOTS && segmentIndex % 2 == 1) {
                drawCircle(
                    color = skin.accentColor.copy(alpha = 0.55f * bodyAlpha * alphaMultiplier),
                    radius = strokeWidth * 0.16f,
                    center = Offset((p1.x + p2.x) * 0.5f, (p1.y + p2.y) * 0.5f)
                )
            }
        }

        fun drawChain(points: List<Offset?>, alphaMultiplier: Float) {
            if (points.size < 2) return
            val pulseWave = ((timeMs % 900L) / 900f) * points.size
            val connected = BooleanArray(points.size)

            for (i in 1 until points.size) {
                val p1 = points[i - 1] ?: continue
                val p2 = points[i] ?: continue
                if (abs(p2.x - p1.x) > maxSegmentDx || abs(p2.y - p1.y) > maxSegmentDy) continue

                drawBodySegment(p1, p2, i, points.size, pulseWave, alphaMultiplier)
                connected[i - 1] = true
                connected[i] = true
            }

            for (i in points.indices) {
                val pt = points[i] ?: continue
                if (!connected[i]) {
                    drawCircle(
                        color = segmentColor(i, points.size).let {
                            it.copy(alpha = it.alpha * alphaMultiplier)
                        },
                        radius = strokeWidth * 0.5f,
                        center = pt
                    )
                }
            }
        }

        drawChain(primaryPoints, alphaMultiplier = 1f)
        drawChain(ghostPoints, alphaMultiplier = 0.9f)

        if (state.isGhostActive) {
            val ghostTint = Color(0xFF4DD0E1)
            val coreGlow = Color(0xFFB2EBF2)
            val pulse = (0.78f + 0.22f * sin(timeMs / 110.0).toFloat()).coerceIn(0.5f, 1f)

            for (i in 1 until primaryPoints.size) {
                val p1 = primaryPoints[i - 1]
                val p2 = primaryPoints[i]
                if (abs(p2.x - p1.x) > maxSegmentDx || abs(p2.y - p1.y) > maxSegmentDy) continue

                segmentPath.reset()
                segmentPath.moveTo(p1.x, p1.y)
                segmentPath.lineTo(p2.x, p2.y)
                drawPath(
                    path = segmentPath,
                    color = ghostTint.copy(alpha = 0.24f * pulse),
                    style = Stroke(width = strokeWidth * 1.48f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = segmentPath,
                    color = coreGlow.copy(alpha = 0.42f * pulse),
                    style = Stroke(width = strokeWidth * 1.12f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            val sparkCount = (primaryPoints.size).coerceIn(4, 10)
            for (k in 0 until sparkCount) {
                val idx = (k * primaryPoints.size) / sparkCount
                val base = primaryPoints[idx]
                val phase = (timeMs / 420.0 + k * 1.37)
                val ox = cos(phase).toFloat() * strokeWidth * 0.62f
                val oy = sin(phase * 1.3).toFloat() * strokeWidth * 0.62f
                val alpha = (0.35f + 0.45f * ((sin(phase * 2.1) + 1.0) * 0.5)).toFloat()

                drawCircle(
                    color = coreGlow.copy(alpha = alpha),
                    radius = strokeWidth * 0.085f,
                    center = Offset(base.x + ox, base.y + oy)
                )
            }
        }

        if (ghostCastPulse > 0.01f) {
            val flashAlpha = ghostCastPulse.coerceIn(0f, 1f) * 0.55f
            for (i in 1 until primaryPoints.size) {
                val p1 = primaryPoints[i - 1]
                val p2 = primaryPoints[i]
                if (abs(p2.x - p1.x) > maxSegmentDx || abs(p2.y - p1.y) > maxSegmentDy) continue

                segmentPath.reset()
                segmentPath.moveTo(p1.x, p1.y)
                segmentPath.lineTo(p2.x, p2.y)
                drawPath(
                    path = segmentPath,
                    color = Color.White.copy(alpha = flashAlpha),
                    style = Stroke(width = strokeWidth * (1.1f + 0.4f * (1f - ghostCastPulse)), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }

        ghostPoints.firstOrNull()?.let { ghostHead ->
            drawCircle(
                color = skin.head.copy(alpha = if (state.isGameOver) 0.75f else 0.9f),
                radius = strokeWidth * 0.56f,
                center = ghostHead
            )
        }

        visuals.forEachIndexed { index, seg ->
            val g = seg.ghost ?: return@forEachIndexed
            drawCircle(
                color = segmentColor(index, primaryPoints.size),
                radius = strokeWidth * 0.5f,
                center = g
            )
        }

        val headCenter = primaryPoints.first()

        val dirVector = if (current.size >= 2) {
            val headCell = current[0]
            val neckCell = current[1]
            val dxCells = shortestCellDelta(neckCell.x, headCell.x, cols)
            val dyCells = shortestCellDelta(neckCell.y, headCell.y, rows)

            val wrappedBetweenHeadAndNeck = abs(headCell.x - neckCell.x) > 1 || abs(headCell.y - neckCell.y) > 1
            val rawOffset = if (wrappedBetweenHeadAndNeck) {
                Offset(dxCells * cellWidth, dyCells * cellHeight)
            } else {
                headCenter - primaryPoints[1]
            }

            val len = hypot(rawOffset.x, rawOffset.y)
            if (len > 0.001f) Offset(rawOffset.x / len, rawOffset.y / len) else Offset(1f, 0f)
        } else {
            Offset(1f, 0f)
        }

        val perpVector = Offset(-dirVector.y, dirVector.x)

        val tonguePhase = ((timeMs % 1400L) / 1400f)
        val tongueExtend = if (tonguePhase < 0.25f) {
            sin((tonguePhase / 0.25f) * Math.PI).toFloat()
        } else {
            0f
        }

        val breathScale = if (state.isGameOver) 0.94f else 1f + 0.04f * sin(timeMs / 260.0).toFloat()
        val eatScale = 1f + 0.24f * eatPulse.coerceIn(0f, 1f)
        val headRadius = strokeWidth * 0.56f * breathScale * eatScale

        if (!state.isGameOver && tongueExtend > 0.05f) {
            val tongueStart = headCenter + dirVector * (headRadius * 0.85f)
            val tongueTip = tongueStart + dirVector * (strokeWidth * 0.42f * tongueExtend)
            val forkOffset = strokeWidth * 0.14f * tongueExtend
            val leftFork = tongueTip + dirVector * forkOffset + perpVector * forkOffset
            val rightFork = tongueTip + dirVector * forkOffset - perpVector * forkOffset

            val tonguePath = Path().apply {
                moveTo(tongueStart.x, tongueStart.y)
                lineTo(tongueTip.x, tongueTip.y)
                moveTo(tongueTip.x, tongueTip.y)
                lineTo(leftFork.x, leftFork.y)
                moveTo(tongueTip.x, tongueTip.y)
                lineTo(rightFork.x, rightFork.y)
            }
            drawPath(
                path = tonguePath,
                color = skin.tongueColor,
                style = Stroke(width = strokeWidth * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        val headColor = skin.head.copy(alpha = if (state.isGameOver) 0.85f else 1f)
        drawCircle(color = headColor, radius = headRadius, center = headCenter)
        drawCircle(
            color = headColor,
            radius = headRadius * 0.84f,
            center = headCenter + dirVector * (headRadius * 0.35f)
        )

        if (skin.headStyle == HeadStyle.CROWN) {
            val crownBase = headCenter - perpVector * (headRadius * 0.45f)
            val crownTip = headCenter - perpVector * (headRadius * 0.95f)
            drawCircle(color = Color(0xFFFFF59D), radius = headRadius * 0.22f, center = crownTip)
            drawLine(
                color = Color(0xFFFFD54F),
                start = crownBase,
                end = crownTip,
                strokeWidth = strokeWidth * 0.12f,
                cap = StrokeCap.Round
            )
        }

        val eyeScale = if (state.isGameOver) 1f else (1f + 0.18f * eatPulse.coerceIn(0f, 1f))
        val eyeForward = headRadius * 0.28f
        val eyeSide = headRadius * 0.42f
        val eyeRadius = strokeWidth * 0.11f * eyeScale
        val leftEye = headCenter + dirVector * eyeForward + perpVector * eyeSide
        val rightEye = headCenter + dirVector * eyeForward - perpVector * eyeSide

        if (!state.isGameOver && skin.headStyle == HeadStyle.BLUSH) {
            val blushOffset = dirVector * (headRadius * 0.05f)
            drawCircle(
                color = skin.accentColor.copy(alpha = 0.42f),
                radius = headRadius * 0.22f,
                center = leftEye + perpVector * (headRadius * 0.32f) + blushOffset
            )
            drawCircle(
                color = skin.accentColor.copy(alpha = 0.42f),
                radius = headRadius * 0.22f,
                center = rightEye - perpVector * (headRadius * 0.32f) + blushOffset
            )
        }

        if (state.isGameOver) {
            val crossColor = if (headColor.luminance() < 0.25f) Color.White else Color(0xFF11181C)
            val crossRadius = eyeRadius * 1.35f
            val crossStroke = strokeWidth * 0.065f
            drawDeathCross(leftEye, crossRadius, crossStroke, crossColor)
            drawDeathCross(rightEye, crossRadius, crossStroke, crossColor)
        } else {
            val eyeColor = Color(0xFF11181C)
            drawCircle(color = eyeColor, radius = eyeRadius, center = leftEye)
            drawCircle(color = eyeColor, radius = eyeRadius, center = rightEye)

            val glintRadius = eyeRadius * 0.42f
            val glintOffset = dirVector * (eyeRadius * 0.25f) + perpVector * (eyeRadius * 0.15f) - Offset(0f, eyeRadius * 0.22f)
            drawCircle(color = Color.White.copy(alpha = 0.9f), radius = glintRadius, center = leftEye + glintOffset)
            drawCircle(color = Color.White.copy(alpha = 0.9f), radius = glintRadius, center = rightEye + glintOffset)

            if (skin.headStyle == HeadStyle.VISOR) {
                drawLine(
                    color = skin.accentColor.copy(alpha = 0.85f),
                    start = leftEye + perpVector * (eyeRadius * 0.6f),
                    end = rightEye - perpVector * (eyeRadius * 0.6f),
                    strokeWidth = eyeRadius * 1.15f,
                    cap = StrokeCap.Round
                )
            } else if (skin.headStyle == HeadStyle.FROST) {
                val frostColor = Color(0xFFE1F5FE).copy(alpha = 0.75f)
                for (k in -1..1) {
                    val angle = k * 0.45f
                    val dir = Offset(
                        dirVector.x * cos(angle) - dirVector.y * sin(angle),
                        dirVector.x * sin(angle) + dirVector.y * cos(angle)
                    )
                    drawLine(
                        color = frostColor,
                        start = headCenter + dirVector * (headRadius * 0.75f),
                        end = headCenter + dir * (headRadius * 1.25f),
                        strokeWidth = strokeWidth * 0.06f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }

    private fun DrawScope.drawDeathCross(
        center: Offset,
        radius: Float,
        stroke: Float,
        color: Color
    ) {
        val d = radius * 0.72f
        drawLine(
            color = color,
            start = Offset(center.x - d, center.y - d),
            end = Offset(center.x + d, center.y + d),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(center.x - d, center.y + d),
            end = Offset(center.x + d, center.y - d),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }

    private fun DrawScope.drawHookEffect(
        state: SnakeGridState,
        hook: HookVisualState,
        progress: Float,
        cellWidth: Float,
        cellHeight: Float,
        color: Color = Color(0xFF38BDF8)
    ) {
        val headPos = resolveCurrentHeadCenter(
            state = state,
            fallbackCell = hook.from,
            progress = progress,
            cellWidth = cellWidth,
            cellHeight = cellHeight
        )
        val appleHome = Offset((hook.target.x + 0.5f) * cellWidth, (hook.target.y + 0.5f) * cellHeight)

        val (tipPos, applePos) = when (hook.phase) {
            HookPhase.FLYING_OUT -> {
                val t = hook.flyProgress
                val tip = Offset(
                    headPos.x + (appleHome.x - headPos.x) * t,
                    headPos.y + (appleHome.y - headPos.y) * t
                )
                tip to appleHome
            }
            HookPhase.PULLING_IN -> {
                val t = hook.pullProgress
                val pos = Offset(
                    appleHome.x + (headPos.x - appleHome.x) * t,
                    appleHome.y + (headPos.y - appleHome.y) * t
                )
                pos to pos
            }
        }

        drawLine(
            color = color,
            start = headPos,
            end = tipPos,
            strokeWidth = minOf(cellWidth, cellHeight) * 0.14f,
            cap = StrokeCap.Round
        )
        drawCircle(color = color, radius = minOf(cellWidth, cellHeight) * 0.18f, center = tipPos)

        val r = minOf(cellWidth, cellHeight) * 0.34f
        drawOval(
            color = Color(0xFFFF5252),
            topLeft = Offset(applePos.x - r, applePos.y - r),
            size = Size(r * 2f, r * 2f)
        )
    }

    private fun resolveCurrentHeadCenter(
        state: SnakeGridState,
        fallbackCell: Cell,
        progress: Float,
        cellWidth: Float,
        cellHeight: Float
    ): Offset {
        val currHead = state.snake.firstOrNull() ?: fallbackCell
        val prevHead = state.previousSnake.firstOrNull() ?: currHead

        val wrapped = abs(currHead.x - prevHead.x) > 1 || abs(currHead.y - prevHead.y) > 1
        val startCell = if (wrapped) currHead else prevHead

        val t = progress.coerceIn(0f, 1f)
        val x = startCell.x + (currHead.x - startCell.x) * t
        val y = startCell.y + (currHead.y - startCell.y) * t
        return Offset((x + 0.5f) * cellWidth, (y + 0.5f) * cellHeight)
    }

    private fun DrawScope.drawChronoSlowMo(
        state: SnakeGridState,
        timeMs: Long,
        castPulse: Float
    ) {
        val active = state.isSlowMoActive
        if (!active && castPulse <= 0.01f) return

        val center = Offset(size.width * 0.5f, size.height * 0.5f)
        val maxRadius = hypot(size.width, size.height) * 0.5f

        if (active) {
            val breath = 1f + 0.025f * sin(timeMs / 480.0).toFloat()
            val domeRadius = maxRadius * 0.96f * breath

            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF1A1033).copy(alpha = 0.14f),
                        0.55f to Color(0xFF3B1D7A).copy(alpha = 0.24f),
                        0.88f to Color(0xFF6D28D9).copy(alpha = 0.34f),
                        1.0f to Color(0xFF090514).copy(alpha = 0.55f)
                    ),
                    center = center,
                    radius = domeRadius
                ),
                radius = domeRadius,
                center = center
            )

            drawCircle(
                color = Color(0xFFA78BFA).copy(alpha = 0.45f),
                radius = domeRadius * 0.985f,
                center = center,
                style = Stroke(width = 3f)
            )
            drawCircle(
                color = Color(0xFF38BDF8).copy(alpha = 0.18f),
                radius = domeRadius * 0.94f,
                center = center,
                style = Stroke(width = 1.5f)
            )

            val slowPhase = timeMs / 2400.0
            val count = 14
            for (i in 0 until count) {
                val angle = slowPhase * (if (i % 2 == 0) 1.0 else -1.0) + i * 0.45
                val distFactor = 0.18f + 0.68f * (((i * 37) % 100) / 100f)
                val r = maxRadius * distFactor
                val px = center.x + cos(angle).toFloat() * r
                val py = center.y + sin(angle).toFloat() * r
                val alpha = 0.25f + 0.35f * ((sin(slowPhase * 2.0 + i) + 1.0) * 0.5).toFloat()

                drawCircle(
                    color = Color(0xFFE9D5FF).copy(alpha = alpha),
                    radius = if (i % 3 == 0) 2.6f else 1.6f,
                    center = Offset(px, py)
                )
            }
        }

        if (castPulse > 0.01f) {
            val p = (1f - castPulse).coerceIn(0f, 1f)
            val waveRadius = maxRadius * (0.15f + 0.92f * p)
            drawCircle(
                color = Color(0xFFC4B5FD).copy(alpha = castPulse * 0.75f),
                radius = waveRadius,
                center = center,
                style = Stroke(width = 6f * castPulse + 1.5f)
            )
        }
    }
}