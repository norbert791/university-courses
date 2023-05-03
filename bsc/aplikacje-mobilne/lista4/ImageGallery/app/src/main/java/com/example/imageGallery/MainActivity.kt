package com.example.imageGallery

import android.content.Intent
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts

class MainActivity : AppCompatActivity() {
  private lateinit var _galleryFragment: GalleryFragment
  private val ratingEventLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
    result ->
    if (result.resultCode == RESULT_OK) {
      val data = result.data!!
      val index = data.getIntExtra("com.example.imageGallery.imageIndex", -1)
      val rating = data.getFloatExtra("com.example.imageGallery.imageRating", -1.0f)
      if (index == -1 || rating < 0f) {
        Log.d("eventLauncher", "Index = $index, rating = $rating")
      } else {
        _galleryFragment.rateImage(index, rating)
      }
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_main)
    _galleryFragment = supportFragmentManager.findFragmentById(R.id.GalleryFragment) as GalleryFragment

    supportFragmentManager.setFragmentResultListener("ratingRequest", this) {
      _, bundle -> val index = bundle.getInt("imageIndex")
      val source = bundle.getString("imageSource")
      val rating = bundle.getFloat("imageRating")
      makeRatingRequest(index, source!!, rating)
    }

    supportFragmentManager.setFragmentResultListener("ratingResponse", this) {
      _, bundle -> val index = bundle.getInt("imageIndex")
      val rating = bundle.getFloat("imageRating")
      _galleryFragment.rateImage(index, rating)
    }
  }

  private fun makeRatingRequest(pos: Int, source: String, currentRating: Float) {
    if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
      Log.d("makeRatingRequest", "Landscape version")
      val frag = supportFragmentManager.findFragmentById(R.id.GalleryFragmentRating) as RatingImageFragment
      frag.setImage(pos, source, currentRating)
    } else {
      Log.d("makeRatingRequest", "The other one")
      val temp = Intent(this, RateImageActivity::class.java)
      temp.putExtra("com.example.imageGallery.imageSource", source)
      temp.putExtra("com.example.imageGallery.imageIndex", pos)
      temp.putExtra("com.example.imageGallery.imageRating", currentRating)
      ratingEventLauncher.launch(temp)
    }
  }
}