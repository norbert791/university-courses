package com.example.circularprogressbar

import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.*

class MainActivity : AppCompatActivity() {
  lateinit var progressBar: MyCircularProgressBar
  lateinit var job: Job

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_main)
    progressBar = findViewById(R.id.progressBar)
    progressBar.currentVal = 0f
    progressBar.barWidth = 50f
    progressBar.color = Color.rgb(0, 128, 1)
  }

  override fun onStart() {
    super.onStart()
    job = GlobalScope.launch { changeProgress() }
  }

  override fun onStop() {
    super.onStop()
    job.cancel("Activity finished")
  }

  private suspend fun changeProgress() {
    var progress = 0

    while (true) {
      if (progress == 360) {
        progress = 0
      }
      progressBar.currentVal = progress.toFloat()
      progress += 1
      delay(200)
    }
  }
}