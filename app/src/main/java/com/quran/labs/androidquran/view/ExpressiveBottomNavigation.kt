package com.quran.labs.androidquran.view

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.RippleDrawable
import android.os.Build
import android.transition.AutoTransition
import android.transition.TransitionManager
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.google.android.material.shape.MaterialShapeDrawable
import com.google.android.material.shape.ShapeAppearanceModel

/**
 * Content-sized expressive destination bar. The selected destination grows to
 * fit its label while inactive destinations retain a 48dp touch target.
 */
class ExpressiveBottomNavigation @JvmOverloads constructor(
  context: Context,
  attrs: AttributeSet? = null,
  defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {

  data class Tab(val id: Int, val title: CharSequence, val iconRes: Int)

  private data class TabItem(
    val tab: Tab,
    val frame: FrameLayout,
    val icon: ImageView,
    val label: TextView
  )

  // Keep expressive touch/selection motion off on Android 10 and older.
  private val supportsExpressiveMotion = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
  private val items = mutableListOf<TabItem>()
  private var selectedId: Int = View.NO_ID
  private var barColor: Int = Color.LTGRAY
  private var selectedColor: Int = Color.DKGRAY
  private var iconColor: Int = Color.BLACK
  private var inactiveIconColor: Int = Color.DKGRAY
  private var rippleColor: Int = 0x22000000
  var onTabSelected: ((Int) -> Unit)? = null

  init {
    orientation = HORIZONTAL
    gravity = Gravity.CENTER
    setPadding(dp(4), dp(4), dp(4), dp(4))
    clipChildren = false
    clipToPadding = false
    isFocusable = false
  }

  fun setTabs(tabs: List<Tab>) {
    removeAllViews()
    items.clear()
    tabs.forEach { tab ->
      val frame = FrameLayout(context).apply {
        minimumWidth = dp(48)
        minimumHeight = dp(48)
        isClickable = true
        isFocusable = true
        contentDescription = tab.title
        setOnClickListener {
          if (selectedId != tab.id) {
            selectTab(tab.id, true)
            onTabSelected?.invoke(tab.id)
          }
        }
        if (supportsExpressiveMotion) setOnTouchListener { view, event ->
          when (event.actionMasked) {
            android.view.MotionEvent.ACTION_DOWN -> {
              view.animate().cancel()
              view.animate()
                .scaleX(0.96f)
                .scaleY(0.96f)
                .translationY(-dp(2).toFloat())
                .setDuration(90L)
                .start()
            }
            android.view.MotionEvent.ACTION_UP,
            android.view.MotionEvent.ACTION_CANCEL -> {
              view.animate().cancel()
              view.animate()
                .scaleX(1f)
                .scaleY(1f)
                .translationY(0f)
                .setInterpolator(android.view.animation.OvershootInterpolator(0.8f))
                .setDuration(280L)
                .start()
            }
          }
          false
        }
      }
      val content = LinearLayout(context).apply {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER
        minimumWidth = dp(48)
        setPadding(dp(12), 0, dp(12), 0)
        clipChildren = false
        clipToPadding = false
      }
      val icon = ImageView(context).apply {
        setImageResource(tab.iconRes)
        scaleType = ImageView.ScaleType.FIT_CENTER
        layoutParams = LinearLayout.LayoutParams(dp(24), dp(24))
      }
      val label = TextView(context).apply {
        text = tab.title
        textSize = 12f
        setTextColor(iconColor)
        typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
        maxLines = 1
        includeFontPadding = false
        visibility = View.GONE
        alpha = 0f
        layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
          marginStart = dp(7)
        }
      }
      content.addView(icon)
      content.addView(label)
      frame.addView(
        content,
        FrameLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT, Gravity.CENTER)
      )
      items += TabItem(tab, frame, icon, label)
      addView(frame, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT))
    }
    if (tabs.isNotEmpty()) selectTab(tabs.first().id, false)
  }

  fun setPalette(
    background: Int,
    selected: Int,
    foreground: Int,
    inactive: Int,
    ripple: Int
  ) {
    barColor = background
    selectedColor = selected
    iconColor = foreground
    inactiveIconColor = inactive
    rippleColor = ripple
    // Restore the dock's own surface; the page behind its container remains unchanged.
    this.background = rounded(barColor)
    items.forEach { item ->
      item.icon.imageTintList = ColorStateList.valueOf(if (item.tab.id == selectedId) iconColor else inactiveIconColor)
      item.label.setTextColor(iconColor)
    }
    if (selectedId != View.NO_ID) selectTab(selectedId, false)
  }

  fun selectTab(id: Int, animate: Boolean = true) {
    if (items.none { it.tab.id == id }) return
    if (supportsExpressiveMotion && animate && selectedId != id) {
      TransitionManager.beginDelayedTransition(this, AutoTransition().apply {
        duration = 300L
        interpolator = android.view.animation.OvershootInterpolator(0.55f)
      })
    }
    selectedId = id
    items.forEach { item ->
      val selected = item.tab.id == id
      item.frame.isSelected = selected
      item.frame.contentDescription = item.tab.title
      item.icon.imageTintList = ColorStateList.valueOf(if (selected) iconColor else inactiveIconColor)
      item.label.visibility = if (selected) View.VISIBLE else View.GONE
      item.label.alpha = if (selected) 1f else 0f
      item.frame.background = RippleDrawable(
        ColorStateList.valueOf(rippleColor),
        if (selected) rounded(selectedColor) else null,
        rounded(Color.WHITE)
      )
      item.frame.requestLayout()
    }
    requestLayout()
  }

  private fun rounded(color: Int) = MaterialShapeDrawable(
    ShapeAppearanceModel.builder(
      context,
      com.google.android.material.R.style.ShapeAppearance_Material3_Corner_Full,
      0
    ).build()
  ).apply {
    fillColor = ColorStateList.valueOf(color)
  }

  private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()
}
