package com.example.imageGallery

import android.content.res.Configuration
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2

class MainActivity : AppCompatActivity() {

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_main)
    val demoCollectionAdapter = DemoCollectionAdapter(this)
    val tabs = findViewById<ViewPager2>(R.id.FragmentPager)
    tabs.adapter = demoCollectionAdapter
  }

  class DemoCollectionAdapter(fragment: FragmentActivity) : FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
      // Return a NEW fragment instance in createFragment(int)
      return if (position == 0) GalleryFragment() else RatingImageFragment()
    }
  }
}