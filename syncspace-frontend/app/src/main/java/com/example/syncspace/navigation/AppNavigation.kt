package com.example.syncspace.navigation

import android.widget.Toast
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.syncspace.network.LoginRequest
import com.example.syncspace.network.RegisterRequest
import com.example.syncspace.network.RetrofitClient
import com.example.syncspace.ui.screens.ForgotPasswordScreen
import com.example.syncspace.ui.screens.LoginScreen
import com.example.syncspace.ui.screens.MainScreen
import com.example.syncspace.ui.screens.OnboardingScreen
import com.example.syncspace.ui.screens.RegisterScreen
import com.example.syncspace.ui.screens.SplashScreen
import com.example.syncspace.ui.screens.ChatScreen
import com.example.syncspace.ui.screens.VerificationCodeScreen
import kotlinx.coroutines.launch

enum class Screen {
    Splash,
    Onboarding,
    Login,
    Register,
    Verification,
    ForgotPassword,
    Chat,
    Main
}

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var currentScreen by remember { mutableStateOf(Screen.Splash) }
    var userEmail by remember { mutableStateOf("") }
    var loggedInUserName by remember { mutableStateOf("") }
    var verificationSource by remember { mutableStateOf(Screen.Register) }
    var authToken by remember { mutableStateOf("") }
    var loggedInUserId by remember { mutableLongStateOf(-1L) }
    var isLoading by remember { mutableStateOf(false) }

    val registeredUsers = remember {
        mutableStateListOf(
            "mertkahveci@gmail.com",
            "test@gmail.com",
            "user@syncspace.com",
            "admin@syncspace.com"
        )
    }
    val registeredUserNames = remember { mutableStateMapOf<String, String>() }

    var loginErrorMessage by remember { mutableStateOf<String?>(null) }
    var otpErrorMessage by remember { mutableStateOf<String?>(null) }
    var forgotPasswordErrorMessage by remember { mutableStateOf<String?>(null) }

    Crossfade(targetState = currentScreen, label = "screen_transition") { screen ->
        when (screen) {
            Screen.Splash -> SplashScreen(
                onTimeout = { currentScreen = Screen.Onboarding }
            )

            Screen.Onboarding -> OnboardingScreen(
                onLoginClick = {
                    loginErrorMessage = null
                    currentScreen = Screen.Login
                },
                onRegisterClick = { currentScreen = Screen.Register }
            )

            Screen.Login -> LoginScreen(
                onBackClick = { currentScreen = Screen.Onboarding },
                onLoginClick = { email, password ->
                    if (isLoading) return@LoginScreen
                    val cleanEmail = email.trim()
                    if (cleanEmail.isBlank() || password.isBlank() || (!cleanEmail.contains("@") && cleanEmail.length < 3) || password.length < 6) {
                        loginErrorMessage = "Your password or gmail/username is wrong"
                        return@LoginScreen
                    }
                    isLoading = true
                    coroutineScope.launch {
                        try {
                            val response = RetrofitClient.apiService.login(
                                LoginRequest(email = cleanEmail, password = password)
                            )
                            if (response.isSuccessful && response.body() != null) {
                                val data = response.body()!!
                                val resolvedName = registeredUserNames[cleanEmail.lowercase()]
                                    ?: data.name.takeIf { it.isNotBlank() && !it.equals("User", ignoreCase = true) }
                                    ?: cleanEmail.substringBefore("@")
                                loginErrorMessage = null
                                authToken = data.token
                                loggedInUserId = data.userId
                                loggedInUserName = resolvedName
                                userEmail = data.email.ifBlank { cleanEmail }
                                otpErrorMessage = null
                                verificationSource = Screen.Login
                                Toast.makeText(context, "Login sukses! Halo $resolvedName", Toast.LENGTH_SHORT).show()
                                currentScreen = Screen.Verification
                            } else {
                                loginErrorMessage = "Your password or gmail/username is wrong"
                            }
                        } catch (e: Exception) {
                            Toast.makeText(context, "Koneksi error: ${e.message}", Toast.LENGTH_LONG).show()
                        } finally {
                            isLoading = false
                        }
                    }
                },
                onForgotPasswordClick = {
                    forgotPasswordErrorMessage = null
                    currentScreen = Screen.ForgotPassword
                },
                onGoogleSignInClick = {
                    Toast.makeText(context, "Continue with Google clicked", Toast.LENGTH_SHORT).show()
                },
                onRegisterClick = {
                    loginErrorMessage = null
                    currentScreen = Screen.Register
                },
                errorMessage = loginErrorMessage
            )

            Screen.Register -> RegisterScreen(
                onBackClick = { currentScreen = Screen.Onboarding },
                onRegisterClick = { username, email, password ->
                    if (isLoading) return@RegisterScreen
                    isLoading = true
                    coroutineScope.launch {
                        try {
                            val cleanEmail = email.trim()
                            val cleanUsername = username.trim()
                            val response = RetrofitClient.apiService.register(
                                RegisterRequest(
                                    name = cleanUsername,
                                    email = cleanEmail,
                                    password = password
                                )
                            )
                            if (response.isSuccessful && response.body() != null) {
                                val data = response.body()!!
                                authToken = data.token
                                loggedInUserId = data.userId
                                loggedInUserName = cleanUsername.ifBlank { data.name }
                                userEmail = data.email.ifBlank { cleanEmail }
                                if (cleanEmail.isNotEmpty() && !registeredUsers.contains(cleanEmail)) {
                                    registeredUsers.add(cleanEmail)
                                }
                                if (cleanEmail.isNotEmpty() && cleanUsername.isNotEmpty()) {
                                    registeredUserNames[cleanEmail.lowercase()] = cleanUsername
                                }
                                otpErrorMessage = null
                                verificationSource = Screen.Register
                                Toast.makeText(context, "Akun ${loggedInUserName} berhasil dibuat!", Toast.LENGTH_SHORT).show()
                                currentScreen = Screen.Verification
                            } else {
                                Toast.makeText(context, "Register gagal (${response.code()})", Toast.LENGTH_LONG).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(context, "Koneksi error: ${e.message}", Toast.LENGTH_LONG).show()
                        } finally {
                            isLoading = false
                        }
                    }
                },
                onGoogleSignInClick = {
                    Toast.makeText(context, "Continue with Google clicked", Toast.LENGTH_SHORT).show()
                },
                onLoginClick = {
                    loginErrorMessage = null
                    currentScreen = Screen.Login
                }
            )

            Screen.Verification -> VerificationCodeScreen(
                email = userEmail,
                onBackClick = { currentScreen = verificationSource },
                onVerifyClick = { code ->
                    if (code.length < 4 || code != "1234") {
                        otpErrorMessage = "Verification code is wrong. Please check and try again."
                    } else {
                        otpErrorMessage = null
                        if (verificationSource == Screen.Register) {
                            Toast.makeText(context, "Registration verified! Please log in.", Toast.LENGTH_SHORT).show()
                            currentScreen = Screen.Login
                        } else {
                            currentScreen = Screen.Main
                        }
                    }
                },
                onResendCodeClick = {
                    otpErrorMessage = null
                    Toast.makeText(context, "Verification code resent! (Code: 1234)", Toast.LENGTH_SHORT).show()
                },
                errorMessage = otpErrorMessage
            )

            Screen.ForgotPassword -> ForgotPasswordScreen(
                onBackClick = { currentScreen = Screen.Login },
                onSendResetLinkClick = { email ->
                    val cleanEmail = email.trim().lowercase()
                    if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
                        forgotPasswordErrorMessage = "Please enter a valid email address."
                    } else {
                        val isRegistered = registeredUsers.any { it.equals(cleanEmail, ignoreCase = true) }
                        if (!isRegistered) {
                            forgotPasswordErrorMessage = "This email is not registered"
                        } else {
                            forgotPasswordErrorMessage = null
                            Toast.makeText(context, "Reset link sent! Please check your email.", Toast.LENGTH_SHORT).show()
                            currentScreen = Screen.Login
                        }
                    }
                },
                onLoginClick = { currentScreen = Screen.Login },
                errorMessage = forgotPasswordErrorMessage
            )

            Screen.Main -> MainScreen(
                userName = loggedInUserName,
                userEmail = userEmail,
                onLogout = {
                    authToken = ""
                    loggedInUserId = -1L
                    loginErrorMessage = null
                    currentScreen = Screen.Login
                }
            )
            Screen.Chat -> ChatScreen(
                onBackClick = { currentScreen = Screen.Onboarding }
            )
        }
    }
}
