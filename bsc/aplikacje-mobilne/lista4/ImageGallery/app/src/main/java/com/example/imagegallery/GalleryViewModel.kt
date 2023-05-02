package com.example.imagegallery

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ImageData(val source: String, val rating: Int)

class GalleryViewModel : ViewModel() {
  private val _initialSources = listOf(
    "https://external-content.duckduckgo.com/iu/?u=https%3A%2F%2Fwallpapercave.com%2Fwp%2Fwp2081170.jpg&f=1&nofb=1&ipt=4b2286b4caeae22f79ecd6445047bb081f0bc886ce61bdc657c1162dc9573f61&ipo=images",
    "https://external-content.duckduckgo.com/iu/?u=https%3A%2F%2Ftse2.mm.bing.net%2Fth%3Fid%3DOIP.flMro0LlFDwZDvh1PEvaQAHaEo%26pid%3DApi&f=1&ipt=e1764eb42e92cbeb23f51815c7c1d7b6989aa37fb7b64caaf5f00eabd2f9fc3b&ipo=images",
    "https://external-content.duckduckgo.com/iu/?u=https%3A%2F%2Ftse1.mm.bing.net%2Fth%3Fid%3DOIP.hpzHzBmZs9phfBIR5xbQdwHaEK%26pid%3DApi&f=1&ipt=a1b815c64a1af5180450a6dfbf49833a375003088a4376b32749c0d49763dca7&ipo=images"
  )
  private val _imageData: MutableStateFlow<List<ImageData>> =
    MutableStateFlow(_initialSources.map { x -> ImageData(x, 0) })
  val imageData = _imageData.asStateFlow()

  fun addImage(imageSource: String) {
    if (imageSource in imageData.value.map { x -> x.source }) {return}
    val newImage = ImageData(imageSource, 0)
    val temp = imageData.value.toMutableList()
    temp.add(newImage)
    _imageData.value = temp
  }

  fun rateImage(imageSource: String, rating: Int) {
    val temp = imageData.value.map { x ->
      if (x.source == imageSource) {
        ImageData(imageSource, rating)
      } else { x}
    }
    val sortedTemp = (temp.sortedBy { x -> x.rating }).reversed()
    _imageData.value = sortedTemp
  }
}