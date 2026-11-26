package com.example.util

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.model.PlayerProfile

object SupportContactHelper {
    const val HELPLINE_WHATSAPP_DISPLAY = "9732066695"
    const val HELPLINE_WHATSAPP_E164 = "919732066695"
    const val SUPPORT_EMAIL = "sanjaymandi290@gmail.com"
    const val OFFICIAL_UPI_ID = "9732066695@ibl"
    const val OFFICIAL_UPI_NAME = "SANJAY MANDI"
    const val YOUTUBE_CHANNEL_URL = "https://www.youtube.com/@HIT444.live9"
    const val YOUTUBE_HANDLE = "@HIT444.live9"
    const val INSTAGRAM_PROFILE_URL = "https://www.instagram.com/hit444.live?jplx=YXdtemFmMWU1dGU="
    const val INSTAGRAM_HANDLE = "@hit444.live"

    fun buildUpiPaymentIntent(
        upiId: String,
        payeeName: String,
        amountInr: Int,
        note: String = "SANJAY ESPORTS Wallet"
    ): Intent {
        val cleanUpi = upiId.trim().ifBlank { OFFICIAL_UPI_ID }
        val cleanName = payeeName.trim().ifBlank { OFFICIAL_UPI_NAME }
        val txnRef = "SNJ${System.currentTimeMillis()}"
        val upiUri = Uri.Builder()
            .scheme("upi")
            .authority("pay")
            .appendQueryParameter("pa", cleanUpi)
            .appendQueryParameter("pn", cleanName)
            .appendQueryParameter("tr", txnRef)
            .appendQueryParameter("am", amountInr.coerceAtLeast(10).toString())
            .appendQueryParameter("cu", "INR")
            .appendQueryParameter("tn", note)
            .build()
        return Intent(Intent.ACTION_VIEW, upiUri)
    }

    fun parseUpiIntentResponse(response: String?): Pair<String, String> {
        if (response.isNullOrBlank()) return "" to ""
        val params = response.split("&").mapNotNull { part ->
            val idx = part.indexOf('=')
            if (idx > 0) {
                part.substring(0, idx).lowercase() to Uri.decode(part.substring(idx + 1))
            } else {
                null
            }
        }.toMap()
        val status = params["status"].orEmpty().trim().uppercase()
        val utrDigits = listOf(params["approvalrefno"], params["txnref"], params["txnid"])
            .firstNotNullOfOrNull { raw ->
                raw?.filter(Char::isDigit)?.takeIf { it.length == 12 }
            }.orEmpty()
        return status to utrDigits
    }

    fun openUpiPayment(
        context: Context,
        upiId: String,
        payeeName: String,
        amountInr: Int,
        note: String = "SANJAY ESPORTS Wallet",
        onFeedback: (String) -> Unit
    ) {
        val cleanUpi = upiId.trim().ifBlank { OFFICIAL_UPI_ID }
        val intent = buildUpiPaymentIntent(cleanUpi, payeeName, amountInr, note).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            val chooser = Intent.createChooser(intent, "Pay ₹$amountInr via PhonePe / UPI").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (_: ActivityNotFoundException) {
            copyToClipboard(context, "UPI ID", cleanUpi)
            onFeedback("No UPI app detected — UPI ID $cleanUpi copied. Scan QR or pay via PhonePe, then submit UTR.")
        }
    }

