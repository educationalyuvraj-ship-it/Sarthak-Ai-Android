package com.satarkai.app.core

import kotlin.math.roundToInt

/**
 * Hybrid SATARK AI detection engine combining:
 * 1) Pure-Kotlin TF-IDF + Naive Bayes probabilistic signal
 * 2) Deterministic multilingual EN/HI/Hinglish regex rules
 * 3) Zero-visit URL & homoglyph inspection
 * 4) Six-dimension contextual risk advisor
 */
object ScamDetectorEngine {

    private data class RuleSpec(
        val id: String,
        val labelEn: String,
        val labelHi: String,
        val category: String,
        val weight: Int,
        val regex: Regex
    )

    private val rules = listOf(
        RuleSpec(
            id = "urgency_block",
            labelEn = "Account suspension / urgency threat",
            labelHi = "खाता बंद होने की धमकी / जल्दबाजी",
            category = "urgency",
            weight = 28,
            regex = Regex(
                "(?i)(account\s+(will\s+be\s+)?(blocked|suspended|deactivated|frozen)|within\s+\d+\s*(hours?|hrs?|mins?)|disconnect(ed)?\s+tonight|aaj\s+raat\s+kat\s+jayega|khata\s+band\s+ho\s+jayega|turant\s+update|immediately|digital\s+arrest)"
            )
        ),
        RuleSpec(
            id = "kyc_lure",
            labelEn = "Fake KYC / PAN / Aadhaar verification lure",
            labelHi = "नकली KYC / PAN / आधार अपडेट झांसा",
            category = "impersonation",
            weight = 26,
            regex = Regex("(?i)(update\s+(your\s+)?kyc|kyc\s+(expired|pending|suspended|update)|pan\s+card\s+update|aadhaar\s+deactivated|kyc\s+update\s+karein)")
        ),
        RuleSpec(
            id = "upi_collect_trap",
            labelEn = "UPI PIN / collect-request cashback trap",
            labelHi = "UPI PIN डालकर पैसे पाने का झांसा",
            category = "financial",
            weight = 34,
            regex = Regex("(?i)((enter|share|daalkar)\s+(your\s+)?upi\s*pin|approve\s+collect\s+request|receive\s+.*cashback|cashback\s+.*upi\s*pin|paise\s+prapt\s+karein)")
        ),
        RuleSpec(
            id = "credential_harvest",
            labelEn = "OTP / CVV / password harvesting request",
            labelHi = "OTP / CVV या पासवर्ड मांगने का प्रयास",
            category = "financial",
            weight = 32,
            regex = Regex("(?i)(share\s+(your\s+)?(otp|cvv|pin|password)|verify\s+.*(otp|cvv)|send\s+otp|otp\s+batayein)")
        ),
        RuleSpec(
            id = "lottery_job_lure",
            labelEn = "Lottery prize / prepaid Telegram task lure",
            labelHi = "लॉटरी इनाम या टेलीग्राम पार्ट-टाइम जॉब झांसा",
            category = "financial",
            weight = 30,
            regex = Regex("(?i)(won\s+(a\s+)?(lottery|prize|jackpot)|processing\s+fee|earn\s+\d+\s*(daily|per\s+day)|telegram\s+.*task|prepaid\s+task|free\s+recharge\s+.*forward)")
        ),
        RuleSpec(
            id = "govt_police_fear",
            labelEn = "Impersonated police / customs / tax threat",
            labelHi = "नकली पुलिस / कस्टम / टैक्स धमकी",
            category = "impersonation",
            weight = 30,
            regex = Regex("(?i)(customs\s+parcel\s+held|illegal\s+package|pay\s+penalty|cbi\s+officer|trai\s+disconnect|income\s+tax\s+refund\s+approved)")
        )
    )

    private val safeOtpGuardRegex = Regex("(?i)(do\s+not\s+share\s+(this\s+)?otp|never\s+asks?\s+for\s+otp|otp\s+kisi\s+ke\s+saath\s+share\s+na\s+karein|available\s+balance|pnr\s+\d+)")

    fun analyze(text: String): ScanResult {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) {
            return ScanResult(
                riskScore = 0,
                riskLevel = RiskLevel.SAFE,
                mlProbability = 0.0,
                ruleScore = 0,
                summaryEn = "Paste a suspicious SMS, WhatsApp forward, or email to begin.",
                summaryHi = "जांच शुरू करने के लिए कोई संदिग्ध SMS, WhatsApp संदेश या ईमेल पेस्ट करें।",
                simpleGuidanceEn = "No message entered yet.",
                simpleGuidanceHi = "अभी कोई संदेश दर्ज नहीं किया गया है।",
                hits = emptyList(),
                mergedSpans = emptyList(),
                dimensions = emptyList(),
                extractedUrls = emptyList()
            )
        }

