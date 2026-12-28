package com.example.data.remote

import com.example.util.TurkishUtils
import com.example.util.ValidationUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

sealed class WhatsAppSendResult {
    data class Success(val statusCode: Int, val detail: String) : WhatsAppSendResult()
    data class Failure(val reason: String) : WhatsAppSendResult()
}

class WhatsAppService(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()
) {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun sendThankYouMessage(
        endpointUrl: String,
        rawPhone: String,
        message: String,
        donorName: String,
        bloodType: String,
        dateDisplay: String
    ): WhatsAppSendResult = withContext(Dispatchers.IO) {
        val cleanUrl = endpointUrl.trim()
        if (!ValidationUtils.isValidEndpointUrl(cleanUrl)) {
            return@withContext WhatsAppSendResult.Failure("Geçersiz API adresi: $cleanUrl")
        }

        val normalizedPhone = TurkishUtils.normalizePhoneForWhatsApp(rawPhone)
        if (normalizedPhone.length < 10) {
            return@withContext WhatsAppSendResult.Failure("Geçersiz telefon numarası")
        }

        val payload = JSONObject().apply {
            put("phone", normalizedPhone)
            put("message", message)
            put("name", donorName)
            put("bloodType", bloodType)
            put("date", dateDisplay)
        }

        val request = Request.Builder()
            .url(cleanUrl)
            .post(payload.toString().toRequestBody(jsonMediaType))
            .header("Accept", "application/json")
            .header("Content-Type", "application/json")
            .build()

        try {
            client.newCall(request).execute().use { response ->
                val bodyPreview = response.body?.string()?.take(180).orEmpty()
                if (response.isSuccessful) {
                    WhatsAppSendResult.Success(
                        statusCode = response.code,
                        detail = if (bodyPreview.isNotBlank()) "HTTP ${response.code}: $bodyPreview"
                        else "HTTP ${response.code} — Gönderildi"
                    )
                } else {
                    WhatsAppSendResult.Failure(
                        "HTTP ${response.code}${if (bodyPreview.isNotBlank()) " — $bodyPreview" else " hata döndü"}"
                    )
                }
            }
        } catch (e: IOException) {
            WhatsAppSendResult.Failure("Sunucuya ulaşılamadı (${e.localizedMessage ?: "Bağlantı hatası"})")
        } catch (e: IllegalArgumentException) {
            WhatsAppSendResult.Failure("Geçersiz istek URL'si")
        }
    }
}
