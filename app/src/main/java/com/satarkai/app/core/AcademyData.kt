package com.satarkai.app.core

object AcademyData {
    val questions: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = 1,
            questionEn = "Someone sends a UPI link saying 'Enter your UPI PIN to receive Rs 5,000 cashback.' What should you do?",
            questionHi = "कोई UPI लिंक भेजकर कहता है '₹5,000 कैशबैक पाने के लिए UPI PIN डालें।' आपको क्या करना चाहिए?",
            optionsEn = listOf(
                "Enter PIN quickly before the offer expires",
                "Decline immediately — UPI PIN is NEVER needed to receive money",
                "Share OTP instead of UPI PIN"
            ),
            optionsHi = listOf(
                "ऑफर खत्म होने से पहले तुरंत PIN डालें",
                "तुरंत मना करें — पैसे प्राप्त करने के लिए कभी UPI PIN नहीं लगता",
                "UPI PIN के बजाय OTP साझा करें"
            ),
            correctIndex = 1,
            explanationEn = "UPI PIN is only required to SEND money out of your account, never to receive funds.",
            explanationHi = "UPI PIN केवल पैसे भेजने के लिए होता है, पैसे प्राप्त करने के लिए कभी नहीं।"
        ),
        QuizQuestion(
            id = 2,
            questionEn = "Which URL is a homoglyph / lookalike spoofing attempt targeting State Bank of India?",
            questionHi = "इनमें से कौन-सा URL स्टेट बैंक ऑफ इंडिया (SBI) की नकल (होमोग्लिफ) है?",
            optionsEn = listOf(
                "https://onlinesbi.sbi",
                "https://sb1-online-verify.xyz/kyc",
                "https://sbi.co.in"
            ),
            optionsHi = listOf(
                "https://onlinesbi.sbi",
                "https://sb1-online-verify.xyz/kyc",
                "https://sbi.co.in"
            ),
            correctIndex = 1,
            explanationEn = "'sb1' replaces the letter 'i' with the digit '1' on an unofficial .xyz domain.",
            explanationHi = "'sb1' में अक्षर 'i' की जगह अंक '1' और अनधिकृत .xyz डोमेन का उपयोग किया गया है।"
        ),
        QuizQuestion(
            id = 3,
            questionEn = "What is India's official toll-free National Cyber Crime Helpline number for financial fraud?",
            questionHi = "वित्तीय साइबर धोखाधड़ी के लिए भारत का आधिकारिक टोल-फ्री हेल्पलाइन नंबर क्या है?",
            optionsEn = listOf("1930", "1800-000-000", "1098"),
            optionsHi = listOf("1930", "1800-000-000", "1098"),
            correctIndex = 0,
            explanationEn = "Dial 1930 immediately or report online at cybercrime.gov.in to freeze fraudulent transfers.",
            explanationHi = "धोखाधड़ी की राशि फ्रीज करने के लिए तुरंत 1930 डायल करें या cybercrime.gov.in पर रिपोर्ट करें।"
        ),
        QuizQuestion(
            id = 4,
            questionEn = "A caller claims to be a Customs/CBI officer putting you under 'Digital Arrest' on video call. Is this real?",
            questionHi = "वीडियो कॉल पर कोई खुद को कस्टम/CBI अधिकारी बताकर 'डिजिटल अरेस्ट' की धमकी देता है। क्या यह असली है?",
            optionsEn = listOf(
                "Yes, transfer money to verify innocence",
                "No — Indian law enforcement never conducts 'Digital Arrest' or demands money on video calls",
                "Only if they wear a uniform on camera"
            ),
            optionsHi = listOf(
                "हाँ, बेगुनाही साबित करने के लिए पैसे भेजें",
                "नहीं — भारतीय पुलिस कभी वीडियो कॉल पर 'डिजिटल अरेस्ट' नहीं करती और न पैसे मांगती है",
                "केवल तब जब वे वर्दी में हों"
            ),
            correctIndex = 1,
            explanationEn = "'Digital Arrest' is a well-known impersonation scam. Hang up immediately and report on 1930.",
            explanationHi = "'डिजिटल अरेस्ट' एक साइबर घोटाला है। तुरंत कॉल काटें और 1930 पर रिपोर्ट करें।"
        )
    )
}