    fun openWhatsAppSupport(
        context: Context,
        player: PlayerProfile,
        customTopic: String = "",
        onFeedback: (String) -> Unit
    ) {
        val greeting = buildString {
            append("Hello SANJAY ESPORTS Support,")
            if (player.gamerTag.isNotBlank()) {
                append("\nPlayer IGN: ").append(player.gamerTag)
            }
            if (player.freeFireUid.isNotBlank()) {
                append("\nFree Fire UID: ").append(player.freeFireUid)
            }
            if (customTopic.isNotBlank()) {
                append("\nIssue: ").append(customTopic)
            }
        }
        val url = "https://wa.me/$HELPLINE_WHATSAPP_E164?text=${Uri.encode(greeting)}"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            copyToClipboard(context, "WhatsApp Helpline", HELPLINE_WHATSAPP_DISPLAY)
            onFeedback("WhatsApp not found — helpline $HELPLINE_WHATSAPP_DISPLAY copied.")
        }
    }

    fun openEmailSupport(
        context: Context,
        player: PlayerProfile,
        subjectPrefix: String = "SANJAY ESPORTS Support Request",
        bodyDetails: String = "",
        onFeedback: (String) -> Unit
    ) {
        val body = buildString {
            append("Hello SANJAY ESPORTS Support Team,\n\n")
            if (player.gamerTag.isNotBlank()) {
                append("Player IGN: ").append(player.gamerTag).append('\n')
            }
            if (player.freeFireUid.isNotBlank()) {
                append("Free Fire UID: ").append(player.freeFireUid).append('\n')
            }
            if (bodyDetails.isNotBlank()) {
                append("\nDetails:\n").append(bodyDetails)
            }
        }
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            putExtra(Intent.EXTRA_EMAIL, arrayOf(SUPPORT_EMAIL))
            putExtra(Intent.EXTRA_SUBJECT, subjectPrefix)
            putExtra(Intent.EXTRA_TEXT, body)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            val chooser = Intent.createChooser(intent, "Email SANJAY ESPORTS Support").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (_: ActivityNotFoundException) {
            copyToClipboard(context, "Support Email", SUPPORT_EMAIL)
            onFeedback("Email app not found — $SUPPORT_EMAIL copied.")
        }
    }

    fun shareReferralInvite(
        context: Context,
        referralCode: String,
        bonusInr: Int,
        onFeedback: (String) -> Unit
    ) {
        val cleanCode = referralCode.trim().uppercase()
        if (cleanCode.isBlank()) {
            onFeedback("Referral code is loading. Please try again.")
            return
        }
        val shareText = buildString {
            append("Join me on SANJAY ESPORTS Free Fire Tournaments!\n\n")
            append("Register with Phone OTP using my Referral Code: ").append(cleanCode).append("\n")
            append("Play Solo, Duo & Squad matches (₹1 = ₹1) and win daily cash prizes!\n")
            append("Referral Bonus: ₹").append(bonusInr)
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Join SANJAY ESPORTS • Code: $cleanCode")
            putExtra(Intent.EXTRA_TEXT, shareText)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            val chooser = Intent.createChooser(intent, "Refer Friends & Earn ₹$bonusInr").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (_: ActivityNotFoundException) {
            copyToClipboard(context, "Referral Code", cleanCode)
            onFeedback("Referral code $cleanCode copied! Share it with friends.")
        }
    }

    fun openYouTubeChannel(
        context: Context,
        onFeedback: (String) -> Unit
    ) {
        openExternalUrl(
            context = context,
            url = YOUTUBE_CHANNEL_URL,
            clipboardLabel = "YouTube Channel",
            fallbackMessage = "Browser not found — YouTube link $YOUTUBE_CHANNEL_URL copied.",
            onFeedback = onFeedback
        )
    }

    fun openInstagramProfile(
        context: Context,
        onFeedback: (String) -> Unit
    ) {
        openExternalUrl(
            context = context,
            url = INSTAGRAM_PROFILE_URL,
            clipboardLabel = "Instagram Profile",
            fallbackMessage = "Browser/Instagram not found — link $INSTAGRAM_PROFILE_URL copied.",
            onFeedback = onFeedback
        )
    }

    private fun openExternalUrl(
        context: Context,
        url: String,
        clipboardLabel: String,
        fallbackMessage: String,
        onFeedback: (String) -> Unit
    ) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            copyToClipboard(context, clipboardLabel, url)
            onFeedback(fallbackMessage)
        }
    }

    fun copyToClipboard(context: Context, label: String, value: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, value))
    }
}
