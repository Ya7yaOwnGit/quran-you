package com.quran.mobile.feature.audiobar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.quran.labs.androidquran.common.ui.core.QuranIcons
import com.quran.labs.androidquran.common.ui.core.QuranTheme
import com.quran.mobile.feature.audiobar.R
import com.quran.mobile.feature.audiobar.state.AudioBarUiEvent

private val ControlShape = RoundedCornerShape(14.dp)

@Composable
internal fun RecitationListeningAudioBar(
  eventSink: (AudioBarUiEvent.CommonRecordingEvent) -> Unit,
  listeningEventSink: (AudioBarUiEvent.RecitationListeningEvent) -> Unit,
  modifier: Modifier = Modifier
) {
  RecitationAudioBar(eventSink, true, modifier = modifier) {
    FilledTonalIconButton(
      onClick = { listeningEventSink(AudioBarUiEvent.RecitationListeningEvent.HideVerses) },
      shape = ControlShape
    ) {
      Icon(QuranIcons.MenuBook, contentDescription = stringResource(R.string.audio_toggle_verses))
    }
  }
}

@Composable
internal fun RecitationPlayingAudioBar(
  eventSink: (AudioBarUiEvent.CommonRecordingEvent) -> Unit,
  playingEventSink: (AudioBarUiEvent.RecitationPlayingEvent) -> Unit,
  modifier: Modifier = Modifier
) {
  RecitationAudioBar(eventSink, false, modifier = modifier) {
    FilledTonalIconButton(
      onClick = { playingEventSink(AudioBarUiEvent.RecitationPlayingEvent.EndSession) },
      shape = ControlShape
    ) {
      Icon(QuranIcons.Close, contentDescription = stringResource(R.string.audio_end_recitation))
    }

    FilledTonalIconButton(
      onClick = { playingEventSink(AudioBarUiEvent.RecitationPlayingEvent.PauseRecitation) },
      shape = ControlShape
    ) {
      Icon(QuranIcons.Pause, contentDescription = stringResource(R.string.audio_pause))
    }
  }
}

@Composable
internal fun RecitationStoppedAudioBar(
  eventSink: (AudioBarUiEvent.CommonRecordingEvent) -> Unit,
  stoppedEventSink: (AudioBarUiEvent.RecitationStoppedEvent) -> Unit,
  modifier: Modifier = Modifier
) {
  RecitationAudioBar(eventSink, false, modifier = modifier) {
    FilledTonalIconButton(
      onClick = { stoppedEventSink(AudioBarUiEvent.RecitationStoppedEvent.EndSession) },
      shape = ControlShape
    ) {
      Icon(QuranIcons.Close, contentDescription = stringResource(R.string.audio_end_recitation))
    }

    FilledTonalIconButton(
      onClick = { stoppedEventSink(AudioBarUiEvent.RecitationStoppedEvent.PlayRecitation) },
      shape = ControlShape
    ) {
      Icon(QuranIcons.PlayArrow, contentDescription = stringResource(R.string.audio_play))
    }
  }
}

@Composable
internal fun RecitationAudioBar(
  eventSink: (AudioBarUiEvent.CommonRecordingEvent) -> Unit,
  isRecitationActive: Boolean,
  modifier: Modifier = Modifier,
  actions: @Composable () -> Unit
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    modifier = modifier
  ) {
    actions()

    Spacer(modifier = Modifier.weight(1f))

    FilledTonalIconButton(
      onClick = { eventSink(AudioBarUiEvent.CommonRecordingEvent.Transcript) },
      shape = ControlShape
    ) {
      Icon(QuranIcons.Chat, contentDescription = stringResource(R.string.audio_recitation_transcript))
    }

    Box(
      modifier = Modifier
        .size(48.dp)
        .clip(ControlShape)
        .background(
          if (isRecitationActive) MaterialTheme.colorScheme.primaryContainer
          else MaterialTheme.colorScheme.surfaceContainerHighest
        )
        .combinedClickable(
          role = Role.Button,
          onClick = { eventSink(AudioBarUiEvent.CommonRecordingEvent.Recitation) },
          onLongClick = { eventSink(AudioBarUiEvent.CommonRecordingEvent.RecitationLongPress) }
        ),
      contentAlignment = Alignment.Center
    ) {
      val tint = if (isRecitationActive) {
        MaterialTheme.colorScheme.onPrimaryContainer
      } else {
        MaterialTheme.colorScheme.onSurface
      }
      val micLabel = if (isRecitationActive) R.string.audio_stop_reciting else R.string.audio_recite
      Icon(QuranIcons.Mic, contentDescription = stringResource(micLabel), tint = tint)
    }
  }
}

@Preview
@Composable
private fun RecitationListeningAudioBarPreview() {
  QuranTheme {
    RecitationListeningAudioBar(eventSink = {}, listeningEventSink = {})
  }
}

@Preview
@Composable
private fun RecitationPlayingAudioBarPreview() {
  QuranTheme {
    RecitationPlayingAudioBar(eventSink = {}, playingEventSink = {})
  }
}

@Preview
@Composable
private fun RecitationStoppedAudioBarPreview() {
  QuranTheme {
    RecitationStoppedAudioBar(eventSink = {}, stoppedEventSink = {})
  }
}
