package com.cyberlab.ai.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.cyberlab.ai.ui.theme.*
import com.cyberlab.ai.util.AIEngine

data class Msg(val text: String, val isUser: Boolean)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIAssistantScreen(nav: NavController) {
    val messages = remember {
        mutableStateListOf(
            Msg("Hi! I'm CyberLab AI. Ask me about phishing, SQLi, XSS, passwords, MFA, VPN, hashing, OWASP Top 10, or OSINT.", false)
        )
    }
    var input by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Security Assistant") },
                navigationIcon = { IconButton({ nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, null, tint = CyberText) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CyberBg, titleContentColor = CyberText)
            )
        },
        containerColor = CyberBg,
        bottomBar = {
            Surface(color = CyberSurface) {
                Row(Modifier.padding(8.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = input, onValueChange = { input = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Ask a security question...", color = CyberMuted) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = CyberText, unfocusedTextColor = CyberText,
                            focusedBorderColor = CyberCyan, unfocusedBorderColor = CyberMuted
                        )
                    )
                    IconButton(onClick = {
                        val q = input.trim()
                        if (q.isNotEmpty()) {
                            messages += Msg(q, true)
                            messages += Msg(AIEngine.ask(q), false)
                            input = ""
                        }
                    }) { Icon(Icons.Default.Send, null, tint = CyberCyan) }
                }
            }
        }
    ) { p ->
        LazyColumn(
            Modifier.padding(p).padding(8.dp).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { m ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (m.isUser) Arrangement.End else Arrangement.Start) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (m.isUser) CyberCyan.copy(alpha = 0.2f) else CyberSurface
                        ),
                        modifier = Modifier.widthIn(max = 300.dp)
                    ) {
                        Text(
                            m.text,
                            Modifier.padding(12.dp),
                            color = CyberText,
                            fontSize = 13.sp,
                            fontWeight = if (m.isUser) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}
