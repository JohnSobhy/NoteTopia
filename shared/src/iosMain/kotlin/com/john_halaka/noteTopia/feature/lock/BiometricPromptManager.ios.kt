package com.john_halaka.noteTopia.feature.lock

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCObjectVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import platform.Foundation.NSError
import platform.LocalAuthentication.LAContext
import platform.LocalAuthentication.LAPolicyDeviceOwnerAuthenticationWithBiometrics
import platform.LocalAuthentication.LAErrorBiometryLockout
import platform.LocalAuthentication.LAErrorBiometryNotAvailable
import platform.LocalAuthentication.LAErrorBiometryNotEnrolled
import platform.LocalAuthentication.LAErrorSystemCancel
import platform.LocalAuthentication.LAErrorUserCancel
import platform.LocalAuthentication.LAErrorUserFallback

@OptIn(ExperimentalForeignApi::class)
class IosBiometricPromptManager : BiometricPromptManager {

    private val resultChannel = Channel<BiometricResult>(Channel.BUFFERED)
    override val promptResults = resultChannel.receiveAsFlow()

    override fun showBiometricPrompt(title: String, description: String) {
        val context = LAContext()
        context.localizedFallbackTitle = ""

        val evaluationError: NSError?
        val canEvaluate: Boolean = memScoped {
            val errPtr = alloc<ObjCObjectVar<NSError?>>()
            val result = context.canEvaluatePolicy(
                LAPolicyDeviceOwnerAuthenticationWithBiometrics,
                error = errPtr.ptr,
            )
            evaluationError = errPtr.value
            result
        }

        if (!canEvaluate) {
            when (evaluationError?.code) {
                LAErrorBiometryNotEnrolled ->
                    resultChannel.trySend(BiometricResult.AuthenticationNotSet)
                LAErrorBiometryNotAvailable ->
                    resultChannel.trySend(BiometricResult.HardwareUnavailable)
                LAErrorBiometryLockout ->
                    resultChannel.trySend(BiometricResult.FeatureUnavailable)
                else ->
                    resultChannel.trySend(BiometricResult.HardwareUnavailable)
            }
            return
        }

        context.evaluatePolicy(
            policy = LAPolicyDeviceOwnerAuthenticationWithBiometrics,
            localizedReason = description,
        ) { success, error ->
            if (success) {
                resultChannel.trySend(BiometricResult.AuthenticationSuccess)
                return@evaluatePolicy
            }
            val result: BiometricResult = when (error?.code) {
                LAErrorUserCancel,
                LAErrorSystemCancel,
                LAErrorUserFallback,
                -> BiometricResult.AuthenticationError(error?.localizedDescription ?: "Cancelled")

                LAErrorBiometryNotEnrolled -> BiometricResult.AuthenticationNotSet
                LAErrorBiometryNotAvailable -> BiometricResult.HardwareUnavailable
                LAErrorBiometryLockout -> BiometricResult.FeatureUnavailable
                else -> BiometricResult.AuthenticationError(error?.localizedDescription ?: "Failed")
            }
            resultChannel.trySend(result)
        }
    }

    override fun canAuthenticate(): Boolean {
        val context = LAContext()
        return memScoped {
            val errPtr = alloc<ObjCObjectVar<NSError?>>()
            context.canEvaluatePolicy(
                LAPolicyDeviceOwnerAuthenticationWithBiometrics,
                error = errPtr.ptr,
            )
        }
    }
}

@Composable
actual fun rememberBiometricPromptManager(): BiometricPromptManager {
    return remember { IosBiometricPromptManager() }
}

@Composable
actual fun LaunchBiometricEnrollment(enroll: Boolean) {
    // No-op on iOS — LAContext doesn't expose a programmatic enrollment flow; the app should
    // surface a message that guides the user to the system's "Face ID & Passcode" settings.
}
