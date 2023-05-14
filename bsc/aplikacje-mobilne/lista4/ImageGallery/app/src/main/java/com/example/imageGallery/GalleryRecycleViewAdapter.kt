package com.example.imageGallery

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import java.io.Serializable

data class ImageData(val source: String, val rating: Float) : Serializable

class GalleryRecycleViewAdapter(private var _data: List<ImageData>, private val _onItemClickedCallback: (Int) -> Unit) : RecyclerView.Adapter<GalleryRecycleViewAdapter.ViewHolder>() {
  private lateinit var _parentContext: Context
  inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
    val imageView: ImageView

    init {
      imageView = view.findViewById(R.id.iv_photo)
      view.setOnClickListener {
        _onItemClickedCallback(adapterPosition)
      }
    }
  }

  override fun onCreateViewHolder(
    parent: ViewGroup,
    viewType: Int
  ): GalleryRecycleViewAdapter.ViewHolder {
    _parentContext = parent.context
    val inflater = LayoutInflater.from(_parentContext)
    val imageView = inflater.inflate(R.layout.holder_image_layout, parent, false)

    return ViewHolder(imageView)
  }

  override fun onBindViewHolder(holder: GalleryRecycleViewAdapter.ViewHolder, position: Int) {
    val item = _data[position]
    Log.d("Binding", "Binded")
    Picasso.get().load(item.source).into(holder.imageView)
  }

  override fun getItemCount(): Int {
    return _data.size
  }

  fun updateData(data: List<ImageData>) {
    _data = data
    Log.d("updateData", "Called with $data")
  }
}