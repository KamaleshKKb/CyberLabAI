package com.cyberlab.ai.util
import kotlin.math.log2

data class PasswordReport(val score: Int, val entropy: Double, val label: String, val issues: List<String>, val tips: List<String>)

object PasswordAnalyzer {
    private val commonWords = listOf("password","123456","qwerty","admin","letmein","welcome","abc123","iloveyou","monkey","dragon")
    private val keyboardRuns = listOf("qwerty","asdf","zxcv","1234","abcd")

    fun analyze(pw: String): PasswordReport {
        if (pw.isEmpty()) return PasswordReport(0, 0.0, "Empty", listOf("No password entered"), listOf())
        var pool = 0
        if (pw.any { it.isLowerCase() }) pool += 26
        if (pw.any { it.isUpperCase() }) pool += 26
        if (pw.any { it.isDigit() }) pool += 10
        if (pw.any { !it.isLetterOrDigit() }) pool += 32
        val entropy = if (pool > 0) pw.length * log2(pool.toDouble()) else 0.0

        val issues = mutableListOf<String>()
        val tips = mutableListOf<String>()
        val lower = pw.lowercase()
        if (pw.length < 12) { issues += "Shorter than 12 characters"; tips += "Use 12+ characters." }
        if (commonWords.any { lower.contains(it) }) { issues += "Contains a very common word/pattern"; tips += "Avoid dictionary words." }
        if (keyboardRuns.any { lower.contains(it) }) { issues += "Contains keyboard sequence"; tips += "Avoid qwerty/1234 patterns." }
        if (pw.all { it.isDigit() }) { issues += "Digits only"; tips += "Mix letters, digits, symbols." }
        if (pw.any { it.isDigit() } && pw.all { it.isDigit() || it.isLetter() }) { issues += "No symbols"; tips += "Add symbols like !@#$%." }
        if (Regex("(.)\\1{2,}").containsMatchIn(pw)) { issues += "Repeated characters"; tips += "Avoid aaa/111 runs." }

        val score = when {
            entropy < 28 -> 1; entropy < 40 -> 2; entropy < 60 -> 3; entropy < 80 -> 4; else -> 5
        }
        val label = when (score) { 1 -> "Very Weak"; 2 -> "Weak"; 3 -> "Fair"; 4 -> "Strong"; else -> "Excellent" }
        return PasswordReport(score, entropy, label, issues, tips)
    }
}
