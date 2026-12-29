package com.example.myapplication

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import kotlin.random.Random

class MainActivity public constructor() : AppCompatActivity() {
  private val lowerBound : Int = 0
  private val upperBound : Int = 101

  private var score : Int = 0
  private var promptView : TextView? = null
  private var scoreView : TextView? = null
  private var numberEditView : EditText? = null
  private var expectedAnswer = Random.nextInt(lowerBound, upperBound)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_main)
    scoreView = findViewById<TextView>(R.id.scoreCounter)
    promptView = findViewById<TextView>(R.id.currentPrompt)
    numberEditView = findViewById<EditText>(R.id.editTextNumber)
  }

  private fun onSuccess() {
    expectedAnswer = Random.nextInt(0, 101)
    promptView!!.text = getString(R.string.userWinsText, score)
    score = 0
    scoreView!!.text = score.toString()
  }

  fun guessButtonHandler(view: View) {
    if (numberEditView!!.text.isEmpty()) {return;}

    val userGuess = numberEditView!!.text.toString().toInt()
    score++
    scoreView!!.text = score.toString()

    if (userGuess > expectedAnswer) {
      promptView!!.text = getString(R.string.toLargePrompt)
    } else if (userGuess < expectedAnswer) {
      promptView!!.text = getString(R.string.toSmallPrompt)
    } else {
      onSuccess()
    }
  }
}