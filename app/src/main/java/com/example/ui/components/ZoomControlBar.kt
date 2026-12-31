package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.LocalizedStrings
import com.example.ui.theme.CelestialGold
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlin.math.abs
import kotlin.math.roundToInt

object ZoomControlConfig {
  const val MIN_SCALE: Float = 0.8f
  const val MAX_SCALE: Float = 1.8f
  const val DEFAULT_SCALE: Float = 1.0f
  const val STEP: Float = 0.1f

  fun snap(scale: Float): Float = ((scale * 10f).roundToInt() / 10f).coerceIn(MIN_SCALE, MAX_SCALE)

  fun step(current: Float, delta: Float): Float = snap(current + delta)

  fun percentLabel(scale: Float): String = "${(snap(scale) * 100f).roundToInt()}%"
}

@Composable
fun ZoomControlBar(
  zoomScale: Float,
  strings: LocalizedStrings,
  onZoomChange: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val current = ZoomControlConfig.snap(zoomScale)
  val canZoomOut = current > ZoomControlConfig.MIN_SCALE + 0.001f
  val canZoomIn = current < ZoomControlConfig.MAX_SCALE - 0.001f
  val isZoomed = abs(current - ZoomControlConfig.DEFAULT_SCALE) > 0.001f

  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    Surface(
      modifier = modifier.testTag("zoom_control_bar"),
      shape = RoundedCornerShape(28.dp),
      color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f),
      tonalElevation = 6.dp,
      shadowElevation = 8.dp,
      border = BorderStroke(
        width = 1.dp,
        color = if (isZoomed) CelestialGold.copy(alpha = 0.7f) else CelestialGold.copy(alpha = 0.4f),
      ),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
      ) {
        IconButton(
          onClick = { onZoomChange(ZoomControlConfig.step(current, -ZoomControlConfig.STEP)) },
          enabled = canZoomOut,
          modifier = Modifier.testTag("zoom_out_button"),
        ) {
          Icon(
            imageVector = Icons.Default.ZoomOut,
            contentDescription = strings.zoomOutLabel,
            modifier = Modifier.size(22.dp),
            tint = if (canZoomOut) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.32f),
          )
        }

        VerticalDivider(
          modifier = Modifier.height(22.dp),
          thickness = 1.dp,
          color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
        )

        Box(
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .widthIn(min = 60.dp)
            .clip(RoundedCornerShape(16.dp))
            .semantics {
              contentDescription = "${strings.resetZoomLabel} (${ZoomControlConfig.percentLabel(current)})"
            }
            .clickable(enabled = isZoomed) { onZoomChange(ZoomControlConfig.DEFAULT_SCALE) }
            .padding(horizontal = 8.dp)
            .testTag("zoom_reset_button"),
          contentAlignment = Alignment.Center,
        ) {
          AnimatedContent(
            targetState = ZoomControlConfig.percentLabel(current),
            transitionSpec = { fadeIn(spring()) togetherWith fadeOut(spring()) },
            label = "zoom_percentage",
          ) { label ->
            Text(
              text = label,
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 13.sp,
              fontWeight = if (isZoomed) FontWeight.Bold else FontWeight.Medium,
              color = if (isZoomed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
            )
          }
        }

        VerticalDivider(
          modifier = Modifier.height(22.dp),
          thickness = 1.dp,
          color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
        )

        IconButton(
          onClick = { onZoomChange(ZoomControlConfig.step(current, ZoomControlConfig.STEP)) },
          enabled = canZoomIn,
          modifier = Modifier.testTag("zoom_in_button"),
        ) {
          Icon(
            imageVector = Icons.Default.ZoomIn,
            contentDescription = strings.zoomInLabel,
            modifier = Modifier.size(22.dp),
            tint = if (canZoomIn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.32f),
          )
        }
      }
    }
  }
}
