package com.example.data

import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.CacheControl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject

data class FetchHistoryResult(
  val records: List<DrawRecord>,
  val apiMode: String,
)

class WinGoRepository {
  private val client =
    OkHttpClient.Builder()
      .connectTimeout(8500, TimeUnit.MILLISECONDS)
      .readTimeout(8500, TimeUnit.MILLISECONDS)
      .writeTimeout(8500, TimeUnit.MILLISECONDS)
      .retryOnConnectionFailure(true)
      .build()

  private val endpoints: List<Pair<String, String>> =
    buildList {
      val encoded = URLEncoder.encode(API_URL, StandardCharsets.UTF_8.name())
      add("Direct API" to API_URL)
      add("Fallback A" to "https://api.allorigins.win/raw?url=$encoded")
      add("Fallback B" to "https://corsproxy.io/?url=$encoded")
    }

  suspend fun fetchLatestHistory(): Result<FetchHistoryResult> =
    withContext(Dispatchers.IO) {
      var lastError = "No response"
      for ((modeName, url) in endpoints) {
        try {
          val request =
            Request.Builder()
              .url(url)
              .cacheControl(CacheControl.FORCE_NETWORK)
              .header("Accept", "application/json")
              .header("User-Agent", "Mozilla/5.0 (Android) KillerBossAnalyzer/1.0")
              .build()

          client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
              throw IllegalStateException("HTTP ${response.code}")
            }
            val body = response.body?.string().orEmpty()
            if (body.isBlank()) {
              throw IllegalStateException("Empty API response")
            }
            val parsed = parseDrawRecords(body)
            if (parsed.isEmpty()) {
              throw IllegalStateException("Unexpected API response")
            }
            return@withContext Result.success(
              FetchHistoryResult(records = parsed, apiMode = modeName)
            )
          }
        } catch (e: Exception) {
          lastError = e.message?.takeIf { it.isNotBlank() } ?: "Connection failed"
        }
      }
      Result.failure(IllegalStateException(lastError))
    }

  private fun parseDrawRecords(jsonString: String): List<DrawRecord> {
    val root = JSONObject(jsonString)
    val dataNode = root.opt("data") ?: return emptyList()
    val array: JSONArray =
      when (dataNode) {
        is JSONArray -> dataNode
        is JSONObject ->
          dataNode.optJSONArray("list")
            ?: dataNode.optJSONArray("records")
            ?: return emptyList()
        else -> return emptyList()
      }

    val seen = LinkedHashMap<String, DrawRecord>()
    for (i in 0 until array.length()) {
      val item = array.optJSONObject(i) ?: continue
      val issue =
        item.optString("issueNumber").takeIf { it.isNotBlank() }
          ?: item.optString("issue").takeIf { it.isNotBlank() }
          ?: item.optString("period").takeIf { it.isNotBlank() }
          ?: continue
      val rawNumber =
        when {
          item.has("number") && !item.isNull("number") -> item.opt("number")
          item.has("result") && !item.isNull("result") -> item.opt("result")
          item.has("openNumber") && !item.isNull("openNumber") -> item.opt("openNumber")
          else -> null
        }
      val digit = cleanDigit(rawNumber) ?: continue
      if (!seen.containsKey(issue)) {
        seen[issue] = DrawRecord(issue = issue, number = digit)
      }
    }

    return seen.values.sortedWith { a, b -> compareIssuesDescending(a.issue, b.issue) }
  }

  private fun cleanDigit(raw: Any?): Int? {
    val number =
      when (raw) {
        is Number -> raw.toInt()
        is String -> raw.trim().toIntOrNull()
        else -> null
      } ?: return null
    return number.takeIf { it in 0..9 }
  }

  private fun compareIssuesDescending(a: String, b: String): Int {
    val numA = a.toBigIntegerOrNull()
    val numB = b.toBigIntegerOrNull()
    return if (numA != null && numB != null) {
      numB.compareTo(numA)
    } else {
      b.compareTo(a)
    }
  }

  companion object {
    private const val API_URL =
      "https://draw.ar-lottery01.com/WinGo/WinGo_1M/GetHistoryIssuePage.json"
  }
}
