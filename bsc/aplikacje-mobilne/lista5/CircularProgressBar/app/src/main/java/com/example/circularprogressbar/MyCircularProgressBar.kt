package com.example.circularprogressbar

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.util.Log
import android.view.View


class MyCircularProgressBar(context: Context, attrs: AttributeSet) : View(context, attrs) {
  var currentVal: Float = 0f
    set(value) {
      field = value.coerceAtMost(360f)
      field = value.coerceAtLeast(0f)
      Log.d("MyCircularProgressBar", "currentVal set: $value")
      invalidate()
    }
  var barWidth: Float = 10f
    set(value) {
      field = value
      paint.strokeWidth = value
      invalidate()
    }
  var startAngle: Float = -90f
    set(value) {
      field = value
      invalidate()
    }
  var color: Int = Color.MAGENTA
    set(value) {
      field = value
      paint.color = field
    }
  private var paint: Paint = Paint()
  private var rect: RectF = RectF()

  init {
    paint.isAntiAlias = true
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = barWidth
    paint.color = color
  }

  override fun onDraw(canvas: Canvas) {
    super.onDraw(canvas)
    val posX = (width / 2).toFloat()
    val posY = (height / 2).toFloat()
    val radius = (width.coerceAtMost(height) / 2).toFloat()

    rect.set(posX - radius,posY - radius,posX + radius,posY + radius)

    canvas.drawArc(rect, startAngle, currentVal, false, paint)
  }
}