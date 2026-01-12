package com.sneha.vaultx.core.security

import android.content.Context
import android.net.Uri
import java.io.File

class FileEncryptionManager(private val context: Context) {

    private val vaultDir: File = File(context.filesDir, "vault").apply {
        if (!exists()) mkdirs()
    }

    fun encryptAndStoreFile(uri: Uri): File {
        // Read original file bytes
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: throw IllegalStateException("Cannot open file")

        val originalBytes = inputStream.readBytes()
        inputStream.close()

        // Encrypt bytes
        val (encryptedData, iv) = CryptoManager.encrypt(originalBytes)

        // Create encrypted file
        val encryptedFile = File(vaultDir, "${System.currentTimeMillis()}.vault")

        encryptedFile.writeText(
            iv + ":" + encryptedData
        )

        return encryptedFile
    }

    fun decryptFile(file: File): ByteArray {
        val content = file.readText()
        val parts = content.split(":")

        val iv = parts[0]
        val encryptedData = parts[1]

        return CryptoManager.decrypt(encryptedData, iv)
    }

    fun getAllEncryptedFiles(): List<File> {
        return vaultDir.listFiles()?.toList() ?: emptyList()
    }
}
