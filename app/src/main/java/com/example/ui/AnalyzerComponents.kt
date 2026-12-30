package com.example.ui

import androidx.compose.animation.animateColor
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AnalysisResult
import com.example.data.AnalyzerMode
import com.example.data.ConnectionState
import com.example.data.DrawRecord
import com.example.data.PredictionSide
import com.example.ui.theme.KillerBossTokens
import com.example.ui.theme.OrbitronFontFamily
import kotlin.math.abs

@Composable
fun rememberNeonGlowColor(): Color {
  val colors = KillerBossTokens.colors
  val infiniteTransition = rememberInfiniteTransition(label = "neon_glow")
  val animatedColor by
    infiniteTransition.animateColor(
      initialValue = colors.neonRed,
      targetValue = colors.neonPurple,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 800, easing = LinearEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "border_color",
    )
  return animatedColor
}

@Composable
fun NeonGlowingCard(
  glowColor: Color,
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 22.dp,
  borderWidth: Dp = 2.5.dp,
  containerColor: Color = KillerBossTokens.colors.cardSurface,
  contentPadding: PaddingValues = PaddingValues(18.dp),
  content: @Composable () -> Unit,
) {
  val shape = RoundedCornerShape(cornerRadius)
  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .shadow(
          elevation = 10.dp,
          shape = shape,
          ambientColor = glowColor.copy(alpha = 0.5f),
          spotColor = glowColor.copy(alpha = 0.65f),
        ),
    shape = shape,
    color = containerColor,
    border = BorderStroke(borderWidth, glowColor),
  ) {
    Box(modifier = Modifier.padding(contentPadding)) { content() }
  }
}

