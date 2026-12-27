package com.cyberlab.ai.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.cyberlab.ai.ui.theme.*

data class LabTrack(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val color: Color,
    val steps: List<String>,
    val commands: List<String> = emptyList(),
    val learn: String
)

val labTracks = listOf(
    LabTrack(
        title = "OWASP Juice Shop",
        subtitle = "নিজের PC-তে Docker দিয়ে ওয়েব ল্যাব",
        icon = Icons.Default.Computer,
        color = CyberCyan,
        steps = listOf(
            "১. PC-তে Docker Desktop ইনস্টল করুন।",
            "২. নিচের কমান্ড চালিয়ে Juice Shop চালু করুন।",
            "৩. PC-র লোকাল IP বের করুন (ipconfig / ifconfig)।",
            "৪. ফোন ও PC একই Wi-Fi-তে রেখে ব্রাউজারে যান: http://PC-IP:3000",
            "৫. Score Board থেকে ধাপে ধাপে চ্যালেঞ্জ সমাধান করুন।"
        ),
        commands = listOf("docker run -d -p 3000:3000 bkimminich/juice-shop"),
        learn = "শিখবেন: SQLi, XSS, Broken Auth, Access Control ও Business Logic flaws।"
    ),
    LabTrack(
        title = "DVWA (Damn Vulnerable Web App)",
        subtitle = "সবচেয়ে জনপ্রিয় শিক্ষার ওয়েব ল্যাব",
        icon = Icons.Default.Security,
        color = CyberPurple,
        steps = listOf(
            "১. নিচের Docker কমান্ড চালান।",
            "২. ব্রাউজারে যান: http://PC-IP:8080",
            "৩. ডিফল্ট লগইন: admin / password",
            "৪. DVWA Security থেকে level = Low করুন।",
            "৫. SQLi, XSS, Command Injection প্র্যাকটিস করুন।"
        ),
        commands = listOf("docker run -d -p 8080:80 vulnerables/web-dvwa"),
        learn = "শিখবেন: দুর্বলতা কীভাবে তৈরি হয় ও কোডে কীভাবে ঠিক করতে হয়।"
    ),
    LabTrack(
        title = "PortSwigger Web Security Academy",
        subtitle = "ফ্রি ব্রাউজার-ভিত্তিক অফিসিয়াল ল্যাব",
        icon = Icons.Default.Cloud,
        color = CyberGreen,
        steps = listOf(
            "১. ব্রাউজারে যান: portswigger.net/web-security",
            "২. ফ্রি অ্যাকাউন্ট খুলুন।",
            "৩. SQLi, XSS, CSRF, SSRF টপিক বেছে নিন।",
            "৪. প্রতিটি টপিকের ল্যাব চ্যালেঞ্জ সমাধান করুন।"
        ),
        commands = listOf("https://portswigger.net/web-security"),
        learn = "শিখবেন: রিয়েল-ওয়ার্ল্ড ওয়েব সিকিউরিটি ও Burp Suite ব্যবহার।"
    ),
    LabTrack(
        title = "TryHackMe / Hack The Box",
        subtitle = "গাইডেড CTF ও রুম-বেইজড শেখা",
        icon = Icons.Default.School,
        color = CyberCyan,
        steps = listOf(
            "১. tryhackme.com-এ ফ্রি অ্যাকাউন্ট খুলুন।",
            "২. Pre Security ও Complete Beginner পাথ শুরু করুন।",
            "৩. প্রতিটি রুমের মেশিনে টুল চালিয়ে প্র্যাকটিস করুন।",
            "৪. Hack The Box-এ Starting Point মেশিন ফ্রি।"
        ),
        commands = listOf("https://tryhackme.com", "https://www.hackthebox.com"),
        learn = "শিখবেন: Enumeration, exploitation ধারণা ও privilege escalation basics।"
    ),
    LabTrack(
        title = "Termux (Android-এ নিজের ল্যাব)",
        subtitle = "ফোনেই Python ও লোকাল ওয়েব সার্ভার",
        icon = Icons.Default.Terminal,
        color = CyberPurple,
        steps = listOf(
            "১. F-Droid থেকে Termux ইনস্টল করুন।",
            "২. নিচের কমান্ড দিয়ে Python ও nmap ইনস্টল করুন।",
            "৩. লোকাল সার্ভার চালান এবং ব্রাউজারে 127.0.0.1:8080 খুলুন।",
            "৪. শুধু নিজের ফোনের localhost-এ সীমাবদ্ধ থাকুন।"
        ),
        commands = listOf(
            "pkg update && pkg upgrade -y",
            "pkg install python nmap -y",
            "python -m http.server 8080"
        ),
        learn = "শিখবেন: Linux কমান্ডলাইন ও লোকাল ওয়েব সার্ভার টেস্টিং।"
    )
)

