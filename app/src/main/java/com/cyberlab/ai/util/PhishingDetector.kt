package com.cyberlab.ai.util

data class PhishingResult(val risk: Int, val verdict: String, val reasons: List<String>)

object PhishingDetector {
    private val suspiciousTlds = listOf(".tk",".ml",".ga",".cf",".gq",".xyz",".top",".click",".zip")
    private val brands = listOf("paypal","google","facebook","amazon","apple","microsoft","bank","netflix","instagram")
    private val urlShorteners = listOf("bit.ly","t.co","tinyurl","goo.gl","is.gd","shorturl")

    fun analyze(raw: String): PhishingResult {
        val url = raw.trim().lowercase()
        if (url.isEmpty()) return PhishingResult(0, "Enter a URL", emptyList())
        val reasons = mutableListOf<String>()
        var risk = 0

        if (url.contains("@")) { risk += 25; reasons += "Contains '@' (credential trick)" }
        if (url.startsWith("http://")) { risk += 15; reasons += "Uses plain HTTP (no TLS)" }
        if (Regex("\\d{1,3}(\\.\\d{1,3}){3}").containsMatchIn(url)) { risk += 25; reasons += "Host is a raw IP address" }
        if (url.length > 75) { risk += 10; reasons += "Very long URL" }
        if (url.count { it == '-' } > 3) { risk += 15; reasons += "Many hyphens in URL" }
        if (suspiciousTlds.any { url.contains(it) }) { risk += 25; reasons += "Suspicious TLD" }
        if (urlShorteners.any { url.contains(it) }) { risk += 20; reasons += "URL shortener hides destination" }
        brands.forEach { b ->
            if (url.contains(b) && !url.startsWith("https://www.$b") && !url.startsWith("https://$b")) {
                risk += 20; reasons += "Brand '$b' appears but not as official domain"
            }
        }
        if (url.contains("login") || url.contains("verify") || url.contains("secure")) {
            if (!url.startsWith("https://")) { risk += 10; reasons += "Sensitive keyword without HTTPS" }
        }
        risk = risk.coerceAtMost(100)
        val verdict = when {
            risk >= 70 -> "HIGH RISK — Likely phishing"
            risk >= 40 -> "SUSPICIOUS — Verify before use"
            risk >= 15 -> "LOW RISK — Minor concerns"
            else -> "Looks safe"
        }
        return PhishingResult(risk, verdict, reasons)
    }
}
