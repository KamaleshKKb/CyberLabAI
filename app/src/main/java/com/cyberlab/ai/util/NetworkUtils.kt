package com.cyberlab.ai.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.Build
import androidx.core.content.ContextCompat
import java.net.Inet4Address
import java.net.NetworkInterface

object NetworkUtils {

    fun getLocalIp(): String {
        return try {
            NetworkInterface.getNetworkInterfaces().toList().forEach { ni ->
                ni.inetAddresses.toList().forEach { addr ->
                    if (!addr.isLoopbackAddress && addr is Inet4Address) {
                        return addr.hostAddress ?: "Unknown"
                    }
                }
            }
            "Unavailable"
        } catch (_: Throwable) {
            "Unavailable"
        }
    }

    @Suppress("DEPRECATION")
    fun getWifiSsid(context: Context): String {
        return try {
            val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
                ?: return "Unknown"
            wm.connectionInfo?.ssid?.trim('"') ?: "Unknown"
        } catch (_: Throwable) {
            "Unknown"
        }
    }

    @Suppress("DEPRECATION")
    fun isConnected(context: Context): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            cm.activeNetworkInfo?.isConnected == true
        } catch (_: Throwable) {
            false
        }
    }

    fun hasWifiPermission(context: Context): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.NEARBY_WIFI_DEVICES
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
            }
        } catch (_: Throwable) {
            false
        }
    }

    @Suppress("DEPRECATION")
    fun getWifiSecurityType(context: Context): String {
        return try {
            if (!hasWifiPermission(context)) return "Permission Required"
            val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
                ?: return "Unknown"
            val info = wm.connectionInfo ?: return "Unknown"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                when (info.currentSecurityType) {
                    WifiInfo.SECURITY_TYPE_OPEN -> "Open (Unsafe)"
                    WifiInfo.SECURITY_TYPE_WEP -> "WEP (Weak)"
                    WifiInfo.SECURITY_TYPE_PSK -> "WPA2-PSK (Good)"
                    WifiInfo.SECURITY_TYPE_EAP -> "WPA2-Enterprise (Good)"
                    WifiInfo.SECURITY_TYPE_SAE -> "WPA3-SAE (Strong)"
                    WifiInfo.SECURITY_TYPE_OWE -> "OWE (Enhanced Open)"
                    WifiInfo.SECURITY_TYPE_EAP_WPA3_ENTERPRISE -> "WPA3-Enterprise (Strong)"
                    else -> "Secured / Unknown"
                }
            } else {
                "Secured / Unknown"
            }
        } catch (_: Throwable) {
            "Unknown"
        }
    }

    @Suppress("DEPRECATION")
    fun getWifiInfoList(context: Context): List<Pair<String, String>> {
        return try {
            if (!hasWifiPermission(context)) {
                return listOf("Permission" to "Wi-Fi তথ্য দেখতে অনুমতি দিন")
            }
            val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
                ?: return listOf("Error" to "Wi-Fi Manager পাওয়া যায়নি")
            val wi = wm.connectionInfo
            listOf(
                "SSID" to (wi?.ssid?.trim('"') ?: "Unknown"),
                "BSSID" to (wi?.bssid ?: "Unavailable"),
                "Security Type" to getWifiSecurityType(context),
                "Link Speed" to "${wi?.linkSpeed ?: 0} Mbps",
                "Signal Strength" to "${wi?.rssi ?: 0} dBm",
                "Frequency" to "${wi?.frequency ?: 0} MHz",
                "Local IP" to getLocalIp()
            )
        } catch (t: Throwable) {
            listOf("Error" to (t.message ?: "Wi-Fi তথ্য পাওয়া যায়নি"))
        }
    }
}
