package com.example.otpauthapp.viewmodel

sealed class AuthState {

    object Idle : AuthState()

    data class OtpSent(
        val email: String,
        val otpExpiryTime: Long
    ) : AuthState()

    data class LoggedIn(
        val email: String,
        val sessionStartTime: Long
    ) : AuthState()

    data class Error(
        val message: String
    ) : AuthState()
}
