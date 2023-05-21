package com.example.spaceinvaders

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class GameEntity(
  @PrimaryKey val id: Int,
  val highScore: Int
)
