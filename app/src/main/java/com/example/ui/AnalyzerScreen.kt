package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AnalyzerUiState
import com.example.data.PredictionSide
import com.example.data.ResultPopupState
import com.example.data.TrackedLogEntry
import com.example.ui.theme.KillerBossTokens
import com.example.viewmodel.AnalyzerViewModel

@Composable
fun AnalyzerScreen(
  viewModel: AnalyzerViewModel,
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val glowColor = rememberNeonGlowColor()

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
  ) { innerPadding ->
    Box(
      modifier =
        Modifier.fillMaxSize()
          .padding(innerPadding),
    ) {
      BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
      ) {
        val isWide = maxWidth >= 820.dp
        val scrollState = rememberScrollState()

        if (isWide) {
          Row(
            modifier =
              Modifier.widthIn(max = 1160.dp)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              BrandHeaderBar(
                glowColor = glowColor,
                darkTheme = state.darkTheme,
                onToggleTheme = viewModel::toggleTheme,
                onResetClick = viewModel::openResetDialog,
              )
              ModesSelectorRow(
                selectedMode = state.selectedMode,
                glowColor = glowColor,
                onSelectMode = viewModel::selectMode,
              )
              ConnectionStatusCard(
                connectionState = state.connectionState,
                isRefreshing = state.isRefreshing,
                onRefresh = viewModel::refreshHistory,
              )
              PredictionHeroCard(
                shortIssue = state.shortPredictionIssue,
                prediction = state.prediction,
                analysis = state.analysis,
                level = state.level,
                istTimeText = state.istTimeText,
                secondsRemaining = state.secondsRemaining,
                glowColor = glowColor,
              )
              StatsSummaryRow(
                wins = state.wins,
                losses = state.losses,
                winRateText = state.winRateText,
              )
            }
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              RecentDrawsStrip(draws = state.recentDraws)
              AnalysisConsoleCard(
                analysis = state.analysis,
                selectedMode = state.selectedMode,
              )
              HistoryLogCard(logs = state.logs)
            }
          }
        } else {
          Column(
            modifier =
              Modifier.widthIn(max = 560.dp)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            BrandHeaderBar(
              glowColor = glowColor,
              darkTheme = state.darkTheme,
              onToggleTheme = viewModel::toggleTheme,
              onResetClick = viewModel::openResetDialog,
            )
            ModesSelectorRow(
              selectedMode = state.selectedMode,
              glowColor = glowColor,
              onSelectMode = viewModel::selectMode,
            )
            ConnectionStatusCard(
              connectionState = state.connectionState,
              isRefreshing = state.isRefreshing,
              onRefresh = viewModel::refreshHistory,
            )
            PredictionHeroCard(
              shortIssue = state.shortPredictionIssue,
              prediction = state.prediction,
              analysis = state.analysis,
              level = state.level,
              istTimeText = state.istTimeText,
              secondsRemaining = state.secondsRemaining,
              glowColor = glowColor,
            )
            RecentDrawsStrip(draws = state.recentDraws)
            AnalysisConsoleCard(
              analysis = state.analysis,
              selectedMode = state.selectedMode,
            )
            StatsSummaryRow(
              wins = state.wins,
              losses = state.losses,
              winRateText = state.winRateText,
            )
            HistoryLogCard(logs = state.logs)
            Spacer(modifier = Modifier.height(16.dp))
          }
        }
      }

      ResultPopupOverlay(
        popup = state.popup,
        onDismiss = viewModel::dismissPopup,
        modifier =
          Modifier.align(Alignment.TopCenter)
            .windowInsetsPadding(WindowInsets(top = 8.dp)),
      )
    }
  }

  if (state.showResetDialog) {
    ResetStatsDialog(
      onDismiss = viewModel::dismissResetDialog,
      onConfirm = viewModel::confirmResetStats,
    )
  }
}

