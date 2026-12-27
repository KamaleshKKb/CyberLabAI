package com.cyberlab.ai.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.cyberlab.ai.ui.theme.*

data class ModuleItem(val title: String, val desc: String, val route: String, val icon: ImageVector, val color: Color)

val modules = listOf(
    ModuleItem("AI Assistant", "Ask security questions", "ai", Icons.Default.Psychology, CyberCyan),
    ModuleItem("Device Info", "IP, Wi-Fi, MAC", "device", Icons.Default.PhoneAndroid, CyberGreen),
    ModuleItem("Network & Port Scanner", "Scan own subnet + ports", "network", Icons.Default.WifiTethering, CyberPurple),
    ModuleItem("Local Lab Guide", "নিরাপদ প্র্যাকটিস সেটআপ", "labguide", Icons.Default.Science, CyberGreen),
    ModuleItem("Wi-Fi Security Auditor", "SSID, Security, Signal", "wifiaudit", Icons.Default.Wifi, CyberPurple),
    ModuleItem("Subnet / CIDR Calculator", "Network range calculator", "subnet", Icons.Default.Dns, CyberGreen),
    ModuleItem("SSL / TLS Checker", "Certificate info & TLS", "tls", Icons.Default.Lock, CyberCyan),
    ModuleItem("HTTP Security Headers", "OWASP headers check", "headers", Icons.Default.Security, CyberPurple),
    ModuleItem("File / APK Checksum", "Verify SHA-256 & MD5", "filehash", Icons.Default.Folder, CyberGreen),
    ModuleItem("Password Analyzer", "AI strength check", "password", Icons.Default.Password, CyberCyan),
    ModuleItem("Phishing Detector", "URL risk analysis", "phishing", Icons.Default.Link, CyberPurple),
    ModuleItem("Hash Tool", "MD5, SHA-1/256/512", "hash", Icons.Default.Tag, CyberGreen),
    ModuleItem("Encoding", "Base64, Hex, URL", "encoding", Icons.Default.Code, CyberCyan),
    ModuleItem("Learn", "Lessons", "learn", Icons.Default.School, CyberPurple),
    ModuleItem("Legal", "Terms & notice", "legal", Icons.Default.Gavel, CyberMuted)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(nav: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("CyberLab AI", fontWeight = FontWeight.Bold)
                        Text("Ethical Hacking Learning Toolkit", fontSize = 11.sp, color = CyberMuted)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CyberBg, titleContentColor = CyberText
                )
            )
        },
        containerColor = CyberBg
    ) { padding ->
        Column(
            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Modules", color = CyberCyan, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            modules.forEach { m ->
                Card(
                    onClick = { nav.navigate(m.route) },
                    colors = CardDefaults.cardColors(containerColor = CyberSurface)
                ) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = m.color.copy(alpha = 0.15f),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(m.icon, null, tint = m.color)
                            }
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(m.title, color = CyberText, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            Text(m.desc, color = CyberMuted, fontSize = 12.sp)
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = CyberMuted)
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            Text("Educational use only. Only test your own devices.", color = CyberMuted, fontSize = 11.sp)
        }
    }
}
