package com.cyberlab.ai.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cyberlab.ai.ui.theme.CyberCyan
import com.cyberlab.ai.ui.theme.CyberPurple

object HistoryManager {
    private const val PREF = "cyberlab_history_pref"
    private const val KEY = "history_items"
    private const val SEP = "|||"
    private const val MAX_ITEMS = 30

    fun add(context: Context, title: String, detail: String) {
        val prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        val current = prefs.getString(KEY, "") ?: ""
        val entry = "$title$SEP$detail"
        val list = (listOf(entry) + current.split("\n").filter { it.isNotBlank() })
            .distinct()
            .take(MAX_ITEMS)
        prefs.edit().putString(KEY, list.joinToString("\n")).apply()
    }

    fun getAll(context: Context): List<Pair<String, String>> {
        val prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY, "") ?: ""
        return raw.split("\n").filter { it.contains(SEP) }.map {
            val parts = it.split(SEP)
            (parts.getOrElse(0) { "Item" }) to parts.getOrElse(1) { "" }
        }
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().clear().apply()
    }
}

fun shareText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Share via"))
}

@Composable
fun CopyShareRow(text: String) {
    val clipboard = LocalClipboardManager.current
    val ctx = LocalContext.current
    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
        TextButton(onClick = { clipboard.setText(AnnotatedString(text)) }) {
            Icon(Icons.Default.ContentCopy, null, tint = CyberCyan, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Copy", color = CyberCyan, fontSize = 12.sp)
        }
        TextButton(onClick = { shareText(ctx, text) }) {
            Icon(Icons.Default.Share, null, tint = CyberPurple, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Share", color = CyberPurple, fontSize = 12.sp)
        }
    }
}
