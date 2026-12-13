package com.satarkai.app.core

/**
 * Zero-visit URL & Unicode UTS #39 homoglyph lookalike inspector.
 * Never performs any network request to the target URL.
 */
object UrlHomoglyphInspector {

    private val protectedBrands = mapOf(
        "sbi" to setOf("sbi.co.in", "onlinesbi.sbi", "onlinesbi.com"),
        "hdfc" to setOf("hdfcbank.com"),
        "icici" to setOf("icicibank.com"),
        "axis" to setOf("axisbank.com"),
        "paytm" to setOf("paytm.com"),
        "phonepe" to setOf("phonepe.com"),
        "gpay" to setOf("pay.google.com"),
        "npci" to setOf("npci.org.in"),
        "uidai" to setOf("uidai.gov.in"),
        "incometax" to setOf("incometax.gov.in"),
        "epfo" to setOf("epfindia.gov.in"),
        "irctc" to setOf("irctc.co.in"),
        "cybercrime" to setOf("cybercrime.gov.in")
    )

    private val riskyTlds = setOf(
        "xyz", "top", "click", "tk", "ml", "ga", "cf", "gq", "buzz", "loan", "work", "vip", "live", "site"
    )

    private val shorteners = setOf(
        "bit.ly", "tinyurl.com", "t.co", "rb.gy", "cutt.ly", "shorturl.at", "is.gd"
    )

    private val suspiciousPathTokens = listOf(
        "kyc", "verify", "update", "unblock", "refund", "claim", "reward", "login", "otp", "pan", "upi"
    )

    private val confusableMap = mapOf(
        '0' to 'o', '1' to 'i', '3' to 'e', '4' to 'a', '5' to 's', '7' to 't', '@' to 'a',
        // Cyrillic homoglyphs (UTS #39)
        'а' to 'a', 'е' to 'e', 'о' to 'o', 'р' to 'p',
        'с' to 'c', 'у' to 'y', 'х' to 'x', 'і' to 'i'
    )

    private val ipHostRegex = Regex("""^\d{1,3}(\.\d{1,3}){3}$""")
    private val urlExtractRegex = Regex("""(https?://[^\s]+|(?:www\.)?[a-zA-Z0-9-]+\.[a-zA-Z]{2,}(?:/[^\s]*)?)""")

    fun extractUrls(text: String): List<String> =
        urlExtractRegex.findAll(text).map { it.value.trimEnd('.', ',', ')', ']') }.distinct().toList()

