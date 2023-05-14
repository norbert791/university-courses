package com.example.imageGallery

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class ImageListViewModel : ViewModel(){
    private val _imageList: MutableLiveData<List<ImageData>>
    val imageList: LiveData<List<ImageData>>
    private val _selectedImage = MutableLiveData(0)
    val selectedImage: LiveData<Int> = _selectedImage

    init {
        val sources = listOf(
            "https://external-content.duckduckgo.com/iu/?u=https%3A%2F%2Fwallpapercave.com%2Fwp%2Fwp2081170.jpg&f=1&nofb=1&ipt=4b2286b4caeae22f79ecd6445047bb081f0bc886ce61bdc657c1162dc9573f61&ipo=images",
            "https://external-content.duckduckgo.com/iu/?u=https%3A%2F%2Ftse1.mm.bing.net%2Fth%3Fid%3DOIP.hpzHzBmZs9phfBIR5xbQdwHaEK%26pid%3DApi&f=1&ipt=a1b815c64a1af5180450a6dfbf49833a375003088a4376b32749c0d49763dca7&ipo=images",
            "https://external-content.duckduckgo.com/iu/?u=https%3A%2F%2Ftse1.mm.bing.net%2Fth%3Fid%3DOIP.mDdD27g2LMuj2dTb8cl9KAHaEr%26pid%3DApi&f=1&ipt=b57bfa2d6d44374734c638c58f41047f22aa5df0eb8880b1bf3e59b599d66afa&ipo=images"
        )

        _imageList = MutableLiveData(sources.map { x -> ImageData(x, 0f) })
        imageList = _imageList
    }

    fun setSelectedImage(index: Int) {
        _selectedImage.value = index
    }

    fun setRating(index: Int, rating: Float) {
        val temp = _imageList.value!!.toMutableList()
        Log.d("setRating", "Called with rating=$rating index=$index")
        val updatedElem = ImageData(temp[index].source, rating)
        temp[index] = updatedElem
        temp.sortWith(compareByDescending { y -> y.rating })
        val newIndex = temp.indexOf(updatedElem)
        _imageList.value = temp
        _selectedImage.value = newIndex
    }

    fun sortData() {
        val temp = _imageList.value!!.toMutableList()
        temp.sortWith(compareByDescending { y -> y.rating })
        _imageList.value = temp
    }
}