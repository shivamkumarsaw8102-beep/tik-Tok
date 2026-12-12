package com.example.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class Scoreboard(
  val xWins: Int = 0,
  val oWins: Int = 0,
  val draws: Int = 0,
  val streakHolder: Mark? = null,
  val streakCount: Int = 0
)

data class TicTacToeUiState(
  val board: List<Mark?> = TicTacToeEngine.emptyBoard(),
  val mode: GameMode = GameMode.VS_BOT,
  val difficulty: BotDifficulty = BotDifficulty.UNBEATABLE,
  val humanMark: Mark = Mark.X,
  val startingMark: Mark = Mark.X,
  val roundNumber: Int = 1,
  val status: RoundStatus = RoundStatus.InProgress(Mark.X),
  val moveHistory: List<Int> = emptyList(),
  val scoreboard: Scoreboard = Scoreboard(),
  val isBotThinking: Boolean = false,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
  val showResetDialog: Boolean = false,
  val lastMoveIndex: Int? = null
) {
  val botMark: Mark get() = humanMark.opposite()

  val canUndo: Boolean
    get() = !isBotThinking && status is RoundStatus.InProgress && when (mode) {
      GameMode.TWO_PLAYERS -> moveHistory.isNotEmpty()
      GameMode.VS_BOT -> moveHistory.any { board[it] == humanMark }
    }
}

