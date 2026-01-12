package com.sneha.vaultx.uii.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sneha.vaultx.uii.viewmodel.PinViewModel

@Composable
fun PinScreen(
    onPinSuccess: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: PinViewModel = viewModel()
    val pin by viewModel.pin.collectAsState()

    val isPinSet = viewModel.isPinSet()
    var error by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = if (isPinSet) "Enter PIN" else "Set New PIN"
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "●".repeat(pin.length))

        if (error) {
            Text(
                text = "Incorrect PIN",
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        (1..9).chunked(3).forEach { row ->
            Row {
                row.forEach { number ->
                    Button(
                        onClick = {
                            viewModel.addDigit(number.toString())
                            error = false
                        },
                        modifier = Modifier.padding(4.dp)
                    ) {
                        Text(number.toString())
                    }
                }
            }
        }

        Row {
            Button(
                onClick = { viewModel.addDigit("0") },
                modifier = Modifier.padding(4.dp)
            ) {
                Text("0")
            }

            Button(
                onClick = { viewModel.removeDigit() },
                modifier = Modifier.padding(4.dp)
            ) {
                Text("⌫")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            enabled = pin.length == 4,
            onClick = {
                if (!isPinSet) {
                    // 🔐 FIRST TIME: SAVE PIN
                    viewModel.savePin()
                    Toast.makeText(context, "PIN Set Successfully 🔐", Toast.LENGTH_SHORT).show()
                    onPinSuccess()
                } else {
                    // 🔑 NORMAL LOGIN: VERIFY PIN
                    if (viewModel.verifyPin()) {
                        Toast.makeText(context, "PIN Verified ✅", Toast.LENGTH_SHORT).show()
                        onPinSuccess()
                    } else {
                        error = true
                        viewModel.reset()
                    }
                }
            }
        ) {
            Text(
                text = if (isPinSet) "Unlock" else "Set PIN"
            )
        }
    }
}
