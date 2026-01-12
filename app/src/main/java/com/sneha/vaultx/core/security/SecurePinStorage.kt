package com.sneha.vaultx.core.security

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class SecurePinStorage(context: Context) {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "vaultx_secure_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun savePin(pin: String) {
        val hashedPin = PinHasher.hashPin(pin)
        val (encryptedHash, iv) = CryptoManager.encrypt(hashedPin)

        prefs.edit()
            .putString("pin_hash", encryptedHash)
            .putString("pin_iv", iv)
            .apply()
    }

    fun verifyPin(pin: String): Boolean {
        val encryptedHash = prefs.getString("pin_hash", null) ?: return false
        val iv = prefs.getString("pin_iv", null) ?: return false

        val decryptedHash = CryptoManager.decrypt(encryptedHash, iv)
        val enteredHash = PinHasher.hashPin(pin)

        return decryptedHash.contentEquals(enteredHash)
    }

    fun isPinSet(): Boolean {
        return prefs.contains("pin_hash")
    }
}
