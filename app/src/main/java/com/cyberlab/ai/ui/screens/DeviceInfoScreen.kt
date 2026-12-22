package com.cyberlab.ai.ui.screens

import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.cyberlab.ai.ui.theme.*
import com.cyberlab.ai.util.NetworkUtils
import java.net.NetworkInterface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceInfoScreen(nav: NavController) {
    val ctx = LocalContext.current
    val info = remember {
        val wifiMac = try {
            NetworkInterface.getNetworkInterfaces().toList()
                .firstOrNull { it.name.startsWith("wlan") }
                ?.hardwareAddress?.joinToString(":") { "%02X".format(it) } ?: "Unavailable"
        } catch (_: Exception) { "Unavailable" }
        listOf(
            "Device" to "${Build.MANUFACTURER} ${Build.MODEL}",
            "Android" to "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            "Local IP" to NetworkUtils.getLocalIp(),
            "Wi-Fi SSID" to NetworkUtils.getWifiSsid(ctx),
            "Wi-Fi MAC" to wifiMac,
            "Connected" to if (NetworkUtils.isConnected(ctx)) "Yes" else "No"
        )
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Device Info") },
                navigationIcon = { IconButton({ nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, null, tint = CyberText) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CyberBg, titleContentColor = CyberText)
            )
        },
        containerColor = CyberBg
    ) { p ->
        Column(Modifier.padding(p).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            info.forEach { (k, v) ->
                Card(colors = CardDefaults.cardColors(containerColor = CyberSurface)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(k, color = CyberMuted, fontSize = 12.sp)
                        Text(v, color = CyberText, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}
