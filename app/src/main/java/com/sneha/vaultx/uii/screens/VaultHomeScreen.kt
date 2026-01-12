package com.sneha.vaultx.uii.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.sneha.vaultx.core.security.FileEncryptionManager
import androidx.compose.material3.ExperimentalMaterial3Api
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultHomeScreen() {

    val context = LocalContext.current
    val fileManager = remember(context) {
        FileEncryptionManager(context)
    }

    var encryptedFiles by remember {
        mutableStateOf<List<java.io.File>>(emptyList())
    }

    // ✅ Load files AFTER composition
    LaunchedEffect(Unit) {
        encryptedFiles = fileManager.getAllEncryptedFiles()
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            fileManager.encryptAndStoreFile(it)
            encryptedFiles = fileManager.getAllEncryptedFiles()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("VaultX 🔐") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    filePickerLauncher.launch(arrayOf("*/*"))
                }
            ) {
                Text("+")
            }
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            if (encryptedFiles.isEmpty()) {
                EmptyVaultState()
            } else {
                LazyColumn {
                    items(encryptedFiles) { file ->
                        VaultFileItem(file)
                    }
                }
            }
        }
    }
}
