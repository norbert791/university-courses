package com.example.calendar

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.TimePicker
import android.widget.Toast

class AddEvent : AppCompatActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_add_event)
    nameField = findViewById(R.id.NameField)
    startPicker = findViewById(R.id.StartHourTimer)
    startPicker.setIs24HourView(true)
    finishPicker = findViewById(R.id.FinishHourTimer)
    finishPicker.setIs24HourView(true)
  }

  fun eventConfirm(view: View) {
    val startHour = startPicker.hour
    val startMinute = startPicker.minute
    val finishHour = finishPicker.hour
    val finishMinute = finishPicker.minute
    val goodTime = (startHour < finishHour) || (startHour == finishHour && startMinute <= finishMinute)
    if (!goodTime) {
      Toast.makeText(this,
                    "Finish hour must be greater or equal to start hour",
                    Toast.LENGTH_SHORT).show()
      return
    }
    if (nameField.text.toString() == "") {
      Toast.makeText(this, "The name must not be empty", Toast.LENGTH_SHORT).show()
      return
    }
    intent = Intent()
    intent.putExtra("com.example.calendar.eventName", nameField.text.toString())
    intent.putExtra("com.example.calendar.startHour", startHour)
    intent.putExtra("com.example.calendar.startMinute", startMinute)
    intent.putExtra("com.example.calendar.finishHour", finishHour)
    intent.putExtra("com.example.calendar.finishMinute", finishMinute)
    setResult(RESULT_OK, intent)
    finish()
  }

  lateinit var nameField: TextView
  lateinit var startPicker: TimePicker
  lateinit var finishPicker: TimePicker
}