@Composable
fun ModesSelectorRow(
  selectedMode: AnalyzerMode,
  glowColor: Color,
  onSelectMode: (AnalyzerMode) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = KillerBossTokens.colors
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    AnalyzerMode.entries.forEach { mode ->
      val (accent, icon) =
        when (mode) {
          AnalyzerMode.PATTERN -> colors.neonBlue to Icons.Rounded.GridView
          AnalyzerMode.TREND -> colors.neonGreen to Icons.AutoMirrored.Rounded.TrendingUp
          AnalyzerMode.SERVER -> colors.neonAmber to Icons.Rounded.CloudSync
          AnalyzerMode.PHANTOM -> colors.neonPurple to Icons.Rounded.AutoAwesome
        }
      ModeCircleTile(
        mode = mode,
        accent = accent,
        icon = icon,
        selected = selectedMode == mode,
        glowColor = glowColor,
        onClick = { onSelectMode(mode) },
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun ModeCircleTile(
  mode: AnalyzerMode,
  accent: Color,
  icon: ImageVector,
  selected: Boolean,
  glowColor: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val borderColor by
    animateColorAsState(
      targetValue = if (selected) glowColor else accent,
      animationSpec = tween(220),
      label = "mode_border",
    )
  val bgColor by
    animateColorAsState(
      targetValue = if (selected) accent.copy(alpha = 0.18f) else accent.copy(alpha = 0.08f),
      animationSpec = tween(220),
      label = "mode_bg",
    )

  Surface(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .aspectRatio(1f)
        .shadow(
          elevation = if (selected) 8.dp else 3.dp,
          shape = CircleShape,
          ambientColor = borderColor.copy(alpha = 0.45f),
          spotColor = borderColor.copy(alpha = 0.55f),
        )
        .clip(CircleShape)
        .clickable(onClick = onClick)
        .testTag("mode_chip_${mode.name.lowercase()}"),
    shape = CircleShape,
    color = bgColor,
    border = BorderStroke(if (selected) 3.dp else 2.dp, borderColor),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier.padding(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = mode.label,
        tint = accent,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.height(3.dp))
      Text(
        text = mode.label,
        style = MaterialTheme.typography.labelMedium.copy(fontSize = 8.5.sp, letterSpacing = 0.4.sp),
        color = accent,
        maxLines = 1,
        overflow = TextOverflow.Clip,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
fun ConnectionStatusCard(
  connectionState: ConnectionState,
  isRefreshing: Boolean,
  onRefresh: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = KillerBossTokens.colors
  val (dotColor, borderColor, message) =
    when (connectionState) {
      ConnectionState.Connecting ->
        Triple(
          colors.neonAmber,
          colors.neonAmber.copy(alpha = 0.7f),
          stringResource(R.string.status_starting),
        )
      is ConnectionState.Connected ->
        Triple(
          colors.neonGreen,
          colors.neonGreen,
          "API CONNECTED (${connectionState.apiMode}) • ${connectionState.recordCount} verified records • Synced ${connectionState.syncedTime}",
        )
      is ConnectionState.Error ->
        Triple(
          colors.neonAmber,
          colors.neonAmber,
          "CONNECTION FAILED • ${connectionState.message} • Retrying every 5s",
        )
      ConnectionState.Offline ->
        Triple(
          colors.neonRed,
          colors.neonRed,
          stringResource(R.string.status_offline),
        )
    }

  Surface(
    modifier = modifier.fillMaxWidth().testTag("connection_status_card"),
    shape = RoundedCornerShape(14.dp),
    color = colors.consoleBg,
    border = BorderStroke(1.5.dp, borderColor),
  ) {
    Row(
      modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(10.dp)
            .clip(CircleShape)
            .background(dotColor),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = message,
        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
        color = colors.consoleText,
        modifier = Modifier.weight(1f),
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      IconButton(
        onClick = onRefresh,
        modifier = Modifier.testTag("refresh_history_button"),
      ) {
        if (isRefreshing) {
          CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            strokeWidth = 2.dp,
            color = colors.neonPurpleLight,
          )
        } else {
          Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = stringResource(R.string.action_refresh),
            tint = colors.consoleText,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }
  }
}

@Composable
fun PredictionHeroCard(
  shortIssue: String,
  prediction: PredictionSide?,
  analysis: AnalysisResult?,
  level: Int,
  istTimeText: String,
  secondsRemaining: Int,
  glowColor: Color,
  modifier: Modifier = Modifier,
) {
  val colors = KillerBossTokens.colors
  val predColor =
    when (prediction) {
      PredictionSide.BIG -> colors.neonPurple
      PredictionSide.SMALL -> colors.neonBlue
      null -> colors.neonPurple
    }
  val progress by
    animateFloatAsState(
      targetValue = (secondsRemaining.coerceIn(0, 60)) / 60f,
      animationSpec = tween(durationMillis = 350, easing = LinearEasing),
      label = "countdown_progress",
    )

  NeonGlowingCard(
    glowColor = glowColor,
    modifier = modifier.testTag("prediction_hero_card"),
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.next_prediction_label),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = colors.neonPurple.copy(alpha = 0.12f),
          border = BorderStroke(1.dp, colors.neonPurple.copy(alpha = 0.45f)),
        ) {
          Text(
            text = "WINGO 1M",
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 9.sp),
            color = colors.neonPurple,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = shortIssue,
        style = MaterialTheme.typography.headlineSmall.copy(fontSize = 26.sp),
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.testTag("period_id_text"),
      )

      Spacer(modifier = Modifier.height(8.dp))

      Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.timerTint,
        border = BorderStroke(1.dp, colors.neonRed.copy(alpha = 0.35f)),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Schedule,
            contentDescription = null,
            tint = colors.neonRed,
            modifier = Modifier.size(14.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          val secLabel = (secondsRemaining % 60).toString().padStart(2, '0')
          Text(
            text = "IST: $istTimeText • NEXT: 00:$secLabel",
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 11.5.sp),
            color = colors.neonRed,
            maxLines = 1,
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier.fillMaxWidth(0.75f).height(5.dp).clip(RoundedCornerShape(4.dp)),
        color = if (secondsRemaining <= 10) colors.neonRed else colors.neonPurple,
        trackColor = colors.divider,
        strokeCap = StrokeCap.Round,
      )

      Spacer(modifier = Modifier.height(16.dp))

      Box(
        modifier =
          Modifier.width(190.dp)
            .height(84.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
              Brush.linearGradient(
                listOf(
                  colors.neonRed.copy(alpha = 0.10f),
                  predColor.copy(alpha = 0.16f),
                )
              )
            )
            .border(2.dp, predColor, RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = prediction?.label ?: stringResource(R.string.connecting_value),
          style =
            MaterialTheme.typography.displaySmall.copy(
              fontFamily = OrbitronFontFamily,
              fontWeight = FontWeight.Black,
              fontSize = if (prediction != null) 28.sp else 18.sp,
            ),
          color = predColor,
          maxLines = 1,
          modifier = Modifier.testTag("prediction_value_text"),
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.cardAltSurface,
        border = BorderStroke(1.dp, colors.border),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Shield,
            contentDescription = null,
            tint = colors.neonPurple,
            modifier = Modifier.size(15.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          val numsText = analysis?.auxiliaryNumbers?.joinToString(" • ") ?: "0 • 0 • 0"
          Text(
            text = numsText,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.testTag("auxiliary_numbers_text"),
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      val confidenceText = analysis?.confidence?.let { "$it%" } ?: "--%"
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Verified,
          contentDescription = null,
          tint = colors.neonPurple,
          modifier = Modifier.size(15.dp),
        )
        Text(
          text = "LEVEL: $level  •  AI CONFIDENCE: $confidenceText",
          style = MaterialTheme.typography.titleSmall.copy(fontSize = 11.5.sp),
          color = colors.neonPurple,
          modifier = Modifier.testTag("level_confidence_text"),
        )
      }
    }
  }
}

@Composable
fun StatsSummaryRow(
  wins: Int,
  losses: Int,
  winRateText: String,
  modifier: Modifier = Modifier,
) {
  val colors = KillerBossTokens.colors
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    StatMetricCard(
      value = wins.toString(),
      label = stringResource(R.string.stat_win),
      valueColor = colors.neonGreen,
      modifier = Modifier.weight(1f).testTag("stat_win_card"),
    )
    StatMetricCard(
      value = losses.toString(),
      label = stringResource(R.string.stat_loss),
      valueColor = colors.neonRed,
      modifier = Modifier.weight(1f).testTag("stat_loss_card"),
    )
    StatMetricCard(
      value = winRateText,
      label = stringResource(R.string.stat_win_rate),
      valueColor = colors.neonBlue,
      modifier = Modifier.weight(1f).testTag("stat_rate_card"),
    )
  }
}

@Composable
private fun StatMetricCard(
  value: String,
  label: String,
  valueColor: Color,
  modifier: Modifier = Modifier,
) {
  val colors = KillerBossTokens.colors
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    color = colors.cardAltSurface,
    border = BorderStroke(1.5.dp, colors.border),
    shadowElevation = 2.dp,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.headlineSmall.copy(fontSize = 19.sp),
        color = valueColor,
        maxLines = 1,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
      )
    }
  }
}

@Composable
fun RecentDrawsStrip(
  draws: List<DrawRecord>,
  modifier: Modifier = Modifier,
) {
  if (draws.isEmpty()) return
  val colors = KillerBossTokens.colors
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = colors.cardAltSurface,
    border = BorderStroke(1.dp, colors.border),
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Text(
        text = stringResource(R.string.live_draws_title),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(8.dp))
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(draws.take(12), key = { it.issue }) { draw ->
          val isBig = draw.side == PredictionSide.BIG
          val badgeColor = if (isBig) colors.neonPurple else colors.neonBlue
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(42.dp),
          ) {
            Box(
              modifier =
                Modifier.size(34.dp)
                  .clip(CircleShape)
                  .background(badgeColor.copy(alpha = 0.14f))
                  .border(1.5.dp, badgeColor, CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = draw.number.toString(),
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
                color = badgeColor,
              )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
              text = if (isBig) "B" else "S",
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = draw.issue.takeLast(3),
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
              color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            )
          }
        }
      }
    }
  }
}

