package com.example.data

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

interface SmsOtpService {
    suspend fun sendOtpSms(phoneNumber10Digits: String, otpCode: String): Result<Unit>
}

class Fast2SmsOtpService(
    private val client: OkHttpClient = defaultClient()
) : SmsOtpService {

    override suspend fun sendOtpSms(phoneNumber10Digits: String, otpCode: String): Result<Unit> {
        val cleanPhone = phoneNumber10Digits.filter(Char::isDigit)
        val cleanOtp = otpCode.filter(Char::isDigit)
        if (!PHONE_REGEX.matches(cleanPhone)) {
            return Result.failure(IllegalArgumentException("Enter a valid 10-digit Indian mobile number."))
        }
        if (!OTP_REGEX.matches(cleanOtp)) {
            return Result.failure(IllegalArgumentException("Invalid 6-digit OTP format."))
        }

        val apiKey = BuildConfig.FAST2SMS_API_KEY.trim()
        if (apiKey.isBlank() || apiKey.equals(PLACEHOLDER_KEY, ignoreCase = true)) {
            return Result.failure(
                IllegalStateException(
                    "SMS gateway API key not configured. Add FAST2SMS_API_KEY in the AI Studio Secrets panel to send live SMS OTPs."
                )
            )
        }

        if (!FAST2SMS_ENDPOINT.startsWith("https://")) {
            return Result.failure(SecurityException("Insecure SMS endpoint blocked."))
        }

        return withContext(Dispatchers.IO) {
            try {
                val payloadJson = JSONObject().apply {
                    put("route", "otp")
                    put("variables_values", cleanOtp)
                    put("numbers", cleanPhone)
                }.toString()

                val requestBody = payloadJson.toRequestBody(JSON_MEDIA_TYPE)
                val request = Request.Builder()
                    .url(FAST2SMS_ENDPOINT)
                    .addHeader("authorization", apiKey)
                    .addHeader("accept", "application/json")
                    .post(requestBody)
                    .build()

                client.newCall(request).execute().use { response ->
                    val rawBody = response.body?.string().orEmpty()
                    val parsedJson = runCatching { JSONObject(rawBody) }.getOrNull()
                    val gatewayMessage = parsedJson?.opt("message")?.let { msg ->
                        when (msg) {
                            is org.json.JSONArray -> (0 until msg.length()).joinToString("; ") { idx ->
                                msg.optString(idx)
                            }
                            else -> msg.toString()
                        }
                    }.orEmpty().trim()

                    if (!response.isSuccessful) {
                        val safeReason = gatewayMessage.ifBlank { "HTTP ${response.code}" }
                        return@withContext Result.failure(
                            IllegalStateException("SMS OTP delivery failed ($safeReason).")
                        )
                    }

                    val delivered = parsedJson?.optBoolean("return", false) == true
                    if (!delivered) {
                        val safeReason = gatewayMessage.ifBlank { "Gateway rejected SMS request." }
                        return@withContext Result.failure(
                            IllegalStateException("SMS OTP not sent: $safeReason")
                        )
                    }

                    Result.success(Unit)
                }
            } catch (ioEx: IOException) {
                Result.failure(
                    IllegalStateException(
                        "Network error while sending SMS OTP. Check internet connection and try again.",
                        ioEx
                    )
                )
            } catch (ex: Exception) {
                Result.failure(
                    IllegalStateException(ex.message ?: "Unable to send SMS OTP right now.", ex)
                )
            }
        }
    }

    companion object {
        private const val FAST2SMS_ENDPOINT = "https://www.fast2sms.com/dev/bulkV2"
        private const val PLACEHOLDER_KEY = "YOUR_FAST2SMS_API_KEY"
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
        private val PHONE_REGEX = Regex("^\\d{10}$")
        private val OTP_REGEX = Regex("^\\d{6}$")

        private fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }
}
