package com.example.data

enum class PredictionSide(val label: String) {
  BIG("BIG"),
  SMALL("SMALL");

  companion object {
    fun fromNumber(number: Int): PredictionSide = if (number >= 5) BIG else SMALL
  }
}

enum class AnalyzerMode(val label: String, val summary: String) {
  PATTERN(
    label = "PATTERN",
    summary = "Evaluates 3-draw alternation and repeat signatures (BIG/SMALL breaker & trend rider).",
  ),
  TREND(
    label = "TREND",
    summary = "Balances 5-draw short momentum, 12-draw equilibrium, streak context, and digit average.",
  ),
  SERVER(
    label = "SERVER",
    summary = "Polls live WinGo 1M history with automatic fallback routes every 5 seconds.",
  ),
  PHANTOM(
    label = "PHANTOM",
    summary = "Synthesizes weighted SXM consensus score and picks low-frequency auxiliary numbers.",
  ),
}

data class DrawRecord(
  val issue: String,
  val number: Int,
) {
  val side: PredictionSide
    get() = PredictionSide.fromNumber(number)
}

data class SignalContribution(
  val name: String,
  val rawScore: Double,
  val weight: Double,
) {
  val weightedScore: Double
    get() = rawScore * weight
}

data class SxmRuleResult(
  val prediction: PredictionSide,
  val bigWeight: Int,
  val smallWeight: Int,
  val pattern: String,
  val last3Text: String,
)

data class AnalysisResult(
  val prediction: PredictionSide,
  val confidence: Int,
  val base: PredictionSide,
  val sxm: SxmRuleResult,
  val signals: List<SignalContribution>,
  val totalScore: Double,
  val auxiliaryNumbers: List<Int>,
  val frequency: List<Int>,
  val analyzedCount: Int,
  val sameTransitions: Int,
  val oppositeTransitions: Int,
  val streakLength: Int,
  val streakSide: PredictionSide,
  val recentAvgNumber: Double,
)

data class TrackedLogEntry(
  val issue: String,
  val predicted: PredictionSide,
  val actual: PredictionSide,
  val number: Int,
  val won: Boolean,
)

sealed interface ConnectionState {
  data object Connecting : ConnectionState

  data class Connected(
    val apiMode: String,
    val recordCount: Int,
    val syncedTime: String,
  ) : ConnectionState

  data class Error(
    val message: String,
  ) : ConnectionState

  data object Offline : ConnectionState
}

data class ResultPopupState(
  val message: String,
  val isWin: Boolean,
  val issueSuffix: String,
)

data class AnalyzerUiState(
  val connectionState: ConnectionState = ConnectionState.Connecting,
  val isRefreshing: Boolean = false,
  val latestIssue: String? = null,
  val predictionIssue: String? = null,
  val prediction: PredictionSide? = null,
  val analysis: AnalysisResult? = null,
  val recentDraws: List<DrawRecord> = emptyList(),
  val logs: List<TrackedLogEntry> = emptyList(),
  val wins: Int = 0,
  val losses: Int = 0,
  val level: Int = 1,
  val istTimeText: String = "--:--:--",
  val secondsRemaining: Int = 60,
  val selectedMode: AnalyzerMode = AnalyzerMode.PHANTOM,
  val popup: ResultPopupState? = null,
  val darkTheme: Boolean = false,
  val showResetDialog: Boolean = false,
) {
  val totalTracked: Int
    get() = wins + losses

  val winRateText: String
    get() =
      if (totalTracked == 0) {
        "0%"
      } else {
        String.format(java.util.Locale.US, "%.1f%%", (wins.toDouble() / totalTracked) * 100.0)
      }

  val shortPredictionIssue: String
    get() = predictionIssue?.takeLast(6) ?: "----"
}
