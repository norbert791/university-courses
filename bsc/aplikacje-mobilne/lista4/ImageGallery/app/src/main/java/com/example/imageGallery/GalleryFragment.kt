package com.example.imageGallery

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class GalleryFragment : Fragment() {
  private lateinit var _galleryRecycleView: RecyclerView
  private lateinit var adapter: GalleryRecycleViewAdapter
  private val viewModel: ImageListViewModel by activityViewModels()

  companion object {
    fun newInstance() = GalleryFragment()
  }

  @SuppressLint("NotifyDataSetChanged")
  override fun onCreateView(
    inflater: LayoutInflater, container: ViewGroup?,
    savedInstanceState: Bundle?
  ): View? {

    val temp = inflater.inflate(R.layout.fragment_gallery, container, false)
    _galleryRecycleView = temp.findViewById(R.id.galleryRecycleView)

    val images = viewModel.imageList.value!!
    adapter =  GalleryRecycleViewAdapter(images) {
      x -> viewModel.setSelectedImage(x)
      Log.d("RecycleViewAdapter", "clicked $x")
    }
    _galleryRecycleView.adapter = adapter
    viewModel.imageList.observe(viewLifecycleOwner) {
      adapter.updateData(viewModel.imageList.value!!)
      adapter.notifyDataSetChanged()
      Log.d("GalleryObserver", "Observed")
    }
    return temp
  }

//  override fun onResume() {
//    viewModel.sortData()
//    val temp = viewModel.imageList.value!!
//    Log.d("onResumeGallery", "$temp")
//    adapter.updateData(temp)
//    super.onResume()s
//  }

}