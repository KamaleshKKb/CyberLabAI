package com.cyberlab.ai.ui.screens

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.cyberlab.ai.ui.theme.*
import com.cyberlab.ai.util.HashUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileChecksumScreen(nav: NavController) {
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    var fileName by remember { mutableStateOf("কোনো ফাইল সিলেক্ট করা হয়নি") }
    var fileSize by remember { mutableStateOf("") }
    var md5 by remember { mutableStateOf("") }
    var sha1 by remember { mutableStateOf("") }
    var sha256 by remember { mutableStateOf("") }
    var expected by remember { mutableStateOf("") }
    var verifyMsg by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            loading = true
            verifyMsg = ""
            md5 = ""; sha1 = ""; sha256 = ""
            scope.launch {
                withContext(Dispatchers.IO) {
                    var name = uri.lastPathSegment ?: "Selected File"
                    var sizeBytes: Long = -1
                    try {
                        ctx.contentResolver.query(uri, null, null, null, null)?.use { c ->
                            if (c.moveToFirst()) {
                                val nameIdx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                                val sizeIdx = c.getColumnIndex(OpenableColumns.SIZE)
                                if (nameIdx >= 0) name = c.getString(nameIdx) ?: name
                                if (sizeIdx >= 0) sizeBytes = c.getLong(sizeIdx)
                            }
                        }
                    } catch (_: Exception) {}

                    fileName = name
                    fileSize = if (sizeBytes > 0) "%.2f MB".format(sizeBytes / (1024.0 * 1024.0)) else "Unknown size"

                    try {
                        ctx.contentResolver.openInputStream(uri)?.use { stream ->
                            sha256 = HashUtils.hashInputStream(stream, "SHA-256")
                        }
                        ctx.contentResolver.openInputStream(uri)?.use { stream ->
                            sha1 = HashUtils.hashInputStream(stream, "SHA-1")
                        }
                        ctx.contentResolver.openInputStream(uri)?.use { stream ->
                            md5 = HashUtils.hashInputStream(stream, "MD5")
                        }
                    } catch (e: Exception) {
                        verifyMsg = "ফাইল পড়তে সমস্যা: ${e.message}"
                    }
                }
                loading = false
            }
        }
    }

    fun verifyHash() {
        val exp = expected.trim().replace(" ", "").lowercase()
        if (exp.isEmpty() || sha256.isEmpty()) {
            verifyMsg = "আগে ফাইল সিলেক্ট করুন এবং Expected হ্যাশ দিন"
            return
        }
        verifyMsg = when (exp.length) {
            32 -> if (exp == md5.lowercase()) "✅ MD5 মিলেছে — ফাইল অক্ষত" else "❌ MD5 মেলেনি"
            40 -> if (exp == sha1.lowercase()) "✅ SHA-1 মিলেছে — ফাইল অক্ষত" else "❌ SHA-1 মেলেনি"
            64 -> if (exp == sha256.lowercase()) "✅ SHA-256 মিলেছে — ফাইল অক্ষত" else "❌ SHA-256 মেলেনি"
            else -> if (exp == sha256.lowercase() || exp == sha1.lowercase() || exp == md5.lowercase())
                "✅ হ্যাশ মিলেছে" else "❌ হ্যাশের দৈর্ঘ্য সঠিক নয় বা মেলেনি"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("File / APK Checksum") },
                navigationIcon = { IconButton({ nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, null, tint = CyberText) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CyberBg, titleContentColor = CyberText)
            )
        },
        containerColor = CyberBg
    ) { p ->
        Column(Modifier.padding(p).padding(16.dp).verticalScroll(rememberScrollState())) {
            Button(
                onClick = { launcher.launch("*/*") },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberBg)
            ) { Text("Select File / APK") }

            Spacer(Modifier.height(12.dp))
            Text(fileName, color = CyberCyan, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            if (fileSize.isNotEmpty()) {
                Text("Size: $fileSize", color = CyberMuted, fontSize = 12.sp)
            }
            if (loading) {
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = CyberCyan)
                Text("হ্যাশ তৈরি হচ্ছে...", color = CyberMuted, fontSize = 12.sp)
            }

            if (sha256.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Card(colors = CardDefaults.cardColors(containerColor = CyberSurface)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text("SHA-256", color = CyberCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(sha256, color = CyberText, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("SHA-1", color = CyberCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(sha1, color = CyberText, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("MD5", color = CyberCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(md5, color = CyberText, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                        Spacer(Modifier.height(8.dp))
                        TextButton(onClick = {
                            clipboard.setText(AnnotatedString("SHA-256: $sha256\nSHA-1: $sha1\nMD5: $md5"))
                        }) { Text("হ্যাশ কপি করুন", color = CyberCyan) }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = expected,
                onValueChange = { expected = it },
                label = { Text("Expected Hash (MD5/SHA-1/SHA-256)") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = CyberText, unfocusedTextColor = CyberText,
                    focusedBorderColor = CyberCyan, unfocusedBorderColor = CyberMuted,
                    focusedLabelColor = CyberCyan, unfocusedLabelColor = CyberMuted
                )
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { verifyHash() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = CyberPurple, contentColor = CyberText)
            ) { Text("Verify Hash") }

            if (verifyMsg.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    verifyMsg,
                    color = if (verifyMsg.startsWith("✅")) CyberGreen else Color(0xFFFF5252),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
