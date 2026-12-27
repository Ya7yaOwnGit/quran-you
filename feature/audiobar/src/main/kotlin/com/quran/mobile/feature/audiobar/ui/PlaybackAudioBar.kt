package com.quran.mobile.feature.audiobar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import kotlin.math.sin
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import com.quran.labs.androidquran.common.ui.core.QuranIcons
import com.quran.labs.androidquran.common.ui.core.QuranTheme
import com.quran.mobile.feature.audiobar.R
import com.quran.mobile.feature.audiobar.state.AudioBarState
import com.quran.mobile.feature.audiobar.state.AudioBarUiEvent

@Composable
internal fun PlayingAudioBar(
  state: AudioBarState.Playing,
  eventSink: (AudioBarUiEvent.CommonPlaybackEvent) -> Unit,
  playbackEventSink: (AudioBarUiEvent.PlayingPlaybackEvent) -> Unit,
  modifier: Modifier = Modifier
) {
  AudioBar(state, eventSink, modifier, isPlaying = true) {
    ExpressivePlayPauseButton(
      isPlaying = true,
      contentDescription = stringResource(R.string.audio_pause),
      onClick = { playbackEventSink(AudioBarUiEvent.PlayingPlaybackEvent.Pause) }
    )
  }
}

@Composable
internal fun PausedAudioBar(
  state: AudioBarState.Paused,
  eventSink: (AudioBarUiEvent.CommonPlaybackEvent) -> Unit,
  pausedEventSink: (AudioBarUiEvent.PausedPlaybackEvent) -> Unit,
  modifier: Modifier = Modifier
) {
  AudioBar(state = state, eventSink, modifier = modifier, isPlaying = false) {
    ExpressivePlayPauseButton(
      isPlaying = false,
      contentDescription = stringResource(R.string.audio_play),
      onClick = { pausedEventSink(AudioBarUiEvent.PausedPlaybackEvent.Play) }
    )
  }
}

@Composable
private fun ExpressivePlayPauseButton(
  isPlaying: Boolean,
  contentDescription: String,
  onClick: () -> Unit
) {
  val corner = remember { Animatable(16f) }
  val counterCorner = remember { Animatable(16f) }
  LaunchedEffect(isPlaying) {
    corner.animateTo(25f, animationSpec = tween(180))
    counterCorner.animateTo(7f, animationSpec = tween(180))
    corner.animateTo(16f, animationSpec = tween(260))
    counterCorner.animateTo(16f, animationSpec = tween(260))
  }

  IconButton(
    onClick = onClick,
    modifier = Modifier
      .size(64.dp)
      .clip(
        RoundedCornerShape(
          topStart = corner.value.dp,
          bottomEnd = corner.value.dp,
          topEnd = counterCorner.value.dp,
          bottomStart = counterCorner.value.dp
        )
      )
      .background(MaterialTheme.colorScheme.primaryContainer)
  ) {
    Icon(
      imageVector = if (isPlaying) QuranIcons.Pause else QuranIcons.PlayArrow,
      contentDescription = contentDescription,
      tint = MaterialTheme.colorScheme.onPrimaryContainer,
      modifier = Modifier.size(30.dp)
    )
  }
}

