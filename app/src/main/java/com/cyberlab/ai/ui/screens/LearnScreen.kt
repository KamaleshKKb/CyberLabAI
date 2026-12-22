package com.cyberlab.ai.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.cyberlab.ai.ui.theme.*
import com.cyberlab.ai.data.KnowledgeBase

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnScreen(nav: NavController) {
    var expanded by remember { mutableStateOf<Int?>(null) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Learn Security") },
                navigationIcon = { IconButton({ nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, null, tint = CyberText) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CyberBg, titleContentColor = CyberText)
            )
        },
        containerColor = CyberBg
    ) { p ->
        Column(Modifier.padding(p).padding(16.dp).verticalScroll(rememberScrollState())) {
            Text("Tap a topic to read the summary", color = CyberMuted, fontSize = 12.sp)
            Spacer(Modifier.height(12.dp))
            KnowledgeBase.entries.forEachIndexed { i, e ->
                Card(
                    modifier = Modifier.padding(vertical = 6.dp),
                    colors = CardDefaults.cardColors(containerColor = CyberSurface)
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(
                            e.keywords.first().replaceFirstChar { it.uppercase() },
                            color = CyberCyan, fontWeight = FontWeight.Bold, fontSize = 15.sp
                        )
                        if (expanded == i) {
                            Spacer(Modifier.height(8.dp))
                            Text(e.answer, color = CyberText, fontSize = 13.sp)
                        }
                        Spacer(Modifier.height(8.dp))
                        TextButton(onClick = { expanded = if (expanded == i) null else i }) {
                            Text(if (expanded == i) "Hide" else "Read", color = CyberPurple)
                        }
                    }
                }
            }
        }
    }
}
