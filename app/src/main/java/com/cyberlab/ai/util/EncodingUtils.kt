package com.cyberlab.ai.util
import android.util.Base64
import java.net.URLDecoder
import java.net.URLEncoder

object EncodingUtils {
    fun encodeBase64(s: String) = Base64.encodeToString(s.toByteArray(), Base64.NO_WRAP)
    fun decodeBase64(s: String): String = try { String(Base64.decode(s, Base64.NO_WRAP)) } catch (e: Exception) { "Invalid Base64" }
    fun encodeHex(s: String) = s.toByteArray().joinToString("") { "%02x".format(it) }
    fun decodeHex(s: String): String = try { s.chunked(2).map { it.toInt(16).toByte() }.toByteArray().decodeToString() } catch (e: Exception) { "Invalid Hex" }
    fun encodeUrl(s: String) = URLEncoder.encode(s, "UTF-8")
    fun decodeUrl(s: String): String = try { URLDecoder.decode(s, "UTF-8") } catch (e: Exception) { "Invalid URL" }
}
