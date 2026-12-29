package com.example.calendar

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.View.OnClickListener
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class EventListAdapter(private val data: List<MainActivity.ItemListData>, private val parent: MainActivity) : RecyclerView.Adapter<EventListAdapter.ViewHolder>() {
  inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
    val textView: TextView
    init {
      textView =  view.findViewById(R.id.eventListItem)
      val temp = this.adapterPosition
      view.setOnClickListener { parent.deleteItem(this.adapterPosition) }
    }
  }

  override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
    val view = LayoutInflater.from(parent.context).inflate(R.layout.event_list_item, parent, false)
    return ViewHolder(view)
  }

  override fun onBindViewHolder(holder: ViewHolder, position: Int) {
    val item = data[position]
    holder.textView.text = "${item.name}| ${item.startHour}:${item.startMinute}-${item.finishHour}:${item.finishMinute}"
  }

  override fun getItemCount(): Int {
    return data.size
  }
}