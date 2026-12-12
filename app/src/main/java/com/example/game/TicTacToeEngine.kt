package com.example.game

import kotlin.random.Random

enum class Mark {
  X,
  O;

  fun opposite(): Mark = if (this == X) O else X
}

enum class GameMode {
  VS_BOT,
  TWO_PLAYERS
}

enum class BotDifficulty {
  EASY,
  MEDIUM,
  UNBEATABLE
}

data class WinLine(
  val startIndex: Int,
  val middleIndex: Int,
  val endIndex: Int
) {
  val indices: Set<Int> = setOf(startIndex, middleIndex, endIndex)
}

sealed interface RoundStatus {
  data class InProgress(val activeTurn: Mark) : RoundStatus
  data class Won(val winner: Mark, val line: WinLine) : RoundStatus
  data object Draw : RoundStatus
}

object TicTacToeEngine {

  val winningLines: List<WinLine> = listOf(
    WinLine(0, 1, 2),
    WinLine(3, 4, 5),
    WinLine(6, 7, 8),
    WinLine(0, 3, 6),
    WinLine(1, 4, 7),
    WinLine(2, 5, 8),
    WinLine(0, 4, 8),
    WinLine(2, 4, 6)
  )

  fun emptyBoard(): List<Mark?> = List(9) { null }

  fun evaluate(board: List<Mark?>, nextTurn: Mark): RoundStatus {
    for (line in winningLines) {
      val mark = board[line.startIndex]
      if (mark != null && mark == board[line.middleIndex] && mark == board[line.endIndex]) {
        return RoundStatus.Won(winner = mark, line = line)
      }
    }
    return if (board.none { it == null }) {
      RoundStatus.Draw
    } else {
      RoundStatus.InProgress(activeTurn = nextTurn)
    }
  }

  fun availableMoves(board: List<Mark?>): List<Int> =
    board.indices.filter { board[it] == null }

  fun chooseBotMove(
    board: List<Mark?>,
    botMark: Mark,
    difficulty: BotDifficulty,
    random: Random = Random.Default
  ): Int? {
    val open = availableMoves(board)
    if (open.isEmpty()) return null

    // Opening speedup: center or corners are always optimal when board is completely empty.
    if (open.size == 9) {
      return when (difficulty) {
        BotDifficulty.EASY -> open.random(random)
        BotDifficulty.MEDIUM -> listOf(0, 2, 4, 6, 8).random(random)
        BotDifficulty.UNBEATABLE -> listOf(0, 2, 4, 6, 8).random(random)
      }
    }

    return when (difficulty) {
      BotDifficulty.EASY -> {
        findImmediateWinningMove(board, botMark)
          ?.takeIf { random.nextFloat() < 0.35f }
          ?: open.random(random)
      }

      BotDifficulty.MEDIUM -> {
        findImmediateWinningMove(board, botMark)
          ?: findImmediateWinningMove(board, botMark.opposite())?.takeIf { random.nextFloat() < 0.8f }
          ?: if (random.nextFloat() < 0.55f) findBestMinimaxMove(board, botMark, random) else open.random(random)
      }

      BotDifficulty.UNBEATABLE -> findBestMinimaxMove(board, botMark, random)
    }
  }

  private fun findImmediateWinningMove(board: List<Mark?>, mark: Mark): Int? {
    val mutable = board.toMutableList()
    for (idx in 0 until 9) {
      if (mutable[idx] != null) continue
      mutable[idx] = mark
      val status = evaluate(mutable, mark.opposite())
      mutable[idx] = null
      if (status is RoundStatus.Won && status.winner == mark) {
        return idx
      }
    }
    return null
  }

  private fun findBestMinimaxMove(
    board: List<Mark?>,
    botMark: Mark,
    random: Random
  ): Int {
    val mutable = board.toMutableList()
    var bestScore = Int.MIN_VALUE
    val bestMoves = mutableListOf<Int>()

    for (idx in 0 until 9) {
      if (mutable[idx] != null) continue
      mutable[idx] = botMark
      val score = minimax(
        board = mutable,
        depth = 0,
        isMaximizing = false,
        botMark = botMark,
        alphaInit = Int.MIN_VALUE,
        betaInit = Int.MAX_VALUE
      )
      mutable[idx] = null

      if (score > bestScore) {
        bestScore = score
        bestMoves.clear()
        bestMoves.add(idx)
      } else if (score == bestScore) {
        bestMoves.add(idx)
      }
    }
    return bestMoves.random(random)
  }

  private fun minimax(
    board: MutableList<Mark?>,
    depth: Int,
    isMaximizing: Boolean,
    botMark: Mark,
    alphaInit: Int,
    betaInit: Int
  ): Int {
    val currentMark = if (isMaximizing) botMark else botMark.opposite()
    when (val status = evaluate(board, currentMark)) {
      is RoundStatus.Won -> return if (status.winner == botMark) 10 - depth else depth - 10
      RoundStatus.Draw -> return 0
      is RoundStatus.InProgress -> Unit
    }

    var alpha = alphaInit
    var beta = betaInit

    if (isMaximizing) {
      var best = Int.MIN_VALUE
      for (idx in 0 until 9) {
        if (board[idx] != null) continue
        board[idx] = botMark
        best = maxOf(best, minimax(board, depth + 1, false, botMark, alpha, beta))
        board[idx] = null
        alpha = maxOf(alpha, best)
        if (beta <= alpha) break
      }
      return best
    } else {
      var best = Int.MAX_VALUE
      val humanMark = botMark.opposite()
      for (idx in 0 until 9) {
        if (board[idx] != null) continue
        board[idx] = humanMark
        best = minOf(best, minimax(board, depth + 1, true, botMark, alpha, beta))
        board[idx] = null
        beta = minOf(beta, best)
        if (beta <= alpha) break
      }
      return best
    }
  }
}
