package com.example.tictactoe

import android.os.Bundle
import android.util.Log
import android.widget.ImageButton
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.textInputServiceFactory
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.tictactoe.ui.theme.TicTacToeTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContent {
      TicTacToeTheme {
        val navController = rememberNavController()
        NavHost(navController = navController, startDestination = "MenuScreen") {
          composable("MenuScreen") { MenuScreen(initGameScreenFun = {gameSize -> navController.navigate("GameScreen/$gameSize")})}
          composable(
            "GameScreen/{gameSize}",
            arguments = listOf(navArgument("gameSize") {type = NavType.IntType})) {
            navBackStackEntry ->  GameScreen(gameSize = navBackStackEntry.arguments!!.getInt("gameSize")) {
            navController.navigate(
              "MenuScreen"
            )
            }
          }
        }
      }
    }
  }
}

@Composable
fun GameField(state : FieldState) {
  val msg = when (state) {
    FieldState.EMPTY -> " "
    FieldState.CIRCLE -> "O"
    FieldState.CROSS -> "X"
  }
  Text(msg, fontSize = 12.sp)
}

@Composable
fun GameTable(gameSize: Int, firstPlayer: FieldState, returnFun: () -> Unit) {
  val gameState: GameState = viewModel(factory = GameStateFactory(gameSize = gameSize, firstPlayer = firstPlayer))
  val boardState = gameState.gameData.value
  val gameBoard = boardState.gameGrid
//TODO: move to composable functions
  Column() {
    for (row in 0 until gameSize) {
      Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier
        .fillMaxWidth()
        .weight(1f)) {
        for (col in 0 until gameSize) {
          Button(onClick = {
            if (gameBoard[row][col] == FieldState.EMPTY) {gameState.makeMove(row, col);}
          }, modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(0.dp)
          ) {
            GameField(state = gameBoard[row][col])
          }
        }
      }
    }
    val newState: GameState = viewModel(factory = GameStateFactory(gameSize = gameSize, firstPlayer = firstPlayer))
    val winner = newState.gameData.value.winner
    if (winner != FieldState.EMPTY) {
      WinnerInfo(winner = winner)
      ReplayPrompt(gameState = newState, returnFun)
    }
  }

}

@Composable
fun ReplayPrompt(gameState : GameState, returnFun: () -> Unit) {
   Row() {
     Button(onClick = { gameState.clearGame() }) {
       Text("Replay?")
     }
     Button(onClick = returnFun) {
       Text("Back to menu")
     }
   }
}

@Composable
fun WinnerInfo(winner: FieldState) {
  val msg : String = if (winner == FieldState.CIRCLE) {
    "Circle wins"
  } else {
    "Cross wins"
  }
  Text(text = msg)
}

@Composable
fun MenuScreen(initGameScreenFun : (Int) -> Unit) {
  Box(modifier = Modifier
    .fillMaxSize()
    .wrapContentSize(Alignment.Center)) {
    var expanded by remember { mutableStateOf(false) }
    Row() {
      Text("Select board size")
      IconButton(onClick = { expanded = true }) {
        Icon(Icons.Default.MoreVert, contentDescription = "Localized description")
      }
      DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
        for (i in 3..20) {
          DropdownMenuItem(onClick = { initGameScreenFun(i) }, text = { Text(text = "$i")})
        }
      }
    }
  }
}

@Composable
fun GameScreen(gameSize : Int, returnFun : () -> Unit) {
  Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
    GameTable(gameSize, FieldState.CIRCLE, returnFun)
  }
}
