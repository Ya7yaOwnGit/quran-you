package com.quran.labs.androidquran.ui.preference

import android.content.Context
import android.util.AttributeSet
import androidx.preference.PreferenceViewHolder
import androidx.preference.TwoStatePreference
import com.google.android.material.materialswitch.MaterialSwitch
import com.quran.labs.androidquran.R

/**
 * Two-state preference backed by the Material switch component.
 *
 * TwoStatePreference retains persistence, dependency handling and row-click
 * behavior; the widget itself uses MaterialSwitch for the M3 control.
 */
class MaterialSwitchPreference @JvmOverloads constructor(
  context: Context,
  attrs: AttributeSet? = null
) : TwoStatePreference(context, attrs) {

  init {
    widgetLayoutResource = R.layout.preference_widget_material_switch
  }

  override fun onBindViewHolder(holder: PreferenceViewHolder) {
    super.onBindViewHolder(holder)
    val switch = holder.findViewById(R.id.switchWidget) as? MaterialSwitch ?: return
    switch.setOnCheckedChangeListener(null)
    switch.setThumbIconDrawable(
      androidx.core.content.ContextCompat.getDrawable(
        switch.context,
        R.drawable.switch_thumb_icon
      )
    )
    switch.thumbIconSize = (16f * switch.resources.displayMetrics.density + 0.5f).toInt()
    switch.isChecked = isChecked
    switch.isEnabled = isEnabled
    switch.contentDescription = title
    switch.setOnCheckedChangeListener { button, checked ->
      if (callChangeListener(checked)) {
        setChecked(checked)
      } else {
        button.isChecked = isChecked
      }
    }
  }
}
