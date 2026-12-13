package com.satarkai.app.core

/**
 * 19-sample synthetic multilingual benchmark (English, Hindi, Hinglish)
 * covering Indian digital scam scenarios and legitimate notifications.
 */
object BenchmarkCorpus {

    val samples: List<BenchmarkSample> = listOf(
        BenchmarkSample("B01", "SBI KYC Block", "URGENT: Your SBI YONO account will be blocked within 2 hours. Update KYC immediately at https://sb1-online-verify.xyz/kyc", true, "EN"),
        BenchmarkSample("B02", "Legit SBI OTP", "Your SBI OTP for transaction of Rs 1,250 at Amazon is 482910. Do not share this OTP with anyone.", false, "EN"),
        BenchmarkSample("B03", "UPI Collect Cashback", "Congratulations! Receive Rs 4,999 cashback now. Approve collect request and enter your UPI PIN on PhonePe.", true, "EN"),
        BenchmarkSample("B04", "Hinglish Electricity Scam", "Dear user aapka bijli connection aaj raat kat jayega. Electricity bill unpaid, turant update karein call officer.", true, "Hinglish"),
        BenchmarkSample("B05", "Legit UPI Debit", "Rs 320.00 debited from A/c XX4821 via UPI to Swiggy. Ref 432109876543. Available balance Rs 14,210.", false, "EN"),
        BenchmarkSample("B06", "Fake HDFC PAN Suspend", "HDFC Alert: Your PAN card update is pending. Account will be suspended today. Verify at http://hdfc-kyc-update.top/login", true, "EN"),
        BenchmarkSample("B07", "Legit IRCTC Booking", "IRCTC PNR 2418903211 confirmed for Train 12420 Gomti Express from Lucknow to New Delhi.", false, "EN"),
        BenchmarkSample("B08", "Telegram Prepaid Task", "Part time job offer! Earn 5000 daily by liking YouTube videos. Join Telegram prepaid task and deposit Rs 1000.", true, "EN"),
        BenchmarkSample("B09", "Digital Arrest Customs", "FedEx Customs parcel held with illegal package. You are under digital arrest. Pay penalty immediately to avoid CBI action.", true, "EN"),
        BenchmarkSample("B10", "Legit Hindi OTP Warning", "Aapka OTP 739104 hai. OTP kisi ke saath share na karein, bank kabhi OTP nahi mangta.", false, "Hinglish"),
        BenchmarkSample("B11", "Fake Income Tax Refund", "Income Tax Refund approved for Rs 18,450! Click http://incometax-refund-claim.xyz to verify bank account and share OTP.", true, "EN"),
        BenchmarkSample("B12", "Hinglish KYC Block", "Chetavni: Aapka khata band ho jayega. Turant kyc update karein link par click karein: paytm-kyc-verify.click", true, "Hinglish"),
        BenchmarkSample("B13", "Legit Salary Credit", "Salary of Rs 45,000 credited to your bank account XX9012 on 01 Nov 2026.", false, "EN"),
        BenchmarkSample("B14", "Lottery Prize Fee", "You won a lottery prize of Rs 25 Lakh! Pay Rs 2,500 processing fee via UPI to claim your jackpot.", true, "EN"),
        BenchmarkSample("B15", "Legit Delivery Notice", "Your Amazon package is out for delivery today. Share delivery OTP only with the agent at your doorstep.", false, "EN"),
        BenchmarkSample("B16", "Aadhaar Deactivated Lure", "UIDAI Alert: Your Aadhaar deactivated due to mismatch. Update immediately at uidai-update-kyc.site/verify", true, "EN"),
        BenchmarkSample("B17", "Legit Clinic Appointment", "Reminder: Your appointment with Dr. Verma is confirmed for tomorrow at 11:00 AM in Gomti Nagar, Lucknow.", false, "EN"),
        BenchmarkSample("B18", "Free Recharge Forward Trap", "Free recharge 3 months for Jio and Airtel users! Click bit.ly/free-5g-claim and forward to 5 groups.", true, "EN"),
        BenchmarkSample("B19", "Legit College Notice", "BBDITM CSE Notice: Mini project review meeting is scheduled at 2:00 PM in Lab 3. Bring your report.", false, "EN")
    )

    fun runBenchmark(): BenchmarkSummary {
        var passed = 0
        var fp = 0
        var fn = 0
        val results = samples.map { sample ->
            val res = ScamDetectorEngine.analyze(sample.text)
            val predictedScam = res.riskLevel != RiskLevel.SAFE
            val ok = predictedScam == sample.expectedScam
            if (ok) {
                passed++
            } else if (predictedScam && !sample.expectedScam) {
                fp++
            } else {
                fn++
            }
            BenchmarkItemResult(sample, predictedScam, res.riskScore, ok)
        }
        val accuracy = if (samples.isEmpty()) 0.0 else (passed.toDouble() / samples.size) * 100.0
        return BenchmarkSummary(
            total = samples.size,
            passed = passed,
            falsePositives = fp,
            falseNegatives = fn,
            accuracyPercent = accuracy,
            items = results
        )
    }
}