val labGoldenRules = listOf(
    "শুধু নিজের ডিভাইস, রাউটার ও নিজের তৈরি VM/কন্টেইনারে টেস্ট করুন।",
    "ল্যাবের জন্য isolated VM বা আলাদা Guest Wi-Fi ব্যবহার করুন।",
    "অনুমতি ছাড়া অন্যের সিস্টেমে স্ক্যান/অ্যাক্সেস করা আইনত দণ্ডনীয়।",
    "শেখার সেরা জায়গা: PortSwigger, TryHackMe, HTB, Juice Shop, DVWA।"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabGuideScreen(nav: NavController) {
    val clipboard = LocalClipboardManager.current
    var expanded by remember { mutableStateOf<Int?>(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Local Lab Guide", fontWeight = FontWeight.Bold)
                        Text("নিরাপদ ও বৈধ প্র্যাকটিস সেটআপ", fontSize = 11.sp, color = CyberMuted)
                    }
                },
                navigationIcon = {
                    IconButton({ nav.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, null, tint = CyberText)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CyberBg, titleContentColor = CyberText
                )
            )
        },
        containerColor = CyberBg
    ) { p ->
        Column(
            Modifier.padding(p).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(colors = CardDefaults.cardColors(containerColor = CyberSurface)) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Science, null, tint = CyberCyan)
                        Spacer(Modifier.width(8.dp))
                        Text("গোল্ডেন রুলস", color = CyberCyan, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    labGoldenRules.forEach { rule ->
                        Text("• $rule", color = CyberText, fontSize = 13.sp, modifier = Modifier.padding(vertical = 2.dp))
                    }
                }
            }

            Text("ল্যাব ট্র্যাকগুলো", color = CyberCyan, fontWeight = FontWeight.Bold, fontSize = 14.sp)

            labTracks.forEachIndexed { idx, track ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberSurface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = track.color.copy(alpha = 0.15f),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(track.icon, null, tint = track.color)
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(track.title, color = CyberText, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                Text(track.subtitle, color = CyberMuted, fontSize = 11.sp)
                            }
                            IconButton(onClick = { expanded = if (expanded == idx) null else idx }) {
                                Icon(
                                    if (expanded == idx) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    null, tint = CyberCyan
                                )
                            }
                        }

                        if (expanded == idx) {
                            Spacer(Modifier.height(12.dp))
                            HorizontalDivider(color = Color(0xFF1E2540))
                            Spacer(Modifier.height(12.dp))

                            Text("ধাপসমূহ", color = CyberCyan, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Spacer(Modifier.height(4.dp))
                            track.steps.forEach { step ->
                                Text(step, color = CyberText, fontSize = 13.sp, modifier = Modifier.padding(vertical = 3.dp))
                            }

                            if (track.commands.isNotEmpty()) {
                                Spacer(Modifier.height(10.dp))
                                Text("কমান্ড / লিংক (কপি করুন)", color = CyberCyan, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Spacer(Modifier.height(4.dp))
                                track.commands.forEach { cmd ->
                                    Surface(
                                        shape = MaterialTheme.shapes.small,
                                        color = CyberBg,
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                                    ) {
                                        Row(
                                            Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                cmd,
                                                color = CyberGreen,
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 11.sp,
                                                modifier = Modifier.weight(1f)
                                            )
                                            IconButton(
                                                onClick = { clipboard.setText(AnnotatedString(cmd)) },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.ContentCopy,
                                                    contentDescription = "Copy",
                                                    tint = CyberMuted,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(10.dp))
                            Card(colors = CardDefaults.cardColors(containerColor = track.color.copy(alpha = 0.1f))) {
                                Text(
                                    "🎯 ${track.learn}",
                                    color = CyberText,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
