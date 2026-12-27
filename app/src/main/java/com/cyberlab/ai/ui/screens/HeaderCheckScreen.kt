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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.cyberlab.ai.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

data class HeaderResult(
    val name: String,
    val present: Boolean,
    val value: String,
    val purpose: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeaderCheckScreen(nav: NavController) {
    val scope = rememberCoroutineScope()
    var url by remember { mutableStateOf("https://google.com") }
    var loading by remember { mutableStateOf(false) }
    var statusCode by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<HeaderResult>>(emptyList()) }

    val headerInfo = listOf(
        Triple("Strict-Transport-Security", "HTTPS বাধ্যতামূলক করে (HSTS)", "HSTS"),
        Triple("Content-Security-Policy", "XSS ও ডেটা ইনজেকশন প্রতিরোধ করে", "CSP"),
        Triple("X-Frame-Options", "Clickjacking প্রতিরোধ করে", "Clickjacking"),
        Triple("X-Content-Type-Options", "MIME sniffing বন্ধ করে", "MIME Sniffing"),
        Triple("Referrer-Policy", "Referrer তথ্য নিয়ন্ত্রণ করে", "Privacy"),
        Triple("Permissions-Policy", "ব্রাউজার ফিচার সীমিত করে", "Feature Policy")
    )

    fun check() {
        val input = url.trim()
        if (input.isBlank()) return
        val fullUrl = if (input.startsWith("http://") || input.startsWith("https://")) input else "https://$input"

        loading = true
        results = emptyList()
        statusCode = ""

        scope.launch {
            val list = mutableListOf<HeaderResult>()
            var codeText = ""
            withContext(Dispatchers.IO) {
                var conn: HttpURLConnection? = null
                try {
                    conn = URL(fullUrl).openConnection() as HttpURLConnection
                    conn.requestMethod = "HEAD"
                    conn.instanceFollowRedirects = true
                    conn.connectTimeout = 7000
                    conn.readTimeout = 7000
                    conn.connect()

                    if (conn.responseCode >= 400) {
                        try { conn.disconnect() } catch (_: Exception) {}
                        conn = URL(fullUrl).openConnection() as HttpURLConnection
                        conn.requestMethod = "GET"
                        conn.instanceFollowRedirects = true
                        conn.connectTimeout = 7000
                        conn.readTimeout = 7000
                        conn.connect()
                    }

                    codeText = "HTTP ${conn.responseCode} ${conn.responseMessage ?: ""}"

                    for ((hName, purpose, _) in headerInfo) {
                        val v = conn.getHeaderField(hName)
                        list += HeaderResult(
                            name = hName,
                            present = v != null && v.isNotBlank(),
                            value = v ?: "Missing",
                            purpose = purpose
                        )
                    }

                    val server = conn.getHeaderField("Server")
                    if (!server.isNullOrBlank()) {
                        list += HeaderResult(
                            name = "Server",
                            present = true,
                            value = server,
                            purpose = "সার্ভার সংস্করণ ফাঁস হতে পারে — শিক্ষামূলক তথ্য"
                        )
                    }
                } catch (e: Exception) {
                    list += HeaderResult(
                        name = "Connection Error",
                        present = false,
                        value = e.message ?: "Failed to connect",
                        purpose = "নেটওয়ার্ক বা ডোমেইন সমস্যা"
                    )
                } finally {
                    try { conn?.disconnect() } catch (_: Exception) {}
                }
            }
            statusCode = codeText
            results = list
            loading = false
        }
    }

    LaunchedEffect(Unit) { check() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("HTTP Security Headers") },
                navigationIcon = { IconButton({ nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, null, tint = CyberText) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CyberBg, titleContentColor = CyberText)
            )
        },
        containerColor = CyberBg
    ) { p ->
        Column(Modifier.padding(p).padding(16.dp).verticalScroll(rememberScrollState())) {
            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                label = { Text("URL (যেমন https://example.com)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = CyberText, unfocusedTextColor = CyberText,
                    focusedBorderColor = CyberCyan, unfocusedBorderColor = CyberMuted,
                    focusedLabelColor = CyberCyan, unfocusedLabelColor = CyberMuted
                )
            )
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { check() },
                enabled = !loading,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberBg)
            ) { Text(if (loading) "Checking..." else "Check Headers") }

            if (statusCode.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text("Response: $statusCode", color = CyberCyan, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }

            Spacer(Modifier.height(12.dp))
            results.forEach { r ->
                Card(Modifier.padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = CyberSurface)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(
                            (if (r.present) "✅ " else "⚠️ ") + r.name,
                            color = if (r.present) CyberGreen else Color(0xFFFF9800),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(r.purpose, color = CyberMuted, fontSize = 11.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            r.value,
                            color = if (r.present) CyberText else Color(0xFFFF5252),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