    fun inspect(input: String): UrlInspectionResult {
        val raw = input.trim()
        if (raw.isEmpty()) {
            return UrlInspectionResult(
                rawUrl = "",
                scheme = "-",
                host = "-",
                tld = "-",
                path = "/",
                riskScore = 0,
                riskLevel = RiskLevel.SAFE,
                spoofedBrand = null,
                findingsEn = listOf("Enter a URL to inspect statically without visiting it."),
                findingsHi = listOf("बिना खोले जांचने के लिए कोई URL दर्ज करें।")
            )
        }

        val normalizedInput = if (raw.startsWith("http://", ignoreCase = true) ||
            raw.startsWith("https://", ignoreCase = true)
        ) raw else "https://$raw"

        val scheme = normalizedInput.substringBefore("://").lowercase()
        val afterScheme = normalizedInput.substringAfter("://")
        val hostPort = afterScheme.substringBefore("/").substringBefore("?").lowercase()
        val host = hostPort.substringBefore(":").substringAfter("@")
        val path = "/" + afterScheme.substringAfter("/", "")
        val tld = host.substringAfterLast(".", "")

        var score = 0
        var spoofedBrand: String? = null
        val findingsEn = mutableListOf<String>()
        val findingsHi = mutableListOf<String>()

        if (afterScheme.substringBefore("/").contains("@")) {
            score += 35
            findingsEn += "Contains '@' authority trick used to disguise the real destination host."
            findingsHi += "URL में '@' का उपयोग असली वेबसाइट छिपाने के लिए किया गया है।"
        }

        if (raw.startsWith("http://", ignoreCase = true)) {
            score += 15
            findingsEn += "Uses unencrypted HTTP instead of HTTPS."
            findingsHi += "यह सुरक्षित HTTPS के बजाय असुरक्षित HTTP का उपयोग करता है।"
        }

        if (ipHostRegex.matches(host)) {
            score += 40
            findingsEn += "Uses a raw IP address instead of a registered domain name."
            findingsHi += "असली डोमेन के बजाय सीधे IP एड्रेस का उपयोग किया गया है।"
        }

        if (host.contains("xn--") || host.any { it.code > 127 }) {
            score += 35
            findingsEn += "Contains Punycode or non-ASCII characters (Unicode homoglyph spoofing risk)."
            findingsHi += "इसमें नकली दिखने वाले यूनिकोड/प्यूनीकोड अक्षर (होमोग्लिफ खतरा) हैं।"
        }

        if (host in shorteners) {
            score += 25
            findingsEn += "URL shortener hides the true final destination."
            findingsHi += "यह शॉर्ट लिंक असली वेबसाइट का पता छिपाता है।"
        }

        if (tld in riskyTlds) {
            score += 25
            findingsEn += "High-risk top-level domain (.$tld) frequently abused in phishing campaigns."
            findingsHi += "संदिग्ध डोमेन एक्सटेंशन (.$tld) जो अक्सर फिशिंग में उपयोग होता है।"
        }

        // Homoglyph / leetspeak skeleton normalization
        val skeleton = host.map { confusableMap[it] ?: it }.joinToString("")
        val hasDigitSubstitution = host.any { it in setOf('0', '1', '3', '4', '5', '7') }

        for ((brand, officialDomains) in protectedBrands) {
            val isOfficial = officialDomains.any { host == it || host.endsWith(".$it") }
            if (isOfficial) {
                findingsEn += "Matches official verified domain for ${brand.uppercase()}."
                findingsHi += "${brand.uppercase()} के आधिकारिक डोमेन से मेल खाता है।"
                return UrlInspectionResult(
                    rawUrl = raw,
                    scheme = scheme,
                    host = host,
                    tld = tld,
                    path = path,
                    riskScore = 0,
                    riskLevel = RiskLevel.SAFE,
                    spoofedBrand = null,
                    findingsEn = findingsEn,
                    findingsHi = findingsHi
                )
            }
            if (skeleton.contains(brand)) {
                spoofedBrand = brand.uppercase()
                score += if (hasDigitSubstitution && !host.contains(brand)) 48 else 38
                findingsEn += if (hasDigitSubstitution && !host.contains(brand)) {
                    "Digit-substitution homoglyph impersonating ${brand.uppercase()} (e.g., '1'/'0' trick)."
                } else {
                    "Impersonates Indian brand ${brand.uppercase()} on an unofficial domain ($host)."
                }
                findingsHi += "अनधिकृत डोमेन ($host) पर ${brand.uppercase()} की नकल (ब्रांड स्पूफिंग) पाई गई।"
                break
            }
        }

        val combined = "$host$path".lowercase()
        val matchedTokens = suspiciousPathTokens.filter { combined.contains(it) }
        if (matchedTokens.isNotEmpty()) {
            score += (matchedTokens.size * 10).coerceAtMost(25)
            findingsEn += "Contains phishing keywords in domain/path: ${matchedTokens.joinToString(", ")}."
            findingsHi += "लिंक में संदिग्ध शब्द मिले: ${matchedTokens.joinToString(", ")}।"
        }

        val finalScore = score.coerceIn(0, 100)
        val level = when {
            finalScore >= 55 -> RiskLevel.HIGH_RISK
            finalScore >= 25 -> RiskLevel.CAUTION
            else -> RiskLevel.SAFE
        }

        if (findingsEn.isEmpty()) {
            findingsEn += "No known homoglyph, brand-impersonation, or high-risk TLD indicators detected."
            findingsHi += "कोई ज्ञात होमोग्लिफ, ब्रांड नकल या संदिग्ध डोमेन संकेत नहीं मिला।"
        }

        return UrlInspectionResult(
            rawUrl = raw,
            scheme = scheme,
            host = host,
            tld = tld,
            path = path,
            riskScore = finalScore,
            riskLevel = level,
            spoofedBrand = spoofedBrand,
            findingsEn = findingsEn,
            findingsHi = findingsHi
        )
    }
}
