package com.example.spaceinvaders

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GameViewModel : ViewModel() {
  private var _score = MutableLiveData(0)
  private var _highScore = MutableLiveData(0)
  val score:LiveData<Int> = _score
  val highScore:LiveData<Int> = _highScore

  fun updateScore(score: Int) {
    _score.value = score
    if (score > _highScore.value!!) {_highScore.value = score}
  }
}