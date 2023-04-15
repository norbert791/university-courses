package com.example.calendar

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.TextView

class AddEvent : AppCompatActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_add_event)
    nameField = findViewById(R.id.NameField)
  }

  fun eventConfirm(view: View) {
    intent = Intent()
    intent.putExtra("com.example.calendar.eventName", nameField.text)
    intent.putExtra("com.example.calendar.startTime", "n")
    intent.putExtra("com.example.calendar.finishTime", "g")
    setResult(RESULT_OK, intent)
    finish()
  }

  lateinit var nameField: TextView
}