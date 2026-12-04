package com.anon.anywallet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.anon.anywallet.ui.WalletViewModel
import com.anon.anywallet.ui.screens.CardEditorScreen
import com.anon.anywallet.ui.screens.WalletHomeScreen
import com.anon.anywallet.ui.theme.AnyWalletTheme
import com.anon.anywallet.util.AppLauncher
import com.anon.anywallet.util.LaunchResult
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AnyWalletTheme {
                val navController = rememberNavController()
                val viewModel: WalletViewModel = viewModel()
                val cards by viewModel.cards.collectAsState()
                val snackbarHostState = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()

                NavHost(
                    navController = navController,
                    startDestination = "home"
                ) {
                    composable("home") {
                        WalletHomeScreen(
                            cards = cards,
                            snackbarHostState = snackbarHostState,
                            onAddCard = { navController.navigate("editor/-1") },
                            onEditCard = { cardId -> navController.navigate("editor/$cardId") },
                            onLaunchCard = { card ->
                                val result = AppLauncher.launchTarget(
                                    context = this@MainActivity,
                                    packageName = card.targetPackageName,
                                    deepLinkUri = card.targetUri
                                )
                                if (result is LaunchResult.Failure) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar(result.reason)
                                    }
                                }
                            },
                            onReorderCards = { reordered ->
                                viewModel.reorderCards(reordered)
                            }
                        )
                    }

                    composable(
                        route = "editor/{cardId}",
                        arguments = listOf(
                            navArgument("cardId") { type = NavType.LongType }
                        )
                    ) { backStackEntry ->
                        val cardId = backStackEntry.arguments?.getLong("cardId") ?: -1L
                        val existingCard = cards.firstOrNull { it.id == cardId }
                        CardEditorScreen(
                            existingCard = existingCard,
                            onBack = { navController.popBackStack() },
                            onSave = { updated ->
                                viewModel.saveCard(updated) {
                                    navController.popBackStack()
                                }
                            },
                            onDelete = { id ->
                                viewModel.deleteCard(id) {
                                    navController.popBackStack()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
