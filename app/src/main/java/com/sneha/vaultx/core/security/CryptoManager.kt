package com.sneha.vaultx.core.security

import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec

object CryptoManager {

    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val IV_SIZE = 12
    private const val TAG_SIZE = 128

    fun encrypt(data: ByteArray): Pair<String, String> {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, KeyStoreManager.getOrCreateSecretKey())

        val iv = cipher.iv
        val encryptedData = cipher.doFinal(data)

        return Pair(
            Base64.encodeToString(encryptedData, Base64.DEFAULT),
            Base64.encodeToString(iv, Base64.DEFAULT)
        )
    }

    fun decrypt(encryptedData: String, iv: String): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        val spec = GCMParameterSpec(TAG_SIZE, Base64.decode(iv, Base64.DEFAULT))

        cipher.init(
            Cipher.DECRYPT_MODE,
            KeyStoreManager.getOrCreateSecretKey(),
            spec
        )

        return cipher.doFinal(Base64.decode(encryptedData, Base64.DEFAULT))
    }
}
