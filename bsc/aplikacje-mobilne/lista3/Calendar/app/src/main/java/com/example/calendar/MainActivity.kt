package com.example.calendar

import android.annotation.SuppressLint
import android.content.Intent
import android.icu.util.Calendar
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.CalendarView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.room.*
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_main)
    db = Room.databaseBuilder(this, AppDataBase::class.java, "Events").allowMainThreadQueries().build()
    eventList = findViewById(R.id.EventList)
    eventList.layoutManager = LinearLayoutManager(this)
    eventList.adapter = EventListAdapter(currentDateEvents, this)
    calendar = findViewById(R.id.calendarView)
    deleteButton = findViewById(R.id.ToggleDeleteButton)
    conflictView = findViewById(R.id.ConflictText)

    val calInst = Calendar.getInstance()
    currentDate = Date(
      calInst.get(Calendar.YEAR),
      calInst.get(Calendar.MONTH),
      calInst.get(Calendar.DAY_OF_MONTH))

    val dao = db.eventDao()

    val allEvents = dao.getAllEvents()
    for (ev in allEvents) {
      val date = ev.date
      if (date !in eventMap.keys) {
        eventMap[date] = ArrayList()
      }
      eventMap[date]!!.add(ev.item)
      oldItems[ev.item] = ev.id
    }

    calendar.setOnDateChangeListener {
        calView: CalendarView, year: Int, month: Int, dayOfMonth: Int ->
      val calender: Calendar = Calendar.getInstance()
      // Set attributes in calender object as per selected date.
      calender.set(year, month, dayOfMonth)
      // Now set calenderView with this calender object to highlight selected date on UI.
      calView.setDate(calender.timeInMillis, true, true)
      currentDate = Date(year, month, dayOfMonth)
      displayEvents()
    }

    displayEvents()
  }

  fun deleteItem(position: Int) {
    if (deleteEnabled) {
      val removedElem = currentDateEvents[position]
      currentDateEvents.removeAt(position)
      eventMap[currentDate]!!.removeAt(position)
      eventList.adapter!!.notifyItemRemoved(position)
      val id = oldItems[removedElem]
      if (id != null) {
        val dao = db.eventDao()
        dao.deleteEvent(EventDbItem(id, currentDate, removedElem))
      } else {
        newItems.remove(removedElem)
      }

      updateConflicts()
    }
  }

  fun addEventHandler(view: View) {
    val intent = Intent(this, AddEvent::class.java)
    if (deleteEnabled) {toggleDelete(deleteButton)}
    addEventLauncher.launch(intent)
  }

  private fun addEvent(event: ItemListData) {
    if (eventMap[currentDate] == null) {
      eventMap[currentDate] = ArrayList()
    }
    eventMap[currentDate]!!.add(event)
    eventMap[currentDate]!!.sortWith( compareBy<ItemListData> { x -> x.startHour }.thenBy { x -> x.startMinute })
    newItems.add(event)
  }

  private fun updateConflicts() {
    if (hasConflicts(currentDateEvents)) {
      conflictView.text = getText(R.string.you_have_conflicting_events_on_this_day)
    } else {
      conflictView.text = getText(R.string.no_conflicting_events_on_this_day)
    }
  }

  @SuppressLint("NotifyDataSetChanged")
  private fun displayEvents() {
    val temp = eventMap[currentDate]
    currentDateEvents.clear()
    if (temp != null) {
      currentDateEvents.addAll(temp)
    }
    updateConflicts()
    eventList.adapter!!.notifyDataSetChanged()
  }

  override fun onSaveInstanceState(outState: Bundle) {
    outState.putSerializable("currentDate", currentDate)
    outState.putSerializable("currentDateEvents", ArrayList<ItemListData>(currentDateEvents))
    outState.putSerializable("eventMap", HashMap(eventMap))
    val dao = db.eventDao()

    for (pair in eventMap) {
      for (it in pair.value) {
        if (it in newItems) {
          val temp = dao.insertEvents(EventDbItem(0, pair.key, it))
        }
      }
    }
    this.newItems.clear()
    super.onSaveInstanceState(outState)
  }

  override fun onRestoreInstanceState(savedInstanceState: Bundle) {
    this.currentDate = savedInstanceState.getSerializable("currentDate") as Date
    this.currentDateEvents = savedInstanceState.getSerializable("currentDateEvents") as ArrayList<ItemListData>
    this.eventMap = savedInstanceState.getSerializable("eventMap") as HashMap<Date, MutableList<ItemListData>>
    this.eventList.adapter = EventListAdapter(currentDateEvents, this)
    this.oldItems.clear()
    for (ev in db.eventDao().getAllEvents()) {
      this.oldItems[ev.item] = ev.id
    }
    super.onRestoreInstanceState(savedInstanceState)
    displayEvents()
  }

  fun toggleDelete(view: View) {
    deleteEnabled = !deleteEnabled
    if (deleteEnabled) {
      deleteButton.backgroundTintList = this.resources.getColorStateList(R.color.red, this.theme)
    } else {
      deleteButton.backgroundTintList = this.resources.getColorStateList(R.color.teal_200, this.theme)
    }
  }

  private fun hasConflicts(events: List<ItemListData>): Boolean {
    val length = events.size
    for (i in 0 until length - 1) {
      val current = events[i]
      val next = events[i + 1]
      if (current.finishHour > next.startHour) {return true}
      if (current.finishHour == next.startHour &&
          current.finishMinute > next.startMinute) {return true}
    }
    return false
  }

  @Entity
  data class Date(val year: Int, val month: Int, val day: Int) : java.io.Serializable
  @Entity
  data class ItemListData(val name: String, val startHour: Int, val startMinute: Int,
                          val finishHour: Int, val finishMinute: Int) : java.io.Serializable

  @Entity
  data class EventDbItem(
    @PrimaryKey(autoGenerate = true) val id: Int,
    @Embedded
    val date: Date,
    @Embedded
    val item: ItemListData)

  @Dao
  interface EventDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertEvents(vararg event: EventDbItem): List<Long>
    @Query("SELECT * FROM EventDbItem")
    fun getAllEvents(): List<EventDbItem>
    @Delete
    fun deleteEvent(event: EventDbItem)
  }

  @Database(entities = [EventDbItem::class], version = 1)
  abstract class AppDataBase : RoomDatabase() {
    abstract fun eventDao(): EventDao
  }

  private lateinit var eventList: RecyclerView
  private lateinit var calendar: CalendarView
  private lateinit var deleteButton: FloatingActionButton
  private lateinit var conflictView: TextView
  private lateinit var db: AppDataBase

  private var currentDate = Date(0, 0,0)
  private var deleteEnabled = false
  private var eventMap: MutableMap<Date, MutableList<ItemListData>> = HashMap()
  private var currentDateEvents: MutableList<ItemListData> = ArrayList()
  private val newItems: MutableSet<ItemListData> = HashSet()
  private val oldItems: MutableMap<ItemListData, Int> = HashMap()

  private val addEventLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
      result ->
    if (result.resultCode == RESULT_OK) {
      val data: Intent? = result.data
      val eventName = data!!.getStringExtra("com.example.calendar.eventName")
      val startHour = data.getIntExtra("com.example.calendar.startHour", 0)
      val startMinute = data.getIntExtra("com.example.calendar.startMinute", 0)
      val finishHour = data.getIntExtra("com.example.calendar.finishHour", 0)
      val finishMinute = data.getIntExtra("com.example.calendar.finishMinute", 0)
      addEvent(ItemListData(eventName!!, startHour, startMinute, finishHour, finishMinute))
      displayEvents()
    }
  }

}