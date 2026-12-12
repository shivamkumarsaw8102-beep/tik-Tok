package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.TicTacToeViewModel
import com.example.ui.TicTacToeScreen
import com.example.ui.theme.TicTacToeTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      TicTacToeTheme {
        val viewModel: TicTacToeViewModel = viewModel()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        TicTacToeScreen(
          uiState = uiState,
          onCellTapped = viewModel::onCellTapped,
          onModeSelected = viewModel::onModeSelected,
          onDifficultySelected = viewModel::onDifficultySelected,
          onSwapHumanMark = viewModel::onSwapHumanMark,
          onNewRound = viewModel::onNewRound,
          onUndo = viewModel::onUndo,
          onToggleSound = viewModel::onToggleSound,
          onToggleHaptics = viewModel::onToggleHaptics,
          onRequestResetScores = viewModel::onRequestResetScores,
          onDismissResetScores = viewModel::onDismissResetScores,
          onConfirmResetScores = viewModel::onConfirmResetScores
        )
      }
    }
  }
}
