package com.example.parser

import com.example.data.model.ParsedPayment
import com.example.data.model.SupportedUpiApps
import kotlin.math.roundToLong

object UpiNotificationParser {

    private const val MAX_INPUT_CHARS = 512

    private val CURRENCY_AMOUNT_REGEX = Regex(
        pattern = """(?:₹|rs\.?|inr)\s*([0-9][0-9,]*(?:\.[0-9]{1,2})?)""",
        option = RegexOption.IGNORE_CASE,
    )

    private val CREDIT_KEYWORDS = listOf(
        "received",
        "credited",
        "has credited",
        "paid you",
        "sent you",
        "deposited",
        "got paid",
        "payment received",
        "received payment",
        "received money",
        "has sent",
        "transferred to your",
        "money received",
        "cr by",
        "upi/cr",
        "imps/cr",
        "neft/cr",
        "wallet loaded",
        "amount credited",
    )

    private val IGNORE_KEYWORDS = listOf(
        "paid to",
        "sent to",
        "debited",
        "withdrawn",
        "payment failed",
        "failed",
        "declined",
        "requested",
        "request from",
        "collect request",
        "otp",
        "one time password",
        "verification code",
        "bill due",
        "reminder",
        "offer",
        "scratch card",
        "win up to",
        "flat ₹",
        "get ₹",
        "cashback offer",
    )

    private val PAYER_PATTERNS = listOf(
        Regex("""^([A-Za-z][A-Za-z .'-]{1,36}?)\s+(?:paid you|sent you|has sent)\b""", RegexOption.IGNORE_CASE),
        Regex("""\b(?:received|credited)\b.*?\b(?:from|by)\s+([A-Za-z][A-Za-z0-9 .'-]{1,36}?)(?:\s+(?:on|via|to|in|upi|ref|utr|a/c|\.)|$)""", RegexOption.IGNORE_CASE),
        Regex("""\bfrom\s+([A-Za-z][A-Za-z0-9 .'-]{1,32}?)(?:\s+(?:via|on|to|in|ref|utr|\.)|$)""", RegexOption.IGNORE_CASE),
    )

    private val CONTROL_CHARS_REGEX = Regex("""[\p{Cntrl}&&[^\n\t ]]""")

    fun sanitizeInput(raw: String?): String {
        if (raw.isNullOrEmpty()) return ""
        return CONTROL_CHARS_REGEX.replace(raw, "")
            .trim()
            .take(MAX_INPUT_CHARS)
    }

    fun parse(
        packageName: String,
        title: String?,
        text: String?,
        bigText: String? = null,
    ): ParsedPayment? {
        val safeTitle = sanitizeInput(title)
        val safeText = sanitizeInput(text)
        val safeBigText = sanitizeInput(bigText)

        val combined = listOf(safeTitle, safeText, safeBigText)
            .filter { it.isNotEmpty() }
            .distinct()
            .joinToString(" - ")
            .take(MAX_INPUT_CHARS)

        if (combined.isBlank()) return null

        val lower = combined.lowercase()
        val hasCreditKeyword = CREDIT_KEYWORDS.any { lower.contains(it) }
        if (!hasCreditKeyword) return null

        val isOutgoingOrPromo = IGNORE_KEYWORDS.any { lower.contains(it) }
        val stronglyIncoming = lower.contains("paid you") ||
            lower.contains("sent you") ||
            lower.contains("payment received") ||
            lower.contains("credited with") ||
            lower.contains("credited by") ||
            lower.contains("received ₹") ||
            lower.contains("received rs")
        if (isOutgoingOrPromo && !stronglyIncoming) return null

        val amountMatch = CURRENCY_AMOUNT_REGEX.find(combined) ?: return null
        val cleanedNumber = amountMatch.groupValues[1].replace(",", "")
        val rupees = cleanedNumber.toDoubleOrNull() ?: return null
        if (!rupees.isFinite() || rupees <= 0.0 || rupees > 10_000_000.0) return null

        val amountPaise = (rupees * 100.0).roundToLong()
        val payer = extractPayerName(safeTitle, combined)

        return ParsedPayment(
            amountPaise = amountPaise,
            payerName = payer,
            appPackage = packageName.take(128),
            appName = SupportedUpiApps.displayNameFor(packageName),
            rawText = combined.take(240),
        )
    }

    private fun extractPayerName(title: String, combined: String): String {
        for (pattern in PAYER_PATTERNS) {
            val match = pattern.find(combined) ?: continue
            val candidate = match.groupValues[1]
                .replace(Regex("""\s+"""), " ")
                .trim(' ', '-', ':', '.', ',')
            val lower = candidate.lowercase()
            val invalid = lower in setOf("your", "you", "bank", "upi", "account", "a/c", "inr", "rs", "payment")
            if (!invalid && candidate.length >= 2) {
                return candidate.split(" ")
                    .filter { it.isNotBlank() }
                    .joinToString(" ") { word ->
                        word.replaceFirstChar { it.titlecase() }
                    }
                    .take(36)
            }
        }
        if (title.isNotEmpty() && !title.contains("₹") && title.length in 2..28) {
            return title
        }
        return "UPI Payer"
    }
}