        val hits = mutableListOf<SignalHit>()
        for (rule in rules) {
            val match = rule.regex.find(cleaned)
            if (match != null) {
                hits += SignalHit(
                    id = rule.id,
                    labelEn = rule.labelEn,
                    labelHi = rule.labelHi,
                    category = rule.category,
                    weight = rule.weight,
                    start = match.range.first,
                    end = match.range.last + 1,
                    matchedText = match.value
                )
            }
        }

        val urls = UrlHomoglyphInspector.extractUrls(cleaned)
        val urlResults = urls.map { UrlHomoglyphInspector.inspect(it) }
        val maxUrlRisk = urlResults.maxOfOrNull { it.riskScore } ?: 0

        if (maxUrlRisk >= 25) {
            val worstUrl = urlResults.maxBy { it.riskScore }
            val idx = cleaned.indexOf(worstUrl.rawUrl).coerceAtLeast(0)
            hits += SignalHit(
                id = "suspicious_url",
                labelEn = "Suspicious / lookalike URL detected (${worstUrl.host})",
                labelHi = "संदिग्ध या नकली लिंक पाया गया (${worstUrl.host})",
                category = "link",
                weight = (maxUrlRisk * 0.6).roundToInt(),
                start = idx,
                end = (idx + worstUrl.rawUrl.length).coerceAtMost(cleaned.length),
                matchedText = worstUrl.rawUrl
            )
        }

        val rawRuleScore = hits.sumOf { it.weight }.coerceAtMost(95)
        val mlProb = TfIdfNaiveBayes.predictScamProbability(cleaned)
        val mlScore = (mlProb * 100.0).roundToInt()

        val hasLegitGuard = safeOtpGuardRegex.containsMatchIn(cleaned) && maxUrlRisk < 25 && hits.isEmpty()

        val combined = when {
            hasLegitGuard -> (mlScore * 0.25).roundToInt().coerceAtMost(18)
            hits.isNotEmpty() -> (rawRuleScore * 0.72 + mlScore * 0.28).roundToInt().coerceIn(0, 100)
            else -> (mlScore * 0.60).roundToInt().coerceIn(0, 100)
        }

        val finalScore = if (maxUrlRisk >= 55) maxOf(combined, 78) else combined
        val riskLevel = when {
            finalScore >= 55 -> RiskLevel.HIGH_RISK
            finalScore >= 28 -> RiskLevel.CAUTION
            else -> RiskLevel.SAFE
        }

        val mergedSpans = mergeIntervals(hits.map { HighlightSpan(it.start, it.end) })
        val dimensions = buildSixDimensions(hits, maxUrlRisk, riskLevel)

        val (summaryEn, summaryHi, simpleEn, simpleHi) = when (riskLevel) {
            RiskLevel.HIGH_RISK -> Quad(
                "High-confidence scam indicators detected (${hits.size} trigger signals, ML ${(mlProb * 100).roundToInt()}%). Do not click links or share OTP/UPI PIN.",
                "उच्च जोखिम वाले घोटाले के संकेत मिले (${hits.size} संकेत, ML ${(mlProb * 100).roundToInt()}%)। किसी लिंक पर क्लिक न करें और OTP/UPI PIN साझा न करें।",
                "STOP: This looks like a scam. Do not tap any link, do not pay, and block the sender.",
                "रुकें: यह धोखाधड़ी लगता है। किसी लिंक को न छुएं, पैसे न भेजें और भेजने वाले को ब्लॉक करें।"
            )
            RiskLevel.CAUTION -> Quad(
                "Moderate caution advised. Verify directly through the official bank app or helpline before acting.",
                "सावधानी आवश्यक है। कोई भी कदम उठाने से पहले आधिकारिक बैंक ऐप या हेल्पलाइन से पुष्टि करें।",
                "WAIT: Check with your bank's official app before replying or clicking.",
                "प्रतीक्षा करें: उत्तर देने से पहले अपने बैंक के आधिकारिक ऐप में जांचें।"
            )
            RiskLevel.SAFE -> Quad(
                "No high-risk scam patterns or spoofed URLs detected. Always keep OTPs and UPI PINs private.",
                "कोई उच्च-जोखिम वाला घोटाला या नकली लिंक नहीं मिला। फिर भी अपना OTP और UPI PIN हमेशा गोपनीय रखें।",
                "LOOKS SAFE: No scam traps found, but never share OTP or PIN with anyone.",
                "सुरक्षित लगता है: कोई घोटाला संकेत नहीं मिला, लेकिन OTP या PIN कभी साझा न करें।"
            )
        }

