package com.cyberlab.ai.util
import com.cyberlab.ai.data.KnowledgeBase

object AIEngine {
    fun ask(question: String): String {
        val q = question.lowercase().trim()
        if (q.isEmpty()) return "Ask me about phishing, SQLi, XSS, password security, Wi-Fi, MFA, hashing, VPN, OWASP Top 10, or OSINT."
        val best = KnowledgeBase.entries.maxByOrNull { entry ->
            entry.keywords.count { q.contains(it) }
        }
        return if (best != null && best.keywords.any { q.contains(it) }) best.answer
        else "I don't have a specific answer, but these topics are in my knowledge base: " +
             KnowledgeBase.entries.flatMap { it.keywords }.distinct().take(15).joinToString(", ") +
             ". Try rephrasing."
    }
}
