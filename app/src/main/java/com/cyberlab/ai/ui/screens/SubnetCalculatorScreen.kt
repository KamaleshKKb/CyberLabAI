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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.cyberlab.ai.ui.theme.*
import com.cyberlab.ai.util.SubnetResult
import com.cyberlab.ai.util.SubnetUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubnetCalculatorScreen(nav: NavController) {
    val clipboard = LocalClipboardManager.current
    var cidr by remember { mutableStateOf("192.168.1.0/24") }
    var result by remember { mutableStateOf<SubnetResult?>(null) }
    var error by remember { mutableStateOf("") }

    fun doCalc() {
        val r = SubnetUtils.calculate(cidr)
        if (r == null) {
            result = null
            error = "সঠিক CIDR লিখুন (যেমন: 192.168.1.0/24)"
        } else {
            error = ""
            result = r
        }
    }

    LaunchedEffect(Unit) { doCalc() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Subnet / CIDR Calculator") },
                navigationIcon = { IconButton({ nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, null, tint = CyberText) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CyberBg, titleContentColor = CyberText)
            )
        },
        containerColor = CyberBg
    ) { p ->
        Column(Modifier.padding(p).padding(16.dp).verticalScroll(rememberScrollState())) {
            OutlinedTextField(
                value = cidr,
                onValueChange = { cidr = it },
                label = { Text("IPv4 / CIDR (যেমন 192.168.1.0/24)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = CyberText, unfocusedTextColor = CyberText,
                    focusedBorderColor = CyberCyan, unfocusedBorderColor = CyberMuted,
                    focusedLabelColor = CyberCyan, unfocusedLabelColor = CyberMuted
                )
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("/8", "/16", "/24", "/30").forEach { suffix ->
                    val base = cidr.substringBefore("/")
                    AssistChip(
                        onClick = { cidr = "$base$suffix"; doCalc() },
                        label = { Text(suffix, color = CyberText) }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = { doCalc() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberBg)
            ) { Text("Calculate") }

            if (error.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text(error, color = Color(0xFFFF5252), fontSize = 13.sp)
            }

            result?.let { r ->
                Spacer(Modifier.height(16.dp))
                val rows = listOf(
                    "CIDR" to r.inputCidr,
                    "Input IP" to r.ipAddress,
                    "Subnet Mask" to r.subnetMask,
                    "Wildcard Mask" to r.wildcardMask,
                    "Network Address" to r.networkAddress,
                    "Broadcast Address" to r.broadcastAddress,
                    "Usable IP Range" to "${r.firstUsableIp} - ${r.lastUsableIp}",
                    "Total IPs" to r.totalHosts.toString(),
                    "Usable Hosts" to r.usableHosts.toString()
                )
                rows.forEach { (k, v) ->
                    Card(Modifier.padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = CyberSurface)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp)) {
                            Text(k, color = CyberMuted, fontSize = 12.sp)
                            Text(v, color = CyberText, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                TextButton(
                    onClick = {
                        val text = rows.joinToString("\n") { "${it.first}: ${it.second}" }
                        clipboard.setText(AnnotatedString(text))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("সব রেজাল্ট কপি করুন", color = CyberCyan)
                }
            }
        }
    }
}
