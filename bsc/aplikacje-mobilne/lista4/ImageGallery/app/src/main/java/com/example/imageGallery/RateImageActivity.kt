package com.example.imageGallery

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log

class RateImageActivity : AppCompatActivity() {
  private lateinit var _rateImageFragment: RatingImageFragment
  private var _imageIndex = 0
  private var _imageSource: String? = null
  private var _imageRating: Float = 0.0f

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_rate_image)
    _rateImageFragment =
      supportFragmentManager.findFragmentById(R.id.GalleryFragmentRatingActivityRate) as RatingImageFragment
  }

  override fun onDestroy() {
    super.onDestroy()
    Log.d("rating", "Destroyed")
  }

  override fun onStart() {
    super.onStart()
    _imageIndex = intent.getIntExtra("com.example.imageGallery.imageIndex", -1)
    _imageRating = intent.getFloatExtra("com.example.imageGallery.imageRating", -1f)
    _imageSource = intent.getStringExtra("com.example.imageGallery.imageSource")

    if (_imageRating < 0 || _imageIndex == -1 || _imageSource == null) {
      Log.d("RateImageActivity", "Invalid intent values: $_imageRating $_imageIndex $_imageSource")
      setResult(RESULT_CANCELED, Intent())
      finish()
    } else {
      _rateImageFragment.setImage(_imageIndex, _imageSource!!, _imageRating)
    }

    supportFragmentManager.setFragmentResultListener("ratingResponse", this) {
        _, bundle -> val index = bundle.getInt("imageIndex")
      val rating = bundle.getFloat("imageRating")
      intent = Intent()
      intent.putExtra("com.example.imageGallery.imageIndex", index)
      intent.putExtra("com.example.imageGallery.imageRating", rating)
      setResult(RESULT_OK, intent)
      finish()
    }
  }
}