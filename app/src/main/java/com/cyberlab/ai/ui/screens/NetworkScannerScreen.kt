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
import com.cyberlab.ai.util.NetworkUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.InetAddress

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetworkScannerScreen(nav: NavController) {
    val scope = rememberCoroutineScope()
    var scanning by remember { mutableStateOf(false) }
    var results by remember { mutableStateOf<List<String>>(emptyList()) }
    var progress by remember { mutableStateOf("") }

    val localIp = remember { NetworkUtils.getLocalIp() }
    val subnet = localIp.substringBeforeLast(".", missingDelimiterValue = "192.168.1")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Local Network Scan") },
                navigationIcon = { IconButton({ nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, null, tint = CyberText) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CyberBg, titleContentColor = CyberText)
            )
        },
        containerColor = CyberBg
    ) { p ->
        Column(Modifier.padding(p).padding(16.dp).verticalScroll(rememberScrollState())) {
            Text("Your subnet: $subnet.0/24", color = CyberCyan, fontSize = 13.sp)
            Text("This scans only your own local network.", color = CyberMuted, fontSize = 12.sp)
            Spacer(Modifier.height(12.dp))

            Button(
                onClick = {
                    scanning = true; results = emptyList()
                    scope.launch {
                        val found = mutableListOf<String>()
                        withContext(Dispatchers.IO) {
                            for (i in 1..254) {
                                progress = "Pinging $subnet.$i..."
                                try {
                                    if (InetAddress.getByName("$subnet.$i").isReachable(300)) {
                                        found += "$subnet.$i"
                                    }
                                } catch (_: Exception) {}
                                withContext(Dispatchers.Main) { results = found.toList() }
                            }
                        }
                        progress = "Done. ${found.size} host(s) found."
                        scanning = false
                    }
                },
                enabled = !scanning,
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberBg)
            ) { Text(if (scanning) "Scanning..." else "Start Scan") }

            if (progress.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text(progress, color = CyberMuted, fontSize = 12.sp)
            }
            Spacer(Modifier.height(16.dp))
            results.forEach { ip ->
                Card(Modifier.padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = CyberSurface)) {
                    Text(ip, Modifier.padding(16.dp), color = CyberGreen, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
