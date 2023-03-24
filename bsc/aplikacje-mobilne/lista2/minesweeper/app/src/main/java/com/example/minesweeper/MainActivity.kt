package com.example.minesweeper

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.TableLayout
import android.widget.TableRow

class MainActivity : AppCompatActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_main)

    val sweeperTable = findViewById<TableLayout>(R.id.sweeperBoard)
    for ( i in 1..boardSize) {
      val row = TableRow(this)
      sweeperTable.addView(row)
      for (j in 1..boardSize) {
        val button = Button(this)
        button.text = (i * j).toString()
        row.addView(button)
        sweeperFields.add(button)
      }
    }
//
//    for (i in 1..((boardSize * boardSize))) {
//      val button = Button(this)
//      button.text = i.toString()
//      sweeperFields.add(button)
//
//    }
  }
  private val sweeperFields : MutableCollection<Button> = ArrayList()
  private val boardSize = 9
}