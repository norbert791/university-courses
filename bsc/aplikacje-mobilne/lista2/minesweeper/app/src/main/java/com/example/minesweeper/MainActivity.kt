package com.example.minesweeper
//TODO: Refactor code using proper state pattern (one method for button click and for field click each)
//      Add field colors
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.marginBottom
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
//        button.setBackgroundColor(getColor(R.color.grey))
        row.addView(button)
        sweeperFields[i].add(button)
      }
    }
    modeButton = findViewById(R.id.ToggleModeButton)
  }
  private val boardSize = 9
  private val sweeperFields : List<MutableList<Button>> = (1..boardSize).map {ArrayList()}
  private val minePercentage : Float = 0.05F
  private var mines : List<MutableList<Boolean>> = (1..boardSize).map {((1..boardSize).map {false}).toMutableList()}
  private var fieldStatus : List<MutableList<Int>> = (1..boardSize).map {((1..boardSize).map {-1}).toMutableList()}
  private var state = State.PRE_INIT
  private var modeButton : Button? = null

  private fun createHandler(row : Int, col : Int) : (x : View?) -> Unit{
    return {
      if (state == State.PRE_INIT) {
        changeState(State.CHECK)
        initializeGame(row, col)
      }
      if (!clickField(row, col)) {
        Toast.makeText(this, "Game over!", Toast.LENGTH_SHORT).show()
//        sweeperFields[row][col].setBackgroundColor(getColor(R.color.red))
        sweeperFields[row][col].text = "B"
        changeState(State.FINISHED)
      } else {
        reprintBoard()
        checkVictory()
      }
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

  private fun clickField(row : Int, col : Int) : Boolean {
    if (fieldStatus[row][col] > -1) {
      return true
    }
    if (fieldStatus[row][col] == -2 && state == State.CHECK) {
      return true
    }
    if (state == State.MARK) {
      if (fieldStatus[row][col] == -1) {
        sweeperFields[row][col].text = "F"
//        sweeperFields[row][col].setBackgroundColor(getColor(R.color.green))
        fieldStatus[row][col] = -2
      } else {
        sweeperFields[row][col].text = ""
//        sweeperFields[row][col].setBackgroundColor(getColor(R.color.grey))
        fieldStatus[row][col] = -1
      }
      return true
    }
    if (mines[row][col] && fieldStatus[row][col] > -2) {
      return false
    }
    if (state == State.CHECK) {
      exploreField(row, col)
    }
    return true
  }

  private fun exploreField(row : Int, col : Int) {
    if (row < 0 || col < 0 || row >= boardSize || col >= boardSize
       || mines[row][col] || fieldStatus[row][col] > -1) {
      return
    }
    var minesAround = 0

    Log.d("init", "Checking surrounding of: $row $col")
    for (i in -1..1) {
      for (j in -1 .. 1) {
        minesAround += checkField(row + i, col + j)
        Log.d("init", "Checking row, col: " + (row + i).toString() + " " + (col + j).toString())
      }
    }
    
    fieldStatus[row][col] = minesAround
    if (minesAround > 0) {return}

    for (i in -1..1) {
      for (j in -1..1) {
        Log.d("init", "Recursive call on: row, col: " + (row + i).toString() + " " + (col + j).toString())
        exploreField(row + i, col + j)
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
        if (temp > -1) {sweeperFields[i][j].text = temp.toString()}
        else if (temp == -1) {sweeperFields[i][j].text = ""}
        else {sweeperFields[i][j].text = "F"}
      }
    }
  }

  //TODO: Refactor with proper state pattern (onModeButtonClick and onFieldClick)
  enum class State {
    PRE_INIT,
    CHECK,
    MARK,
    FINISHED,
  }

  private fun changeState(newState : State) {
    when(state) {
      State.PRE_INIT -> {
        if (newState == State.CHECK) {
          modeButton!!.text = getString(R.string.modeCheckText)
        }
      }
      State.CHECK -> {
        if (newState == State.MARK) {
          modeButton!!.text = getString(R.string.modeMarkText)
        } else if (newState == State.FINISHED) {
          modeButton!!.text = getString(R.string.restartText)
        }
      }
      State.MARK -> {
        if (newState == State.CHECK) {
          modeButton!!.text = getString(R.string.modeCheckText)
        } else if (newState == State.FINISHED) {
          modeButton!!.text = getString(R.string.restartText)
        }
      }
      State.FINISHED -> {
        if (newState == State.PRE_INIT) {
          modeButton!!.text = getString(R.string.startText)
          cleanUp()
        }
      }
    }
    state = newState
  }
  
  private fun cleanUp() {
    for (i in 0 until boardSize) {
      for (j in 0 until boardSize) {
        val button = sweeperFields[i][j]
        button.text = ""
//        button.setBackgroundColor(getColor(R.color.grey))
        fieldStatus[i][j] = -1
        mines[i][j] = false
      }
    }
  }

  fun modeButtonClick(view: View) {
    when (state) {
      State.CHECK -> changeState(State.MARK)
      State.MARK -> changeState(State.CHECK)
      State.FINISHED -> changeState(State.PRE_INIT)
      else -> {}
    }
  }

  fun checkVictory() {
    var result = true
    for (i in 0 until boardSize) {
      for (j in 0 until boardSize) {
        if (mines[i][j] && fieldStatus[i][j] > -2) {
          result = false
          continue
        }
        if (fieldStatus[i][j] == -1) {
          result = false
          continue
        }
      }
    }
    if (result) {
      changeState(State.FINISHED)
      Toast.makeText(this, "You win", Toast.LENGTH_SHORT).show()
    }
  }
}
