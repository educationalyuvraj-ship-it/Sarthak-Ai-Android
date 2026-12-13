package com.satarkai.app.core

enum class AppLanguage { EN, HI }

enum class AppTab { SCAN, URL, BENCH, LEARN, HELPLINE }

enum class RiskLevel {
    SAFE,
    CAUTION,
    HIGH_RISK
}

data class SignalHit(
    val id: String,
    val labelEn: String,
    val labelHi: String,
    val category: String,
    val weight: Int,
    val start: Int,
    val end: Int,
    val matchedText: String
)

data class HighlightSpan(
    val start: Int,
    val end: Int
)

data class ContextualDimension(
    val titleEn: String,
    val titleHi: String,
    val statusEn: String,
    val statusHi: String,
    val severity: RiskLevel
)

data class ScanResult(
    val riskScore: Int,
    val riskLevel: RiskLevel,
    val mlProbability: Double,
    val ruleScore: Int,
    val summaryEn: String,
    val summaryHi: String,
    val simpleGuidanceEn: String,
    val simpleGuidanceHi: String,
    val hits: List<SignalHit>,
    val mergedSpans: List<HighlightSpan>,
    val dimensions: List<ContextualDimension>,
    val extractedUrls: List<String>
)

data class UrlInspectionResult(
    val rawUrl: String,
    val scheme: String,
    val host: String,
    val tld: String,
    val path: String,
    val riskScore: Int,
    val riskLevel: RiskLevel,
    val spoofedBrand: String?,
    val findingsEn: List<String>,
    val findingsHi: List<String>
)

data class BenchmarkSample(
    val id: String,
    val title: String,
    val text: String,
    val expectedScam: Boolean,
    val languageTag: String
)

data class BenchmarkItemResult(
    val sample: BenchmarkSample,
    val predictedScam: Boolean,
    val riskScore: Int,
    val passed: Boolean
)

data class BenchmarkSummary(
    val total: Int,
    val passed: Int,
    val falsePositives: Int,
    val falseNegatives: Int,
    val accuracyPercent: Double,
    val items: List<BenchmarkItemResult>
)

data class QuizQuestion(
    val id: Int,
    val questionEn: String,
    val questionHi: String,
    val optionsEn: List<String>,
    val optionsHi: List<String>,
    val correctIndex: Int,
    val explanationEn: String,
    val explanationHi: String
)

data class ScanHistoryItem(
    val id: String,
    val timestampLabel: String,
    val previewMasked: String,
    val riskScore: Int,
    val riskLevel: RiskLevel,
    val signalCount: Int
)