        return ScanResult(
            riskScore = finalScore,
            riskLevel = riskLevel,
            mlProbability = mlProb,
            ruleScore = rawRuleScore,
            summaryEn = summaryEn,
            summaryHi = summaryHi,
            simpleGuidanceEn = simpleEn,
            simpleGuidanceHi = simpleHi,
            hits = hits,
            mergedSpans = mergedSpans,
            dimensions = dimensions,
            extractedUrls = urls
        )
    }

    private fun mergeIntervals(spans: List<HighlightSpan>): List<HighlightSpan> {
        if (spans.isEmpty()) return emptyList()
        val sorted = spans.filter { it.end > it.start }.sortedBy { it.start }
        if (sorted.isEmpty()) return emptyList()
        val out = mutableListOf(sorted.first())
        for (i in 1 until sorted.size) {
            val cur = sorted[i]
            val prev = out.last()
            if (cur.start <= prev.end) {
                out[out.lastIndex] = HighlightSpan(prev.start, maxOf(prev.end, cur.end))
            } else {
                out += cur
            }
        }
        return out
    }

    private fun buildSixDimensions(
        hits: List<SignalHit>,
        maxUrlRisk: Int,
        overall: RiskLevel
    ): List<ContextualDimension> {
        val hasUrgency = hits.any { it.category == "urgency" }
        val hasFinancial = hits.any { it.category == "financial" }
        val hasImpersonation = hits.any { it.category == "impersonation" }
        val hasLinkRisk = maxUrlRisk >= 25

        return listOf(
            ContextualDimension(
                "Urgency Pressure", "जल्दबाजी का दबाव",
                if (hasUrgency) "High fear/deadline pressure" else "No artificial deadline",
                if (hasUrgency) "तुरंत कार्रवाई का डर दिखाया गया" else "कोई कृत्रिम समय-सीमा नहीं",
                if (hasUrgency) RiskLevel.HIGH_RISK else RiskLevel.SAFE
            ),
            ContextualDimension(
                "Financial / Credential Ask", "पैसे / OTP / PIN की मांग",
                if (hasFinancial) "Requests PIN, OTP, or fee" else "No credential demand",
                if (hasFinancial) "PIN, OTP या शुल्क की मांग" else "कोई गोपनीय जानकारी नहीं मांगी गई",
                if (hasFinancial) RiskLevel.HIGH_RISK else RiskLevel.SAFE
            ),
            ContextualDimension(
                "Brand / Govt Impersonation", "ब्रांड / सरकारी नकल",
                if (hasImpersonation) "Impersonates bank/KYC/authority" else "No impersonation lure",
                if (hasImpersonation) "बैंक, KYC या अधिकारी की नकल" else "कोई नकली पहचान नहीं मिली",
                if (hasImpersonation) RiskLevel.HIGH_RISK else RiskLevel.SAFE
            ),
            ContextualDimension(
                "Zero-Visit Link Risk", "लिंक सुरक्षा जांच",
                if (hasLinkRisk) "Suspicious / lookalike domain" else "No risky link detected",
                if (hasLinkRisk) "संदिग्ध या नकली डोमेन लिंक" else "कोई खतरनाक लिंक नहीं मिला",
                if (maxUrlRisk >= 55) RiskLevel.HIGH_RISK else if (hasLinkRisk) RiskLevel.CAUTION else RiskLevel.SAFE
            ),
            ContextualDimension(
                "Verification Channel", "सत्यापन का माध्यम",
                if (overall == RiskLevel.SAFE) "Standard notification tone" else "Verify only via official app",
                if (overall == RiskLevel.SAFE) "सामान्य सूचना शैली" else "केवल आधिकारिक ऐप से जांचें",
                if (overall == RiskLevel.SAFE) RiskLevel.SAFE else RiskLevel.CAUTION
            ),
            ContextualDimension(
                "Recommended Action", "सुझाया गया कदम",
                if (overall == RiskLevel.HIGH_RISK) "Block & report on 1930" else "Proceed with normal care",
                if (overall == RiskLevel.HIGH_RISK) "ब्लॉक करें और 1930 पर रिपोर्ट करें" else "सामान्य सावधानी बरतें",
                overall
            )
        )
    }

    private data class Quad(val a: String, val b: String, val c: String, val d: String)
}
