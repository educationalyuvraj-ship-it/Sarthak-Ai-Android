package com.satarkai.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.satarkai.app.core.AppLanguage
import com.satarkai.app.core.AppTab
import com.satarkai.app.core.RiskLevel

fun riskColor(level: RiskLevel): Color = when (level) {
    RiskLevel.HIGH_RISK -> DangerRed
    RiskLevel.CAUTION -> CautionAmber
    RiskLevel.SAFE -> SafeGreen
}

/**
 * Clean SATARK AI header matching v2.2 layout:
 * Shield + SATARK AI title (no version badge), rounded हिंदी pill,
 * circular Sun/Moon theme toggle, and circular Settings (Simple Safety Mode) button.
 */
@Composable
fun SatarkTopBar(
    darkTheme: Boolean,
    language: AppLanguage,
    simpleMode: Boolean,
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit,
    onToggleSimpleMode: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(IndigoAccent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = "SATARK AI Logo",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = "SATARK AI",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Rounded हिंदी pill
            Surface(
                shape = RoundedCornerShape(50),
                color = if (language == AppLanguage.HI) IndigoAccent else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .height(44.dp)
                    .clickable(onClick = onToggleLanguage)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 14.dp)
                ) {
                    Text(
                        text = if (language == AppLanguage.HI) "EN" else "हिंदी",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (language == AppLanguage.HI) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Circular Sun/Moon theme toggle (44dp touch target)
            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Icon(
                    imageVector = if (darkTheme) Icons.Rounded.WbSunny else Icons.Rounded.DarkMode,
                    contentDescription = "Toggle Theme",
                    tint = if (darkTheme) CautionAmber else IndigoAccent
                )
            }

            // Circular Settings button (Simple Safety Mode)
            IconButton(
                onClick = onToggleSimpleMode,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (simpleMode) IndigoAccent else MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Toggle Simple Safety Mode",
                    tint = if (simpleMode) Color.White else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

/**
 * Floating 5-icon bottom dock (Scan, URL, Bench, Learn, 1930)
 * with colored icons and an active indigo highlight pill.
 */
@Composable
fun FloatingBottomDock(
    activeTab: AppTab,
    language: AppLanguage,
    onSelectTab: (AppTab) -> Unit
) {
    data class DockItem(
        val tab: AppTab,
        val labelEn: String,
        val labelHi: String,
        val icon: ImageVector,
        val tint: Color
    )

    val items = listOf(
        DockItem(AppTab.SCAN, "Scan", "स्कैन", Icons.Rounded.Radar, IndigoAccent),
        DockItem(AppTab.URL, "URL", "लिंक", Icons.Rounded.Link, CyanAccent),
        DockItem(AppTab.BENCH, "Bench", "बेंच", Icons.Rounded.Analytics, SafeGreen),
        DockItem(AppTab.LEARN, "Learn", "सीखें", Icons.Rounded.School, CautionAmber),
        DockItem(AppTab.HELPLINE, "1930", "1930", Icons.Rounded.PhoneInTalk, DangerRed)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(28.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val selected = activeTab == item.tab
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (selected) IndigoAccent.copy(alpha = 0.22f) else Color.Transparent)
                            .clickable { onSelectTab(item.tab) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.labelEn,
                            tint = if (selected) item.tint else item.tint.copy(alpha = 0.7f),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (language == AppLanguage.HI) item.labelHi else item.labelEn,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CircularThreatGauge(
    score: Int,
    level: RiskLevel,
    language: AppLanguage
) {
    val activeColor = riskColor(level)
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val label = when (level) {
        RiskLevel.HIGH_RISK -> if (language == AppLanguage.HI) "उच्च खतरा" else "HIGH RISK"
        RiskLevel.CAUTION -> if (language == AppLanguage.HI) "सावधानी" else "CAUTION"
        RiskLevel.SAFE -> if (language == AppLanguage.HI) "सुरक्षित" else "SAFE"
    }

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(148.dp)) {
        Canvas(modifier = Modifier.size(136.dp)) {
            drawArc(
                color = trackColor,
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                color = activeColor,
                startAngle = 140f,
                sweepAngle = (score / 100f) * 260f,
                useCenter = false,
                style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$score",
                fontSize = 34.sp,
                fontWeight = FontWeight.Black,
                color = activeColor
            )
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
