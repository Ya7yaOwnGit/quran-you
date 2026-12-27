package com.quran.mobile.feature.qarilist.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.quran.labs.androidquran.common.audio.model.QariItem
import com.quran.labs.androidquran.common.ui.core.QuranIcons
import com.quran.mobile.feature.qarilist.R

@Composable
fun QariRow(
  qariItem: QariItem,
  isSelected: Boolean,
  onItemSelected: ((QariItem) -> Unit),
  modifier: Modifier = Modifier
) {
  val containerColor by animateColorAsState(
    targetValue = if (isSelected) MaterialTheme.colorScheme.secondaryContainer
    else MaterialTheme.colorScheme.surface,
    label = "qari-row-container"
  )
  val contentColor = if (isSelected) {
    MaterialTheme.colorScheme.onSecondaryContainer
  } else {
    MaterialTheme.colorScheme.onSurface
  }

  Row(
    modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(20.dp))
      .background(containerColor)
      .clickable { onItemSelected(qariItem) }
      .padding(horizontal = 18.dp, vertical = 16.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text(
      text = qariItem.name,
      style = MaterialTheme.typography.bodyLarge,
      color = contentColor,
      modifier = Modifier.weight(1f)
    )

    if (isSelected) {
      Icon(
        imageVector = QuranIcons.Check,
        contentDescription = stringResource(R.string.qarilist_selected),
        tint = MaterialTheme.colorScheme.onSecondaryContainer
      )
    }
  }
}
