package com.example.spaceinvaders

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface GameDao {
  @Query("SELECT * FROM GameEntity")
  fun getAll(): List<GameEntity>
  @Insert
  fun insertAll(vararg users: GameEntity)
}