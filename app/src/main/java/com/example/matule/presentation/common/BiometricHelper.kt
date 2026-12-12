package com.example.matule.presentation.common

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

/**
 * Вход по биометрии (отпечаток пальца или лицо) через системное окно Android.
 *
 * @property activity Activity, поверх которой показывается системное окно.
 */
class BiometricHelper(private val activity: FragmentActivity) {

    /**
     * Проверяет, можно ли использовать биометрию: на устройстве есть датчик
     * и в настройках добавлен хотя бы один отпечаток (или лицо).
     *
     * @return `true`, если биометрия доступна.
     */
    fun isAvailable(): Boolean =
        BiometricManager.from(activity).canAuthenticate(BIOMETRIC_STRONG) ==
                BiometricManager.BIOMETRIC_SUCCESS

    /**
     * Показывает системное окно биометрии. Если пользователь закрыл его или не прошёл проверку,
     * ничего не происходит: остаётся ввод PIN-кода.
     *
     * @param title заголовок окна.
     * @param subtitle пояснение под заголовком.
     * @param negativeText текст кнопки отказа (например, «Ввести PIN-код»).
     * @param onSuccess вызывается, когда биометрия подтверждена.
     */
    fun authenticate(
        title: String,
        subtitle: String,
        negativeText: String,
        onSuccess: () -> Unit
    ) {
        val prompt = BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(activity),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }
            }
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButtonText(negativeText)
            .setAllowedAuthenticators(BIOMETRIC_STRONG)
            .build()
        prompt.authenticate(info)
    }
}