@Composable
fun AnalysisConsoleCard(
  analysis: AnalysisResult?,
  selectedMode: AnalyzerMode,
  modifier: Modifier = Modifier,
) {
  val colors = KillerBossTokens.colors
  Surface(
    modifier = modifier.fillMaxWidth().testTag("analysis_console_card"),
    shape = RoundedCornerShape(16.dp),
    color = colors.consoleBg,
    border = BorderStroke(1.2.dp, colors.neonPurple.copy(alpha = 0.55f)),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.analysis_title),
          style = MaterialTheme.typography.titleSmall,
          color = colors.neonPurpleLight,
        )
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = colors.consoleSurface,
          border = BorderStroke(1.dp, colors.consoleBorder),
        ) {
          Text(
            text = selectedMode.label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 9.sp),
            color = colors.consoleText,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = selectedMode.summary,
        style = MaterialTheme.typography.bodySmall,
        color = colors.neonGold,
      )
      Spacer(modifier = Modifier.height(10.dp))

      if (analysis == null) {
        Text(
          text = stringResource(R.string.analysis_waiting),
          style = MaterialTheme.typography.bodySmall,
          color = colors.consoleTextMuted,
        )
      } else {
        // Weighted BIG/SMALL visual bar
        val totalW = (analysis.sxm.bigWeight + analysis.sxm.smallWeight).coerceAtLeast(1)
        val bigRatio = analysis.sxm.bigWeight.toFloat() / totalW.toFloat()
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "BIG WEIGHT: ${analysis.sxm.bigWeight}",
            style = MaterialTheme.typography.labelSmall,
            color = colors.neonPurpleLight,
          )
          Text(
            text = "SMALL WEIGHT: ${analysis.sxm.smallWeight}",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF93C5FD),
          )
        }
        Spacer(modifier = Modifier.height(5.dp))
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .height(8.dp)
              .clip(RoundedCornerShape(4.dp))
              .background(colors.consoleSurface),
        ) {
          if (bigRatio > 0f) {
            Box(
              modifier =
                Modifier.weight(bigRatio.coerceAtLeast(0.02f))
                  .height(8.dp)
                  .background(colors.neonPurple),
            )
          }
          val smallRatio = 1f - bigRatio
          if (smallRatio > 0f) {
            Box(
              modifier =
                Modifier.weight(smallRatio.coerceAtLeast(0.02f))
                  .height(8.dp)
                  .background(colors.neonBlue),
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))
        ConsoleDetailLine("SXM Python rule", "${analysis.sxm.prediction.label} • ${analysis.sxm.pattern}")
        if (analysis.sxm.last3Text.isNotBlank()) {
          ConsoleDetailLine("Last 3 sequence", analysis.sxm.last3Text)
        }
        ConsoleDetailLine(
          "Enhanced consensus",
          "${analysis.prediction.label} • ${analysis.confidence}% (heuristic, not a guarantee)",
        )
        ConsoleDetailLine(
          "Streak & transitions",
          "${analysis.streakLength}× ${analysis.streakSide.label} • Same ${analysis.sameTransitions} / Opp ${analysis.oppositeTransitions}",
        )
        ConsoleDetailLine(
          "7-draw digit avg",
          String.format(java.util.Locale.US, "%.2f • Aux: %s", analysis.recentAvgNumber, analysis.auxiliaryNumbers.joinToString(" / ")),
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Compact signal breakdown
        analysis.signals.forEach { signal ->
          val direction = if (signal.rawScore >= 0) "BIG" else "SMALL"
          val sigColor = if (signal.rawScore >= 0) colors.neonPurpleLight else Color(0xFF93C5FD)
          val strength = abs(signal.rawScore).coerceIn(0.0, 1.0).toFloat()
          Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = signal.name,
              style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp),
              color = colors.consoleTextMuted,
              modifier = Modifier.weight(1f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Box(
              modifier =
                Modifier.width(58.dp)
                  .height(5.dp)
                  .clip(RoundedCornerShape(3.dp))
                  .background(colors.consoleSurface),
            ) {
              Box(
                modifier =
                  Modifier.fillMaxWidth(strength.coerceAtLeast(0.08f))
                    .height(5.dp)
                    .background(sigColor),
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = direction,
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
              color = sigColor,
              modifier = Modifier.width(36.dp),
              textAlign = TextAlign.End,
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Results analysed: ${analysis.analyzedCount} (SXM window: 15) • ${stringResource(R.string.heuristic_note)}",
          style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
          color = colors.consoleTextMuted.copy(alpha = 0.8f),
        )
      }
    }
  }
}

@Composable
private fun ConsoleDetailLine(label: String, value: String) {
  val colors = KillerBossTokens.colors
  Text(
    text = "$label: $value",
    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
    color = colors.consoleText,
    modifier = Modifier.padding(vertical = 1.5.dp),
  )
}
