package com.cyberlab.ai.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.cyberlab.ai.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalScreen(nav: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Legal & Ethics") },
                navigationIcon = { IconButton({ nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, null, tint = CyberText) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CyberBg, titleContentColor = CyberText)
            )
        },
        containerColor = CyberBg
    ) { p ->
        Column(Modifier.padding(p).padding(16.dp).verticalScroll(rememberScrollState())) {
            Text("Educational Use Only", color = CyberCyan, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(Modifier.height(12.dp))
            listOf(
                "CyberLab AI is a learning tool. It contains no exploit code, no credential harvesters, no DDoS, and no tools to attack devices you don't own.",
                "All network features are limited to your local network. You must only scan devices you own or have written permission to test.",
                "Unauthorized access to computer systems is a criminal offence under the Bangladesh Cyber Security Act 2023 and equivalent laws in most countries.",
                "The AI assistant provides general security education, not professional advice. For real audits, hire a certified professional.",
                "The authors take no responsibility for misuse. By using this app you accept full responsibility for how you use it."
            ).forEach { para ->
                Card(Modifier.padding(vertical = 6.dp), colors = CardDefaults.cardColors(containerColor = CyberSurface)) {
                    Text(para, Modifier.padding(16.dp), color = CyberText, fontSize = 13.sp)
                }
            }
        }
    }
}
