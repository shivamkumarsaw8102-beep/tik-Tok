package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.Mark
import com.example.game.RoundStatus
import com.example.game.WinLine
import com.example.ui.theme.LocalGamePalette

private val TrayPadding = 14.dp
private val CellGap = 12.dp

@Composable
fun TicTacToeBoard(
  board: List<Mark?>,
  status: RoundStatus,
  lastMoveIndex: Int?,
  inputEnabled: Boolean,
  onCellClick: (Int) -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalGamePalette.current
  val winState = status as? RoundStatus.Won
  val winningIndices = winState?.line?.indices.orEmpty()
  val isRoundFinished = status !is RoundStatus.InProgress

  Surface(
    modifier = modifier.aspectRatio(1f),
    shape = RoundedCornerShape(30.dp),
    color = palette.boardTray,
    border = BorderStroke(1.5.dp, palette.tileOutline),
    tonalElevation = 2.dp,
    shadowElevation = 10.dp
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(TrayPadding)
    ) {
      Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(CellGap)
      ) {
        for (row in 0 until 3) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(CellGap)
          ) {
            for (col in 0 until 3) {
              val index = row * 3 + col
              val mark = board[index]
              val isWinningCell = index in winningIndices
              val isDimmed = isRoundFinished && !isWinningCell && winState != null
              val canTap = inputEnabled && mark == null && !isRoundFinished

              BoardCell(
                index = index,
                row = row,
                col = col,
                mark = mark,
                isWinningCell = isWinningCell,
                isLastMove = index == lastMoveIndex && !isRoundFinished,
                isDimmed = isDimmed,
                canTap = canTap,
                onClick = { onCellClick(index) },
                modifier = Modifier
                  .weight(1f)
                  .fillMaxHeight()
              )
            }
          }
        }
      }

      if (winState != null) {
        val lineColor = if (winState.winner == Mark.X) palette.markX else palette.markO
        WinningStrikeOverlay(
          winLine = winState.line,
          color = lineColor,
          cellGap = CellGap,
          modifier = Modifier.fillMaxSize()
        )
      }
    }
  }
}

@Composable
private fun BoardCell(
  index: Int,
  row: Int,
  col: Int,
  mark: Mark?,
  isWinningCell: Boolean,
  isLastMove: Boolean,
  isDimmed: Boolean,
  canTap: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalGamePalette.current
  val shape = RoundedCornerShape(20.dp)
  val interactionSource = remember { MutableInteractionSource() }

  val targetBg = when {
    isWinningCell && mark == Mark.X -> palette.markXContainer
    isWinningCell && mark == Mark.O -> palette.markOContainer
    else -> palette.tileSurface
  }
  val targetBorder = when {
    isWinningCell && mark == Mark.X -> palette.markX
    isWinningCell && mark == Mark.O -> palette.markO
    isLastMove && mark == Mark.X -> palette.markX.copy(alpha = 0.45f)
    isLastMove && mark == Mark.O -> palette.markO.copy(alpha = 0.45f)
    else -> palette.tileOutline
  }

  val containerColor by animateColorAsState(
    targetValue = targetBg,
    animationSpec = tween(durationMillis = 220),
    label = "cell_bg"
  )
  val borderColor by animateColorAsState(
    targetValue = targetBorder,
    animationSpec = tween(durationMillis = 220),
    label = "cell_border"
  )
  val cellAlpha by animateFloatAsState(
    targetValue = if (isDimmed) 0.48f else 1f,
    animationSpec = tween(durationMillis = 240),
    label = "cell_alpha"
  )
  val winScale by animateFloatAsState(
    targetValue = if (isWinningCell) 1.03f else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMedium
    ),
    label = "cell_win_scale"
  )

  val cellLabel = if (mark == null) {
    stringResource(R.string.cell_cd_empty, row + 1, col + 1)
  } else {
    stringResource(R.string.cell_cd_filled, row + 1, col + 1, mark.name)
  }

  Surface(
    modifier = modifier
      .testTag("cell_$index")
      .scale(winScale)
      .alpha(cellAlpha)
      .clip(shape)
      .semantics {
        contentDescription = cellLabel
        role = Role.Button
      }
      .clickable(
        enabled = canTap,
        interactionSource = interactionSource,
        indication = ripple(bounded = true),
        onClick = onClick
      ),
    shape = shape,
    color = containerColor,
    border = BorderStroke(if (isWinningCell) 2.5.dp else 1.25.dp, borderColor),
    shadowElevation = if (mark != null || isWinningCell) 3.dp else 1.dp
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(Color.Transparent),
      contentAlignment = Alignment.Center
    ) {
      if (mark != null) {
        val glyphColor = if (mark == Mark.X) palette.markX else palette.markO
        AnimatedMarkGlyph(
          mark = mark,
          color = glyphColor,
          modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
        )
      }
    }
  }
}

