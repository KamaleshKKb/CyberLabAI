package com.cyberlab.ai.ui

import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.navigation.compose.*
import com.cyberlab.ai.ui.screens.*
import com.cyberlab.ai.ui.theme.CyberLabTheme
import com.cyberlab.ai.ui.theme.CyberCyan
import com.cyberlab.ai.ui.theme.CyberText

@Composable
fun CyberLabApp() {
    CyberLabTheme {
        var showLegal by remember { mutableStateOf(true) }
        if (showLegal) {
            AlertDialog(
                onDismissRequest = { },
                confirmButton = { TextButton(onClick = { showLegal = false }) { Text("I Understand", color = CyberCyan) } },
                title = { Text("Educational Use Only", color = CyberText) },
                text = { Text("CyberLab AI is built for learning security concepts. All scanning is restricted to networks and devices you own or have written permission to test.", color = CyberText) },
                containerColor = MaterialTheme.colorScheme.surface
            )
        }

        val nav = rememberNavController()
        NavHost(nav, startDestination = "home") {
            composable("home") { HomeScreen(nav) }
            composable("device") { DeviceInfoScreen(nav) }
            composable("network") { NetworkScannerScreen(nav) }
            composable("labguide") { LabGuideScreen(nav) }
            composable("passgen") { PasswordGeneratorScreen(nav) }
            composable("wifiaudit") { WifiAuditScreen(nav) }
            composable("subnet") { SubnetCalculatorScreen(nav) }
            composable("tls") { TlsCheckerScreen(nav) }
            composable("headers") { HeaderCheckerScreen(nav) }
            composable("filehash") { FileHashScreen(nav) }
            composable("history") { HistoryScreen(nav) }
            composable("hash") { HashToolScreen(nav) }
            composable("encoding") { EncodingToolScreen(nav) }
            composable("password") { PasswordAnalyzerScreen(nav) }
            composable("phishing") { PhishingDetectorScreen(nav) }
            composable("ai") { AIAssistantScreen(nav) }
            composable("learn") { LearnScreen(nav) }
            composable("legal") { LegalScreen(nav) }
        }
    }
}
