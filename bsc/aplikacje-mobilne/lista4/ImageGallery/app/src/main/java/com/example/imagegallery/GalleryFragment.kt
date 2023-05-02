package com.example.imagegallery

import androidx.lifecycle.ViewModelProvider
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.RecyclerView

class GalleryFragment : Fragment() {
  lateinit var _galleryRecycleView: RecyclerView
  val images: GalleryViewModel by viewModels()

  companion object {
    fun newInstance() = GalleryFragment()
  }

  private lateinit var viewModel: GalleryViewModel

  override fun onCreateView(
    inflater: LayoutInflater, container: ViewGroup?,
    savedInstanceState: Bundle?
  ): View? {
    val temp = inflater.inflate(R.layout.fragment_gallery, container, false)
    _galleryRecycleView = temp.findViewById(R.id.galleryRecycleView)
    _galleryRecycleView.adapter = GalleryRecycleViewAdapter(temp.context, images.imageData)
    return temp
  }

  override fun onActivityCreated(savedInstanceState: Bundle?) {
    super.onActivityCreated(savedInstanceState)
    viewModel = ViewModelProvider(this)[GalleryViewModel::class.java]

  }

}