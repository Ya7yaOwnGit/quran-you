package com.quran.labs.androidquran.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.drawable.Drawable
import android.text.TextPaint
import androidx.core.content.ContextCompat
import com.quran.labs.androidquran.R

class JuzView(
  context: Context,
  type: Int,
  private val overlayText: String?
) : Drawable() {

  private var radius = 0
  private val itemGap = 2f * context.resources.displayMetrics.density
  private var circleY = 0
  private val percentage: Int
  private var textOffset = 0f

  private lateinit var progressRect: RectF
  private val circlePaint = Paint()
  private var overlayTextPaint: TextPaint? = null
  private val circleBackgroundPaint = Paint()

  init {
    val resources = context.resources
    val circleColor = ContextCompat.getColor(context, R.color.accent_color)
    val circleBackground = ContextCompat.getColor(context, R.color.accent_color_dark)

    circlePaint.apply {
      style = Paint.Style.FILL
      color = circleColor
      isAntiAlias = true
    }

    circleBackgroundPaint.apply {
      style = Paint.Style.FILL
      color = circleBackground
      isAntiAlias = true
    }

    if (!overlayText.isNullOrEmpty()) {
      val textPaintColor = ContextCompat.getColor(context, R.color.header_background)
      val textPaintSize = resources.getDimensionPixelSize(R.dimen.juz_overlay_text_size)
      overlayTextPaint = TextPaint()
      overlayTextPaint?.apply {
        isAntiAlias = true
        color = textPaintColor
        textSize = textPaintSize.toFloat()
        textAlign = Paint.Align.CENTER
      }

      overlayTextPaint?.let { textPaint ->
        val textHeight = textPaint.descent() - textPaint.ascent()
        textOffset = textHeight / 2 - textPaint.descent()
      }
    }

    this.percentage = when (type) {
      TYPE_JUZ -> 100
      TYPE_THREE_QUARTERS -> 75
      TYPE_HALF -> 50
      TYPE_QUARTER -> 25
      else -> 0
    }
  }

  override fun setBounds(left: Int, top: Int, right: Int, bottom: Int) {
    super.setBounds(left, top, right, bottom)
    radius = 0
    circleY = (top + bottom) / 2
    progressRect = RectF(
      left + itemGap, top + itemGap, right - itemGap, bottom - itemGap
    )
  }

  override fun draw(canvas: Canvas) {
    canvas.drawRect(progressRect, circleBackgroundPaint)
    if (percentage > 0) {
      val progressRight = progressRect.left + progressRect.width() * percentage / 100f
      canvas.drawRect(progressRect.left, progressRect.top, progressRight, progressRect.bottom, circlePaint)
    }
    overlayTextPaint?.let { textPaint ->
      if (overlayText != null) {
        canvas.drawText(
          overlayText, progressRect.centerX(),
          progressRect.centerY() + textOffset, textPaint
        )
      }
    }
  }

  override fun getOpacity(): Int = PixelFormat.TRANSLUCENT

  override fun setAlpha(alpha: Int) {}

  override fun setColorFilter(cf: ColorFilter?) {}

  companion object {
    const val TYPE_JUZ = 1
    const val TYPE_QUARTER = 2
    const val TYPE_HALF = 3
    const val TYPE_THREE_QUARTERS = 4
  }
}
