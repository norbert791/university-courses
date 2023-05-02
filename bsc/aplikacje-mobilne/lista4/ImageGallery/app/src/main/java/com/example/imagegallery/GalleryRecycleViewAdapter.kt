package com.example.imagegallery

import android.content.Context
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import kotlinx.coroutines.flow.StateFlow

class GalleryRecycleViewAdapter(private val _parentContext: Context, private val _data: StateFlow<List<ImageData>>) : RecyclerView.Adapter<GalleryRecycleViewAdapter.ViewHolder>() {

  inner class ViewHolder(val view: ImageView) : RecyclerView.ViewHolder(view) {

  }

  override fun onCreateViewHolder(
    parent: ViewGroup,
    viewType: Int
  ): GalleryRecycleViewAdapter.ViewHolder {
    val view = ImageView(_parentContext)
    return ViewHolder(view)
  }

  override fun onBindViewHolder(holder: GalleryRecycleViewAdapter.ViewHolder, position: Int) {
    val item = _data.value[position]
    Picasso.get().load(item.source).into(holder.view)
  }

  override fun getItemCount(): Int {
    return _data.value.size
  }

}