@Composable
private fun AnimatedMarkGlyph(
  mark: Mark,
  color: Color,
  modifier: Modifier = Modifier
) {
  val progress = remember(mark) { Animatable(0f) }
  val popScale = remember(mark) { Animatable(0.76f) }

  LaunchedEffect(mark) {
    popScale.animateTo(
      targetValue = 1f,
      animationSpec = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMediumLow
      )
    )
  }
  LaunchedEffect(mark) {
    progress.animateTo(
      targetValue = 1f,
      animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
    )
  }

  Canvas(modifier = modifier.scale(popScale.value)) {
    val strokePx = (size.minDimension * 0.19f).coerceIn(10f, 34f)
    val inset = strokePx / 2f
    val left = inset
    val top = inset
    val right = size.width - inset
    val bottom = size.height - inset

    when (mark) {
      Mark.X -> {
        val firstLeg = (progress.value * 2f).coerceIn(0f, 1f)
        val secondLeg = ((progress.value - 0.45f) / 0.55f).coerceIn(0f, 1f)
        if (firstLeg > 0f) {
          drawLine(
            color = color,
            start = Offset(left, top),
            end = Offset(
              x = left + (right - left) * firstLeg,
              y = top + (bottom - top) * firstLeg
            ),
            strokeWidth = strokePx,
            cap = StrokeCap.Round
          )
        }
        if (secondLeg > 0f) {
          drawLine(
            color = color,
            start = Offset(right, top),
            end = Offset(
              x = right - (right - left) * secondLeg,
              y = top + (bottom - top) * secondLeg
            ),
            strokeWidth = strokePx,
            cap = StrokeCap.Round
          )
        }
      }

      Mark.O -> {
        val diameter = size.minDimension - strokePx
        val offsetX = (size.width - diameter) / 2f
        val offsetY = (size.height - diameter) / 2f
        drawArc(
          color = color,
          startAngle = -90f,
          sweepAngle = 360f * progress.value,
          useCenter = false,
          topLeft = Offset(offsetX, offsetY),
          size = Size(diameter, diameter),
          style = Stroke(width = strokePx, cap = StrokeCap.Round)
        )
      }
    }
  }
}

@Composable
fun MiniMarkGlyph(
  mark: Mark,
  color: Color,
  modifier: Modifier = Modifier
) {
  Canvas(modifier = modifier) {
    val strokePx = (size.minDimension * 0.22f).coerceAtLeast(3f)
    val inset = strokePx / 2f
    when (mark) {
      Mark.X -> {
        drawLine(
          color = color,
          start = Offset(inset, inset),
          end = Offset(size.width - inset, size.height - inset),
          strokeWidth = strokePx,
          cap = StrokeCap.Round
        )
        drawLine(
          color = color,
          start = Offset(size.width - inset, inset),
          end = Offset(inset, size.height - inset),
          strokeWidth = strokePx,
          cap = StrokeCap.Round
        )
      }

      Mark.O -> {
        val diameter = size.minDimension - strokePx
        drawArc(
          color = color,
          startAngle = 0f,
          sweepAngle = 360f,
          useCenter = false,
          topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f),
          size = Size(diameter, diameter),
          style = Stroke(width = strokePx, cap = StrokeCap.Round)
        )
      }
    }
  }
}

@Composable
private fun WinningStrikeOverlay(
  winLine: WinLine,
  color: Color,
  cellGap: Dp,
  modifier: Modifier = Modifier
) {
  val lineProgress = remember(winLine) { Animatable(0f) }

  LaunchedEffect(winLine) {
    lineProgress.animateTo(
      targetValue = 1f,
      animationSpec = tween(durationMillis = 320, delayMillis = 80, easing = FastOutSlowInEasing)
    )
  }

  Canvas(modifier = modifier) {
    val gapPx = cellGap.toPx()
    val cellW = (size.width - gapPx * 2f) / 3f
    val cellH = (size.height - gapPx * 2f) / 3f

    fun centerOf(index: Int): Offset {
      val row = index / 3
      val col = index % 3
      return Offset(
        x = col * (cellW + gapPx) + cellW / 2f,
        y = row * (cellH + gapPx) + cellH / 2f
      )
    }

    val start = centerOf(winLine.startIndex)
    val end = centerOf(winLine.endIndex)
    val dx = end.x - start.x
    val dy = end.y - start.y
    val dist = kotlin.math.hypot(dx, dy).coerceAtLeast(1f)
    val overhang = cellW * 0.22f
    val ux = dx / dist
    val uy = dy / dist
    val pStart = Offset(start.x - ux * overhang, start.y - uy * overhang)
    val pEnd = Offset(end.x + ux * overhang, end.y + uy * overhang)

    val currentEnd = Offset(
      x = pStart.x + (pEnd.x - pStart.x) * lineProgress.value,
      y = pStart.y + (pEnd.y - pStart.y) * lineProgress.value
    )

    val strokePx = (size.minDimension * 0.036f).coerceIn(10f, 22f)
    // Soft halo behind the crisp stroke for instant contrast over marks.
    drawLine(
      color = color.copy(alpha = 0.24f),
      start = pStart,
      end = currentEnd,
      strokeWidth = strokePx * 2.1f,
      cap = StrokeCap.Round
    )
    drawLine(
      color = color,
      start = pStart,
      end = currentEnd,
      strokeWidth = strokePx,
      cap = StrokeCap.Round
    )
  }
}
