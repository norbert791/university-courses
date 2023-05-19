package com.example.spaceinvaders

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.util.Log
import android.view.SurfaceHolder
import android.view.SurfaceView
import kotlin.math.floor

class GameSurface(context: Context, attrs: AttributeSet) : SurfaceView(context, attrs), SurfaceHolder.Callback {

  private val player: GameUnit = GameUnit(ObjectType.PLAYER,
    width / 2f,
    0.9f * height,
    width / 20f,
    height / 20f)
  private val projectiles: MutableList<GameUnit> = ArrayList()
  private val enemies: MutableList<GameUnit> = ArrayList()

  init {
    holder.addCallback(this)
    val enemyWidth = 100f
    val enemyHeight = 150f
    val enemyHorMarg = 20f
    val enemyVertMarg = 20f
    val numOfEnemiesInRow = floor(width / (enemyWidth + enemyHorMarg)).toInt()
    val numOfEnemiesInCol = floor(0.4f * (height / (enemyHeight + enemyVertMarg))).toInt()

  }

  fun updateGameState() {
    val canvas = holder.lockCanvas()
    canvas.drawColor(Color.WHITE)
    drawUnit(canvas, player)
    for (e in enemies) {
      drawUnit(canvas, e)
    }
    holder.unlockCanvasAndPost(canvas)
  }

  private fun launchProjectile(type: ObjectType): GameUnit {
    return GameUnit(type, player.xPos, player.yPos, 20f, 40f)
  }

  fun launchPlayerProjectile() {
    projectiles.add(launchProjectile(ObjectType.PLAYER_PROJECTILE))
  }

  private fun launchEnemyProjectile() {
    projectiles.add(launchProjectile(ObjectType.ENEMY_PROJECTILE))
  }

  enum class ObjectType {
    PLAYER_PROJECTILE,
    ENEMY_PROJECTILE,
    ENEMY,
    PLAYER
  }

  private fun drawUnit(canvas: Canvas, unit: GameUnit) {
    val paint = Paint()
    paint.style = Paint.Style.FILL
    paint.color = when(unit.type) {
      ObjectType.PLAYER -> Color.BLUE
      ObjectType.ENEMY -> Color.GREEN
      ObjectType.PLAYER_PROJECTILE -> Color.GRAY
      ObjectType.ENEMY_PROJECTILE -> Color.RED
    }

    val rect = RectF()
    val halfWidth = unit.rectWidth / 2f
    val halfHeight = unit.rectHeight / 2f
    rect.set(unit.xPos - halfWidth,
      unit.yPos - halfHeight,
      unit.xPos + halfWidth,
      unit.yPos + halfHeight)
    canvas.drawRect(rect, paint)
  }

  data class GameUnit(val type:ObjectType,
                      val xPos: Float,
                      val yPos: Float,
                      val rectWidth: Float,
                      val rectHeight: Float)

  override fun surfaceCreated(holder: SurfaceHolder) {
    alpha = 1f
    updateGameState()
    Log.d("GameSurface", "drawing")
  }

  override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
  }

  override fun surfaceDestroyed(holder: SurfaceHolder) {
  }
}