package com.cyberlab.ai.util
import java.security.MessageDigest

object HashUtils {
    fun hash(algorithm: String, input: String): String {
        val md = MessageDigest.getInstance(algorithm)
        val bytes = md.digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
    val algorithms = listOf("MD5", "SHA-1", "SHA-256", "SHA-512")
}
