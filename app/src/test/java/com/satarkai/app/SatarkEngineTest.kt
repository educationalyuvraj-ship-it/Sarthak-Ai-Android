package com.satarkai.app

import com.satarkai.app.core.*
import org.junit.Assert.*
import org.junit.Test

class SatarkEngineTest {

    @Test
    fun benchmarkAll19SamplesZeroFalsePositivesOrNegatives() {
        val summary = BenchmarkCorpus.runBenchmark()
        assertEquals(19, summary.total)
        assertEquals("Expected 0 false positives", 0, summary.falsePositives)
        assertEquals("Expected 0 false negatives", 0, summary.falseNegatives)
        assertEquals(19, summary.passed)
        assertEquals(100.0, summary.accuracyPercent, 0.01)
    }

    @Test
    fun urlInspectorFlagsHomoglyphAndAllowsOfficialSbi() {
        val spoof = UrlHomoglyphInspector.inspect("https://sb1-online-verify.xyz/kyc")
        assertEquals(RiskLevel.HIGH_RISK, spoof.riskLevel)
        assertEquals("SBI", spoof.spoofedBrand)

        val official = UrlHomoglyphInspector.inspect("https://onlinesbi.sbi")
        assertEquals(RiskLevel.SAFE, official.riskLevel)
        assertNull(official.spoofedBrand)
    }

    @Test
    fun hybridDetectorDistinguishesScamFromLegitOtp() {
        val scam = ScamDetectorEngine.analyze(
            "URGENT: Your SBI account will be blocked within 2 hours. Update KYC at sb1-online-verify.xyz"
        )
        assertEquals(RiskLevel.HIGH_RISK, scam.riskLevel)
        assertTrue(scam.hits.isNotEmpty())
        assertEquals(6, scam.dimensions.size)

        val legit = ScamDetectorEngine.analyze(
            "Your SBI OTP for transaction of Rs 1,250 is 482910. Do not share this OTP with anyone."
        )
        assertEquals(RiskLevel.SAFE, legit.riskLevel)
    }
}
