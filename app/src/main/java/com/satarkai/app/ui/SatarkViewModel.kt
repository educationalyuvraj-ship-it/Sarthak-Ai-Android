package com.satarkai.app.ui

import androidx.lifecycle.ViewModel
import com.satarkai.app.core.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class SatarkUiState(
    val activeTab: AppTab = AppTab.SCAN,
    val darkTheme: Boolean = true,
    val language: AppLanguage = AppLanguage.EN,
    val simpleSafetyMode: Boolean = false,
    val scanInput: String = "",
    val scanResult: ScanResult? = null,
    val history: List<ScanHistoryItem> = emptyList(),
    val urlInput: String = "sb1-online-verify.xyz/kyc",
    val urlResult: UrlInspectionResult = UrlHomoglyphInspector.inspect("sb1-online-verify.xyz/kyc"),
    val benchmarkSummary: BenchmarkSummary = BenchmarkCorpus.runBenchmark(),
    val benchmarkFilter: String = "ALL",
    val selectedQuizAnswers: Map<Int, Int> = emptyMap(),
    val incidentChannel: String = "WhatsApp / SMS",
    val incidentAmount: String = "",
    val incidentSender: String = "",
    val incidentNotes: String = ""
)

class SatarkViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(SatarkUiState())
    val uiState: StateFlow<SatarkUiState> = _uiState.asStateFlow()

    fun selectTab(tab: AppTab) = _uiState.update { it.copy(activeTab = tab) }

    fun toggleTheme() = _uiState.update { it.copy(darkTheme = !it.darkTheme) }

    fun toggleLanguage() = _uiState.update {
        it.copy(language = if (it.language == AppLanguage.EN) AppLanguage.HI else AppLanguage.EN)
    }

    fun toggleSimpleMode() = _uiState.update { it.copy(simpleSafetyMode = !it.simpleSafetyMode) }

    fun updateScanInput(text: String) = _uiState.update { it.copy(scanInput = text) }

    fun handleSharedIncomingText(sharedText: String) {
        val trimmed = sharedText.trim()
        if (trimmed.isEmpty()) return
        val looksLikeSingleUrl = !trimmed.contains(" ") && (trimmed.startsWith("http") || trimmed.contains("."))
        if (looksLikeSingleUrl) {
            _uiState.update {
                it.copy(
                    activeTab = AppTab.URL,
                    urlInput = trimmed,
                    urlResult = UrlHomoglyphInspector.inspect(trimmed)
                )
            }
        } else {
            _uiState.update { it.copy(activeTab = AppTab.SCAN, scanInput = trimmed) }
            runScan(trimmed)
        }
    }

    fun runScan(overrideText: String? = null) {
        val text = (overrideText ?: _uiState.value.scanInput).trim()
        if (text.isEmpty()) return
        val result = ScamDetectorEngine.analyze(text)
        val timeLabel = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        // Privacy-by-default: retain masked preview only, never raw personal message
        val masked = text.take(28).replace(Regex("""\d"""), "*") + if (text.length > 28) "..." else ""
        val entry = ScanHistoryItem(
            id = UUID.randomUUID().toString(),
            timestampLabel = timeLabel,
            previewMasked = masked,
            riskScore = result.riskScore,
            riskLevel = result.riskLevel,
            signalCount = result.hits.size
        )
        _uiState.update {
            it.copy(
                scanInput = text,
                scanResult = result,
                history = (listOf(entry) + it.history).take(10)
            )
        }
    }

    fun updateUrlInput(url: String) = _uiState.update { it.copy(urlInput = url) }

    fun inspectUrl(overrideUrl: String? = null) {
        val target = (overrideUrl ?: _uiState.value.urlInput).trim()
        _uiState.update {
            it.copy(
                urlInput = target,
                urlResult = UrlHomoglyphInspector.inspect(target)
            )
        }
    }

    fun rerunBenchmark() = _uiState.update { it.copy(benchmarkSummary = BenchmarkCorpus.runBenchmark()) }

    fun setBenchmarkFilter(filter: String) = _uiState.update { it.copy(benchmarkFilter = filter) }

    fun answerQuiz(questionId: Int, optionIdx: Int) = _uiState.update {
        it.copy(selectedQuizAnswers = it.selectedQuizAnswers + (questionId to optionIdx))
    }

    fun updateIncident(channel: String? = null, amount: String? = null, sender: String? = null, notes: String? = null) {
        _uiState.update {
            it.copy(
                incidentChannel = channel ?: it.incidentChannel,
                incidentAmount = amount ?: it.incidentAmount,
                incidentSender = sender ?: it.incidentSender,
                incidentNotes = notes ?: it.incidentNotes
            )
        }
    }

    fun buildIncidentReportText(): String {
        val s = _uiState.value
        return buildString {
            appendLine("=== SATARK AI — 1930 Cybercrime Incident Worksheet ===")
            appendLine("Channel: ${s.incidentChannel}")
            appendLine("Suspect Sender / Phone / URL: ${s.incidentSender.ifBlank { "Not specified" }}")
            appendLine("Financial Loss (INR): ${s.incidentAmount.ifBlank { "0 / Attempted" }}")
            appendLine("Incident Details: ${s.incidentNotes.ifBlank { "Suspicious scam attempt" }}")
            s.scanResult?.let {
                appendLine("SATARK AI Risk Score: ${it.riskScore}/100 (${it.riskLevel})")
            }
            appendLine("Official Escalation: Call 1930 or file at https://www.cybercrime.gov.in")
        }
    }
}
