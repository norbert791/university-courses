package com.example.calendar

import android.annotation.SuppressLint
import android.content.Intent
import android.icu.util.Calendar
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.CalendarView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_main)
    eventList = findViewById(R.id.EventList)
    eventList.layoutManager = LinearLayoutManager(this)
    eventList.adapter = EventListAdapter(currentDateEvents)
    calendar = findViewById(R.id.calendarView)

    calendar.setOnDateChangeListener {
        calView: CalendarView, year: Int, month: Int, dayOfMonth: Int ->
      val calender: Calendar = Calendar.getInstance()
      // Set attributes in calender object as per selected date.
      calender.set(year, month, dayOfMonth)
      // Now set calenderView with this calender object to highlight selected date on UI.
      calView.setDate(calender.timeInMillis, true, true)
      currentDate = Date(year, month, dayOfMonth)
//      TODO("refactor to just update the list")
      displayEvent()
    }
  }

  fun addEventHandler(view: View) {
    val intent = Intent(this, AddEvent::class.java)
    addEventLauncher.launch(intent)
  }

  private fun addEvent(name: String, start: String, finish: String) {
    if (eventMap[currentDate] == null) {
      eventMap[currentDate] = ArrayList()
    }
    eventMap[currentDate]!!.add(name)
  }

  @SuppressLint("NotifyDataSetChanged")
  private fun displayEvent() {
    val temp = eventMap[currentDate]
    currentDateEvents.clear()
    if (temp != null) {
      currentDateEvents.addAll(temp)
    }
    eventList.adapter!!.notifyDataSetChanged()
  }

  private data class Date(val year: Int, val month: Int, val day: Int)
  private lateinit var eventList: RecyclerView
  private lateinit var calendar: CalendarView
  private var currentDate = Date(0,0,0)
  private val eventMap: MutableMap<Date, MutableList<String>> = HashMap()
  private val currentDateEvents: MutableList<String> = ArrayList();
  private val addEventLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
      result ->
    if (result.resultCode == RESULT_OK) {
      val data: Intent? = result.data
      val eventName = data!!.getStringExtra("com.example.calendar.eventName")
      val startTime = data.getStringExtra("com.example.calendar.startTime")
      val finishTime = data.getStringExtra("com.example.calendar.finishTime")
      assert(eventName != null)
      assert(startTime != null)
      assert(finishTime != null)
      addEvent(eventName!!, startTime!!, finishTime!!)
    }
  }
}