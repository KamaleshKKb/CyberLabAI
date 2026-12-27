package com.cyberlab.ai.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.cyberlab.ai.ui.theme.*
import com.cyberlab.ai.util.NetworkUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WifiSecurityAuditorScreen(nav: NavController) {
    val ctx = LocalContext.current
    var refreshKey by remember { mutableStateOf(0) }
    val info = remember(refreshKey) { NetworkUtils.getWifiInfoList(ctx) }

    val sec = info.firstOrNull { it.first == "Security Type" }?.second ?: "Unknown"
    val warn = sec.contains("Open") || sec.contains("WEP") || sec.contains("Unknown")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Wi-Fi Security Auditor") },
                navigationIcon = { IconButton({ nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, null, tint = CyberText) } },
                actions = {
                    IconButton({ refreshKey++ }) { Icon(Icons.Default.Refresh, null, tint = CyberCyan) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CyberBg, titleContentColor = CyberText)
            )
        },
        containerColor = CyberBg
    ) { p ->
        Column(
            Modifier.padding(p).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (warn) Color(0xFF3A1414) else Color(0xFF0F2E22)
                )
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (warn) "⚠️ দুর্বল বা অনিরাপদ Wi-Fi!" else "✅ নিরাপদ Wi-Fi সংযোগ",
                        color = if (warn) Color(0xFFFF5252) else CyberGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }

            if (warn) {
                Text(
                    "সতর্কতা: Open বা WEP নেটওয়ার্কে আপনার ডেটা মনিটর করা হতে পারে। ব্যাংকিং বা পাসওয়ার্ড এড়িয়ে চলুন অথবা VPN ব্যবহার করুন।",
                    color = CyberMuted,
                    fontSize = 12.sp
                )
            }

            info.forEach { (k, v) ->
                Card(colors = CardDefaults.cardColors(containerColor = CyberSurface)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(k, color = CyberMuted, fontSize = 12.sp)
                        Text(v, color = CyberText, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}
