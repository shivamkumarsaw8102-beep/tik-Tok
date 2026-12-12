package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.BotDifficulty
import com.example.game.GameMode
import com.example.game.Mark
import com.example.game.RoundStatus
import com.example.game.TicTacToeUiState
import com.example.ui.theme.LocalGamePalette

@Composable
fun TicTacToeScreen(
  uiState: TicTacToeUiState,
  onCellTapped: (Int) -> Unit,
  onModeSelected: (GameMode) -> Unit,
  onDifficultySelected: (BotDifficulty) -> Unit,
  onSwapHumanMark: () -> Unit,
  onNewRound: () -> Unit,
  onUndo: () -> Unit,
  onToggleSound: () -> Unit,
  onToggleHaptics: () -> Unit,
  onRequestResetScores: () -> Unit,
  onDismissResetScores: () -> Unit,
  onConfirmResetScores: () -> Unit
) {
  val colors = MaterialTheme.colorScheme
  val palette = LocalGamePalette.current
  val haptics = LocalHapticFeedback.current

  fun performHaptic(strong: Boolean = false) {
    if (!uiState.hapticsEnabled) return
    val type = if (strong) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
    haptics.performHapticFeedback(type)
  }

  Scaffold(
    containerColor = Color.Transparent,
    contentWindowInsets = WindowInsets(0, 0, 0, 0)
  ) { innerPadding ->
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .background(colors.background)
        .drawBehind {
          drawRect(
            brush = Brush.radialGradient(
              colors = listOf(palette.canvasGlow, colors.background),
              center = Offset(size.width * 0.5f, size.height * 0.16f),
              radius = size.maxDimension * 0.78f
            )
          )
        }
        .padding(innerPadding)
        .statusBarsPadding()
        .navigationBarsPadding()
    ) {
      val isWide = maxWidth >= 680.dp && maxWidth > maxHeight

      if (isWide) {
        Row(
          modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 1040.dp)
            .align(Alignment.Center)
            .padding(horizontal = 28.dp, vertical = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(32.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(
            modifier = Modifier
              .weight(1f)
              .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween
          ) {
            HeaderBar(
              roundNumber = uiState.roundNumber,
              streakCount = uiState.scoreboard.streakCount,
              streakHolder = uiState.scoreboard.streakHolder,
              soundEnabled = uiState.soundEnabled,
              hapticsEnabled = uiState.hapticsEnabled,
              onToggleSound = {
                performHaptic()
                onToggleSound()
              },
              onToggleHaptics = onToggleHaptics
            )
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
              ModeSelector(
                selectedMode = uiState.mode,
                onModeSelected = {
                  performHaptic()
                  onModeSelected(it)
                }
              )
              DifficultyStrip(
                visible = uiState.mode == GameMode.VS_BOT,
                selectedDifficulty = uiState.difficulty,
                humanMark = uiState.humanMark,
                onDifficultySelected = {
                  performHaptic()
                  onDifficultySelected(it)
                },
                onSwapHumanMark = {
                  performHaptic()
                  onSwapHumanMark()
                }
              )
              ScoreboardRow(uiState = uiState)
            }
            BottomControls(
              canUndo = uiState.canUndo,
              roundFinished = uiState.status !is RoundStatus.InProgress,
              hasScores = uiState.scoreboard.xWins > 0 || uiState.scoreboard.oWins > 0 || uiState.scoreboard.draws > 0,
              onUndo = {
                performHaptic()
                onUndo()
              },
              onNewRound = {
                performHaptic(strong = true)
                onNewRound()
              },
              onResetScores = {
                performHaptic()
                onRequestResetScores()
              }
            )
          }

          Column(
            modifier = Modifier
              .weight(1f)
              .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
          ) {
            StatusBanner(uiState = uiState)
            Spacer(modifier = Modifier.height(16.dp))
            TicTacToeBoard(
              board = uiState.board,
              status = uiState.status,
              lastMoveIndex = uiState.lastMoveIndex,
              inputEnabled = !uiState.isBotThinking,
              onCellClick = { idx ->
                performHaptic()
                onCellTapped(idx)
              },
              modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
            )
          }
        }
      } else {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 520.dp)
            .align(Alignment.Center)
            .padding(horizontal = 20.dp, vertical = 12.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          HeaderBar(
            roundNumber = uiState.roundNumber,
            streakCount = uiState.scoreboard.streakCount,
            streakHolder = uiState.scoreboard.streakHolder,
            soundEnabled = uiState.soundEnabled,
            hapticsEnabled = uiState.hapticsEnabled,
            onToggleSound = {
              performHaptic()
              onToggleSound()
            },
            onToggleHaptics = onToggleHaptics
          )

          Spacer(modifier = Modifier.height(14.dp))

          ModeSelector(
            selectedMode = uiState.mode,
            onModeSelected = {
              performHaptic()
              onModeSelected(it)
            }
          )

          DifficultyStrip(
            visible = uiState.mode == GameMode.VS_BOT,
            selectedDifficulty = uiState.difficulty,
            humanMark = uiState.humanMark,
            onDifficultySelected = {
              performHaptic()
              onDifficultySelected(it)
            },
            onSwapHumanMark = {
              performHaptic()
              onSwapHumanMark()
            },
            modifier = Modifier.padding(top = 10.dp)
          )

          Spacer(modifier = Modifier.height(14.dp))

          ScoreboardRow(uiState = uiState)

          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth(),
            contentAlignment = Alignment.Center
          ) {
            Column(
              modifier = Modifier.fillMaxWidth(),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              StatusBanner(uiState = uiState)
              Spacer(modifier = Modifier.height(14.dp))
              TicTacToeBoard(
                board = uiState.board,
                status = uiState.status,
                lastMoveIndex = uiState.lastMoveIndex,
                inputEnabled = !uiState.isBotThinking,
                onCellClick = { idx ->
                  performHaptic()
                  onCellTapped(idx)
                },
                modifier = Modifier
                  .fillMaxWidth()
                  .widthIn(max = 392.dp)
              )
            }
          }

          BottomControls(
            canUndo = uiState.canUndo,
            roundFinished = uiState.status !is RoundStatus.InProgress,
            hasScores = uiState.scoreboard.xWins > 0 || uiState.scoreboard.oWins > 0 || uiState.scoreboard.draws > 0,
            onUndo = {
              performHaptic()
              onUndo()
            },
            onNewRound = {
              performHaptic(strong = true)
              onNewRound()
            },
            onResetScores = {
              performHaptic()
              onRequestResetScores()
            }
          )
        }
      }
    }
  }

  if (uiState.showResetDialog) {
    AlertDialog(
      onDismissRequest = onDismissResetScores,
      title = {
        Text(
          text = stringResource(R.string.reset_dialog_title),
          style = MaterialTheme.typography.headlineSmall
        )
      },
      text = {
        Text(
          text = stringResource(R.string.reset_dialog_message),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      },
      confirmButton = {
        Button(
          onClick = {
            performHaptic(strong = true)
            onConfirmResetScores()
          },
          modifier = Modifier.testTag("confirm_reset_button")
        ) {
          Text(text = stringResource(R.string.reset_dialog_confirm))
        }
      },
      dismissButton = {
        TextButton(
          onClick = onDismissResetScores,
          modifier = Modifier.testTag("cancel_reset_button")
        ) {
          Text(text = stringResource(R.string.reset_dialog_cancel))
        }
      }
    )
  }
}

