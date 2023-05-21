package com.example.spaceinvaders

import android.app.GameState
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.text.BoringLayout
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
  private val enemyHorizontalStep = 3f
  private val enemyVerticalStep = 28f
  private val playerStep = 15f
  private val projectileStep = 20f
  private val enemyShotChance = 0.06f
  private val shotCounterMax = 15
  private val enemyProjectileLimit = 5
  private val numOfObstacles = 4
  private val obstacleMarg = 100f

  private lateinit var player: GameUnit
  private val projectiles: MutableCollection<GameUnit> = ArrayList()
  private val enemies: MutableCollection<GameUnit> = ArrayList()
  private val obstacles: MutableCollection<GameUnit> = ArrayList()
  private var enemiesDirectionRight = true
  private var shotCounter = shotCounterMax
  private var gameOverHeight = 0f
  var score =  0
  var highScore = 0
  var gameFinished = false
  @Volatile
  var playerShot = false
  @Volatile
  var playerDirection = PlayerDirection.NONE
  @Volatile
  var surfaceReady = false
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

  fun reset() {
    enemies.clear()
    projectiles.clear()
    obstacles.clear()
    gameFinished = false
    score = 0
    initPlayer()
    initEnemies()
    initObstacles()
  }

  private fun checkFinishCon(playerHit: Boolean) {
    if (playerHit) {
      gameFinished = true
    }
    val lastVert = enemies.maxBy { x -> x.yPos }
    if (lastVert.yPos + lastVert.rectHeight * 0.5 >= gameOverHeight) {
      gameFinished = true
    }
    if (enemies.isEmpty()) {
      initPlayer()
      initEnemies()
      obstacles.clear()
      initObstacles()
      projectiles.clear()
    }
  }

  fun updateGameState() {
    if (gameFinished) {
      return
    }
    moveEnemies()
    movePlayer()
    launchPlayerProjectile()
    launchEnemyProjectile()
    moveProjectiles()
    val playerHit = resolveCollisions()
    checkFinishCon(playerHit)

    if (score > highScore) {
      highScore = score
    }

    val canvas = holder.lockCanvas()
    canvas.drawColor(Color.WHITE)
    for (o in obstacles) {
      drawUnit(canvas, o)
    }
    for (e in enemies) {
      drawUnit(canvas, e)
    }
    drawUnit(canvas, player)
    for (p in projectiles) {
      drawUnit(canvas, p)
    }
    holder.unlockCanvasAndPost(canvas)
    invalidate()
  }

  fun getGameEntity(): GameEntity {
    return GameEntity(1, highScore = highScore)
  }

  fun setGameState(state: GameEntity) {
    highScore = state.highScore
  }

  private fun resolveCollisions(): Boolean {
    val deletedEnemies = mutableListOf<GameUnit>()
    val deletedProjectiles = mutableListOf<GameUnit>()
    val deletedObstacles = mutableListOf<GameUnit>()

    for (proj in projectiles) {
      for (obs in obstacles) {
        if (detectCollision(obs, proj)) {
          deletedProjectiles.add(proj)
          deletedObstacles.add(obs)
          break
        }
      }

      if (proj.type == ObjectType.PLAYER_PROJECTILE) {
        for (enemy in enemies) {
          if (detectCollision(proj, enemy)) {
            score += 10
            deletedEnemies.add(enemy)
            deletedProjectiles.add(proj)
            break
          }
        }
      }
      if (proj.type == ObjectType.ENEMY_PROJECTILE && detectCollision(player, proj)) {
        deletedProjectiles.add(proj)
        return true
      }
    }
    projectiles.removeAll(deletedProjectiles.toSet())
    enemies.removeAll(deletedEnemies.toSet())
    obstacles.removeAll(deletedObstacles.toSet())

    return false
  }

  private fun moveEnemies() {
    Log.d("GameSurface", "Num of enemies: ${enemies.size}")
    var moveX = 0f
    var moveY = 0f
    if (enemiesDirectionRight) {
      val lastRight = enemies.maxBy { x -> x.xPos }
      if (lastRight.xPos + lastRight.rectWidth * 0.5f + enemyHorizontalStep < width) {
        moveX = enemyHorizontalStep
      } else {
        moveY = enemyVerticalStep * 5f
        enemiesDirectionRight = false
      }
    } else {
      val lastLeft = enemies.minBy { x -> x.xPos }
      if (lastLeft.xPos - lastLeft.rectWidth * 0.5f - enemyHorizontalStep > 0) {
        moveX = -enemyHorizontalStep
      } else {
        moveY = enemyVerticalStep * 5f
        enemiesDirectionRight = true
      }
    }
    enemies.forEach { x -> x.xPos += moveX; x.yPos += moveY }
  }

  private fun movePlayer() {
    if (playerDirection == PlayerDirection.RIGHT && player.xPos + 0.5f * player.rectWidth < width) {
      player.xPos += playerStep
    } else if (playerDirection == PlayerDirection.LEFT && player.xPos - 0.5f * player.rectWidth > 0) {
      player.xPos -= playerStep
    }
  }

  private fun moveProjectiles() {
    val deletedProjectiles = mutableListOf<GameUnit>()

   for (proj in projectiles) {
     if (proj.type == ObjectType.PLAYER_PROJECTILE) {
       if (proj.yPos - proj.rectHeight * 0.5f > 0) {
         proj.yPos -= projectileStep
       } else {
         deletedProjectiles.add(proj)
       }
     }
     if (proj.type == ObjectType.ENEMY_PROJECTILE) {
       if (proj.yPos + proj.rectHeight * 0.5f < height) {
         proj.yPos += projectileStep
       } else {
         deletedProjectiles.add(proj)
       }
      }
    }
    projectiles.removeAll(deletedProjectiles.toSet())
  }

  private fun launchPlayerProjectile() {
    if (playerShot && shotCounter == 0) {
      projectiles.add(GameUnit(ObjectType.PLAYER_PROJECTILE, player.xPos, player.yPos, 20f, 40f))
      shotCounter = shotCounterMax
    } else if (shotCounter > 0) {shotCounter--}
  }

  private fun launchEnemyProjectile() {
    for (enemy in enemies) {
      if (Random.nextFloat() <= enemyShotChance &&
        projectiles.count { p -> p.type == ObjectType.ENEMY_PROJECTILE } < enemyProjectileLimit) {
        projectiles.add(GameUnit(ObjectType.ENEMY_PROJECTILE, enemy.xPos, enemy.yPos, 20f, 40f))
      }
    }
  }

  enum class ObjectType {
    PLAYER_PROJECTILE,
    ENEMY_PROJECTILE,
    ENEMY,
    PLAYER,
    OBSTACLE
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
      ObjectType.OBSTACLE -> Color.MAGENTA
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

  override fun surfaceCreated(holder: SurfaceHolder) {
    alpha = 1f
    initPlayer()
    initEnemies()
    initObstacles()
    surfaceReady = true
  }

  override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
  }

  override fun surfaceDestroyed(holder: SurfaceHolder) {
    surfaceReady = false
  }

  private fun createObstacleAt(xPos: Float, yPos: Float, width: Float, height: Float) {
    val vertPart = 5
    val horPart = 5

    val partWidth = width / horPart.toFloat()
    val partHeight = height / vertPart.toFloat()

    var yStart = yPos - (vertPart / 2) * partHeight

    for (i in 1..vertPart) {
      var xStart = xPos - (horPart / 2) * partWidth

      for (j in 1..horPart) {
        val temp = GameUnit(ObjectType.OBSTACLE, xStart, yStart, partWidth, partHeight)
        obstacles.add(temp)
        xStart += partWidth
      }
      yStart += partHeight
    }

  }

  private fun initObstacles() {
    val obstacleWidth: Float = (width - numOfObstacles * obstacleMarg * 2) / numOfObstacles.toFloat()
    val obsPosY = 0.8f * height

    var obsPosX = (width / 2f - (numOfObstacles / 2) * (obstacleWidth + obstacleMarg * 2))
    if (numOfObstacles % 2 == 0) {
      obsPosX += obstacleMarg * 1f + obstacleWidth * 1f
    }

    for (i in 1..numOfObstacles) {
      createObstacleAt(obsPosX, obsPosY, width = obstacleWidth, height = obstacleWidth)
      obsPosX += obstacleWidth + obstacleMarg
    }

    val temp = obstacles.first()
    gameOverHeight = temp.yPos - 0.5f * temp.rectHeight
  }
}