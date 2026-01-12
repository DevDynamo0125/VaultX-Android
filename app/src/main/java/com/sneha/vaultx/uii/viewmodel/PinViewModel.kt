package com.sneha.vaultx.uii.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.sneha.vaultx.core.security.SecurePinStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class PinViewModel(application: Application) : AndroidViewModel(application) {

    private val securePinStorage = SecurePinStorage(application)

    private val _pin = MutableStateFlow("")
    val pin: StateFlow<String> = _pin

    fun addDigit(digit: String) {
        if (_pin.value.length < 4) {
            _pin.value += digit
        }
    }

    fun removeDigit() {
        if (_pin.value.isNotEmpty()) {
            _pin.value = _pin.value.dropLast(1)
        }
    }

    fun verifyPin(): Boolean {
        return securePinStorage.verifyPin(_pin.value)
    }

    fun reset() {
        _pin.value = ""
    }

    fun isPinSet(): Boolean {
        return securePinStorage.isPinSet()
    }

    fun savePin() {
        securePinStorage.savePin(_pin.value)
    }
}
