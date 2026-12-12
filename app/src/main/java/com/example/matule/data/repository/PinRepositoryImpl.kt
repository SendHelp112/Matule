package com.example.matule.data.repository

import com.example.matule.data.local.AppPreferences
import com.example.matule.data.local.PrefKeys
import com.example.matule.domain.repository.PinRepository
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Реализация [PinRepository]: хранит хэш PIN-кода со случайной солью.
 *
 * @property preferences Хранилище на устройстве.
 */
class PinRepositoryImpl(
    private val preferences: AppPreferences
) : PinRepository {

    override fun hasPin(): Boolean = preferences.getString(PrefKeys.PIN_HASH) != null

    override fun savePin(pin: String) {
        val salt = newSalt()
        preferences.putString(PrefKeys.PIN_SALT, salt)
        preferences.putString(PrefKeys.PIN_HASH, hash(pin, salt))
    }

    override fun verifyPin(pin: String): Boolean {
        val salt = preferences.getString(PrefKeys.PIN_SALT) ?: return false
        val stored = preferences.getString(PrefKeys.PIN_HASH) ?: return false
        return MessageDigest.isEqual(stored.toByteArray(), hash(pin, salt).toByteArray())
    }

    override fun clear() = preferences.remove(PrefKeys.PIN_HASH, PrefKeys.PIN_SALT)

    private fun hash(pin: String, salt: String): String =
        MessageDigest.getInstance("SHA-256").digest((salt + pin).toByteArray()).toHex()

    private fun newSalt(): String = ByteArray(16).also { SecureRandom().nextBytes(it) }.toHex()

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }
}