package com.example.security

import org.json.JSONObject
import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

data class QrTokenPayload(
    val eventId: String,
    val kioskId: String,
    val nonce: String,
    val issuedAt: Long,
    val expireAt: Long,
    val signature: String
) {
    fun toJsonString(): String {
        val json = JSONObject()
        json.put("eventId", eventId)
        json.put("kioskId", kioskId)
        json.put("nonce", nonce)
        json.put("issuedAt", issuedAt)
        json.put("expireAt", expireAt)
        json.put("sig", signature)
        return json.toString()
    }

    companion object {
        private const val SECRET_KEY = "SmartCheckIn_Enterprise_Security_Secret_2026_Key"

        fun generate(eventId: String, kioskId: String = "KIOSK-01"): QrTokenPayload {
            val issuedAt = System.currentTimeMillis()
            val expireAt = issuedAt + 60_000L // Exactly 60 seconds
            val nonce = java.util.UUID.randomUUID().toString().substring(0, 8)
            val rawToSign = "$eventId|$kioskId|$nonce|$issuedAt|$expireAt"
            val signature = calculateHmacSha256(rawToSign, SECRET_KEY)

            return QrTokenPayload(
                eventId = eventId,
                kioskId = kioskId,
                nonce = nonce,
                issuedAt = issuedAt,
                expireAt = expireAt,
                signature = signature
            )
        }

        fun parse(jsonStr: String): QrTokenPayload? {
            return try {
                val json = JSONObject(jsonStr)
                QrTokenPayload(
                    eventId = json.getString("eventId"),
                    kioskId = json.getString("kioskId"),
                    nonce = json.getString("nonce"),
                    issuedAt = json.getLong("issuedAt"),
                    expireAt = json.getLong("expireAt"),
                    signature = json.getString("sig")
                )
            } catch (e: Exception) {
                null
            }
        }

        fun verifySignature(payload: QrTokenPayload): Boolean {
            val rawToSign = "${payload.eventId}|${payload.kioskId}|${payload.nonce}|${payload.issuedAt}|${payload.expireAt}"
            val expectedSig = calculateHmacSha256(rawToSign, SECRET_KEY)
            return expectedSig == payload.signature
        }

        private fun calculateHmacSha256(data: String, key: String): String {
            val sha256HMAC = Mac.getInstance("HmacSHA256")
            val secretKey = SecretKeySpec(key.toByteArray(Charsets.UTF_8), "HmacSHA256")
            sha256HMAC.init(secretKey)
            val hash = sha256HMAC.doFinal(data.toByteArray(Charsets.UTF_8))
            return hash.joinToString("") { "%02x".format(it) }
        }
    }
}
