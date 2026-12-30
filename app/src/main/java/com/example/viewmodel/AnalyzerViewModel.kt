package com.example.viewmodel

import android.app.Application
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AnalyzerMode
import com.example.data.AnalyzerUiState
import com.example.data.ConnectionState
import com.example.data.DrawRecord
import com.example.data.ResultPopupState
import com.example.data.TrackedLogEntry
import com.example.data.WinGoAnalyzer
import com.example.data.WinGoRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class AnalyzerViewModel(
  application: Application,
) : AndroidViewModel(application) {
  private val repository = WinGoRepository()
  private val isFetching = AtomicBoolean(false)
  private var lastResolvedIssue: String? = null
  private var popupJob: Job? = null

  private val istFormat =
    SimpleDateFormat("HH:mm:ss", Locale.US).apply {
      timeZone = TimeZone.getTimeZone("Asia/Kolkata")
    }
  private val localTimeFormat = SimpleDateFormat("hh:mm:ss a", Locale.getDefault())
  private val secondsFormat =
    SimpleDateFormat("ss", Locale.US).apply {
      timeZone = TimeZone.getTimeZone("Asia/Kolkata")
    }

  private val connectivityManager =
    application.getSystemService(ConnectivityManager::class.java)

  private val networkCallback =
    object : ConnectivityManager.NetworkCallback() {
      override fun onAvailable(network: Network) {
        viewModelScope.launch {
          _uiState.update {
            if (it.connectionState is ConnectionState.Offline) {
              it.copy(connectionState = ConnectionState.Connecting)
            } else {
              it
            }
          }
          refreshHistory()
        }
      }

      override fun onLost(network: Network) {
        if (!hasInternetConnection()) {
          _uiState.update { it.copy(connectionState = ConnectionState.Offline) }
        }
      }
    }

  private val _uiState = MutableStateFlow(AnalyzerUiState())
  val uiState: StateFlow<AnalyzerUiState> = _uiState.asStateFlow()

  init {
    registerNetworkCallback()
    startClockTicker()
    startPollingLoop()
  }

  private fun hasInternetConnection(): Boolean {
    val cm = connectivityManager ?: return true
    val active = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(active) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
  }

  private fun registerNetworkCallback() {
    val cm = connectivityManager ?: return
    try {
      val request =
        NetworkRequest.Builder()
          .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
          .build()
      cm.registerNetworkCallback(request, networkCallback)
    } catch (_: Exception) {
      // Ignore if OEM denies callback registration.
    }
  }

  private fun startClockTicker() {
    viewModelScope.launch {
      while (isActive) {
        val now = Date()
        val sec = secondsFormat.format(now).toIntOrNull() ?: 0
        val left = (60 - sec).let { if (it <= 0) 60 else it }
        _uiState.update {
          it.copy(
            istTimeText = istFormat.format(now),
            secondsRemaining = left,
          )
        }
        delay(1000L)
      }
    }
  }

  private fun startPollingLoop() {
    viewModelScope.launch {
      while (isActive) {
        refreshHistory()
        delay(POLL_INTERVAL_MS)
      }
    }
  }

  fun refreshHistory() {
    if (!isFetching.compareAndSet(false, true)) return
    viewModelScope.launch {
      try {
        if (!hasInternetConnection()) {
          _uiState.update {
            it.copy(
              connectionState = ConnectionState.Offline,
              isRefreshing = false,
            )
          }
          return@launch
        }

        _uiState.update { it.copy(isRefreshing = true) }
        val result = repository.fetchLatestHistory()
        result
          .onSuccess { payload ->
            val syncTime = localTimeFormat.format(Date())
            consumeRecords(payload.records, payload.apiMode, syncTime)
          }
          .onFailure { error ->
            _uiState.update {
              it.copy(
                connectionState =
                  ConnectionState.Error(
                    error.message?.takeIf { msg -> msg.isNotBlank() } ?: "Connection failed"
                  ),
                isRefreshing = false,
              )
            }
          }
      } finally {
        isFetching.set(false)
      }
    }
  }

  private fun consumeRecords(
    records: List<DrawRecord>,
    apiMode: String,
    syncTime: String,
  ) {
    val latest = records.firstOrNull() ?: return
    val current = _uiState.value

    var updatedWins = current.wins
    var updatedLosses = current.losses
    var updatedLevel = current.level
    var updatedLogs = current.logs
    var popupToEmit: ResultPopupState? = null

    val pendingIssue = current.predictionIssue
    val pendingPrediction = current.prediction

    if (pendingIssue != null && pendingPrediction != null) {
      val resolved = records.firstOrNull { it.issue == pendingIssue }
      if (resolved != null && resolved.issue != lastResolvedIssue) {
        lastResolvedIssue = resolved.issue
        val actualSide = resolved.side
        val won = actualSide == pendingPrediction

        if (won) {
          updatedWins++
          updatedLevel = 1
        } else {
          updatedLosses++
          updatedLevel = if (updatedLevel >= 2) 1 else updatedLevel + 1
        }

        val entry =
          TrackedLogEntry(
            issue = resolved.issue,
            predicted = pendingPrediction,
            actual = actualSide,
            number = resolved.number,
            won = won,
          )
        updatedLogs = (listOf(entry) + updatedLogs).take(MAX_LOG_ENTRIES)
        popupToEmit =
          ResultPopupState(
            message = if (won) "SUCCESS: RESULT MATCHED" else "RESULT DID NOT MATCH",
            isWin = won,
            issueSuffix = resolved.issue.takeLast(4),
          )
      }
    }

    val isNewIssue = latest.issue != current.latestIssue || current.analysis == null
    val nextAnalysis = if (isNewIssue) WinGoAnalyzer.analyze(records) else current.analysis
    val nextPredIssue =
      if (isNewIssue) WinGoAnalyzer.nextIssueId(latest.issue) else current.predictionIssue
    val nextPrediction =
      if (isNewIssue) nextAnalysis?.prediction else current.prediction

    _uiState.update {
      it.copy(
        connectionState =
          ConnectionState.Connected(
            apiMode = apiMode,
            recordCount = records.size,
            syncedTime = syncTime,
          ),
        isRefreshing = false,
        latestIssue = latest.issue,
        predictionIssue = nextPredIssue,
        prediction = nextPrediction,
        analysis = nextAnalysis,
        recentDraws = records.take(15),
        logs = updatedLogs,
        wins = updatedWins,
        losses = updatedLosses,
        level = updatedLevel,
      )
    }

    if (popupToEmit != null) {
      showPopup(popupToEmit)
    }
  }

  private fun showPopup(popup: ResultPopupState) {
    popupJob?.cancel()
    _uiState.update { it.copy(popup = popup) }
    popupJob =
      viewModelScope.launch {
        delay(2600L)
        _uiState.update { it.copy(popup = null) }
      }
  }

  fun dismissPopup() {
    popupJob?.cancel()
    _uiState.update { it.copy(popup = null) }
  }

  fun selectMode(mode: AnalyzerMode) {
    _uiState.update { it.copy(selectedMode = mode) }
  }

  fun toggleTheme() {
    _uiState.update { it.copy(darkTheme = !it.darkTheme) }
  }

  fun openResetDialog() {
    _uiState.update { it.copy(showResetDialog = true) }
  }

  fun dismissResetDialog() {
    _uiState.update { it.copy(showResetDialog = false) }
  }

  fun confirmResetStats() {
    lastResolvedIssue = null
    _uiState.update {
      it.copy(
        wins = 0,
        losses = 0,
        level = 1,
        logs = emptyList(),
        showResetDialog = false,
      )
    }
  }

  override fun onCleared() {
    super.onCleared()
    popupJob?.cancel()
    try {
      connectivityManager?.unregisterNetworkCallback(networkCallback)
    } catch (_: Exception) {
      // Already unregistered.
    }
  }

  companion object {
    private const val POLL_INTERVAL_MS = 5000L
    private const val MAX_LOG_ENTRIES = 80
  }
}
