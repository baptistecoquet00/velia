package com.velia.velia.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.velia.velia.account.ui.HomeRoute
import com.velia.velia.card.ui.CardsRoute
import com.velia.velia.notification.ui.NotificationsRoute
import com.velia.velia.operation.ui.BudgetRoute
import com.velia.velia.operation.ui.HistoryRoute
import com.velia.velia.transfer.ui.TransferConfirmationRoute
import com.velia.velia.transfer.ui.TransferRoute
import com.velia.velia.user.ui.LoginRoute
import com.velia.velia.user.ui.ProfileRoute

@Composable
fun VeliaNavHost(navController: NavHostController = rememberNavController()) {
    val backStack by navController.currentBackStackEntryAsState()
    val currentTab = VeliaTab.entries.firstOrNull { it.route == backStack?.destination?.route }

    val selectTab: (VeliaTab) -> Unit = { tab ->
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    val open: (String) -> Unit = { route -> navController.navigate(route) { launchSingleTop = true } }
    val back: () -> Unit = { navController.popBackStack() }

    Scaffold(
        bottomBar = { if (currentTab != null) VeliaBottomBar(currentTab, selectTab) },
    ) { innerPadding ->
        // Les en-têtes gèrent eux-mêmes la barre d'état : on ne garde que le padding du bas.
        Box(Modifier.fillMaxSize().padding(bottom = innerPadding.calculateBottomPadding()).consumeWindowInsets(innerPadding)) {
            NavHost(navController = navController, startDestination = VeliaRoutes.LOGIN) {
                composable(VeliaRoutes.LOGIN) {
                    LoginRoute(
                        onLoggedIn = {
                            navController.navigate(VeliaRoutes.HOME) {
                                popUpTo(VeliaRoutes.LOGIN) { inclusive = true }
                            }
                        },
                        onOpenAccount = {},
                    )
                }
                composable(VeliaRoutes.HOME) {
                    HomeRoute(
                        onOpenHistory = { selectTab(VeliaTab.HISTORY) },
                        onOpenTransfer = { selectTab(VeliaTab.TRANSFER) },
                        onOpenBudget = { open(VeliaRoutes.BUDGET) },
                        onOpenNotifications = { open(VeliaRoutes.NOTIFICATIONS) },
                        onOpenCards = { selectTab(VeliaTab.CARDS) },
                    )
                }
                composable(VeliaRoutes.CARDS) { CardsRoute() }
                composable(VeliaRoutes.TRANSFER) {
                    TransferRoute(onTransferSent = { id -> open(VeliaRoutes.transferConfirmation(id)) })
                }
                composable(
                    VeliaRoutes.TRANSFER_CONFIRMATION,
                    arguments = listOf(navArgument("virementId") { type = NavType.IntType }),
                ) { entry ->
                    TransferConfirmationRoute(
                        virementId = entry.arguments?.getInt("virementId") ?: 0,
                        onBackHome = {
                            navController.navigate(VeliaRoutes.HOME) {
                                popUpTo(VeliaRoutes.HOME) { inclusive = true }
                            }
                        },
                    )
                }
                composable(VeliaRoutes.HISTORY) { HistoryRoute() }
                composable(VeliaRoutes.PROFILE) {
                    ProfileRoute(
                        onOpenNotifications = { open(VeliaRoutes.NOTIFICATIONS) },
                        onLoggedOut = {
                            navController.navigate(VeliaRoutes.LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                    )
                }
                composable(VeliaRoutes.BUDGET) { BudgetRoute(onBack = back) }
                composable(VeliaRoutes.NOTIFICATIONS) { NotificationsRoute(onBack = back) }
            }
        }
    }
}