@Composable
private fun WavySeekBar(
  progress: Float,
  enabled: Boolean,
  isPlaying: Boolean,
  onSeek: (Float) -> Unit
) {
  val waveTransition = rememberInfiniteTransition(label = "recitation-wave")
  val animatedPhase by waveTransition.animateFloat(
    initialValue = 0f,
    targetValue = (2f * Math.PI).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1500, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "wave-phase"
  )
  val wavePhase = if (isPlaying) animatedPhase else 0f
  var sliderValue by remember { mutableFloatStateOf(progress.coerceIn(0f, 1f)) }
  var isDragging by remember { mutableStateOf(false) }
  LaunchedEffect(progress) {
    if (!isDragging) sliderValue = progress.coerceIn(0f, 1f)
  }
  val trackColor = MaterialTheme.colorScheme.surfaceVariant
  val progressColor = MaterialTheme.colorScheme.primary
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .height(34.dp),
    contentAlignment = Alignment.Center
  ) {
    Canvas(
      modifier = Modifier
        .fillMaxWidth()
        .height(18.dp)
    ) {
      val centerY = size.height / 2f
      val amplitude = (2.2f + 0.7f * kotlin.math.sin(wavePhase)).dp.toPx()
      val stroke = 3.dp.toPx()
      fun wave(endFraction: Float): Path {
        val path = Path()
        val endX = size.width * endFraction.coerceIn(0f, 1f)
        for (step in 0..120) {
          val x = endX * step / 120f
          val y = centerY + sin(x / size.width * 8f * Math.PI + wavePhase).toFloat() * amplitude
          if (step == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        return path
      }
      drawPath(
        wave(1f),
        color = trackColor,
        style = Stroke(width = stroke, cap = StrokeCap.Round)
      )
      drawPath(
        wave(sliderValue),
        color = progressColor,
        style = Stroke(width = stroke, cap = StrokeCap.Round)
      )
    }
    Slider(
      value = sliderValue,
      onValueChange = {
        isDragging = true
        sliderValue = it
      },
      onValueChangeFinished = {
        onSeek(sliderValue)
        isDragging = false
      },
      enabled = enabled,
      modifier = Modifier.fillMaxWidth(),
      colors = SliderDefaults.colors(
        activeTrackColor = Color.Transparent,
        inactiveTrackColor = Color.Transparent,
        disabledActiveTrackColor = Color.Transparent,
        disabledInactiveTrackColor = Color.Transparent
      )
    )
  }
}

@Composable
internal fun AudioBar(
  state: AudioBarState.ActivePlayback,
  sink: (AudioBarUiEvent.CommonPlaybackEvent) -> Unit,
  modifier: Modifier = Modifier,
  isPlaying: Boolean,
  actionButton: @Composable RowScope.() -> Unit
) {
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    Column(modifier = modifier.fillMaxWidth()) {
      WavySeekBar(
        progress = state.progress,
        enabled = state.seekable,
        isPlaying = isPlaying,
        onSeek = { sink(AudioBarUiEvent.CommonPlaybackEvent.SeekTo(it)) }
      )
      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
      ) {
        FilledTonalIconButton(
          modifier = Modifier.weight(1f),
          shape = RoundedCornerShape(14.dp),
          onClick = { sink(AudioBarUiEvent.CommonPlaybackEvent.Stop) }
        ) {
          Icon(QuranIcons.Stop, contentDescription = stringResource(R.string.audio_stop))
        }

        FilledTonalIconButton(
          modifier = Modifier.weight(1f),
          shape = RoundedCornerShape(14.dp),
          onClick = { sink(AudioBarUiEvent.CommonPlaybackEvent.Rewind) }
        ) {
          Icon(QuranIcons.FastRewind, contentDescription = stringResource(R.string.audio_previous_ayah))
        }

        FilledTonalIconButton(
          modifier = Modifier.weight(1f),
          shape = RoundedCornerShape(14.dp),
          onClick = { sink(AudioBarUiEvent.CommonPlaybackEvent.FastForward) }
        ) {
          Icon(QuranIcons.FastForward, contentDescription = stringResource(R.string.audio_next_ayah))
        }

        val infinity = stringResource(id = com.quran.mobile.common.ui.core.R.string.infinity)
        RepeatableButton(
          icon = QuranIcons.Repeat,
          contentDescription = stringResource(R.string.audio_repeat),
          values = REPEAT_VALUES,
          value = state.repeat,
          defaultValue = 0,
          modifier = Modifier.weight(1f),
          format = { if (it > -1) it.toString() else infinity }
        ) {
          sink(AudioBarUiEvent.CommonPlaybackEvent.SetRepeat(it))
        }

        RepeatableButton(
          icon = QuranIcons.Speed,
          contentDescription = stringResource(R.string.audio_playback_speed),
          values = SPEED_VALUES,
          value = state.speed,
          defaultValue = 1.0f,
          modifier = Modifier.weight(1f),
          format = { it.toString() }
        ) {
          sink(AudioBarUiEvent.CommonPlaybackEvent.SetSpeed(it))
        }

        FilledTonalIconButton(
          modifier = Modifier.weight(1f),
          shape = RoundedCornerShape(14.dp),
          onClick = { sink(AudioBarUiEvent.CommonPlaybackEvent.ShowSettings) }
        ) {
          Icon(QuranIcons.Settings, contentDescription = stringResource(R.string.audio_options))
        }

        actionButton()
      }
    }
  }
}

private val REPEAT_VALUES = listOf(0, 1, 2, 3, -1)
private val SPEED_VALUES = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f)

@Preview
@Composable
private fun PlayingAudioBarPreview() {
  QuranTheme {
    PlayingAudioBar(
      state = AudioBarState.Playing(repeat = 0, speed = 1.0f),
      eventSink = {},
      playbackEventSink = {}
    )
  }
}

@Preview
@Composable
private fun PausedAudioBarPreview() {
  QuranTheme {
    PausedAudioBar(
      state = AudioBarState.Paused(repeat = 1, speed = 0.5f),
      eventSink = {},
      pausedEventSink = {}
    )
  }
}