@Composable
private fun HeaderBar(
  roundNumber: Int,
  streakCount: Int,
  streakHolder: Mark?,
  soundEnabled: Boolean,
  hapticsEnabled: Boolean,
  onToggleSound: () -> Unit,
  onToggleHaptics: () -> Unit
) {
  val colors = MaterialTheme.colorScheme
  val palette = LocalGamePalette.current

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.headlineMedium,
        color = colors.onBackground
      )
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = stringResource(R.string.round_label, roundNumber),
          style = MaterialTheme.typography.labelMedium,
          color = colors.onSurfaceVariant
        )
        if (streakCount >= 2 && streakHolder != null) {
          val streakColor = if (streakHolder == Mark.X) palette.markX else palette.markO
          val streakBg = if (streakHolder == Mark.X) palette.markXContainer else palette.markOContainer
          Surface(
            shape = CircleShape,
            color = streakBg
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
              Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = null,
                tint = streakColor,
                modifier = Modifier.size(13.dp)
              )
              Text(
                text = stringResource(R.string.streak_badge, streakCount),
                style = MaterialTheme.typography.labelMedium,
                color = streakColor
              )
            }
          }
        }
      }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      FilledTonalIconButton(
        onClick = onToggleSound,
        modifier = Modifier
          .size(48.dp)
          .testTag("sound_toggle_button"),
        colors = IconButtonDefaults.filledTonalIconButtonColors(
          containerColor = if (soundEnabled) palette.tileSurface else palette.boardTray,
          contentColor = if (soundEnabled) colors.onSurface else colors.onSurfaceVariant
        )
      ) {
        Icon(
          imageVector = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
          contentDescription = stringResource(if (soundEnabled) R.string.sound_on_cd else R.string.sound_off_cd)
        )
      }
      FilledTonalIconButton(
        onClick = onToggleHaptics,
        modifier = Modifier
          .size(48.dp)
          .testTag("haptics_toggle_button"),
        colors = IconButtonDefaults.filledTonalIconButtonColors(
          containerColor = if (hapticsEnabled) palette.tileSurface else palette.boardTray,
          contentColor = if (hapticsEnabled) colors.onSurface else colors.onSurfaceVariant.copy(alpha = 0.55f)
        )
      ) {
        Icon(
          imageVector = Icons.Rounded.Vibration,
          contentDescription = stringResource(if (hapticsEnabled) R.string.haptics_on_cd else R.string.haptics_off_cd)
        )
      }
    }
  }
}

