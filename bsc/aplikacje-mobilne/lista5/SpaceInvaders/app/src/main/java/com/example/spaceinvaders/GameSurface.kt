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
import kotlin.jvm.internal.Intrinsics.Kotlin
import kotlin.math.floor
import kotlin.random.Random

class GameSurface(context: Context, attrs: AttributeSet) : SurfaceView(context, attrs), SurfaceHolder.Callback {

  private val numOfEnemiesInRow = 12
  private val numOfEnemiesInCol = 5
  private val enemyHorMarg = 20f
  private val enemyVertMarg = 20f
  private val enemyStep = 4f
  private val playerStep = 5f
  private val projectileStep = 10f
  private val enemyShotChance = 0.06f

  private lateinit var player: GameUnit
  private val projectiles: MutableCollection<GameUnit> = ArrayList()
  private val enemies: MutableCollection<GameUnit> = ArrayList()
  private var enemiesDirectionRight = true
  @Volatile
  private var playerShot = false
  @Volatile
  private var playerDirection = PlayerDirection.NONE
  init {
    holder.addCallback(this)
  }

  private fun initEnemies() {
    enemies.clear()
    val enemyWidth = (width * 0.9f - numOfEnemiesInRow * enemyHorMarg * 2) /
            numOfEnemiesInRow.toFloat()

    val enemyHeight = (0.4f * height - numOfEnemiesInCol * enemyVertMarg * 2) /
            numOfEnemiesInCol.toFloat()


    Log.d("GameSurface", "enemyWidth: $enemyWidth")
    Log.d("GameSurface", "enemyHeight: $enemyHeight")

    var yPos = enemyHeight * 0.5f + enemyVertMarg

    for (i in 1..numOfEnemiesInCol) {
      var xPos = enemyWidth * 0.5f + enemyHorMarg

      for (j in 1..numOfEnemiesInRow) {
        val temp = GameUnit(ObjectType.ENEMY, xPos, yPos, enemyWidth, enemyHeight)
        enemies.add(temp)
        xPos += enemyWidth + enemyHorMarg
      }
      yPos += enemyHeight + enemyVertMarg
    }
  }

  private fun initPlayer() {
    player = GameUnit(ObjectType.PLAYER,
      width.toFloat() / 2f,
      height.toFloat() * 0.9f,
      width.toFloat() / 16f,
      height.toFloat() / 16f)
  }

  private fun updateGameState() {
    moveEnemies()
    movePlayer()
    launchPlayerProjectile()
    launchEnemyProjectile()
    moveProjectiles()
    resolveCollisions()

    val canvas = holder.lockCanvas()
    canvas.drawColor(Color.WHITE)
    for (e in enemies) {
      drawUnit(canvas, e)
    }
    drawUnit(canvas, player)
    holder.unlockCanvasAndPost(canvas)
  }

  private fun resolveCollisions() {
    for (proj in projectiles) {
      if (proj.type == ObjectType.PLAYER_PROJECTILE) {
        for (enemy in enemies) {
          if (detectCollision(proj, enemy)) {
            enemies.remove(enemy)
            projectiles.remove(proj)
            break
          }
        }
      }
      if (proj.type == ObjectType.ENEMY_PROJECTILE && detectCollision(player, proj)) {
        projectiles.remove(proj)
        //TODO: Game Over
      }
    }
  }

  private fun moveEnemies() {
    var moveX = 0f
    var moveY = 0f
    if (enemiesDirectionRight) {
      val lastRight = enemies.maxBy { x -> x.xPos }
      if (lastRight.xPos + lastRight.rectWidth * 0.5f + enemyStep < width) {
        moveX = enemyStep
      } else {
        moveY = enemyStep
        enemiesDirectionRight = false
      }
    } else {
      val lastLeft = enemies.minBy { x -> x.xPos }
      if (lastLeft.xPos - lastLeft.rectWidth * 0.5f - enemyStep < 0) {
        moveX = -enemyStep
      } else {
        moveY = enemyStep
        enemiesDirectionRight = true
      }
    }
    enemies.forEach { x -> x.xPos += moveX; x.yPos += moveY }

    val lastVert = enemies.maxBy { x -> x.yPos }
    if (lastVert.yPos + lastVert.rectHeight * 0.5 >= height) {
      //TODO: Lose game
    }
  }

  private fun movePlayer() {
    if (playerDirection == PlayerDirection.RIGHT && player.xPos + 0.5f * player.rectWidth < width) {
      player.xPos += playerStep
    } else if (playerDirection == PlayerDirection.LEFT && player.xPos - 0.5f * player.rectWidth > 0) {
      player.xPos -= playerStep
    }
  }

  private fun moveProjectiles() {
   for (proj in projectiles) {
     if (proj.type == ObjectType.PLAYER_PROJECTILE) {
       if (proj.yPos - proj.rectHeight * 0.5f > 0) {
         proj.yPos -= projectileStep
       } else {
         projectiles.remove(proj)
       }
     }
     if (proj.type == ObjectType.ENEMY_PROJECTILE) {
       if (proj.yPos + proj.rectHeight * 0.5f < height) {
         proj.yPos += projectileStep
       } else {
         projectiles.remove(proj)
       }
     }
   }
  }

  private fun launchPlayerProjectile() {
    if (playerShot) {
      projectiles.add(GameUnit(ObjectType.PLAYER_PROJECTILE, player.xPos, player.yPos, 20f, 40f))
    }
  }

  private fun launchEnemyProjectile() {
    for (enemy in enemies) {
      if (Random.nextFloat() <= enemyShotChance) {
        projectiles.add(GameUnit(ObjectType.ENEMY_PROJECTILE, enemy.xPos, enemy.yPos, 20f, 40f))
      }
    }
  }

  enum class ObjectType {
    PLAYER_PROJECTILE,
    ENEMY_PROJECTILE,
    ENEMY,
    PLAYER
  }

  enum class PlayerDirection {
    NONE,
    LEFT,
    RIGHT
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

    val rect = generateRect(unit)
    Log.d("GameSurface", "Printing rect: ${rect.left}, ${rect.top}," +
            "${rect.right}, ${rect.bottom}")
    canvas.drawRect(rect, paint)
   }

  data class GameUnit(val type:ObjectType,
                      var xPos: Float,
                      var yPos: Float,
                      val rectWidth: Float,
                      val rectHeight: Float)

  override fun surfaceCreated(holder: SurfaceHolder) {
    alpha = 1f
    initEnemies()
    initPlayer()
    for (e in enemies) {
      Log.d("GameSurface", "enemy: $e")
    }
    Log.d("GameSurface", "numOfEnemies: ${enemies.size}")
    updateGameState()
    Log.d("GameSurface", "drawing")
  }

  private fun generateRect(gameUnit: GameUnit): RectF {
    val rect = RectF()
    val halfWidth = gameUnit.rectWidth / 2f
    val halfHeight = gameUnit.rectHeight / 2f

    val left = gameUnit.xPos - halfWidth
    val top = gameUnit.yPos - halfHeight
    val right = gameUnit.xPos + halfWidth
    val bottom = gameUnit.yPos + halfHeight
    rect.set(left, top, right, bottom)
    return rect
  }

  private fun detectCollision(unitOne: GameUnit, unitTwo: GameUnit): Boolean {
    val r1 = generateRect(unitOne)
    val r2 = generateRect(unitTwo)
    return RectF.intersects(r1, r2)
  }

  override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
  }

  override fun surfaceDestroyed(holder: SurfaceHolder) {
  }
}