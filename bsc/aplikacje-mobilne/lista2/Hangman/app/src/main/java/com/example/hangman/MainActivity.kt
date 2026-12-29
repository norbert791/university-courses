package com.example.hangman
import android.os.Bundle
import android.text.InputFilter
import android.text.InputFilter.LengthFilter
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity


class MainActivity : AppCompatActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_main)
    mainButton = findViewById(R.id.mainButton)
    keyword = findViewById(R.id.Keyword)
    textInput = findViewById(R.id.editText)
    image = findViewById(R.id.hangmanImage)
    possibleWords = resources.getStringArray(R.array.possibleWords)
    textInput!!.filters = arrayOf<InputFilter>(LengthFilter(1))
  }

  //Vars
  private var state : ClickBehaviour = StartGame()
  private var mainButton : Button? = null
  private var textInput : EditText? = null
  private var keyword : TextView? = null
  private var image : ImageView? = null
  private var guessedWord = ""
  private var chances = 0
  private var possibleWords : Array<String>? = null

  //Constants
  private val maxChances = 9

  fun mainButtonClick(view: View) {state.onClick()}

  private interface ClickBehaviour {
    fun onClick()
  }

  inner class StartGame : ClickBehaviour {
    override fun onClick() {
      mainButton!!.text = getString(R.string.mainButtonGame)
      state = MidGame()
      guessedWord = possibleWords!!.random()
      Log.d("GuessedWord", "Guessed word: $guessedWord")
      var temp = ""
      for (i in 1..guessedWord.length) {
        temp += "*"
      }
      keyword!!.text = temp
      chances = 0
      textInput!!.text.clear()
      image!!.setImageResource(R.drawable.hangman0)
    }
  }

  inner class MidGame : ClickBehaviour {
    override fun onClick() {
      val userInput = textInput!!.text.toString().lowercase()
      if (userInput.isEmpty()) {return}
      val temp = userInput[0]
      Log.d("keyword", "Got letter $temp")
      val currText = keyword!!.text
      var newText = ""
      if (temp in guessedWord) {
        guessedWord.indices.forEach { x ->
          newText += if (guessedWord[x] == temp) temp else currText[x]
        }
        keyword!!.text = newText
      } else {
        chances++
        image!!.setImageResource(getDrawableId(chances))
      }
      if (chances == maxChances) {
        state = FinishGame()
        mainButton!!.text = getString(R.string.mainButtonRestart)
        Toast.makeText(this@MainActivity, "You loose!", Toast.LENGTH_SHORT).show()
      }
      if ('*' !in keyword!!.text.toString()) {
        Toast.makeText(this@MainActivity, "You win!", Toast.LENGTH_SHORT).show()
        state = FinishGame()
        mainButton!!.text = getString(R.string.mainButtonRestart)
      }
    }

    private fun getDrawableId(num : Int) : Int {
      return when (num) {
        1 -> R.drawable.hangman1
        2 -> R.drawable.hangman2
        3 -> R.drawable.hangman3
        4 -> R.drawable.hangman4
        5 -> R.drawable.hangman5
        6 -> R.drawable.hangman6
        7 -> R.drawable.hangman7
        8 -> R.drawable.hangman8
        9 -> R.drawable.hangman9
        else -> R.drawable.hangman0
      }
    }
  }

  inner class FinishGame : ClickBehaviour{
    override fun onClick() {
      image!!.setImageResource(R.drawable.hangman0)
      mainButton!!.text = getString(R.string.mainButtonStart)
      state = StartGame()
    }
  }
}