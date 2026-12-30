package com.example.data

import java.math.BigInteger
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Direct Kotlin port of the SXM weighted recency rule and multi-signal
 * consensus heuristic from the source HTML dashboard.
 */
object WinGoAnalyzer {
  private val BIG_POOL = listOf(5, 6, 7, 8, 9)
  private val SMALL_POOL = listOf(0, 1, 2, 3, 4)

  fun nextIssueId(issue: String): String =
    try {
      BigInteger(issue).add(BigInteger.ONE).toString()
    } catch (_: NumberFormatException) {
      val numeric = issue.filter { it.isDigit() }.toLongOrNull() ?: 0L
      (numeric + 1L).toString()
    }

  fun evaluateSxmRule(history: List<DrawRecord>): SxmRuleResult {
    if (history.size < 3) {
      return SxmRuleResult(
        prediction = PredictionSide.BIG,
        bigWeight = 0,
        smallWeight = 0,
        pattern = "INSUFFICIENT DATA",
        last3Text = "",
      )
    }

    // Oldest -> newest within the latest 15 unique results.
    val recent = history.take(15).reversed()
    var bigWeight = 0
    var smallWeight = 0

    recent.forEachIndexed { index, record ->
      val weight =
        when (index) {
          recent.lastIndex -> 4
          recent.lastIndex - 1 -> 3
          recent.lastIndex - 2 -> 2
          else -> 1
        }
      if (record.number >= 5) bigWeight += weight else smallWeight += weight
    }

    val last3 = recent.takeLast(3).map { it.side }
    val key = last3.joinToString(",") { it.label }

    val (prediction, pattern) =
      when {
        key == "BIG,SMALL,BIG" ->
          PredictionSide.SMALL to "BIG → SMALL → BIG (pattern breaker)"
        key == "SMALL,BIG,SMALL" ->
          PredictionSide.BIG to "SMALL → BIG → SMALL (pattern breaker)"
        key == "BIG,BIG,BIG" -> PredictionSide.BIG to "3× BIG (trend rider)"
        key == "SMALL,SMALL,SMALL" -> PredictionSide.SMALL to "3× SMALL (trend rider)"
        bigWeight > smallWeight -> PredictionSide.BIG to "WEIGHTED RECENCY"
        smallWeight > bigWeight -> PredictionSide.SMALL to "WEIGHTED RECENCY"
        else -> {
          val digitSum = history.firstOrNull()?.issue?.filter { it.isDigit() }?.sumOf { it.digitToInt() } ?: 0
          val tiePrediction = if (digitSum % 2 == 0) PredictionSide.BIG else PredictionSide.SMALL
          tiePrediction to "PERIOD DIGIT-SUM TIEBREAK"
        }
      }

    return SxmRuleResult(
      prediction = prediction,
      bigWeight = bigWeight,
      smallWeight = smallWeight,
      pattern = pattern,
      last3Text = last3.joinToString(" → ") { it.label },
    )
  }

  fun analyze(history: List<DrawRecord>): AnalysisResult {
    if (history.isEmpty()) {
      return AnalysisResult(
        prediction = PredictionSide.BIG,
        confidence = 50,
        base = PredictionSide.BIG,
        sxm =
          SxmRuleResult(
            prediction = PredictionSide.BIG,
            bigWeight = 0,
            smallWeight = 0,
            pattern = "WAITING FOR DATA",
            last3Text = "",
          ),
        signals = emptyList(),
        totalScore = 0.0,
        auxiliaryNumbers = listOf(0, 0, 0),
        frequency = List(10) { 0 },
        analyzedCount = 0,
        sameTransitions = 0,
        oppositeTransitions = 0,
        streakLength = 0,
        streakSide = PredictionSide.BIG,
        recentAvgNumber = 4.5,
      )
    }

    val sxm = evaluateSxmRule(history)
    val base = sxm.prediction
    val signals = mutableListOf<SignalContribution>()

    var score = 0.0
    var weights = 0.0
    fun addSignal(name: String, raw: Double, weight: Double) {
      score += raw * weight
      weights += weight
      signals += SignalContribution(name = name, rawScore = raw, weight = weight)
    }

    // 1. SXM Python advanced rule
    addSignal("SXM Python advanced rule", if (base == PredictionSide.BIG) 1.0 else -1.0, 0.55)

    // 2. 5-result frequency
    val rec5 = history.take(5)
    val rec5Big = rec5.count { it.side == PredictionSide.BIG }
    addSignal("5-result frequency", (rec5Big.toDouble() / max(1, rec5.size) - 0.5) * 2.0, 0.14)

    // 3. 12-result balance
    val mid12 = history.take(12)
    val mid12Big = mid12.count { it.side == PredictionSide.BIG }
    addSignal("12-result balance", (mid12Big.toDouble() / max(1, mid12.size) - 0.5) * 2.0, 0.08)

    // 4. Transition pattern
    var same = 0
    var opp = 0
    for (i in 0 until history.size - 1) {
      if (history[i + 1].side == history[i].side) same++ else opp++
    }
    val trans = if (same + opp > 0) (same - opp).toDouble() / (same + opp) else 0.0
    val newestSide = history.first().side
    val transPred =
      if (trans >= 0) {
        newestSide
      } else {
        if (newestSide == PredictionSide.BIG) PredictionSide.SMALL else PredictionSide.BIG
      }
    addSignal(
      "Transition pattern",
      if (transPred == PredictionSide.BIG) abs(trans) else -abs(trans),
      0.08,
    )

    // 5. Streak context
    var streak = 1
    while (streak < history.size && history[streak].side == newestSide) {
      streak++
    }
    val streakSign =
      (if (newestSide == PredictionSide.BIG) 1.0 else -1.0) * (min(streak, 4) / 4.0)
    addSignal("Streak context", if (streak >= 3) -streakSign else streakSign, 0.06)

    // 6. Number momentum (last 7 draws)
    val nums7 = history.take(7).map { it.number }
    val avg7 = nums7.average()
    addSignal("Number momentum", (avg7 - 4.5) / 4.5, 0.04)

    val total = if (weights > 0.0) score / weights else 0.0
    var prediction = if (total >= 0.0) PredictionSide.BIG else PredictionSide.SMALL
    if (abs(total) < 0.07) {
      prediction = base
    }

    val confidence = min(82.0, max(51.0, 50.0 + abs(total) * 32.0)).roundToInt()

    // Number frequencies across latest 20 records.
    val freq = IntArray(10)
    history.take(20).forEach { freq[it.number]++ }

    val pool = if (prediction == PredictionSide.BIG) BIG_POOL else SMALL_POOL
    val opposite = if (prediction == PredictionSide.BIG) SMALL_POOL else BIG_POOL
    val seed = history.first().issue.takeLast(3).toIntOrNull() ?: history.first().number

    val bestPool =
      pool.sortedWith(compareBy<Int> { freq[it] }.thenBy { (it + seed) % 5 })
    val oppPool =
      opposite.sortedWith(compareBy<Int> { freq[it] }.thenBy { (it + seed + 2) % 5 })

    return AnalysisResult(
      prediction = prediction,
      confidence = confidence,
      base = base,
      sxm = sxm,
      signals = signals,
      totalScore = total,
      auxiliaryNumbers = listOf(bestPool[0], bestPool[1], oppPool[0]),
      frequency = freq.toList(),
      analyzedCount = min(history.size, 15),
      sameTransitions = same,
      oppositeTransitions = opp,
      streakLength = streak,
      streakSide = newestSide,
      recentAvgNumber = avg7,
    )
  }
}
