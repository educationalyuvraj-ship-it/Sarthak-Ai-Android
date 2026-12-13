package com.satarkai.app.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.satarkai.app.core.*

@Composable
fun ScanScreen(
    state: SatarkUiState,
    onInputChange: (String) -> Unit,
    onScan: (String?) -> Unit,
    onSpeak: (String) -> Unit
) {
    val hi = state.language == AppLanguage.HI
    val quickSamples = listOf(
        "SBI KYC Block" to "URGENT: Your SBI YONO account will be blocked within 2 hours. Update KYC immediately at https://sb1-online-verify.xyz/kyc",
        "UPI Collect Trap" to "Congratulations! Receive Rs 4,999 cashback now. Approve collect request and enter your UPI PIN on PhonePe.",
        "Legit SBI OTP" to "Your SBI OTP for transaction of Rs 1,250 at Amazon is 482910. Do not share this OTP with anyone.",
        "Hinglish Bijli" to "Aapka bijli connection aaj raat kat jayega. Bill unpaid, turant update karein call officer."
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            if (state.simpleSafetyMode) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = IndigoAccent.copy(alpha = 0.16f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (hi) "सरल सुरक्षा मोड सक्रिय: आसान भाषा में मार्गदर्शन" else "Simple Safety Mode Active: Plain-language guidance enabled",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickSamples.forEach { (title, sampleText) ->
                    AssistChip(
                        onClick = { onScan(sampleText) },
                        label = { Text(title, fontSize = 12.sp) }
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = state.scanInput,
                onValueChange = onInputChange,
                label = {
                    Text(if (hi) "संदिग्ध SMS / WhatsApp संदेश पेस्ट करें" else "Paste suspicious SMS, WhatsApp, or email")
                },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = { onScan(null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Radar, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (hi) "संदेश की जांच करें" else "Analyze Message Offline",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        state.scanResult?.let { res ->
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularThreatGauge(res.riskScore, res.riskLevel, state.language)
                        Spacer(Modifier.height(8.dp))
                        val guidanceText = when {
                            state.simpleSafetyMode && hi -> res.simpleGuidanceHi
                            state.simpleSafetyMode -> res.simpleGuidanceEn
                            hi -> res.summaryHi
                            else -> res.summaryEn
                        }
                        Text(
                            text = guidanceText,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { onSpeak(guidanceText) },
                            shape = RoundedCornerShape(50)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Read Aloud")
                            Spacer(Modifier.width(6.dp))
                            Text(if (hi) "सुनें (आवाज़ में पढ़ें)" else "Read Aloud (Voice)")
                        }
                    }
                }
            }

            if (!state.simpleSafetyMode && res.dimensions.isNotEmpty()) {
                item {
                    Text(
                        text = if (hi) "6-आयामी सुरक्षा विश्लेषण" else "6-Dimension Contextual Matrix",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                items(res.dimensions) { dim ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (hi) dim.titleHi else dim.titleEn,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = if (hi) dim.statusHi else dim.statusEn,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(riskColor(dim.severity))
                            )
                        }
                    }
                }
            }
        }

        if (state.history.isNotEmpty()) {
            item {
                Text(
                    text = if (hi) "सत्र इतिहास (गोपनीयता-सुरक्षित)" else "Session History (Masked)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
            items(state.history) { h ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${h.timestampLabel}  ${h.previewMasked}", fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Text(
                            text = "${h.riskScore}/100",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = riskColor(h.riskLevel)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun UrlInspectorScreen(
    state: SatarkUiState,
    onUrlChange: (String) -> Unit,
    onInspect: (String?) -> Unit
) {
    val hi = state.language == AppLanguage.HI
    val samples = listOf("sb1-online-verify.xyz/kyc", "https://onlinesbi.sbi", "paytm-kyc-update.top")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = if (hi) "जीरो-विजिट URL और होमोग्लिफ जांचकर्ता" else "Zero-Visit URL & Homoglyph Inspector",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                samples.forEach { sample ->
                    AssistChip(onClick = { onInspect(sample) }, label = { Text(sample, fontSize = 11.sp) })
                }
            }
        }

        item {
            OutlinedTextField(
                value = state.urlInput,
                onValueChange = onUrlChange,
                label = { Text(if (hi) "URL दर्ज करें (खोला नहीं जाएगा)" else "Enter URL (inspected locally, never visited)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { onInspect(null) },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Link, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (hi) "लिंक की जांच करें" else "Inspect URL Safely", fontWeight = FontWeight.Bold)
            }
        }

        item {
            val res = state.urlResult
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (hi) "जोखिम स्कोर: ${res.riskScore}/100" else "URL Risk Score: ${res.riskScore}/100",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = riskColor(res.riskLevel)
                        )
                        res.spoofedBrand?.let {
                            Surface(color = DangerRed.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp)) {
                                Text("SPOOF: $it", color = DangerRed, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                        }
                    }
                    Text("Scheme: ${res.scheme}   |   Host: ${res.host}   |   TLD: .${res.tld}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    val findings = if (hi) res.findingsHi else res.findingsEn
                    findings.forEach { line ->
                        Text("• $line", fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun BenchmarkScreen(
    state: SatarkUiState,
    onRerun: () -> Unit,
    onFilterChange: (String) -> Unit
) {
    val hi = state.language == AppLanguage.HI
    val summary = state.benchmarkSummary
    val filtered = summary.items.filter {
        when (state.benchmarkFilter) {
            "SCAM" -> it.sample.expectedScam
            "LEGIT" -> !it.sample.expectedScam
            else -> true
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (hi) "19-सैंपल लाइव बेंचमार्क" else "19-Sample Live Benchmark",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Passed: ${summary.passed}/${summary.total}", fontWeight = FontWeight.Bold, color = SafeGreen)
                        Text("FP: ${summary.falsePositives} | FN: ${summary.falseNegatives}", fontSize = 13.sp)
                        Text("${"%.1f".format(summary.accuracyPercent)}%", fontWeight = FontWeight.ExtraBold, color = IndigoAccent)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("ALL", "SCAM", "LEGIT").forEach { f ->
                            FilterChip(
                                selected = state.benchmarkFilter == f,
                                onClick = { onFilterChange(f) },
                                label = { Text(f, fontSize = 12.sp) }
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = onRerun) { Text(if (hi) "पुनः चलाएं" else "Re-run") }
                    }
                }
            }
        }

        items(filtered) { item ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${item.sample.id}: ${item.sample.title} (${item.sample.languageTag})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(item.sample.text, maxLines = 2, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (item.passed) "PASS (${item.riskScore})" else "FAIL",
                        color = if (item.passed) SafeGreen else DangerRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
fun LearnScreen(
    state: SatarkUiState,
    onAnswer: (Int, Int) -> Unit
) {
    val hi = state.language == AppLanguage.HI
    val questions = AcademyData.questions
    val correctCount = questions.count { q -> state.selectedQuizAnswers[q.id] == q.correctIndex }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = if (hi) "सतर्क अकादमी और क्विज़ ($correctCount/${questions.size})" else "SATARK Academy & Quiz ($correctCount/${questions.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        }

        items(questions) { q ->
            val chosen = state.selectedQuizAnswers[q.id]
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Q${q.id}. ${if (hi) q.questionHi else q.questionEn}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    val opts = if (hi) q.optionsHi else q.optionsEn
                    opts.forEachIndexed { idx, opt ->
                        val isSelected = chosen == idx
                        val bg = when {
                            chosen == null -> MaterialTheme.colorScheme.surfaceVariant
                            idx == q.correctIndex -> SafeGreen.copy(alpha = 0.25f)
                            isSelected -> DangerRed.copy(alpha = 0.25f)
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = bg,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onAnswer(q.id, idx) }
                        ) {
                            Text(opt, fontSize = 13.sp, modifier = Modifier.padding(10.dp))
                        }
                    }
                    if (chosen != null) {
                        Text(
                            text = if (hi) q.explanationHi else q.explanationEn,
                            fontSize = 12.sp,
                            color = SafeGreen,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Helpline1930Screen(
    state: SatarkUiState,
    onUpdateIncident: (String?, String?, String?, String?) -> Unit,
    onBuildReport: () -> String
) {
    val hi = state.language == AppLanguage.HI
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = DangerRed.copy(alpha = 0.14f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (hi) "राष्ट्रीय साइबर अपराध हेल्पलाइन — 1930" else "National Cyber Crime Helpline — 1930",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = DangerRed
                    )
                    Text(
                        text = if (hi) "वित्तीय धोखाधड़ी होने पर तुरंत 1930 डायल करें या cybercrime.gov.in पर शिकायत दर्ज करें।" else "If money was lost or a scam was attempted, dial 1930 immediately or file at cybercrime.gov.in.",
                        fontSize = 13.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:1930")))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (hi) "1930 कॉल करें" else "Dial 1930")
                        }
                        OutlinedButton(
                            onClick = {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.cybercrime.gov.in/home")))
                            }
                        ) {
                            Text("cybercrime.gov.in")
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = state.incidentChannel,
                onValueChange = { onUpdateIncident(it, null, null, null) },
                label = { Text(if (hi) "माध्यम (SMS / WhatsApp / कॉल)" else "Channel (SMS / WhatsApp / Call)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = state.incidentSender,
                onValueChange = { onUpdateIncident(null, null, it, null) },
                label = { Text(if (hi) "संदिग्ध नंबर / UPI ID / लिंक" else "Suspect Phone / UPI ID / URL") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = state.incidentAmount,
                onValueChange = { onUpdateIncident(null, it, null, null) },
                label = { Text(if (hi) "राशि (₹ में, यदि कोई हो)" else "Amount Lost (INR, if any)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = state.incidentNotes,
                onValueChange = { onUpdateIncident(null, null, null, it) },
                label = { Text(if (hi) "घटना का संक्षिप्त विवरण" else "Brief Incident Summary") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "SATARK AI 1930 Incident Worksheet")
                        putExtra(Intent.EXTRA_TEXT, onBuildReport())
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share 1930 Worksheet"))
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (hi) "1930 रिपोर्ट सारांश शेयर करें" else "Share / Export 1930 Worksheet")
            }
        }
    }
}
