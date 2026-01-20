package com.epn.criptoapi.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.epn.criptoapi.ui.screens.CryptoDetailScreen
import com.epn.criptoapi.ui.screens.CryptoListScreen
import com.epn.criptoapi.ui.screens.FavoritesScreen
import com.epn.criptoapi.ui.screens.TrendingScreen
import com.epn.criptoapi.ui.viewmodel.CryptoDetailViewModel

/**
 * MainScreen
 * - Bottom navigation (Lista / Trending / Favoritos)
 * - Navegación a detalle: detail/{id}
 */
private data class BottomItem(
    val route: String,
    val label: String,
    val icon: @Composable () -> Unit
)

@Composable
fun MainScreen() {
    val navController = rememberNavController()

    val items = listOf(
        BottomItem(Routes.LIST, "Lista") { Icon(Icons.Default.List, contentDescription = "Lista") },
        BottomItem(Routes.TRENDING, "Trending") { Icon(Icons.Default.TrendingUp, contentDescription = "Trending") },
        BottomItem(Routes.FAVORITES, "Favoritos") { Icon(Icons.Default.Favorite, contentDescription = "Favoritos") },
    )

    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            val showBottomBar = currentRoute?.startsWith("detail/") != true
            if (showBottomBar) {
                NavigationBar {
                    items.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = item.icon,
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            NavHost(
                navController = navController,
                startDestination = Routes.LIST
            ) {
                composable(Routes.LIST) {
                    CryptoListScreen(
                        onCryptoClick = { id -> navController.navigate(Routes.detail(id)) }
                    )
                }

                composable(Routes.TRENDING) {
                    TrendingScreen(
                        onCryptoClick = { id -> navController.navigate(Routes.detail(id)) }
                    )
                }

                composable(Routes.FAVORITES) {
                    FavoritesScreen(
                        onCryptoClick = { id -> navController.navigate(Routes.detail(id)) }
                    )
                }

                composable(Routes.DETAIL) { backStack ->
                    val cryptoId = backStack.arguments?.getString("id") ?: "bitcoin"
                    val detailVm: CryptoDetailViewModel = viewModel()

                    CryptoDetailScreen(
                        cryptoId = cryptoId,
                        viewModel = detailVm,
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
