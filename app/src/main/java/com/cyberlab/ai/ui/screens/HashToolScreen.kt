package com.cyberlab.ai.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.cyberlab.ai.ui.theme.*
import com.cyberlab.ai.util.HashUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HashToolScreen(nav: NavController) {
    val ctx = LocalContext.current
    var input by remember { mutableStateOf("") }

    LaunchedEffect(input) {
        if (input.isNotBlank()) {
            HistoryManager.add(ctx, "Hash Tool", input.take(60))
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hash Tool") },
                navigationIcon = { IconButton({ nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, null, tint = CyberText) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CyberBg, titleContentColor = CyberText)
            )
        },
        containerColor = CyberBg
    ) { p ->
        Column(Modifier.padding(p).padding(16.dp).verticalScroll(rememberScrollState())) {
            OutlinedTextField(
                value = input, onValueChange = { input = it },
                label = { Text("Text") }, modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = CyberText, unfocusedTextColor = CyberText,
                    focusedBorderColor = CyberCyan, unfocusedBorderColor = CyberMuted,
                    focusedLabelColor = CyberCyan, unfocusedLabelColor = CyberMuted
                )
            )
            Spacer(Modifier.height(16.dp))
            if (input.isNotEmpty()) {
                HashUtils.algorithms.forEach { algo ->
                    val hash = remember(input, algo) { HashUtils.hash(algo, input) }
                    Card(Modifier.padding(vertical = 6.dp), colors = CardDefaults.cardColors(containerColor = CyberSurface)) {
                        Column(Modifier.padding(16.dp)) {
                            Text(algo, color = CyberCyan, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text(hash, color = CyberText, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                            CopyShareRow("$algo: $hash")
                        }
                    }
                }
            }
        }
    }
}
