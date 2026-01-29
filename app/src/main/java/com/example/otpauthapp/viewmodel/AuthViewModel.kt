package com.example.otpauthapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.otpauthapp.analytics.AnalyticsLogger
import com.example.otpauthapp.data.OtpManager
import com.example.otpauthapp.data.OtpResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val otpManager = OtpManager()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    fun sendOtp(email: String) {
        val otp = otpManager.generateOtp(email)

        AnalyticsLogger.logOtpGenerated(email)

        _authState.value = AuthState.OtpSent(
            email = email,
            otpExpiryTime = System.currentTimeMillis() + 60_000
        )

        // Debug only (remove in real apps)
        println("DEBUG OTP for $email : $otp") // For testing only
    }

    fun verifyOtp(email: String, enteredOtp: String) {
        viewModelScope.launch {
            when (val result = otpManager.validateOtp(email, enteredOtp)) {
                is OtpResult.Success -> {
                    AnalyticsLogger.logOtpValidationSuccess(email)
                    _authState.value = AuthState.LoggedIn(
                        email = email,
                        sessionStartTime = System.currentTimeMillis()
                    )
                }

                is OtpResult.Error -> {
                    AnalyticsLogger.logOtpValidationFailure(email, result.message)
                    _authState.value = AuthState.Error(result.message)
                }
            }
        }
    }

    fun logout(email: String) {
        AnalyticsLogger.logLogout(email)
        _authState.value = AuthState.Idle
    }
}
