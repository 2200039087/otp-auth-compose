package com.example.otpauthapp.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.otpauthapp.ui.login.LoginScreen
import com.example.otpauthapp.ui.otp.OtpScreen
import com.example.otpauthapp.ui.session.SessionScreen
import com.example.otpauthapp.viewmodel.AuthState
import com.example.otpauthapp.viewmodel.AuthViewModel

@Composable
fun RootScreen(
    authViewModel: AuthViewModel = viewModel()
) {
    val state by authViewModel.authState.collectAsState()

    when (state) {

        is AuthState.Idle -> {
            LoginScreen(
                onSendOtp = { email ->
                    authViewModel.sendOtp(email)
                }
            )
        }

        is AuthState.OtpSent -> {
            val otpState = state as AuthState.OtpSent
            OtpScreen(
                email = otpState.email,
                expiryTime = otpState.otpExpiryTime,
                onVerifyOtp = { otp ->
                    authViewModel.verifyOtp(otpState.email, otp)
                },
                onResendOtp = {
                    authViewModel.sendOtp(otpState.email)
                }
            )
        }

        is AuthState.LoggedIn -> {
            val loggedInState = state as AuthState.LoggedIn
            SessionScreen(
                email = loggedInState.email,
                sessionStart = loggedInState.sessionStartTime,
                onLogout = {
                    authViewModel.logout(loggedInState.email)
                }
            )
        }

        is AuthState.Error -> {
            val errorState = state as AuthState.Error
            LoginScreen(
                errorMessage = errorState.message,
                onSendOtp = { email ->
                    authViewModel.sendOtp(email)
                }
            )
        }
    }
}
