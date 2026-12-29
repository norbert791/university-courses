package com.example.tictactoe

import android.app.Application
import android.util.Log
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.IllegalArgumentException

enum class FieldState {
  EMPTY,
  CROSS,
  CIRCLE
}

data class GameStateData(val gameGrid : List<List<FieldState>>, val currentPlayer : FieldState, val winner : FieldState)

class GameState(private val gameSize : Int, firstPlayer : FieldState) : ViewModel() {
  val gameData : MutableState<GameStateData>

  init {
    if (gameSize < 1) {throw IllegalArgumentException("Game size must be at greater than 0")}
    val temp = List(gameSize) {List(gameSize) {FieldState.EMPTY} }
    gameData = mutableStateOf(GameStateData(temp, firstPlayer, FieldState.EMPTY))
  }

  fun getCurrentPlayer() : FieldState {return gameData.value.currentPlayer}

  fun makeMove(row : Int, col : Int) {
    if (gameData.value.winner != FieldState.EMPTY) {
      return
    }
    val gameGrid = gameData.value.gameGrid
    val player = gameData.value.currentPlayer
    if (row < 0 || row >= gameSize || col < 0 || col >= gameSize) {
      throw IllegalArgumentException("Row and column must be within grid bounds")
    }
    if (gameGrid[row][col] != FieldState.EMPTY) {
      throw IllegalArgumentException("The field is already occupied")
    }
    Log.d("makeMove", "row: $row, col: $col, player: $player")
    val data = gameData.value
    val newGrid = data.gameGrid.toMutableList()
    val temp = newGrid[row].toMutableList()
    temp[col] = player
    newGrid[row] = temp.toList()
    val currentPlayer = if (player == FieldState.CIRCLE) FieldState.CROSS else FieldState.CIRCLE
    gameData.value = GameStateData(newGrid.toList(), currentPlayer, checkWinConditions(newGrid.toList()))
  }

  fun clearGame() {
    val temp = List(gameSize) {List(gameSize) {FieldState.EMPTY} }
    gameData.value = GameStateData(temp, FieldState.CIRCLE, FieldState.EMPTY)
  }

  private fun checkWinConditions(gameGrid: List<List<FieldState>>) : FieldState {
    //Check horizontally
    for (i in gameGrid.indices) {
      for (j in 0 until (gameGrid.size - 2)) {
        if (gameGrid[i][j] == gameGrid[i][j + 1] && gameGrid[i][j] == gameGrid[i][j + 2] &&
          gameGrid[i][j] != FieldState.EMPTY) {
          return gameGrid[i][j]
        }
      }
    }
    //Check vertically
    for (j in gameGrid.indices) {
      for (i in 0 until (gameGrid.size - 2)) {
        if (gameGrid[i][j] == gameGrid[i + 1][j] && gameGrid[i][j] == gameGrid[i + 2][j] &&
          gameGrid[i][j] != FieldState.EMPTY) {
          return gameGrid[i][j]
        }
      }
    }
    //Check top-to-bottom diagonal
    for (i in 0 until (gameGrid.size - 2)) {
      for (j in 0 until (gameGrid.size - 2)) {
        if (gameGrid[i][j] == gameGrid[i + 1][j + 1] && gameGrid[i][j] == gameGrid[i + 2][j + 2] &&
          gameGrid[i][j] != FieldState.EMPTY) {
          return gameGrid[i][j]
        }
      }
    }
    //Check bottom-to-top diagonal
    for (i in 2 until gameGrid.size) {
      for (j in 0 until (gameGrid.size - 2)) {
        if (gameGrid[i][j] == gameGrid[i - 1][j + 1] && gameGrid[i][j] == gameGrid[i - 2][j + 2] &&
          gameGrid[i][j] != FieldState.EMPTY) {
          return gameGrid[i][j]
        }
      }
    }
    return FieldState.EMPTY
  }
}

class GameStateFactory(private val gameSize : Int,
                       private val firstPlayer : FieldState) : ViewModelProvider.Factory {
  override fun <T : ViewModel> create(modelClass: Class<T>): T {
    return GameState(gameSize, firstPlayer) as T
  }
}