class TicTacToeViewModel(
  private val soundFeedback: SoundFeedback = SoundFeedback()
) : ViewModel() {

  private val _uiState = MutableStateFlow(TicTacToeUiState())
  val uiState: StateFlow<TicTacToeUiState> = _uiState.asStateFlow()

  private var botJob: Job? = null

  fun onCellTapped(index: Int) {
    if (index !in 0..8) return
    val current = _uiState.value
    if (current.isBotThinking) return
    val status = current.status as? RoundStatus.InProgress ?: return
    if (current.mode == GameMode.VS_BOT && status.activeTurn != current.humanMark) return
    if (current.board[index] != null) return

    applyMove(index, status.activeTurn)
  }

  fun onModeSelected(mode: GameMode) {
    if (_uiState.value.mode == mode) return
    botJob?.cancel()
    _uiState.update { state ->
      state.copy(
        mode = mode,
        board = TicTacToeEngine.emptyBoard(),
        startingMark = Mark.X,
        roundNumber = 1,
        status = RoundStatus.InProgress(Mark.X),
        moveHistory = emptyList(),
        scoreboard = Scoreboard(),
        isBotThinking = false,
        lastMoveIndex = null
      )
    }
    maybeScheduleBotTurn()
  }

  fun onDifficultySelected(difficulty: BotDifficulty) {
    if (_uiState.value.difficulty == difficulty) return
    botJob?.cancel()
    _uiState.update { state ->
      state.copy(
        difficulty = difficulty,
        board = TicTacToeEngine.emptyBoard(),
        status = RoundStatus.InProgress(state.startingMark),
        moveHistory = emptyList(),
        isBotThinking = false,
        lastMoveIndex = null
      )
    }
    maybeScheduleBotTurn()
  }

  fun onSwapHumanMark() {
    if (_uiState.value.mode != GameMode.VS_BOT) return
    botJob?.cancel()
    _uiState.update { state ->
      val nextHuman = state.humanMark.opposite()
      state.copy(
        humanMark = nextHuman,
        board = TicTacToeEngine.emptyBoard(),
        startingMark = Mark.X,
        roundNumber = 1,
        status = RoundStatus.InProgress(Mark.X),
        moveHistory = emptyList(),
        scoreboard = Scoreboard(),
        isBotThinking = false,
        lastMoveIndex = null
      )
    }
    maybeScheduleBotTurn()
  }

  fun onNewRound() {
    botJob?.cancel()
    _uiState.update { state ->
      val roundFinished = state.status !is RoundStatus.InProgress
      val nextStarter = if (roundFinished) state.startingMark.opposite() else state.startingMark
      val nextRoundNumber = if (roundFinished) state.roundNumber + 1 else state.roundNumber
      state.copy(
        board = TicTacToeEngine.emptyBoard(),
        startingMark = nextStarter,
        roundNumber = nextRoundNumber,
        status = RoundStatus.InProgress(nextStarter),
        moveHistory = emptyList(),
        isBotThinking = false,
        lastMoveIndex = null
      )
    }
    maybeScheduleBotTurn()
  }

  fun onUndo() {
    val current = _uiState.value
    if (!current.canUndo) return
    botJob?.cancel()

    val nextBoard = current.board.toMutableList()
    val nextHistory = current.moveHistory.toMutableList()

    if (current.mode == GameMode.TWO_PLAYERS) {
      val removedIndex = nextHistory.removeAt(nextHistory.lastIndex)
      val restoredTurn = nextBoard[removedIndex] ?: current.startingMark
      nextBoard[removedIndex] = null
      if (current.soundEnabled) soundFeedback.playUndo()
      _uiState.update {
        it.copy(
          board = nextBoard,
          moveHistory = nextHistory,
          status = RoundStatus.InProgress(restoredTurn),
          lastMoveIndex = nextHistory.lastOrNull()
        )
      }
    } else {
      // Step back until the player's own last move is removed so it is immediately their turn.
      while (nextHistory.isNotEmpty()) {
        val idx = nextHistory.removeAt(nextHistory.lastIndex)
        val mark = nextBoard[idx]
        nextBoard[idx] = null
        if (mark == current.humanMark) break
      }
      if (current.soundEnabled) soundFeedback.playUndo()
      _uiState.update {
        it.copy(
          board = nextBoard,
          moveHistory = nextHistory,
          status = RoundStatus.InProgress(current.humanMark),
          lastMoveIndex = nextHistory.lastOrNull()
        )
      }
    }
  }

  fun onToggleSound() {
    _uiState.update { it.copy(soundEnabled = !it.soundEnabled) }
  }

  fun onToggleHaptics() {
    _uiState.update { it.copy(hapticsEnabled = !it.hapticsEnabled) }
  }

  fun onRequestResetScores() {
    _uiState.update { it.copy(showResetDialog = true) }
  }

  fun onDismissResetScores() {
    _uiState.update { it.copy(showResetDialog = false) }
  }

  fun onConfirmResetScores() {
    botJob?.cancel()
    _uiState.update { state ->
      state.copy(
        board = TicTacToeEngine.emptyBoard(),
        startingMark = Mark.X,
        roundNumber = 1,
        status = RoundStatus.InProgress(Mark.X),
        moveHistory = emptyList(),
        scoreboard = Scoreboard(),
        isBotThinking = false,
        showResetDialog = false,
        lastMoveIndex = null
      )
    }
    maybeScheduleBotTurn()
  }

  private fun applyMove(index: Int, mark: Mark) {
    val current = _uiState.value
    val nextBoard = current.board.toMutableList().apply { this[index] = mark }
    val nextStatus = TicTacToeEngine.evaluate(nextBoard, mark.opposite())
    val nextScores = when (nextStatus) {
      is RoundStatus.Won -> {
        val sameHolder = current.scoreboard.streakHolder == nextStatus.winner
        current.scoreboard.copy(
          xWins = current.scoreboard.xWins + if (nextStatus.winner == Mark.X) 1 else 0,
          oWins = current.scoreboard.oWins + if (nextStatus.winner == Mark.O) 1 else 0,
          streakHolder = nextStatus.winner,
          streakCount = if (sameHolder) current.scoreboard.streakCount + 1 else 1
        )
      }

      RoundStatus.Draw -> current.scoreboard.copy(
        draws = current.scoreboard.draws + 1,
        streakHolder = null,
        streakCount = 0
      )

      is RoundStatus.InProgress -> current.scoreboard
    }

    if (current.soundEnabled) {
      when (nextStatus) {
        is RoundStatus.Won -> soundFeedback.playWin()
        RoundStatus.Draw -> soundFeedback.playDraw()
        is RoundStatus.InProgress -> if (mark == Mark.X) soundFeedback.playPlaceX() else soundFeedback.playPlaceO()
      }
    }

    _uiState.update { state ->
      state.copy(
        board = nextBoard,
        status = nextStatus,
        moveHistory = state.moveHistory + index,
        scoreboard = nextScores,
        isBotThinking = false,
        lastMoveIndex = index
      )
    }

    maybeScheduleBotTurn()
  }

  private fun maybeScheduleBotTurn() {
    val state = _uiState.value
    if (state.mode != GameMode.VS_BOT) return
    val status = state.status as? RoundStatus.InProgress ?: return
    if (status.activeTurn != state.botMark) return

    botJob?.cancel()
    _uiState.update { it.copy(isBotThinking = true) }
    botJob = viewModelScope.launch {
      delay(340L)
      val latest = _uiState.value
      val latestStatus = latest.status as? RoundStatus.InProgress ?: return@launch
      if (latest.mode != GameMode.VS_BOT || latestStatus.activeTurn != latest.botMark) return@launch
      val move = TicTacToeEngine.chooseBotMove(latest.board, latest.botMark, latest.difficulty)
      if (move != null) {
        applyMove(move, latest.botMark)
      } else {
        _uiState.update { it.copy(isBotThinking = false) }
      }
    }
  }
}
