package com.john_halaka.noteTopia.feature.lock

import androidx.compose.runtime.Composable
import kotlinx.coroutines.flow.Flow

sealed interface BiometricResult {
    data object HardwareUnavailable : BiometricResult
    data object FeatureUnavailable : BiometricResult
    data class AuthenticationError(val error: String) : BiometricResult
    data object AuthenticationFailed : BiometricResult
    data object AuthenticationSuccess : BiometricResult
    data object AuthenticationNotSet : BiometricResult
}

interface BiometricPromptManager {
    val promptResults: Flow<BiometricResult>
    fun showBiometricPrompt(title: String, description: String)
    fun canAuthenticate(): Boolean
}

@Composable
expect fun rememberBiometricPromptManager(): BiometricPromptManager

/**
 * On Android (API 30+), launches `Settings.ACTION_BIOMETRIC_ENROLL` so the user can register a
 * fingerprint/face. Triggered when the manager reports `AuthenticationNotSet`. No-op on iOS and
 * on Android API < 30 (legacy gating — pre-30 devices fall back to the platform's own enrollment
 * UI, not the explicit intent).
 */
@Composable
expect fun LaunchBiometricEnrollment(enroll: Boolean)
