package com.example.minesweeper

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class MainActivity : AppCompatActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_main)

    val sweeperTable = findViewById<TableLayout>(R.id.sweeperBoard)
    for ( i in 0 until boardSize) {
      val row = TableRow(this)
      sweeperTable.addView(row)
      for (j in 0 until boardSize) {
        val button = Button(this)
        button.setOnClickListener(createHandler(i, j))
        button.text = ""
        row.addView(button)
        sweeperFields[i].add(button)
      }
    }
  }
  private val boardSize = 9
  private val sweeperFields : List<MutableList<Button>> = (1..boardSize).map {ArrayList()}
  private val minePercentage : Float = 0.05F
  private var mines : List<MutableList<Boolean>> = (1..boardSize).map {((1..boardSize).map {false}).toMutableList()}
  private var fieldStatus : List<MutableList<Int>> = (1..boardSize).map {((1..boardSize).map {-1}).toMutableList()}
  private var gameInitialized = false

  private fun createHandler(row : Int, col : Int) : (x : View?) -> Unit{
    return {
      if (!gameInitialized) {
        initializeGame(row, col)
        Toast.makeText(this, "Game initialized!", Toast.LENGTH_SHORT).show()
        gameInitialized = true
      }
      if (!discoverField(row, col)) {
        Toast.makeText(this, "Game over!", Toast.LENGTH_SHORT).show()
      }
      reprintBoard()
    }
  }

  private fun initializeGame(row : Int, col : Int) {
    for (i in mines.indices) {
      for (j in mines[i].indices) {
        if (Random.nextFloat() < minePercentage && (i != row || j != col)) {
          mines[i][j] = true
        }
      }
    }
    exploreField(row, col)
  }

  private fun discoverField(row : Int, col : Int) : Boolean {
    if (fieldStatus[row][col] != -1) {
      return true
    }
    if (mines[row][col]) {
      return false
    }
    exploreField(row, col)
    return true
  }

  private fun exploreField(row : Int, col : Int) {
    if (row < 0 || col < 0 || row >= boardSize || col >= boardSize
       || mines[row][col] || fieldStatus[row][col] > -1) {
      return
    }
    var minesAround = 0

    Log.d("chuj", "Checking surrounding of: $row $col")
    for (i in -1..1) {
      for (j in -1 .. 1) {
        minesAround += checkField(row + i, col + j)
        Log.d("chuj", "row, col: " + (row + i).toString() + " " + (col + j).toString())
      }
    }
    
    fieldStatus[row][col] = minesAround
    if (minesAround > 0) {return}

    for (i in -1..1) {
      for (j in -1..1) {
        exploreField(i, j)
      }
    }
  }

  private fun checkField(row : Int, col : Int) : Int {
    if (row < 0 || col < 0 || row >= boardSize || col >= boardSize) {
      return 0
    }
    return if (mines[row][col]) 1 else 0
  }

  private fun reprintBoard() {
    for (i in 0 until boardSize) {
      for (j in 0 until boardSize) {
        val temp = fieldStatus[i][j]
        sweeperFields[i][j].text = if (temp > -1) temp.toString() else ""
      }
    }
  }
}
