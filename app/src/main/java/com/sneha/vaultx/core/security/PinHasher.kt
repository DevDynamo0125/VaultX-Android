package com.sneha.vaultx.core.security

import java.security.MessageDigest

object PinHasher {

    fun hashPin(pin: String): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest(pin.toByteArray())
    }
}
