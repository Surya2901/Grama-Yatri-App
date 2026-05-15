package com.mindmatrix.gramayatri.ai

import com.mindmatrix.gramayatri.data.model.AiBrief
import com.mindmatrix.gramayatri.data.model.AlertSeverity
import com.mindmatrix.gramayatri.data.model.BusPing
import com.mindmatrix.gramayatri.data.model.EtaPrediction
import com.mindmatrix.gramayatri.data.model.RouteProfile
import com.mindmatrix.gramayatri.data.model.RouteStop
import com.mindmatrix.gramayatri.data.model.TransitAlert
import com.mindmatrix.gramayatri.data.model.UserRequirement
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class GeminiEtaAdvisor(
    private val apiKey: String,
    private val modelName: String,
    private val fallback: EtaAdvisor
) : EtaAdvisor {
    override suspend fun buildBrief(
        route: RouteProfile,
        requirement: UserRequirement,
        selectedStop: RouteStop,
        pings: List<BusPing>,
        predictions: List<EtaPrediction>,
        alerts: List<TransitAlert>
    ): AiBrief {
        val fallbackBrief = fallback.buildBrief(route, requirement, selectedStop, pings, predictions, alerts)
        val prompt = buildBriefPrompt(route, requirement, selectedStop, pings, predictions, alerts)
        val text = generateText(prompt) ?: return fallbackBrief
        val lines = text.lines().map { it.trim() }.filter { it.isNotBlank() }
        return AiBrief(
            headline = lines.getOrNull(0)?.take(54) ?: fallbackBrief.headline,
            body = lines.drop(1).joinToString(" ").ifBlank { fallbackBrief.body }.take(170),
            confidenceLabel = fallbackBrief.confidenceLabel
        )
    }

    override suspend fun rewriteAlert(
        rawText: String,
        stop: RouteStop,
        severity: AlertSeverity
    ): String {
        val fallbackText = fallback.rewriteAlert(rawText, stop, severity)
        val prompt = """
            Rewrite this village bus alert into one short, clear sentence.
            Stop: ${stop.name}, ${stop.district}
            Severity: ${severity.label}
            Raw report: ${rawText.trim()}
            Keep it practical for rural passengers. Do not invent facts.
        """.trimIndent()
        return generateText(prompt)?.lineSequence()?.firstOrNull()?.take(160) ?: fallbackText
    }

    private suspend fun generateText(prompt: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$apiKey"
            val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json")
                connectTimeout = 8_000
                readTimeout = 12_000
                doOutput = true
            }
            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(buildPayload(prompt))
            }
            val stream = if (connection.responseCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }
            val response = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            connection.disconnect()
            if (response.isBlank()) null else extractText(response)
        }.getOrNull()
    }

    private fun buildPayload(prompt: String): String {
        val escaped = prompt
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
        return """
            {
              "contents": [
                {
                  "parts": [
                    { "text": "$escaped" }
                  ]
                }
              ],
              "generationConfig": {
                "temperature": 0.35,
                "maxOutputTokens": 120
              }
            }
        """.trimIndent()
    }

    private fun extractText(response: String): String? {
        val match = Regex("\"text\"\\s*:\\s*\"((?:\\\\.|[^\"])*)\"").find(response)
        return match?.groupValues?.getOrNull(1)
            ?.replace("\\n", "\n")
            ?.replace("\\\"", "\"")
            ?.replace("\\\\", "\\")
            ?.trim()
    }

    private fun buildBriefPrompt(
        route: RouteProfile,
        requirement: UserRequirement,
        selectedStop: RouteStop,
        pings: List<BusPing>,
        predictions: List<EtaPrediction>,
        alerts: List<TransitAlert>
    ): String {
        val selectedPrediction = predictions.firstOrNull { it.stop.id == selectedStop.id }
        val latestPing = pings.maxByOrNull { it.timestampMillis }
        val routeSummary = "${route.title}, ${route.totalKm} km, direction ${route.direction}"
        val etaSummary = selectedPrediction?.let {
            "ETA minutes: ${it.minutesFromNow ?: "passed"}, confidence: ${it.confidence}, source: ${it.source}"
        } ?: "No ETA for selected stop"
        val alertSummary = alerts.take(2).joinToString("; ") { "${it.severity.label} at ${it.title}" }
            .ifBlank { "No active alerts" }

        return """
            You are the AI mobility assistant inside Grama-Yatri, a low-data rural bus tracker.
            Route: $routeSummary
            Passenger need: ${requirement.title}, priority ${requirement.priorityLabel}
            Selected stop: ${selectedStop.name}, need: ${selectedStop.villageNeed}
            Latest ping: ${latestPing?.type?.label ?: "none"} by ${latestPing?.reporterName ?: "none"}
            $etaSummary
            Alerts: $alertSummary

            Return exactly two lines:
            Line 1: short action headline under 8 words.
            Line 2: one practical sentence under 24 words.
            Do not invent schedules, fares, or official guarantees.
        """.trimIndent()
    }
}
