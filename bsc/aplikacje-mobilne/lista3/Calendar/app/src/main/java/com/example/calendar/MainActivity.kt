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
import androidx.recyclerview.widget.RecyclerView.RecyclerListener
import java.text.DateFormat
import java.text.FieldPosition
import java.time.Month
import java.time.Year

class MainActivity : AppCompatActivity() {

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_main)
    eventList = findViewById(R.id.EventList)
    eventList.layoutManager = LinearLayoutManager(this)
    eventList.adapter = EventListAdapter(currentDateEvents, this)
    calendar = findViewById(R.id.calendarView)

    calendar.setOnDateChangeListener {
        calView: CalendarView, year: Int, month: Int, dayOfMonth: Int ->
      val calender: Calendar = Calendar.getInstance()
      // Set attributes in calender object as per selected date.
      calender.set(year, month, dayOfMonth)
      // Now set calenderView with this calender object to highlight selected date on UI.
      calView.setDate(calender.timeInMillis, true, true)
      currentDate = Date(year, month, dayOfMonth)
      displayEvent()
    }

    val calInst = Calendar.getInstance()
    currentDate = Date(
      calInst.get(Calendar.YEAR),
      calInst.get(Calendar.MONTH),
      calInst.get(Calendar.DAY_OF_MONTH))
  }

  fun deleteItem(position: Int) {
    if (deleteEnabled) {
      currentDateEvents.removeAt(position)
      eventMap[currentDate]!!.removeAt(position)
      eventList.adapter!!.notifyItemRemoved(position)
    }
  }

  fun addEventHandler(view: View) {
    val intent = Intent(this, AddEvent::class.java)
    addEventLauncher.launch(intent)
  }

  private fun calendarInit() {

  }

  private fun addEvent(name: String, start: String, finish: String) {
    if (eventMap[currentDate] == null) {
      eventMap[currentDate] = ArrayList()
    }
    eventMap[currentDate]!!.add("$name| $start-$finish")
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

  private data class Date(val year: Int, val month: Int, val day: Int) : java.io.Serializable

  private lateinit var eventList: RecyclerView
  private lateinit var calendar: CalendarView
  private var currentDate = Date(0, 0,0)
  private var deleteEnabled = false
  private var eventMap: MutableMap<Date, MutableList<String>> = HashMap()
  private var currentDateEvents: MutableList<String> = ArrayList()
  private val addEventLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
      result ->
    if (result.resultCode == RESULT_OK) {
      val data: Intent? = result.data
      val eventName = data!!.getStringExtra("com.example.calendar.eventName")
      val startTime = data.getStringExtra("com.example.calendar.startTime")
      val finishTime = data.getStringExtra("com.example.calendar.finishTime")
      addEvent(eventName!!, startTime!!, finishTime!!)
      displayEvent()
    }
  }

  fun toggleDelete(view: View) {
    deleteEnabled = !deleteEnabled
  }

  override fun onSaveInstanceState(outState: Bundle) {
    outState.putSerializable("currentDate", currentDate)
    outState.putSerializable("currentDateEvents", ArrayList<String>(currentDateEvents))
    outState.putSerializable("eventMap", HashMap(eventMap))
    super.onSaveInstanceState(outState)
  }

  override fun onRestoreInstanceState(savedInstanceState: Bundle) {
    this.currentDate = savedInstanceState.getSerializable("currentDate") as Date
    this.currentDateEvents = savedInstanceState.getSerializable("currentDateEvents") as ArrayList<String>
    this.eventMap = savedInstanceState.getSerializable("eventMap") as HashMap<Date, MutableList<String>>
    this.eventList.adapter = EventListAdapter(currentDateEvents, this)
    super.onRestoreInstanceState(savedInstanceState)
    displayEvent()
  }
}