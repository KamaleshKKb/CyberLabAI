package com.cyberlab.ai.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.cyberlab.ai.ui.theme.*
import com.cyberlab.ai.util.PasswordAnalyzer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordAnalyzerScreen(nav: NavController) {
    var pw by remember { mutableStateOf("") }
    val report = remember(pw) { PasswordAnalyzer.analyze(pw) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Password Analyzer") },
                navigationIcon = { IconButton({ nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, null, tint = CyberText) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CyberBg, titleContentColor = CyberText)
            )
        },
        containerColor = CyberBg
    ) { p ->
        Column(Modifier.padding(p).padding(16.dp).verticalScroll(rememberScrollState())) {
            OutlinedTextField(
                value = pw, onValueChange = { pw = it },
                label = { Text("Enter password") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = CyberText, unfocusedTextColor = CyberText,
                    focusedBorderColor = CyberCyan, unfocusedBorderColor = CyberMuted,
                    focusedLabelColor = CyberCyan, unfocusedLabelColor = CyberMuted
                )
            )
            Spacer(Modifier.height(16.dp))

            if (pw.isNotEmpty()) {
                val color = when (report.score) { 1 -> Color.Red; 2 -> Color(0xFFFF9800); 3 -> Color.Yellow; 4 -> CyberGreen; else -> CyberCyan }
                Card(colors = CardDefaults.cardColors(containerColor = CyberSurface)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Strength: ${report.label}", color = color, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Entropy: %.1f bits".format(report.entropy), color = CyberMuted, fontSize = 12.sp)
                    }
                }
                if (report.issues.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Card(colors = CardDefaults.cardColors(containerColor = CyberSurface)) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Issues", color = Color(0xFFFF5252), fontWeight = FontWeight.SemiBold)
                            report.issues.forEach { Text("• $it", color = CyberText, fontSize = 13.sp) }
                        }
                    }
                }
                if (report.tips.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Card(colors = CardDefaults.cardColors(containerColor = CyberSurface)) {
                        Column(Modifier.padding(16.dp)) {
                            Text("AI Tips", color = CyberCyan, fontWeight = FontWeight.SemiBold)
                            report.tips.forEach { Text("• $it", color = CyberText, fontSize = 13.sp) }
                        }
                    }
                }
            }
        }
    }
}
