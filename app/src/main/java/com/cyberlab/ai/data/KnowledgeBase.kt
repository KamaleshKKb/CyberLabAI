package com.cyberlab.ai.data

data class KnowledgeEntry(val keywords: List<String>, val answer: String)

object KnowledgeBase {
    val entries = listOf(
        KnowledgeEntry(listOf("phishing","email scam"),
            "Phishing is when an attacker impersonates a trusted entity to steal credentials or install malware. Red flags: urgency, unknown sender, look-alike domains (paypa1.com), unexpected attachments. Defenses: verify sender domain, hover links, enable MFA, never enter passwords on unfamiliar pages."),
        KnowledgeEntry(listOf("sql injection","sqli"),
            "SQL Injection (SQLi) inserts malicious SQL through input fields. Mitigation: use parameterized queries/prepared statements, input validation, least-privilege DB accounts, and WAFs. Never build SQL with string concatenation."),
        KnowledgeEntry(listOf("xss","cross site"),
            "Cross-Site Scripting (XSS) injects scripts into pages viewed by other users. Types: reflected, stored, DOM-based. Defenses: context-aware output encoding, Content-Security-Policy, HttpOnly cookies, sanitize HTML with DOMPurify."),
        KnowledgeEntry(listOf("mitm","man in the middle"),
            "Man-in-the-Middle attacks intercept traffic between two parties. Over public Wi-Fi this is easy. Defenses: HTTPS/TLS everywhere, certificate pinning on mobile, VPN on untrusted networks, HSTS."),
        KnowledgeEntry(listOf("password","strong password"),
            "Strong passwords are long (16+ chars), unique per site, and randomized. Use a password manager (Bitwarden, KeePassXC). Enable MFA on every account that supports it. Never reuse passwords — one breach exposes all."),
        KnowledgeEntry(listOf("wifi","wi-fi","public wifi"),
            "On public Wi-Fi assume traffic can be monitored. Use HTTPS, a trusted VPN, disable auto-connect, and turn off file sharing. Never log into banking on open Wi-Fi without VPN."),
        KnowledgeEntry(listOf("firewall","port"),
            "A firewall filters network traffic by rules. Open ports (22 SSH, 3389 RDP, 445 SMB) are common attack surfaces. Close unused services and use fail2ban/rate limits on exposed ports."),
        KnowledgeEntry(listOf("osint"),
            "OSINT (Open-Source Intelligence) is gathering public info from websites, social media, and registries. Useful for recon and defensive audits, but respecting privacy and legal boundaries is mandatory."),
        KnowledgeEntry(listOf("malware","ransomware","virus"),
            "Malware includes viruses, worms, trojans, ransomware, spyware. Ransomware encrypts files for payment. Defenses: offline backups (3-2-1 rule), EDR, least privilege, patch management, and phishing awareness."),
        KnowledgeEntry(listOf("mfa","2fa","multi factor"),
            "MFA (Multi-Factor Authentication) adds a second factor beyond passwords. Prefer authenticator apps or hardware keys (WebAuthn) over SMS, which is vulnerable to SIM-swap and interception."),
        KnowledgeEntry(listOf("owasp","top 10"),
            "OWASP Top 10 (2021): Broken Access Control, Cryptographic Failures, Injection, Insecure Design, Security Misconfiguration, Vulnerable Components, Auth Failures, Integrity Failures, Logging Failures, SSRF. Study each — it's the standard web-app risk catalog."),
        KnowledgeEntry(listOf("hash","encrypt","encryption"),
            "Hashing (SHA-256, bcrypt) is one-way — for passwords/integrity. Encryption (AES, RSA) is reversible with a key — for confidentiality. Never hash passwords with MD5/SHA-1; use bcrypt/argon2."),
        KnowledgeEntry(listOf("vpn"),
            "A VPN creates an encrypted tunnel between your device and a VPN server. It hides your IP from local networks but the VPN provider itself can log traffic — choose audited providers (Mullvad, ProtonVPN, IVPN).")
    )
}
