package com.satarkai.app.core

import kotlin.math.exp
import kotlin.math.ln

/**
 * Pure-Kotlin TF-IDF + Multinomial Naive Bayes scam classifier.
 * Runs 100% offline with zero third-party ML dependencies.
 */
object TfIdfNaiveBayes {

    private val scamDocs = listOf(
        "urgent your sbi yono account will be blocked today update kyc immediately click link",
        "dear customer your hdfc bank kyc expired suspend account verify pan card now",
        "congratulations you won lottery prize rs 25 lakh claim fee processing upi pin",
        "receive rs 5000 cashback enter upi pin approve collect request phonepe paytm",
        "electricity bill unpaid power disconnected tonight 930 pm call officer urgently",
        "part time job telegram earn 5000 daily like youtube videos prepaid task deposit",
        "income tax refund approved click here verify bank account otp cvv immediately",
        "customs parcel held fedex courier illegal package pay penalty police digital arrest",
        "aapka khata band ho jayega turant kyc update karein link par click karein",
        "aapko cashback mila hai upi pin daalkar paise prapt karein abhi",
        "bijli connection aaj raat kat jayega turant call karein bill update",
        "kyc pending account block 2 hours verify now xyz link otp share",
        "free recharge jio airtel 3 months click link forward 5 groups claim offer",
        "aadhaar pan deactivated update immediately avoid penalty link"
    )

    private val legitDocs = listOf(
        "your sbi otp for transaction of rs 1250 at amazon is 482910 do not share otp with anyone",
        "rs 450 debited from a/c xx1234 via upi to swiggy ref 431209876543 available balance",
        "irctc pnr 2418903211 confirmed train 12420 gomti express departure lucknow",
        "your electricity bill for consumer no 884120 is generated due date 15 nov pay via official app",
        "salary of rs 42000 credited to your bank account xx9012 on 01 nov",
        "amazon order out for delivery today share delivery otp only with agent at doorstep",
        "appointment confirmed with dr sharma tomorrow at 11 am clinic lucknow",
        "aapka otp 739104 hai ise kisi ke saath share na karein bank kabhi otp nahi mangta",
        "meeting rescheduled to 4 pm in lab 2 please bring project report",
        "thank you for visiting reliance smart total paid rs 890 via upi"
    )

    private val tokenRegex = Regex("[a-z0-9\u0900-\u097F]+")

    private val vocabulary: Set<String>
    private val idf: Map<String, Double>
    private val scamWeights: Map<String, Double>
    private val legitWeights: Map<String, Double>
    private val scamDenom: Double
    private val legitDenom: Double
    private val priorScam: Double
    private val priorLegit: Double

    init {
        val allDocs = scamDocs + legitDocs
        val tokenizedScam = scamDocs.map { tokenize(it) }
        val tokenizedLegit = legitDocs.map { tokenize(it) }
        val allTokenized = tokenizedScam + tokenizedLegit

        val df = mutableMapOf<String, Int>()
        for (tokens in allTokenized) {
            for (t in tokens.toSet()) {
                df[t] = (df[t] ?: 0) + 1
            }
        }
        vocabulary = df.keys
        val nDocs = allDocs.size.toDouble()
        idf = df.mapValues { (_, count) -> ln((nDocs + 1.0) / (count + 1.0)) + 1.0 }

        val sWeights = mutableMapOf<String, Double>()
        for (tokens in tokenizedScam) {
            val tf = termFreq(tokens)
            for ((term, freq) in tf) {
                sWeights[term] = (sWeights[term] ?: 0.0) + freq * (idf[term] ?: 1.0)
            }
        }
        val lWeights = mutableMapOf<String, Double>()
        for (tokens in tokenizedLegit) {
            val tf = termFreq(tokens)
            for ((term, freq) in tf) {
                lWeights[term] = (lWeights[term] ?: 0.0) + freq * (idf[term] ?: 1.0)
            }
        }
        scamWeights = sWeights
        legitWeights = lWeights
        scamDenom = sWeights.values.sum() + vocabulary.size.toDouble()
        legitDenom = lWeights.values.sum() + vocabulary.size.toDouble()
        priorScam = ln(scamDocs.size.toDouble() / nDocs)
        priorLegit = ln(legitDocs.size.toDouble() / nDocs)
    }

    private fun tokenize(text: String): List<String> =
        tokenRegex.findAll(text.lowercase()).map { it.value }.filter { it.length >= 2 }.toList()

    private fun termFreq(tokens: List<String>): Map<String, Double> {
        if (tokens.isEmpty()) return emptyMap()
        val counts = mutableMapOf<String, Int>()
        for (t in tokens) counts[t] = (counts[t] ?: 0) + 1
        val total = tokens.size.toDouble()
        return counts.mapValues { (_, c) -> c / total }
    }

    /**
     * Returns probability in [0.0, 1.0] that [text] is a scam message.
     */
    fun predictScamProbability(text: String): Double {
        val tokens = tokenize(text)
        if (tokens.isEmpty()) return 0.0
        var logScam = priorScam
        var logLegit = priorLegit
        var matchedAny = false

        for (t in tokens) {
            if (t !in vocabulary) continue
            matchedAny = true
            val w = idf[t] ?: 1.0
            val pScam = ((scamWeights[t] ?: 0.0) + 1.0) / scamDenom
            val pLegit = ((legitWeights[t] ?: 0.0) + 1.0) / legitDenom
            logScam += w * ln(pScam)
            logLegit += w * ln(pLegit)
        }
        if (!matchedAny) return 0.15

        val maxLog = maxOf(logScam, logLegit)
        val eScam = exp(logScam - maxLog)
        val eLegit = exp(logLegit - maxLog)
        return (eScam / (eScam + eLegit)).coerceIn(0.0, 1.0)
    }
}
