package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AsmaUlHusnaCatalog
import com.example.data.DivineName
import com.example.data.LunarMansionInfo
import com.example.data.LunarMansionsCatalog
import com.example.data.QuranRepository
import com.example.data.SurahCatalog
import com.example.data.SurahErrorKind
import com.example.data.SurahInfo
import com.example.data.SurahTextState
import com.example.domain.AspectEngine
import com.example.domain.AspectTableRow
import com.example.domain.AspectType
import com.example.domain.CycleSlice
import com.example.domain.CycleStartAnchor
import com.example.domain.MoonriseTiming
import com.example.domain.PlanetaryTiming
import com.example.domain.SiderealMoonState
import com.example.localization.LocalizedStrings
import com.example.ui.TimeFormatting
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.time.ZoneId
import java.util.Locale

@Composable
fun SurahMovementCard(
  title: String,
  surah: SurahInfo,
  slice: CycleSlice,
  activeInstantMillis: Long,
  zoneId: ZoneId,
  strings: LocalizedStrings,
  isYearly: Boolean,
  isExpanded: Boolean,
  surahTextState: SurahTextState?,
  arabicFontSizeSp: Float,
  onToggleExpand: () -> Unit,
  onRequestLoadSurah: () -> Unit,
  onChangeArabicFontSize: (Float) -> Unit,
  testTagPrefix: String,
  cycleOriginLabel: String? = null,
  modifier: Modifier = Modifier,
) {
  LaunchedEffect(isExpanded, surah.number) {
    if (isExpanded) onRequestLoadSurah()
  }

  val remaining = (slice.endTimeMillis - activeInstantMillis).coerceAtLeast(0L)

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer,
          shape = RoundedCornerShape(8.dp),
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
        Text(
          text = "#${surah.number} / 114 • ${surah.ayahCount} ${strings.ayahsLabel}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      if (!cycleOriginLabel.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = cycleOriginLabel,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.secondary,
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = strings.surahHeaderTitle(surah),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = strings.surahHeaderSubtitle(surah),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(8.dp),
          ) {
            Text(
              text = "${strings.surahValueLabel}: ${surah.surahValue}",
              fontFamily = JetBrainsMonoFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
          Text(
            text = "سورة ${surah.arabicName}",
            fontFamily = AmiriFontFamily,
            fontSize = 26.sp,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      TimeWindowAndCountdownGrid(
        startLabel = strings.startTimeLabel,
        startValue = if (isYearly) TimeFormatting.formatShortDateTime(slice.startTimeMillis, zoneId, strings.languageCode)
        else TimeFormatting.formatTime(slice.startTimeMillis, zoneId, strings.languageCode),
        endLabel = strings.endTimeLabel,
        endValue = if (isYearly) TimeFormatting.formatShortDateTime(slice.endTimeMillis, zoneId, strings.languageCode)
        else TimeFormatting.formatTime(slice.endTimeMillis, zoneId, strings.languageCode),
        countdownLabel = strings.countdownLabel,
        countdownValue = TimeFormatting.formatCountdown(remaining, strings.dayShort),
      )

      Spacer(modifier = Modifier.height(8.dp))
      LinearProgressIndicator(
        progress = { slice.progress },
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(RoundedCornerShape(4.dp)),
        color = MaterialTheme.colorScheme.secondary,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
      )

      Spacer(modifier = Modifier.height(10.dp))

      // Touchable Dropdown Trigger to display full clear readable Arabic Surah text
      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(12.dp))
          .clickable(onClick = onToggleExpand)
          .testTag("${testTagPrefix}_dropdown_toggle"),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = strings.tapToReadFullSurah,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
          )
          Icon(
            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription = strings.tapToReadFullSurah,
            tint = MaterialTheme.colorScheme.primary,
          )
        }
      }

      AnimatedVisibility(visible = isExpanded) {
        SurahArabicReaderBody(
          surah = surah,
          textState = surahTextState,
          arabicFontSizeSp = arabicFontSizeSp,
          strings = strings,
          onChangeFontSize = onChangeArabicFontSize,
          onRetry = onRequestLoadSurah,
        )
      }
    }
  }
}

