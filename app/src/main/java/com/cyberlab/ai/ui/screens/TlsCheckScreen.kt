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
import java.net.InetSocketAddress
import java.security.cert.X509Certificate
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TlsCheckScreen(nav: NavController) {
    val scope = rememberCoroutineScope()
    var domain by remember { mutableStateOf("google.com") }
    var loading by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }

    fun cleanHost(input: String): String {
        return input.trim()
            .removePrefix("https://")
            .removePrefix("http://")
            .substringBefore("/")
            .substringBefore(":")
            .trim()
    }

    fun check() {
        val host = cleanHost(domain)
        if (host.isBlank()) return
        loading = true
        result = emptyList()
        scope.launch {
            val res = mutableListOf<Pair<String, String>>()
            withContext(Dispatchers.IO) {
                var socket: SSLSocket? = null
                try {
                    val factory = SSLSocketFactory.getDefault() as SSLSocketFactory
                    socket = factory.createSocket() as SSLSocket
                    socket.soTimeout = 6000
                    socket.connect(InetSocketAddress(host, 443), 6000)
                    socket.startHandshake()

                    val session = socket.session
                    val cert = session.peerCertificates.firstOrNull() as? X509Certificate

                    res.add("Domain" to host)
                    res.add("TLS Protocol" to session.protocol)
                    res.add("Cipher Suite" to session.cipherSuite)

                    if (cert != null) {
                        res.add("Subject" to cert.subjectDN.name)
                        res.add("Issuer" to cert.issuerDN.name)
                        res.add("Serial Number" to cert.serialNumber.toString())
                        res.add("Signature Algorithm" to cert.sigAlgName)
                        res.add("Public Key" to cert.publicKey.algorithm)
                        res.add("Valid From" to cert.notBefore.toString())
                        res.add("Valid Until" to cert.notAfter.toString())
                        val validity = try {
                            cert.checkValidity()
                            "✅ সার্টিফিকেট বৈধ (Valid)"
                        } catch (_: Exception) {
                            "❌ মেয়াদোত্তীর্ণ বা এখনো বৈধ নয় (Invalid/Expired)"
                        }
                        res.add("Validity Status" to validity)
                    } else {
                        res.add("Certificate" to "সার্টিফিকেট তথ্য পাওয়া যায়নি")
                    }
                } catch (e: Exception) {
                    res.add("Error" to (e.message ?: "TLS connection failed"))
                } finally {
                    try { socket?.close() } catch (_: Exception) {}
                }
            }
            result = res.toList()
            loading = false
        }
    }

    LaunchedEffect(Unit) { check() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SSL / TLS Checker") },
                navigationIcon = { IconButton({ nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, null, tint = CyberText) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CyberBg, titleContentColor = CyberText)
            )
        },
        containerColor = CyberBg
    ) { p ->
        Column(Modifier.padding(p).padding(16.dp).verticalScroll(rememberScrollState())) {
            OutlinedTextField(
                value = domain,
                onValueChange = { domain = it },
                label = { Text("Domain (যেমন google.com)") },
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
            ) { Text(if (loading) "Checking..." else "Check TLS Certificate") }

            Spacer(Modifier.height(16.dp))
            result.forEach { pair ->
                val k = pair.first
                val v = pair.second
                val isError = k == "Error" || v.contains("❌")
                Card(Modifier.padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = CyberSurface)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(k, color = CyberMuted, fontSize = 12.sp)
                        Text(
                            v,
                            color = if (isError) Color(0xFFFF5252) else CyberText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
