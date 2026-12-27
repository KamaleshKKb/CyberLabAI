package com.cyberlab.ai.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.cyberlab.ai.ui.theme.*
import com.cyberlab.ai.util.PhishingDetector
import com.cyberlab.ai.util.PhishingResult

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhishingDetectorScreen(nav: NavController) {
    val ctx = LocalContext.current
    var url by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<PhishingResult?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Phishing Detector") },
                navigationIcon = { IconButton({ nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, null, tint = CyberText) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CyberBg, titleContentColor = CyberText)
            )
        },
        containerColor = CyberBg
    ) { p ->
        Column(Modifier.padding(p).padding(16.dp)) {
            OutlinedTextField(
                value = url, onValueChange = { url = it },
                label = { Text("URL to analyze") },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = CyberText, unfocusedTextColor = CyberText,
                    focusedBorderColor = CyberCyan, unfocusedBorderColor = CyberMuted,
                    focusedLabelColor = CyberCyan, unfocusedLabelColor = CyberMuted
                )
            )
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    val r = PhishingDetector.analyze(url)
                    result = r
                    HistoryManager.add(ctx, "Phishing Check (${r.risk}/100)", url.take(60))
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberBg)
            ) { Text("Analyze") }

            result?.let { r ->
                Spacer(Modifier.height(16.dp))
                val color = when { r.risk >= 70 -> Color.Red; r.risk >= 40 -> Color(0xFFFF9800); r.risk >= 15 -> Color.Yellow; else -> CyberGreen }
                Card(colors = CardDefaults.cardColors(containerColor = CyberSurface)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Risk Score: ${r.risk}/100", color = color, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(r.verdict, color = color, fontSize = 14.sp)
                        if (r.reasons.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            r.reasons.forEach { Text("• $it", color = CyberText, fontSize = 13.sp) }
                        }
                        val summary = "URL: $url\nRisk: ${r.risk}/100\nVerdict: ${r.verdict}\nReasons: ${r.reasons.joinToString("; ")}"
                        CopyShareRow(summary)
                    }
                }
            }
        }
    }
}