@Composable
fun SurahArabicReaderBody(
  surah: SurahInfo,
  textState: SurahTextState?,
  arabicFontSizeSp: Float,
  strings: LocalizedStrings,
  onChangeFontSize: (Float) -> Unit,
  onRetry: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 12.dp)
      .clip(RoundedCornerShape(14.dp))
      .background(MaterialTheme.colorScheme.background.copy(alpha = 0.7f))
      .padding(14.dp),
  ) {
    // Font size controls
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "${strings.fontSizeLabel}: ${arabicFontSizeSp.toInt()}sp",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = { onChangeFontSize(arabicFontSizeSp - 2f) },
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Icon(Icons.Default.Remove, contentDescription = strings.decreaseFontSizeLabel)
        }
        IconButton(
          onClick = { onChangeFontSize(arabicFontSizeSp + 2f) },
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Icon(Icons.Default.Add, contentDescription = strings.increaseFontSizeLabel)
        }
      }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    Spacer(modifier = Modifier.height(10.dp))

    // Bismillah for all Surahs except Surah 1 (already Ayah 1) and Surah 9 (At-Tawbah)
    if (surah.number != 1 && surah.number != 9) {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
          text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
          fontFamily = AmiriFontFamily,
          fontSize = (arabicFontSizeSp + 2f).sp,
          lineHeight = (arabicFontSizeSp * 1.85f).sp,
          color = MaterialTheme.colorScheme.primary,
          textAlign = TextAlign.Center,
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        )
      }
    }

    when (textState) {
      null, is SurahTextState.Loading -> {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          CircularProgressIndicator(modifier = Modifier.size(28.dp), color = MaterialTheme.colorScheme.primary)
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = strings.loadingSurahText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      is SurahTextState.Error -> {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          val localizedError = when (textState.errorKind) {
            SurahErrorKind.EMPTY_RESPONSE -> strings.emptySurahResponseLabel
            SurahErrorKind.NETWORK_OR_LOAD_FAILED -> strings.loadSurahErrorLabel
          }
          Text(
            text = localizedError,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(8.dp))
          OutlinedButton(
            onClick = onRetry,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
          ) {
            Text(strings.retryLabel)
          }
        }
      }

      is SurahTextState.Success -> {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            textState.ayahs.forEach { ayah ->
              val cleanAyahText = QuranRepository.stripLeadingBismillahIfNeeded(
                surahNumber = surah.number,
                numberInSurah = ayah.numberInSurah,
                rawText = ayah.arabicText,
              )
              val ayahDisplay = "$cleanAyahText  ﴿${TimeFormatting.toArabicIndicDigits(ayah.numberInSurah)}﴾"
              Text(
                text = ayahDisplay,
                fontFamily = AmiriFontFamily,
                fontSize = arabicFontSizeSp.sp,
                lineHeight = (arabicFontSizeSp * 1.95f).sp,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth(),
              )
              HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DivineNameMovementCard(
  title: String,
  name: DivineName,
  slice: CycleSlice,
  activeInstantMillis: Long,
  zoneId: ZoneId,
  strings: LocalizedStrings,
  isYearly: Boolean,
  cycleOriginLabel: String? = null,
  modifier: Modifier = Modifier,
) {
  val remaining = (slice.endTimeMillis - activeInstantMillis).coerceAtLeast(0L)

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer,
          shape = RoundedCornerShape(8.dp),
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
        Text(
          text = "#${name.number} / 99",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      if (!cycleOriginLabel.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = cycleOriginLabel,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.secondary,
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = strings.divineNameHeadline(name),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${strings.meaningLabel}: ${strings.divineNameMeaning(name)}",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.secondary,
          )
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
          Text(
            text = name.arabic,
            fontFamily = AmiriFontFamily,
            fontSize = 32.sp,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Abjad Value excluding ال
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = strings.abjadValueExcludingAl,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
              text = "${name.abjad.totalValue}",
              fontFamily = JetBrainsMonoFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 20.sp,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            name.abjad.letterBreakdown.forEach { item ->
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(6.dp),
              ) {
                Text(
                  text = "${item.letter}=${item.value}",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      TimeWindowAndCountdownGrid(
        startLabel = strings.startTimeLabel,
        startValue = if (isYearly) TimeFormatting.formatShortDateTime(slice.startTimeMillis, zoneId, strings.languageCode)
        else TimeFormatting.formatTime(slice.startTimeMillis, zoneId, strings.languageCode),
        endLabel = strings.endTimeLabel,
        endValue = if (isYearly) TimeFormatting.formatShortDateTime(slice.endTimeMillis, zoneId, strings.languageCode)
        else TimeFormatting.formatTime(slice.endTimeMillis, zoneId, strings.languageCode),
        countdownLabel = strings.countdownLabel,
        countdownValue = TimeFormatting.formatCountdown(remaining, strings.dayShort),
      )

      Spacer(modifier = Modifier.height(8.dp))
      LinearProgressIndicator(
        progress = { slice.progress },
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(RoundedCornerShape(4.dp)),
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
      )
    }
  }
}

@Composable
fun PlanetaryRulerCard(
  timing: PlanetaryTiming,
  activeInstantMillis: Long,
  zoneId: ZoneId,
  strings: LocalizedStrings,
  moonriseTiming: MoonriseTiming? = null,
  cycleAnchor: CycleStartAnchor = CycleStartAnchor.SUNRISE,
  todaySolarSunriseMillis: Long? = null,
  todaySolarSunsetMillis: Long? = null,
  modifier: Modifier = Modifier,
) {
  val hourRemaining = (timing.currentHour.endTimeMillis - activeInstantMillis).coerceAtLeast(0L)
  val hourProgress = (
    (activeInstantMillis - timing.currentHour.startTimeMillis).toDouble() /
      (timing.currentHour.endTimeMillis - timing.currentHour.startTimeMillis).coerceAtLeast(1L).toDouble()
    ).toFloat().coerceIn(0f, 1f)

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Planetary Day Ruler
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f),
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Text(
              text = strings.planetaryDayRuler,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "${timing.dayRuler.symbol} ${strings.planetName(timing.dayRuler)}",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            val dayElement = strings.elementName(timing.dayRuler.element)
            Text(
              text = if (strings.languageCode == "ar") dayElement else "${timing.dayRuler.arabicName} • $dayElement",
              fontFamily = AmiriFontFamily,
              fontSize = 15.sp,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        // Planetary Hour Ruler
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f),
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = if (timing.currentHour.isDayHour) Icons.Default.WbSunny else Icons.Default.NightlightRound,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = strings.planetaryHourRuler,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "${timing.currentHour.planet.symbol} ${strings.planetName(timing.currentHour.planet)}",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            val hourScope = if (timing.currentHour.isDayHour) strings.dayHourLabel else strings.nightHourLabel
            Text(
              text = if (strings.languageCode == "ar") "$hourScope • #${timing.currentHour.hourNumber}/24"
              else "${timing.currentHour.planet.arabicName} • #${timing.currentHour.hourNumber}/24",
              fontFamily = AmiriFontFamily,
              fontSize = 15.sp,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      val sunRiseDisplay = todaySolarSunriseMillis ?: timing.sunriseMillis
      val sunSetDisplay = todaySolarSunsetMillis ?: timing.sunsetMillis
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "☀ ${strings.sunriseLabel}: ${TimeFormatting.formatTime(sunRiseDisplay, zoneId, strings.languageCode)}",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = if (cycleAnchor == CycleStartAnchor.SUNRISE) FontWeight.Bold else FontWeight.Normal,
          color = if (cycleAnchor == CycleStartAnchor.SUNRISE) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = "🌇 ${strings.sunsetLabel}: ${TimeFormatting.formatTime(sunSetDisplay, zoneId, strings.languageCode)}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      if (moonriseTiming != null) {
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          val riseText = moonriseTiming.todayMoonriseMillis?.let {
            TimeFormatting.formatTime(it, zoneId, strings.languageCode)
          } ?: strings.noMoonriseTodayLabel
          Text(
            text = "🌙 ${strings.moonriseLabel}: $riseText",
            style = MaterialTheme.typography.labelSmall,
            color = if (cycleAnchor == CycleStartAnchor.MOONRISE) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
            fontWeight = if (cycleAnchor == CycleStartAnchor.MOONRISE) FontWeight.Bold else FontWeight.SemiBold,
          )
          val secondaryLunarText = moonriseTiming.todayMoonsetMillis?.let {
            "🌘 ${strings.moonsetLabel}: ${TimeFormatting.formatTime(it, zoneId, strings.languageCode)}"
          } ?: "${strings.nextMoonriseLabel}: ${TimeFormatting.formatShortDateTime(moonriseTiming.nextMoonriseMillis, zoneId, strings.languageCode)}"
          Text(
            text = secondaryLunarText,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      TimeWindowAndCountdownGrid(
        startLabel = strings.startTimeLabel,
        startValue = TimeFormatting.formatTime(timing.currentHour.startTimeMillis, zoneId, strings.languageCode),
        endLabel = strings.endTimeLabel,
        endValue = TimeFormatting.formatTime(timing.currentHour.endTimeMillis, zoneId, strings.languageCode),
        countdownLabel = strings.countdownLabel,
        countdownValue = TimeFormatting.formatCountdown(hourRemaining, strings.dayShort),
      )

      Spacer(modifier = Modifier.height(8.dp))
      LinearProgressIndicator(
        progress = { hourProgress },
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(RoundedCornerShape(4.dp)),
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
      )
    }
  }
}

@Composable
fun SiderealMansionCard(
  moonState: SiderealMoonState,
  mansion: LunarMansionInfo,
  activeInstantMillis: Long,
  zoneId: ZoneId,
  strings: LocalizedStrings,
  isDropdownExpanded: Boolean,
  onToggleDropdown: () -> Unit,
  moonriseTiming: MoonriseTiming? = null,
  modifier: Modifier = Modifier,
) {
  val remaining = (moonState.estimatedEndMillis - activeInstantMillis).coerceAtLeast(0L)

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer,
          shape = RoundedCornerShape(8.dp),
        ) {
          Text(
            text = strings.siderealLunarMansion,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
        Text(
          text = "#${mansion.index} / 28",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "♉ ${strings.mansionOrigin5TaurusLabel}",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.secondary,
      )

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = strings.mansionHeadline(mansion),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = strings.mansionSubline(mansion),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
          Text(
            text = mansion.arabicName,
            fontFamily = AmiriFontFamily,
            fontSize = 26.sp,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Active Lunar Mansion Functionality & Caution box
      Surface(
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("active_mansion_functionality_card"),
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = strings.functionalityLabel,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.secondary,
          )
          Text(
            text = "${strings.favorableForLabel}: ${strings.mansionFunctionality(mansion)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${strings.cautionLabel}: ${strings.mansionCaution(mansion)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "${strings.siderealLongitudeLabel}: ${TimeFormatting.formatDegreeMin(moonState.siderealLongitudeDeg)}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = "${strings.illuminationLabel}: ${moonState.illuminationPercent}% ${if (moonState.isWaxing) strings.waxingLabel else strings.waningLabel}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Text(
        text = "${strings.ayanamsaLabel}: ${TimeFormatting.formatDegreeMin(moonState.lahiriAyanamsaDeg)} • ${strings.spanLabel} ${TimeFormatting.formatDegreeMin(mansion.startDegree)}–${TimeFormatting.formatDegreeMin(mansion.endDegree)}",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      if (moonriseTiming != null) {
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "🌙 ${strings.moonriseLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = moonriseTiming.todayMoonriseMillis?.let {
                  TimeFormatting.formatTime(it, zoneId, strings.languageCode)
                } ?: strings.noMoonriseTodayLabel,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.primary,
              )
            }
            Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
              Text(
                text = if (moonriseTiming.todayMoonsetMillis != null) "🌘 ${strings.moonsetLabel}" else "🌙 ${strings.nextMoonriseLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = moonriseTiming.todayMoonsetMillis?.let {
                  TimeFormatting.formatTime(it, zoneId, strings.languageCode)
                } ?: TimeFormatting.formatShortDateTime(moonriseTiming.nextMoonriseMillis, zoneId, strings.languageCode),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      TimeWindowAndCountdownGrid(
        startLabel = strings.startTimeLabel,
        startValue = TimeFormatting.formatShortDateTime(moonState.estimatedStartMillis, zoneId, strings.languageCode),
        endLabel = strings.endTimeLabel,
        endValue = TimeFormatting.formatShortDateTime(moonState.estimatedEndMillis, zoneId, strings.languageCode),
        countdownLabel = strings.countdownLabel,
        countdownValue = TimeFormatting.formatCountdown(remaining, strings.dayShort),
      )

      Spacer(modifier = Modifier.height(8.dp))
      LinearProgressIndicator(
        progress = { moonState.progressInMansion },
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(RoundedCornerShape(4.dp)),
        color = MaterialTheme.colorScheme.secondary,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
      )

      Spacer(modifier = Modifier.height(10.dp))

      // Touchable Dropdown List for all 28 Sidereal Lunar Mansions
      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(12.dp))
          .clickable(onClick = onToggleDropdown)
          .testTag("lunar_mansions_dropdown_toggle"),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = strings.all28LunarMansionsDropdown,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Icon(
            imageVector = if (isDropdownExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription = strings.all28LunarMansionsDropdown,
            tint = MaterialTheme.colorScheme.primary,
          )
        }
      }

      AnimatedVisibility(visible = isDropdownExpanded) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          LunarMansionsCatalog.allMansions.forEach { item ->
            val isActive = item.index == mansion.index
            Surface(
              color = if (isActive) MaterialTheme.colorScheme.primaryContainer
              else MaterialTheme.colorScheme.background.copy(alpha = 0.6f),
              shape = RoundedCornerShape(10.dp),
              border = if (isActive) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(
                  modifier = Modifier.weight(1f),
                  verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                  Text(
                    text = "${item.index}. ${strings.mansionHeadline(item)} (${strings.zodiacSignName(item.siderealSign)})",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "${TimeFormatting.formatDegreeMin(item.startDegree)} – ${TimeFormatting.formatDegreeMin(item.endDegree)} • ${strings.elementName(item.element)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Text(
                    text = "${strings.favorableForLabel}: ${strings.mansionFunctionality(item)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "${strings.cautionLabel}: ${strings.mansionCaution(item)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                  Text(
                    text = item.arabicName,
                    fontFamily = AmiriFontFamily,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun TimeWindowAndCountdownGrid(
  startLabel: String,
  startValue: String,
  endLabel: String,
  endValue: String,
  countdownLabel: String,
  countdownValue: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    MetricPill(
      label = startLabel,
      value = startValue,
      highlight = false,
      modifier = Modifier.weight(1f),
    )
    MetricPill(
      label = endLabel,
      value = endValue,
      highlight = false,
      modifier = Modifier.weight(1f),
    )
    MetricPill(
      label = countdownLabel,
      value = countdownValue,
      highlight = true,
      modifier = Modifier.weight(1.1f),
    )
  }
}

@Composable
private fun MetricPill(
  label: String,
  value: String,
  highlight: Boolean,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = if (highlight) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
    shape = RoundedCornerShape(10.dp),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        if (highlight) {
          Icon(
            imageVector = Icons.Default.Schedule,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(12.dp),
          )
          Spacer(modifier = Modifier.width(3.dp))
        }
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          fontSize = 10.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
        )
      }
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = value,
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SurahAspectTableCard(
  dailySurah: SurahInfo,
  yearlySurah: SurahInfo,
  dailyAspects: List<AspectTableRow>,
  yearlyAspects: List<AspectTableRow>,
  dailyWindows: List<Pair<Long, Long>>,
  yearlyWindows: List<Pair<Long, Long>>,
  isYearlySelected: Boolean,
  onSelectCycle: (Boolean) -> Unit,
  isExpanded: Boolean,
  onToggleExpand: () -> Unit,
  zoneId: ZoneId,
  strings: LocalizedStrings,
  testTagPrefix: String,
  modifier: Modifier = Modifier,
) {
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var customCenterNumber by rememberSaveable { mutableStateOf<Int?>(null) }

  val activeSurah = if (isYearlySelected) yearlySurah else dailySurah
  val centerSurah = customCenterNumber?.let { SurahCatalog.getByNumber(it) } ?: activeSurah
  val rows = remember(customCenterNumber, isYearlySelected, dailyAspects, yearlyAspects) {
    val overrideNum = customCenterNumber
    if (overrideNum != null) AspectEngine.computeAspectTable(overrideNum, 114)
    else if (isYearlySelected) yearlyAspects
    else dailyAspects
  }
  val windows = if (isYearlySelected) yearlyWindows else dailyWindows

  val filteredRows = remember(rows, searchQuery, strings.languageCode) {
    if (searchQuery.isBlank()) rows
    else rows.filter { row ->
      val wax = SurahCatalog.getByNumber(row.waxingIndex)
      val wan = SurahCatalog.getByNumber(row.waningIndex)
      AspectEngine.matchesAspectQuery(
        row = row,
        query = searchQuery,
        localizedAspectName = strings.aspectName(row.aspect),
        extraTokens = listOf(
          wax.arabicName,
          wax.transliteration,
          wax.englishName,
          wax.surahValue.toString(),
          wan.arabicName,
          wan.transliteration,
          wan.englishName,
          wan.surahValue.toString(),
        ),
      )
    }
  }

  val centerSuggestions = remember(searchQuery) {
    val q = searchQuery.trim().lowercase()
    if (q.isEmpty()) emptyList()
    else SurahCatalog.allSurahs.filter { s ->
      s.number.toString() == q.removePrefix("#") ||
        s.arabicName.contains(q) ||
        s.transliteration.lowercase().contains(q) ||
        s.englishName.lowercase().contains(q) ||
        s.surahValue.toString().contains(q)
    }.take(6)
  }

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(12.dp))
          .clickable(onClick = onToggleExpand)
          .testTag("${testTagPrefix}_dropdown_toggle"),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = strings.surahAspectTableTitle,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "#${centerSurah.number} • ${strings.surahHeaderTitle(centerSurah)} (${centerSurah.arabicName}) • ${strings.surahValueLabel}: ${centerSurah.surahValue}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Icon(
            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription = strings.surahAspectTableTitle,
            tint = MaterialTheme.colorScheme.primary,
          )
        }
      }

      AnimatedVisibility(visible = isExpanded) {
        Column(modifier = Modifier.padding(top = 12.dp)) {
          AspectCycleSelectorRow(
            isYearlySelected = isYearlySelected,
            onSelectCycle = onSelectCycle,
            strings = strings,
            testTagPrefix = testTagPrefix,
          )

          Spacer(modifier = Modifier.height(10.dp))

          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
              if (searchQuery.isNotEmpty()) {
                IconButton(
                  onClick = { searchQuery = "" },
                  modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("${testTagPrefix}_search_clear"),
                ) {
                  Icon(Icons.Default.Close, contentDescription = strings.clearSearchLabel)
                }
              }
            },
            placeholder = { Text(strings.searchAspectHint) },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("${testTagPrefix}_search_input"),
          )

          if (customCenterNumber != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "${strings.selectedLabel}: #${centerSurah.number} ${strings.surahHeaderTitle(centerSurah)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
              )
              TextButton(
                onClick = { customCenterNumber = null },
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .testTag("${testTagPrefix}_reset_center"),
              ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(strings.resetToActiveLabel)
              }
            }
          }

          if (centerSuggestions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = strings.inspectAnyLabel,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              centerSuggestions.forEach { s ->
                FilterChip(
                  selected = centerSurah.number == s.number,
                  onClick = { customCenterNumber = s.number },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                  label = { Text("#${s.number} ${strings.surahHeaderTitle(s)}") },
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Header row
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = strings.aspectLabel,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.weight(0.95f),
            )
            Text(
              text = strings.waxingAspectLabel,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.weight(1.05f),
            )
            Text(
              text = strings.waningAspectLabel,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.weight(1.05f),
            )
          }
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
          Spacer(modifier = Modifier.height(6.dp))

          if (filteredRows.isEmpty()) {
            Text(
              text = strings.noMatchingAspectsLabel,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            )
          } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              filteredRows.forEach { row ->
                val waxSurah = SurahCatalog.getByNumber(row.waxingIndex)
                val wanSurah = SurahCatalog.getByNumber(row.waningIndex)
                val waxWin = windows.getOrNull(waxSurah.number - 1)
                val wanWin = windows.getOrNull(wanSurah.number - 1)

                val formatWin: (Pair<Long, Long>?) -> String = { win ->
                  if (win == null) ""
                  else if (isYearlySelected) TimeFormatting.formatShortDateTime(win.first, zoneId, strings.languageCode)
                  else TimeFormatting.formatTime(win.first, zoneId, strings.languageCode)
                }

                Surface(
                  color = if (row.aspect == AspectType.CONJUNCTION) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                  } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                  },
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Column(modifier = Modifier.weight(0.95f)) {
                      Text(
                        text = "${row.aspect.symbol} ${strings.aspectName(row.aspect)}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                      Text(
                        text = String.format(Locale.US, "%d° (%.1f°)", row.aspect.angleDeg, row.actualAngleDeg),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }

                    SurahAspectTargetCell(
                      surah = waxSurah,
                      windowText = formatWin(waxWin),
                      strings = strings,
                      accentColor = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.weight(1.05f),
                    )

                    SurahAspectTargetCell(
                      surah = wanSurah,
                      windowText = formatWin(wanWin),
                      strings = strings,
                      accentColor = MaterialTheme.colorScheme.secondary,
                      modifier = Modifier.weight(1.05f),
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SurahAspectTargetCell(
  surah: SurahInfo,
  windowText: String,
  strings: LocalizedStrings,
  accentColor: androidx.compose.ui.graphics.Color,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier) {
    Text(
      text = "#${surah.number} ${strings.surahHeaderTitle(surah)}",
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.SemiBold,
      color = accentColor,
      maxLines = 1,
    )
    Text(
      text = "${surah.arabicName} • ${surah.surahValue}",
      fontFamily = JetBrainsMonoFontFamily,
      fontSize = 10.sp,
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
    )
    if (windowText.isNotEmpty()) {
      Text(
        text = windowText,
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 10.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NamesAspectTableCard(
  dailyName: DivineName,
  yearlyName: DivineName,
  dailyAspects: List<AspectTableRow>,
  yearlyAspects: List<AspectTableRow>,
  dailyWindows: List<Pair<Long, Long>>,
  yearlyWindows: List<Pair<Long, Long>>,
  isYearlySelected: Boolean,
  onSelectCycle: (Boolean) -> Unit,
  isExpanded: Boolean,
  onToggleExpand: () -> Unit,
  zoneId: ZoneId,
  strings: LocalizedStrings,
  testTagPrefix: String,
  modifier: Modifier = Modifier,
) {
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var customCenterNumber by rememberSaveable { mutableStateOf<Int?>(null) }

  val activeName = if (isYearlySelected) yearlyName else dailyName
  val centerName = customCenterNumber?.let { AsmaUlHusnaCatalog.getByNumber(it) } ?: activeName
  val rows = remember(customCenterNumber, isYearlySelected, dailyAspects, yearlyAspects) {
    val overrideNum = customCenterNumber
    if (overrideNum != null) AspectEngine.computeAspectTable(overrideNum, 99)
    else if (isYearlySelected) yearlyAspects
    else dailyAspects
  }
  val windows = if (isYearlySelected) yearlyWindows else dailyWindows

  val filteredRows = remember(rows, searchQuery, strings.languageCode) {
    if (searchQuery.isBlank()) rows
    else rows.filter { row ->
      val wax = AsmaUlHusnaCatalog.getByNumber(row.waxingIndex)
      val wan = AsmaUlHusnaCatalog.getByNumber(row.waningIndex)
      AspectEngine.matchesAspectQuery(
        row = row,
        query = searchQuery,
        localizedAspectName = strings.aspectName(row.aspect),
        extraTokens = listOf(
          wax.arabic,
          wax.transliteration,
          wax.meaningEn,
          wax.meaningAr,
          strings.divineNameMeaning(wax),
          wax.abjad.totalValue.toString(),
          wan.arabic,
          wan.transliteration,
          wan.meaningEn,
          wan.meaningAr,
          strings.divineNameMeaning(wan),
          wan.abjad.totalValue.toString(),
        ),
      )
    }
  }

  val centerSuggestions = remember(searchQuery, strings.languageCode) {
    val q = searchQuery.trim().lowercase()
    if (q.isEmpty()) emptyList()
    else AsmaUlHusnaCatalog.allNames.filter { n ->
      n.number.toString() == q.removePrefix("#") ||
        n.arabic.contains(q) ||
        n.transliteration.lowercase().contains(q) ||
        n.meaningEn.lowercase().contains(q) ||
        n.meaningAr.contains(q) ||
        strings.divineNameMeaning(n).lowercase().contains(q) ||
        n.abjad.totalValue.toString() == q
    }.take(6)
  }

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(12.dp))
          .clickable(onClick = onToggleExpand)
          .testTag("${testTagPrefix}_dropdown_toggle"),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = strings.namesAspectTableTitle,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.secondary,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "#${centerName.number} • ${centerName.arabic} (${strings.divineNameHeadline(centerName)}) • ${strings.abjadShortLabel}: ${centerName.abjad.totalValue}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Icon(
            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription = strings.namesAspectTableTitle,
            tint = MaterialTheme.colorScheme.secondary,
          )
        }
      }

      AnimatedVisibility(visible = isExpanded) {
        Column(modifier = Modifier.padding(top = 12.dp)) {
          AspectCycleSelectorRow(
            isYearlySelected = isYearlySelected,
            onSelectCycle = onSelectCycle,
            strings = strings,
            testTagPrefix = testTagPrefix,
          )

          Spacer(modifier = Modifier.height(10.dp))

          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
              if (searchQuery.isNotEmpty()) {
                IconButton(
                  onClick = { searchQuery = "" },
                  modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("${testTagPrefix}_search_clear"),
                ) {
                  Icon(Icons.Default.Close, contentDescription = strings.clearSearchLabel)
                }
              }
            },
            placeholder = { Text(strings.searchAspectHint) },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("${testTagPrefix}_search_input"),
          )

          if (customCenterNumber != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "${strings.selectedLabel}: #${centerName.number} ${strings.divineNameHeadline(centerName)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f),
              )
              TextButton(
                onClick = { customCenterNumber = null },
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .testTag("${testTagPrefix}_reset_center"),
              ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(strings.resetToActiveLabel)
              }
            }
          }

          if (centerSuggestions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = strings.inspectAnyLabel,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              centerSuggestions.forEach { n ->
                FilterChip(
                  selected = centerName.number == n.number,
                  onClick = { customCenterNumber = n.number },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                  label = { Text("#${n.number} ${strings.divineNameHeadline(n)}") },
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = strings.aspectLabel,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.weight(0.95f),
            )
            Text(
              text = strings.waxingAspectLabel,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.weight(1.05f),
            )
            Text(
              text = strings.waningAspectLabel,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.weight(1.05f),
            )
          }
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
          Spacer(modifier = Modifier.height(6.dp))

          if (filteredRows.isEmpty()) {
            Text(
              text = strings.noMatchingAspectsLabel,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            )
          } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              filteredRows.forEach { row ->
                val waxName = AsmaUlHusnaCatalog.getByNumber(row.waxingIndex)
                val wanName = AsmaUlHusnaCatalog.getByNumber(row.waningIndex)
                val waxWin = windows.getOrNull(waxName.number - 1)
                val wanWin = windows.getOrNull(wanName.number - 1)

                val formatWin: (Pair<Long, Long>?) -> String = { win ->
                  if (win == null) ""
                  else if (isYearlySelected) TimeFormatting.formatShortDateTime(win.first, zoneId, strings.languageCode)
                  else TimeFormatting.formatTime(win.first, zoneId, strings.languageCode)
                }

                Surface(
                  color = if (row.aspect == AspectType.CONJUNCTION) {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                  } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                  },
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Column(modifier = Modifier.weight(0.95f)) {
                      Text(
                        text = "${row.aspect.symbol} ${strings.aspectName(row.aspect)}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                      Text(
                        text = String.format(Locale.US, "%d° (%.1f°)", row.aspect.angleDeg, row.actualAngleDeg),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }

                    NameAspectTargetCell(
                      name = waxName,
                      windowText = formatWin(waxWin),
                      strings = strings,
                      accentColor = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.weight(1.05f),
                    )

                    NameAspectTargetCell(
                      name = wanName,
                      windowText = formatWin(wanWin),
                      strings = strings,
                      accentColor = MaterialTheme.colorScheme.secondary,
                      modifier = Modifier.weight(1.05f),
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun NameAspectTargetCell(
  name: DivineName,
  windowText: String,
  strings: LocalizedStrings,
  accentColor: androidx.compose.ui.graphics.Color,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier) {
    Text(
      text = "#${name.number} ${name.arabic}",
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Bold,
      color = accentColor,
      maxLines = 1,
    )
    Text(
      text = "${strings.divineNameHeadline(name)} • ${name.abjad.totalValue}",
      fontFamily = JetBrainsMonoFontFamily,
      fontSize = 10.sp,
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Text(
      text = strings.divineNameMeaning(name),
      style = MaterialTheme.typography.labelSmall,
      fontSize = 9.5.sp,
      color = MaterialTheme.colorScheme.secondary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    if (windowText.isNotEmpty()) {
      Text(
        text = windowText,
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 10.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun AspectCycleSelectorRow(
  isYearlySelected: Boolean,
  onSelectCycle: (Boolean) -> Unit,
  strings: LocalizedStrings,
  testTagPrefix: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Surface(
      color = if (!isYearlySelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
      shape = RoundedCornerShape(10.dp),
      border = if (!isYearlySelected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
      modifier = Modifier
        .weight(1f)
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(10.dp))
        .clickable { onSelectCycle(false) }
        .testTag("${testTagPrefix}_daily_tab"),
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = strings.dailyLabel,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = if (!isYearlySelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    Surface(
      color = if (isYearlySelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
      shape = RoundedCornerShape(10.dp),
      border = if (isYearlySelected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
      modifier = Modifier
        .weight(1f)
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(10.dp))
        .clickable { onSelectCycle(true) }
        .testTag("${testTagPrefix}_yearly_tab"),
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = strings.yearlyLabel,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = if (isYearlySelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
