package com.example.otpauthapp.data

import java.util.concurrent.TimeUnit
import kotlin.random.Random

data class OtpData(
    val otp: String,
    val generatedAt: Long,
    var attempts: Int
)

sealed class OtpResult {
    object Success : OtpResult()
    data class Error(val message: String) : OtpResult()
}

class OtpManager {

    private val otpStore: MutableMap<String, OtpData> = mutableMapOf()

    private val OTP_EXPIRY_MS = TimeUnit.SECONDS.toMillis(60)
    private val MAX_ATTEMPTS = 3

    fun generateOtp(email: String): String {
        val otp = Random.nextInt(100000, 999999).toString()

        otpStore[email] = OtpData(
            otp = otp,
            generatedAt = System.currentTimeMillis(),
            attempts = 0
        )

        return otp
    }

    fun validateOtp(email: String, enteredOtp: String): OtpResult {
        val otpData = otpStore[email]
            ?: return OtpResult.Error("OTP not generated")

        if (isExpired(otpData)) {
            otpStore.remove(email)
            return OtpResult.Error("OTP expired")
        }

        if (otpData.attempts >= MAX_ATTEMPTS) {
            otpStore.remove(email)
            return OtpResult.Error("Maximum attempts exceeded")
        }

        return if (otpData.otp == enteredOtp) {
            otpStore.remove(email)
            OtpResult.Success
        } else {
            otpData.attempts++
            OtpResult.Error("Incorrect OTP")
        }
    }

    private fun isExpired(otpData: OtpData): Boolean {
        return System.currentTimeMillis() - otpData.generatedAt > OTP_EXPIRY_MS
    }
}
