package com.example.game

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TicTacToeEngineTest {

  @Test
  fun evaluatesAllWinningLines() {
    for (line in TicTacToeEngine.winningLines) {
      val board = TicTacToeEngine.emptyBoard().toMutableList()
      board[line.startIndex] = Mark.X
      board[line.middleIndex] = Mark.X
      board[line.endIndex] = Mark.X
      val status = TicTacToeEngine.evaluate(board, Mark.O)
      assertTrue("Expected X win for $line", status is RoundStatus.Won && status.winner == Mark.X && status.line == line)
    }
  }

  @Test
  fun evaluatesDrawBoard() {
    val board = listOf(
      Mark.X, Mark.O, Mark.X,
      Mark.X, Mark.O, Mark.O,
      Mark.O, Mark.X, Mark.X
    )
    assertEquals(RoundStatus.Draw, TicTacToeEngine.evaluate(board, Mark.O))
  }

  @Test
  fun unbeatableBotNeverLosesWhenGoingSecond() {
    val rng = Random(42)
    fun verify(board: MutableList<Mark?>, humanTurn: Boolean) {
      val status = TicTacToeEngine.evaluate(board, if (humanTurn) Mark.X else Mark.O)
      when (status) {
        is RoundStatus.Won -> assertEquals("Bot should never lose", Mark.O, status.winner)
        RoundStatus.Draw -> return
        is RoundStatus.InProgress -> {
          if (humanTurn) {
            for (idx in 0 until 9) {
              if (board[idx] == null) {
                board[idx] = Mark.X
                verify(board, humanTurn = false)
                board[idx] = null
              }
            }
          } else {
            val move = TicTacToeEngine.chooseBotMove(board, Mark.O, BotDifficulty.UNBEATABLE, rng)
            assertNotNull(move)
            board[move!!] = Mark.O
            verify(board, humanTurn = true)
            board[move] = null
          }
        }
      }
    }
    verify(TicTacToeEngine.emptyBoard().toMutableList(), humanTurn = true)
  }
}