@Composable
private fun BrandHeaderBar(
  glowColor: Color,
  darkTheme: Boolean,
  onToggleTheme: () -> Unit,
  onResetClick: () -> Unit,
) {
  val colors = KillerBossTokens.colors
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    NeonGlowingCard(
      glowColor = glowColor,
      cornerRadius = 16.dp,
      borderWidth = 2.5.dp,
      containerColor = colors.cardAltSurface,
      contentPadding = PaddingValues(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.brand_title),
          style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp, letterSpacing = 1.6.sp),
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        IconButton(
          onClick = onToggleTheme,
          modifier = Modifier.testTag("toggle_theme_button"),
        ) {
          Icon(
            imageVector = if (darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
            contentDescription = if (darkTheme) "Switch to light mode" else "Switch to dark mode",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
          )
        }
        IconButton(
          onClick = onResetClick,
          modifier = Modifier.testTag("reset_stats_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.DeleteSweep,
            contentDescription = stringResource(R.string.action_reset_stats),
            tint = colors.neonRed,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }

    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(14.dp),
      border = BorderStroke(1.5.dp, colors.border),
      color = Color.Transparent,
    ) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .background(Brush.linearGradient(listOf(colors.bannerStart, colors.bannerEnd)))
            .padding(vertical = 10.dp, horizontal = 14.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = stringResource(R.string.subtitle_banner),
          style = MaterialTheme.typography.titleSmall.copy(letterSpacing = 1.8.sp),
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
fun HistoryLogCard(
  logs: List<TrackedLogEntry>,
  modifier: Modifier = Modifier,
) {
  val colors = KillerBossTokens.colors
  Surface(
    modifier = modifier.fillMaxWidth().testTag("history_log_card"),
    shape = RoundedCornerShape(18.dp),
    color = colors.cardAltSurface,
    border = BorderStroke(1.5.dp, colors.border),
    shadowElevation = 3.dp,
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.History,
          contentDescription = null,
          tint = colors.neonPurple,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = stringResource(R.string.history_title),
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Table Header
      Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        TableHeaderCell(stringResource(R.string.col_period), Modifier.weight(1.1f))
        TableHeaderCell(stringResource(R.string.col_pred), Modifier.weight(1f))
        TableHeaderCell(stringResource(R.string.col_res), Modifier.weight(1f))
        TableHeaderCell(stringResource(R.string.col_num), Modifier.weight(0.75f))
        TableHeaderCell(
          stringResource(R.string.col_status),
          Modifier.weight(1.35f),
          textAlign = TextAlign.End,
        )
      }
      HorizontalDivider(thickness = 1.5.dp, color = colors.border)

      if (logs.isEmpty()) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(vertical = 26.dp, horizontal = 12.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Icon(
            imageVector = Icons.Rounded.History,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier.size(32.dp),
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = stringResource(R.string.empty_history),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
        }
      } else {
        logs.forEach { entry ->
          HistoryLogRow(entry = entry)
          HorizontalDivider(thickness = 0.8.dp, color = colors.divider)
        }
      }
    }
  }
}

@Composable
private fun TableHeaderCell(
  text: String,
  modifier: Modifier = Modifier,
  textAlign: TextAlign = TextAlign.Start,
) {
  Text(
    text = text,
    style = MaterialTheme.typography.labelMedium.copy(fontSize = 9.5.sp),
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    textAlign = textAlign,
    maxLines = 1,
    modifier = modifier,
  )
}

@Composable
private fun HistoryLogRow(entry: TrackedLogEntry) {
  val colors = KillerBossTokens.colors
  val statusColor = if (entry.won) colors.neonGreen else colors.neonRed
  val statusBg = if (entry.won) colors.winTint else colors.lossTint
  val statusLabel =
    if (entry.won) stringResource(R.string.status_success) else stringResource(R.string.status_failed)

  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 9.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = entry.issue.takeLast(4),
      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(1.1f),
    )
    Text(
      text = entry.predicted.label,
      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
      color = if (entry.predicted == PredictionSide.BIG) colors.neonPurple else colors.neonBlue,
      modifier = Modifier.weight(1f),
    )
    Text(
      text = entry.actual.label,
      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(1f),
    )
    Text(
      text = entry.number.toString(),
      style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.sp),
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(0.75f),
    )
    Box(
      modifier = Modifier.weight(1.35f),
      contentAlignment = Alignment.CenterEnd,
    ) {
      Surface(
        shape = RoundedCornerShape(6.dp),
        color = statusBg,
        border = BorderStroke(1.dp, statusColor),
      ) {
        Text(
          text = statusLabel,
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Black),
          color = statusColor,
          modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
private fun ResultPopupOverlay(
  popup: ResultPopupState?,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = KillerBossTokens.colors
  AnimatedVisibility(
    visible = popup != null,
    enter = slideInVertically { -it } + fadeIn(),
    exit = slideOutVertically { -it } + fadeOut(),
    modifier = modifier.padding(horizontal = 20.dp),
  ) {
    if (popup != null) {
      val borderColor = if (popup.isWin) colors.neonGreen else colors.neonRed
      Surface(
        modifier =
          Modifier.clickable(onClick = onDismiss)
            .testTag("result_popup_banner"),
        shape = RoundedCornerShape(16.dp),
        color = colors.consoleBg.copy(alpha = 0.96f),
        border = BorderStroke(2.dp, borderColor),
        shadowElevation = 14.dp,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp),
        ) {
          Text(
            text = popup.message,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
            color = Color.White,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "PERIOD #${popup.issueSuffix}",
            style = MaterialTheme.typography.labelSmall,
            color = borderColor,
          )
        }
      }
    }
  }
}

@Composable
private fun ResetStatsDialog(
  onDismiss: () -> Unit,
  onConfirm: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = stringResource(R.string.reset_dialog_title),
        style = MaterialTheme.typography.titleMedium,
      )
    },
    text = {
      Text(
        text = stringResource(R.string.reset_dialog_message),
        style = MaterialTheme.typography.bodyMedium,
      )
    },
    confirmButton = {
      TextButton(
        onClick = onConfirm,
        modifier = Modifier.testTag("confirm_reset_button"),
      ) {
        Text(
          text = stringResource(R.string.confirm_reset),
          color = KillerBossTokens.colors.neonRed,
        )
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(text = stringResource(R.string.cancel))
      }
    },
  )
}
