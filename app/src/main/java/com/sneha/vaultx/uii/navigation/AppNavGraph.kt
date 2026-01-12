package com.sneha.vaultx.uii.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sneha.vaultx.uii.screens.LockScreen
import com.sneha.vaultx.uii.screens.PinScreen
import com.sneha.vaultx.uii.screens.VaultHomeScreen

@Composable
fun AppNavGraph() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "lock"
    ) {

        composable(route = "lock") {
            LockScreen(
                onUnlockClicked = {
                    navController.navigate("pin")
                }
            )
        }

        composable(route = "pin") {
            PinScreen(
                onPinSuccess = {
                    navController.navigate("vault") {
                        popUpTo("lock") { inclusive = true }
                    }
                }
            )
        }

        composable(route = "vault") {
            VaultHomeScreen()
        }
    }
}
