package com.example.spaceinvaders

import android.annotation.SuppressLint
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.MotionEvent
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity(), LifecycleOwner {
  lateinit var surface: GameSurface
  lateinit var moveLeft: ImageButton
  lateinit var moveRight: ImageButton
  lateinit var shoot: Button
  private lateinit var highScore: TextView
  private var dbInitialized = false
  private lateinit var currentScore: TextView

  lateinit var gameThreadJob: Job

  private val viewModel: GameViewModel by viewModels()
  private lateinit var db: GameDatabase

  @SuppressLint("ClickableViewAccessibility")
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_main)
    surface = findViewById(R.id.gameSurface)
    moveLeft = findViewById(R.id.moveLeft)
    moveRight = findViewById(R.id.moveRight)
    shoot = findViewById(R.id.shoot)
    highScore = findViewById(R.id.highScore)
    currentScore = findViewById(R.id.currentScore)

    moveLeft.setOnTouchListener { _, event ->
      if (event.action == MotionEvent.ACTION_DOWN) {
        surface.playerDirection = GameSurface.PlayerDirection.LEFT
      } else if (event.action == MotionEvent.ACTION_UP) {
        surface.playerDirection = GameSurface.PlayerDirection.NONE
      }
      true
    }

    moveRight.setOnTouchListener { _, event ->
      if (event.action == MotionEvent.ACTION_DOWN) {
        surface.playerDirection = GameSurface.PlayerDirection.RIGHT
      } else if (event.action == MotionEvent.ACTION_UP) {
        surface.playerDirection = GameSurface.PlayerDirection.NONE
      }
      true
    }

    shoot.setOnTouchListener { _, event ->
      if (event.action == MotionEvent.ACTION_DOWN) {
        surface.playerShot = true
      } else if (event.action == MotionEvent.ACTION_UP) {
        surface.playerShot = false
      }
      true
    }

    viewModel.score.observe(this) {
      highScore.text = getString(R.string.high_score, surface.highScore)
      currentScore.text = getString(R.string.score, surface.score)
    }

    db = Room.databaseBuilder(applicationContext, GameDatabase::class.java, "game-database").allowMainThreadQueries().build()
  }

  override fun onStart() {
    super.onStart()
    val dao = db.gameDao()
    val states = dao.getAll()
    if (states.isNotEmpty()) {
      dbInitialized = true
      surface.setGameState(states[0])
    }
    gameThreadJob = GlobalScope.launch(Dispatchers.Main) { gameLoop() }
  }

  override fun onStop() {
    super.onStop()
    if (dbInitialized) {
      db.gameDao().updateAll(surface.getGameEntity())
    } else {
      db.gameDao().insertAll(surface.getGameEntity())
    }
    gameThreadJob.cancel(null)
  }

  private suspend fun gameLoop() {
    //Spin lock
    while (!surface.surfaceReady) {}

    while (true) {
      surface.updateGameState()
      viewModel.updateScore(surface.score)
      if (surface.gameFinished) {
        Toast.makeText(this, "You lost. Restarting..", Toast.LENGTH_SHORT).show()
        delay(1000)
        surface.reset()
        continue
      }
      delay(1000 / 30)
    }
  }
}