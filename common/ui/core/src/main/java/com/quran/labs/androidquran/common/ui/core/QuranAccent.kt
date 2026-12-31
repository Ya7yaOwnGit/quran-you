package com.quran.labs.androidquran.common.ui.core

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/**
 * The accent color the app icon lends the interface.
 *
 * @param onLight text and glyphs drawn on a filled [light] background
 * @param onDark text and glyphs drawn on a filled [dark] background
 */
@Immutable
data class QuranAccent(
  val light: Color,
  val dark: Color,
  val onLight: Color = Color.White,
  val onDark: Color
) {

  companion object {
    // Keep in sync with the legacy XML quranAccent theme color.
    val Lavender = QuranAccent(
      light = Color(0xFF7965B5),
      dark = Color(0xFFC8B8FF),
      onLight = Color.White,
      onDark = Color(0xFF2A2048)
    )

    /** The accent [QuranTheme] uses. */
    var current: QuranAccent by mutableStateOf(Lavender)
  }
}
