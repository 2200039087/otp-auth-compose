package com.example.otpauthapp.analytics

import timber.log.Timber

object AnalyticsLogger {

    fun logOtpGenerated(email: String) {
        Timber.d("OTP generated for email: $email")
    }

    fun logOtpValidationSuccess(email: String) {
        Timber.d("OTP validation SUCCESS for email: $email")
    }

    fun logOtpValidationFailure(email: String, reason: String) {
        Timber.d("OTP validation FAILURE for email: $email | Reason: $reason")
    }

    fun logLogout(email: String) {
        Timber.d("User logged out: $email")
    }
}
