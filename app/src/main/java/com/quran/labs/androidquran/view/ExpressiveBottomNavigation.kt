package com.quran.labs.androidquran.view

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.RippleDrawable
import android.transition.AutoTransition
import android.transition.TransitionManager
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.google.android.material.shape.CornerFamily
import com.google.android.material.shape.MaterialShapeDrawable
import com.google.android.material.shape.ShapeAppearanceModel
import com.quran.labs.androidquran.R

/**
 * A compact, expressive destination bar. The active destination grows into a
 * horizontal icon-and-label pill; inactive destinations remain icon-only.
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
    val content: LinearLayout,
    val icon: ImageView,
    val label: TextView
  )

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
        isClickable = true
        isFocusable = true
        contentDescription = tab.title
        setOnClickListener {
          if (selectedId != tab.id) {
            selectTab(tab.id, true)
            onTabSelected?.invoke(tab.id)
          }
        }
      }
      val content = LinearLayout(context).apply {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER
        setPadding(dp(10), 0, dp(10), 0)
      }
      val icon = ImageView(context).apply {
        setImageResource(tab.iconRes)
        scaleType = ImageView.ScaleType.CENTER_INSIDE
        layoutParams = LinearLayout.LayoutParams(dp(24), dp(24))
      }
      val label = TextView(context).apply {
        text = tab.title
        textSize = 12f
        setTextColor(iconColor)
        typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL)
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
      frame.addView(content, FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
      items += TabItem(tab, frame, content, icon, label)
      addView(frame, LayoutParams(0, LayoutParams.MATCH_PARENT, 1f))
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
    setBackground(rounded(barColor, dp(30).toFloat()))
    items.forEach { item ->
      item.icon.imageTintList = ColorStateList.valueOf(if (item.tab.id == selectedId) iconColor else inactiveIconColor)
      item.label.setTextColor(iconColor)
    }
    if (selectedId != View.NO_ID) selectTab(selectedId, false)
  }

  fun selectTab(id: Int, animate: Boolean = true) {
    if (items.none { it.tab.id == id }) return
    if (animate && selectedId != id) {
      TransitionManager.beginDelayedTransition(this, AutoTransition().apply {
        duration = 240L
        interpolator = android.view.animation.AccelerateDecelerateInterpolator()
      })
    }
    selectedId = id
    items.forEach { item ->
      val selected = item.tab.id == id
      val params = item.frame.layoutParams as LayoutParams
      params.weight = if (selected) 1.55f else 1f
      item.frame.layoutParams = params
      item.frame.isSelected = selected
      item.frame.contentDescription = item.tab.title
      item.icon.imageTintList = ColorStateList.valueOf(if (selected) iconColor else inactiveIconColor)
      item.label.visibility = if (selected) View.VISIBLE else View.GONE
      item.label.alpha = if (selected) 1f else 0f
      item.frame.background = RippleDrawable(
        ColorStateList.valueOf(rippleColor),
        if (selected) rounded(selectedColor, dp(24).toFloat()) else null,
        rounded(Color.WHITE, dp(24).toFloat())
      )
    }
  }

  private fun rounded(color: Int, radius: Float) = MaterialShapeDrawable(
    ShapeAppearanceModel.builder()
      .setAllCorners(CornerFamily.ROUNDED, radius)
      .build()
  ).apply {
    fillColor = ColorStateList.valueOf(color)
  }

  private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()
}
