package com.example.imageGallery

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.RatingBar
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResult
import com.squareup.picasso.Picasso

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [RatingImageFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class RatingImageFragment : Fragment() {
  private lateinit var _imageView: ImageView
  private lateinit var _ratingBar: RatingBar
  private lateinit var _returnButton: Button
  override fun onCreateView(
    inflater: LayoutInflater, container: ViewGroup?,
    savedInstanceState: Bundle?
  ): View? {
    val result = inflater.inflate(R.layout.fragment_rating_image, container, false)
    _imageView = result.findViewById(R.id.ratingFragmentImage)
    _ratingBar = result.findViewById(R.id.ratingBar)
    _returnButton = result.findViewById(R.id.ReturnButton)

    return result
  }

  fun setImage(index: Int, source: String, currentRating: Float) {
    Picasso.get().load(source).into(_imageView)
    _ratingBar.rating = currentRating
    _returnButton.setOnClickListener {
      setFragmentResult("ratingResponse", bundleOf(
        "imageIndex" to index, "imageRating" to _ratingBar.rating))
    }
  }
}