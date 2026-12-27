package com.cyberlab.ai.util

data class SubnetResult(
    val inputCidr: String,
    val ipAddress: String,
    val prefix: Int,
    val subnetMask: String,
    val wildcardMask: String,
    val networkAddress: String,
    val broadcastAddress: String,
    val firstUsableIp: String,
    val lastUsableIp: String,
    val totalHosts: Long,
    val usableHosts: Long
)

object SubnetUtils {

    private fun ipToLong(ip: String): Long? {
        val parts = ip.trim().split(".")
        if (parts.size != 4) return null
        var result = 0L
        for (part in parts) {
            val num = part.toIntOrNull() ?: return null
            if (num !in 0..255) return null
            result = (result shl 8) or num.toLong()
        }
        return result
    }

    private fun longToIp(value: Long): String {
        return "${(value shr 24) and 0xFF}.${(value shr 16) and 0xFF}.${(value shr 8) and 0xFF}.${value and 0xFF}"
    }

    fun calculate(cidrInput: String): SubnetResult? {
        val trimmed = cidrInput.trim()
        val parts = trimmed.split("/")
        if (parts.size != 2) return null

        val ipStr = parts[0].trim()
        val prefix = parts[1].trim().toIntOrNull() ?: return null
        if (prefix !in 0..32) return null

        val ipLong = ipToLong(ipStr) ?: return null

        val maskLong: Long = if (prefix == 0) 0L else (0xFFFFFFFFL shl (32 - prefix)) and 0xFFFFFFFFL
        val wildcardLong = 0xFFFFFFFFL xor maskLong

        val networkLong = ipLong and maskLong
        val broadcastLong = networkLong or wildcardLong

        val totalHosts = 1L shl (32 - prefix)
        val usableHosts = if (prefix >= 31) 0L else totalHosts - 2
        val firstUsable = if (prefix >= 31) networkLong else networkLong + 1
        val lastUsable = if (prefix >= 31) broadcastLong else broadcastLong - 1

        return SubnetResult(
            inputCidr = "$ipStr/$prefix",
            ipAddress = ipStr,
            prefix = prefix,
            subnetMask = longToIp(maskLong),
            wildcardMask = longToIp(wildcardLong),
            networkAddress = longToIp(networkLong),
            broadcastAddress = longToIp(broadcastLong),
            firstUsableIp = longToIp(firstUsable),
            lastUsableIp = longToIp(lastUsable),
            totalHosts = totalHosts,
            usableHosts = usableHosts
        )
    }
}
