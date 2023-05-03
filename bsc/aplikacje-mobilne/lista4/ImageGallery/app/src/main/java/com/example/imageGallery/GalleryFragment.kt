package com.example.imageGallery

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResult
import androidx.recyclerview.widget.RecyclerView

class GalleryFragment : Fragment() {
  private lateinit var _galleryRecycleView: RecyclerView
  private var images: MutableList<ImageData> = listOf(
    "https://external-content.duckduckgo.com/iu/?u=https%3A%2F%2Fwallpapercave.com%2Fwp%2Fwp2081170.jpg&f=1&nofb=1&ipt=4b2286b4caeae22f79ecd6445047bb081f0bc886ce61bdc657c1162dc9573f61&ipo=images",
    "https://external-content.duckduckgo.com/iu/?u=https%3A%2F%2Ftse1.mm.bing.net%2Fth%3Fid%3DOIP.hpzHzBmZs9phfBIR5xbQdwHaEK%26pid%3DApi&f=1&ipt=a1b815c64a1af5180450a6dfbf49833a375003088a4376b32749c0d49763dca7&ipo=images",
    "https://external-content.duckduckgo.com/iu/?u=https%3A%2F%2Ftse1.mm.bing.net%2Fth%3Fid%3DOIP.mDdD27g2LMuj2dTb8cl9KAHaEr%26pid%3DApi&f=1&ipt=b57bfa2d6d44374734c638c58f41047f22aa5df0eb8880b1bf3e59b599d66afa&ipo=images"
  ).map { x -> ImageData(x, 0f) } as MutableList<ImageData>

  companion object {
    fun newInstance() = GalleryFragment()
  }

  override fun onSaveInstanceState(outState: Bundle) {
    super.onSaveInstanceState(outState)
    outState.putSerializable("imageList", ArrayList(images))
  }

  override fun onCreateView(
    inflater: LayoutInflater, container: ViewGroup?,
    savedInstanceState: Bundle?
  ): View? {
    //Recover state
    if (savedInstanceState != null) {
      val temp = savedInstanceState.getSerializable("imageList")
      if (temp != null) {
        images = temp as ArrayList<ImageData>
      }
    }

    val temp = inflater.inflate(R.layout.fragment_gallery, container, false)
    _galleryRecycleView = temp.findViewById(R.id.galleryRecycleView)
    _galleryRecycleView.adapter = GalleryRecycleViewAdapter(images) {
      x -> setFragmentResult("ratingRequest", bundleOf("imageIndex" to x, "imageSource" to images[x].source, "imageRating" to images[x].rating))
    }
    return temp
  }

  @SuppressLint("NotifyDataSetChanged")
  fun rateImage(pos: Int, grade: Float) {
    images[pos] = images[pos].copy(rating = grade)
    images.sortWith(compareByDescending { x -> x.rating })
    Log.d("rateImage", "currentOrder: $images")
    _galleryRecycleView.adapter!!.notifyDataSetChanged()
    Log.d("rateImage", "Rated")
  }

}