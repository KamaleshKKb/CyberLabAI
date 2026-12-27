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
import com.cyberlab.ai.util.EncodingUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EncodingToolScreen(nav: NavController) {
    val ctx = LocalContext.current
    var input by remember { mutableStateOf("") }

    LaunchedEffect(input) {
        if (input.isNotBlank()) {
            HistoryManager.add(ctx, "Encoding Tool", input.take(60))
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Encoding Tool") },
                navigationIcon = { IconButton({ nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, null, tint = CyberText) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CyberBg, titleContentColor = CyberText)
            )
        },
        containerColor = CyberBg
    ) { p ->
        Column(Modifier.padding(p).padding(16.dp).verticalScroll(rememberScrollState())) {
            OutlinedTextField(
                value = input, onValueChange = { input = it },
                label = { Text("Input") }, modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = CyberText, unfocusedTextColor = CyberText,
                    focusedBorderColor = CyberCyan, unfocusedBorderColor = CyberMuted,
                    focusedLabelColor = CyberCyan, unfocusedLabelColor = CyberMuted
                )
            )
            Spacer(Modifier.height(12.dp))
            val rows = listOf(
                "Base64 Encode" to EncodingUtils.encodeBase64(input),
                "Base64 Decode" to EncodingUtils.decodeBase64(input),
                "Hex Encode" to EncodingUtils.encodeHex(input),
                "Hex Decode" to EncodingUtils.decodeHex(input),
                "URL Encode" to EncodingUtils.encodeUrl(input),
                "URL Decode" to EncodingUtils.decodeUrl(input)
            )
            rows.forEach { (label, value) ->
                Card(Modifier.padding(vertical = 6.dp), colors = CardDefaults.cardColors(containerColor = CyberSurface)) {
                    Column(Modifier.padding(16.dp)) {
                        Text(label, color = CyberCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(value, color = CyberText, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                        CopyShareRow("$label: $value")
                    }
                }
            }
        }
    }
}
