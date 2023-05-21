package com.example.spaceinvaders

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface GameDao {
  @Query("SELECT * FROM GameEntity")
  fun getAll(): List<GameEntity>
  @Insert
  fun insertAll(vararg games: GameEntity)

  @Update
  fun updateAll(vararg games: GameEntity)
}