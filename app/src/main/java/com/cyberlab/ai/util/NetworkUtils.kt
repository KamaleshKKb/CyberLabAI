package com.cyberlab.ai.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.Build
import java.net.Inet4Address
import java.net.NetworkInterface

object NetworkUtils {
    fun getLocalIp(): String {
        try {
            NetworkInterface.getNetworkInterfaces().toList().forEach { ni ->
                ni.inetAddresses.toList().forEach { addr ->
                    if (!addr.isLoopbackAddress && addr is Inet4Address) return addr.hostAddress ?: "Unknown"
                }
            }
        } catch (_: Exception) {}
        return "Unavailable"
    }

    fun getWifiSsid(context: Context): String {
        val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager ?: return "Unknown"
        @Suppress("DEPRECATION")
        return wm.connectionInfo?.ssid?.trim('"') ?: "Unknown"
    }

    fun isConnected(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        @Suppress("DEPRECATION")
        return cm.activeNetworkInfo?.isConnected == true
    }

    @Suppress("DEPRECATION")
    fun getWifiSecurityType(context: Context): String {
        val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            ?: return "Unknown"
        val info = wm.connectionInfo ?: return "Unknown"
        val caps = (info.capabilities ?: "").uppercase()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val type = try { info.currentSecurityType } catch (_: Exception) { -1 }
            when (type) {
                WifiInfo.SECURITY_TYPE_OPEN -> return "Open (Unsafe)"
                WifiInfo.SECURITY_TYPE_WEP -> return "WEP (Weak)"
                WifiInfo.SECURITY_TYPE_PSK -> {
                    return if (caps.contains("WPA3")) "WPA3/WPA2-PSK (Strong)" else "WPA2-PSK (Good)"
                }
                WifiInfo.SECURITY_TYPE_EAP -> {
                    return if (caps.contains("WPA3")) "WPA3-Enterprise (Strong)" else "WPA2-Enterprise (Good)"
                }
                WifiInfo.SECURITY_TYPE_SAE -> return "WPA3-SAE (Strong)"
                WifiInfo.SECURITY_TYPE_OWE -> return "OWE (Enhanced Open)"
                WifiInfo.SECURITY_TYPE_EAP_WPA2_WPA3_PSK -> return "WPA2/WPA3-PSK (Strong)"
                WifiInfo.SECURITY_TYPE_EAP_WPA3_ENTERPRISE -> return "WPA3-Enterprise (Strong)"
                WifiInfo.SECURITY_TYPE_UNKNOWN -> { /* fallback */ }
            }
        }

        return when {
            caps.contains("WPA3") -> "WPA3 (Strong)"
            caps.contains("WPA2") -> "WPA2 (Good)"
            caps.contains("WPA") -> "WPA (Old)"
            caps.contains("WEP") -> "WEP (Weak)"
            else -> "Open / Unknown (Unsafe)"
        }
    }

    @Suppress("DEPRECATION")
    fun getWifiInfoList(context: Context): List<Pair<String, String>> {
        val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        val wi = wm?.connectionInfo
        return listOf(
            "SSID" to (wi?.ssid?.trim('"') ?: "Unknown"),
            "BSSID" to (wi?.bssid ?: "Unavailable"),
            "Security Type" to getWifiSecurityType(context),
            "Link Speed" to "${wi?.linkSpeed ?: 0} Mbps",
            "Signal Strength" to "${wi?.rssi ?: 0} dBm",
            "Frequency" to "${wi?.frequency ?: 0} MHz",
            "Local IP" to getLocalIp()
        )
    }
}