@Composable
private fun ModeSelector(
  selectedMode: GameMode,
  onModeSelected: (GameMode) -> Unit
) {
  val palette = LocalGamePalette.current
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = palette.boardTray,
    border = BorderStroke(1.dp, palette.tileOutline)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      ModeSegment(
        label = stringResource(R.string.mode_vs_bot),
        icon = Icons.Rounded.SmartToy,
        selected = selectedMode == GameMode.VS_BOT,
        onClick = { onModeSelected(GameMode.VS_BOT) },
        modifier = Modifier
          .weight(1f)
          .testTag("mode_bot_button")
      )
      ModeSegment(
        label = stringResource(R.string.mode_two_players),
        icon = Icons.Rounded.Group,
        selected = selectedMode == GameMode.TWO_PLAYERS,
        onClick = { onModeSelected(GameMode.TWO_PLAYERS) },
        modifier = Modifier
          .weight(1f)
          .testTag("mode_pvp_button")
      )
    }
  }
}

@Composable
private fun ModeSegment(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val colors = MaterialTheme.colorScheme
  val bg by animateColorAsState(
    targetValue = if (selected) colors.primary else Color.Transparent,
    animationSpec = tween(180),
    label = "mode_bg"
  )
  val fg by animateColorAsState(
    targetValue = if (selected) colors.onPrimary else colors.onSurfaceVariant,
    animationSpec = tween(180),
    label = "mode_fg"
  )
  val shape = RoundedCornerShape(14.dp)

  Box(
    modifier = modifier
      .height(48.dp)
      .clip(shape)
      .background(bg)
      .clickable(onClick = onClick),
    contentAlignment = Alignment.Center
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = fg,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
private fun DifficultyStrip(
  visible: Boolean,
  selectedDifficulty: BotDifficulty,
  humanMark: Mark,
  onDifficultySelected: (BotDifficulty) -> Unit,
  onSwapHumanMark: () -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalGamePalette.current
  val colors = MaterialTheme.colorScheme

  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(tween(180)) + expandVertically(tween(200)),
    exit = fadeOut(tween(140)) + shrinkVertically(tween(180)),
    modifier = modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      val items = listOf(
        Triple(BotDifficulty.EASY, R.string.difficulty_easy, "difficulty_easy"),
        Triple(BotDifficulty.MEDIUM, R.string.difficulty_medium, "difficulty_medium"),
        Triple(BotDifficulty.UNBEATABLE, R.string.difficulty_unbeatable, "difficulty_hard")
      )
      items.forEach { (diff, labelRes, tag) ->
        val selected = selectedDifficulty == diff
        Surface(
          modifier = Modifier
            .weight(if (diff == BotDifficulty.UNBEATABLE) 1.25f else 0.9f)
            .height(40.dp)
            .testTag(tag)
            .clip(CircleShape)
            .clickable { onDifficultySelected(diff) },
          shape = CircleShape,
          color = if (selected) palette.tileSurface else Color.Transparent,
          border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) colors.primary else palette.tileOutline
          )
        ) {
          Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
            Text(
              text = stringResource(labelRes),
              style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
              ),
              color = if (selected) colors.onSurface else colors.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }

      val markColor = if (humanMark == Mark.X) palette.markX else palette.markO
      val markBg = if (humanMark == Mark.X) palette.markXContainer else palette.markOContainer
      Surface(
        modifier = Modifier
          .height(40.dp)
          .testTag("swap_mark_button")
          .clip(CircleShape)
          .clickable(onClick = onSwapHumanMark),
        shape = CircleShape,
        color = markBg,
        border = BorderStroke(1.dp, markColor.copy(alpha = 0.45f))
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          Text(
            text = stringResource(if (humanMark == Mark.X) R.string.play_as_x else R.string.play_as_o),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = markColor,
            maxLines = 1
          )
          Icon(
            imageVector = Icons.Rounded.SwapHoriz,
            contentDescription = stringResource(R.string.swap_mark_cd),
            tint = markColor,
            modifier = Modifier.size(16.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun ScoreboardRow(uiState: TicTacToeUiState) {
  val palette = LocalGamePalette.current
  val activeMark = (uiState.status as? RoundStatus.InProgress)?.activeTurn
  val winnerMark = (uiState.status as? RoundStatus.Won)?.winner
  val isDraw = uiState.status is RoundStatus.Draw

  val xLabel = when {
    uiState.mode == GameMode.TWO_PLAYERS -> stringResource(R.string.player_x_label)
    uiState.humanMark == Mark.X -> stringResource(R.string.you_x_label)
    else -> stringResource(R.string.bot_x_label)
  }
  val oLabel = when {
    uiState.mode == GameMode.TWO_PLAYERS -> stringResource(R.string.player_o_label)
    uiState.humanMark == Mark.O -> stringResource(R.string.you_o_label)
    else -> stringResource(R.string.bot_o_label)
  }

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    ScoreCard(
      label = xLabel,
      score = uiState.scoreboard.xWins,
      accent = palette.markX,
      activeContainer = palette.markXContainer,
      highlighted = activeMark == Mark.X || winnerMark == Mark.X,
      mark = Mark.X,
      modifier = Modifier
        .weight(1f)
        .testTag("score_x_card")
    )
    ScoreCard(
      label = stringResource(R.string.draws_label),
      score = uiState.scoreboard.draws,
      accent = palette.drawAccent,
      activeContainer = palette.drawContainer,
      highlighted = isDraw,
      mark = null,
      modifier = Modifier
        .weight(0.85f)
        .testTag("score_draw_card")
    )
    ScoreCard(
      label = oLabel,
      score = uiState.scoreboard.oWins,
      accent = palette.markO,
      activeContainer = palette.markOContainer,
      highlighted = activeMark == Mark.O || winnerMark == Mark.O,
      mark = Mark.O,
      modifier = Modifier
        .weight(1f)
        .testTag("score_o_card")
    )
  }
}

@Composable
private fun ScoreCard(
  label: String,
  score: Int,
  accent: Color,
  activeContainer: Color,
  highlighted: Boolean,
  mark: Mark?,
  modifier: Modifier = Modifier
) {
  val palette = LocalGamePalette.current
  val colors = MaterialTheme.colorScheme
  val bg by animateColorAsState(
    targetValue = if (highlighted) activeContainer else palette.tileSurface,
    animationSpec = tween(200),
    label = "score_bg"
  )
  val border by animateColorAsState(
    targetValue = if (highlighted) accent else palette.tileOutline,
    animationSpec = tween(200),
    label = "score_border"
  )

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(18.dp),
    color = bg,
    border = BorderStroke(if (highlighted) 2.dp else 1.dp, border),
    shadowElevation = if (highlighted) 3.dp else 0.dp
  ) {
    Column(
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
      ) {
        if (mark != null) {
          MiniMarkGlyph(mark = mark, color = accent, modifier = Modifier.size(11.dp))
        }
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = if (highlighted) accent else colors.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
      Text(
        text = score.toString(),
        style = MaterialTheme.typography.headlineSmall,
        color = colors.onSurface
      )
    }
  }
}

@Composable
private fun StatusBanner(uiState: TicTacToeUiState) {
  val palette = LocalGamePalette.current

  val (text, accent, bg, mark) = when (val status = uiState.status) {
    is RoundStatus.InProgress -> {
      val m = status.activeTurn
      val c = if (m == Mark.X) palette.markX else palette.markO
      val b = if (m == Mark.X) palette.markXContainer else palette.markOContainer
      val label = when {
        uiState.mode == GameMode.TWO_PLAYERS && m == Mark.X -> stringResource(R.string.turn_x)
        uiState.mode == GameMode.TWO_PLAYERS -> stringResource(R.string.turn_o)
        uiState.isBotThinking -> stringResource(R.string.turn_bot_thinking)
        else -> stringResource(R.string.turn_your)
      }
      Quad(label, c, b, m)
    }

    is RoundStatus.Won -> {
      val m = status.winner
      val c = if (m == Mark.X) palette.markX else palette.markO
      val b = if (m == Mark.X) palette.markXContainer else palette.markOContainer
      val label = when {
        uiState.mode == GameMode.TWO_PLAYERS && m == Mark.X -> stringResource(R.string.result_x_wins)
        uiState.mode == GameMode.TWO_PLAYERS -> stringResource(R.string.result_o_wins)
        m == uiState.humanMark -> stringResource(R.string.result_you_win)
        else -> stringResource(R.string.result_bot_wins)
      }
      Quad(label, c, b, m)
    }

    RoundStatus.Draw -> Quad(
      stringResource(R.string.result_draw),
      palette.drawAccent,
      palette.drawContainer,
      null
    )
  }

  Surface(
    modifier = Modifier.testTag("status_banner"),
    shape = CircleShape,
    color = bg,
    border = BorderStroke(1.25.dp, accent.copy(alpha = 0.5f))
  ) {
    AnimatedContent(
      targetState = text to mark,
      transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
      label = "status_text"
    ) { (label, glyph) ->
      Row(
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        if (glyph != null) {
          MiniMarkGlyph(mark = glyph, color = accent, modifier = Modifier.size(16.dp))
        }
        Text(
          text = label,
          style = MaterialTheme.typography.titleMedium,
          color = accent
        )
      }
    }
  }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun BottomControls(
  canUndo: Boolean,
  roundFinished: Boolean,
  hasScores: Boolean,
  onUndo: () -> Unit,
  onNewRound: () -> Unit,
  onResetScores: () -> Unit
) {
  val colors = MaterialTheme.colorScheme
  val palette = LocalGamePalette.current

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 8.dp),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    OutlinedButton(
      onClick = onUndo,
      enabled = canUndo,
      modifier = Modifier
        .height(54.dp)
        .testTag("undo_button"),
      shape = RoundedCornerShape(18.dp),
      border = BorderStroke(1.25.dp, if (canUndo) palette.tileOutline else palette.tileOutline.copy(alpha = 0.5f)),
      contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.Undo,
        contentDescription = null,
        modifier = Modifier.size(20.dp)
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(text = stringResource(R.string.action_undo), style = MaterialTheme.typography.labelLarge)
    }

    Button(
      onClick = onNewRound,
      modifier = Modifier
        .weight(1f)
        .height(54.dp)
        .testTag("new_round_button"),
      shape = RoundedCornerShape(18.dp),
      colors = ButtonDefaults.buttonColors(
        containerColor = if (roundFinished) palette.markX else colors.primary,
        contentColor = if (roundFinished) Color.White else colors.onPrimary
      )
    ) {
      Icon(
        imageVector = Icons.Rounded.Refresh,
        contentDescription = null,
        modifier = Modifier.size(20.dp)
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = stringResource(if (roundFinished) R.string.action_play_again else R.string.action_new_round),
        style = MaterialTheme.typography.titleMedium
      )
    }

    FilledTonalIconButton(
      onClick = onResetScores,
      enabled = hasScores,
      modifier = Modifier
        .size(54.dp)
        .testTag("reset_scores_button"),
      shape = RoundedCornerShape(18.dp),
      colors = IconButtonDefaults.filledTonalIconButtonColors(
        containerColor = palette.boardTray,
        contentColor = colors.onSurface
      )
    ) {
      Icon(
        imageVector = Icons.Rounded.DeleteSweep,
        contentDescription = stringResource(R.string.action_reset_scores)
      )
    }
  }
}
