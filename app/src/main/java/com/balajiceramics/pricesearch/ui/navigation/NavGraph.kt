package com.balajiceramics.pricesearch.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.balajiceramics.pricesearch.PriceApplication
import com.balajiceramics.pricesearch.data.repository.ProductRepository
import com.balajiceramics.pricesearch.ui.details.ProductDetailsScreen
import com.balajiceramics.pricesearch.ui.details.ProductDetailsViewModel
import com.balajiceramics.pricesearch.ui.details.ProductDetailsViewModelFactory
import com.balajiceramics.pricesearch.ui.favorites.FavoritesScreen
import com.balajiceramics.pricesearch.ui.favorites.FavoritesViewModel
import com.balajiceramics.pricesearch.ui.favorites.FavoritesViewModelFactory
import com.balajiceramics.pricesearch.ui.home.HomeScreen
import com.balajiceramics.pricesearch.ui.home.HomeViewModel
import com.balajiceramics.pricesearch.ui.home.HomeViewModelFactory
import com.balajiceramics.pricesearch.ui.settings.SettingsScreen
import com.balajiceramics.pricesearch.ui.settings.SettingsViewModel
import com.balajiceramics.pricesearch.ui.settings.SettingsViewModelFactory
import androidx.compose.ui.platform.LocalContext

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Details : Screen("product/{productId}") {
        fun createRoute(productId: Int) = "product/$productId"
    }
    object Favorites : Screen("favorites")
    object Settings : Screen("settings")
}

@Composable
fun NavGraph(
    navController: NavHostController,
    repository: ProductRepository,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val application = context.applicationContext as PriceApplication

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(Screen.Home.route) {
            val viewModel: HomeViewModel = viewModel(
                factory = HomeViewModelFactory(repository, application.userPreferences)
            )
            HomeScreen(
                viewModel = viewModel,
                onProductClick = { productId ->
                    navController.navigate(Screen.Details.createRoute(productId))
                }
            )
        }
        composable(
            route = Screen.Details.route,
            arguments = listOf(navArgument("productId") { type = NavType.IntType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getInt("productId") ?: return@composable
            val viewModel: ProductDetailsViewModel = viewModel(
                factory = ProductDetailsViewModelFactory(repository, productId)
            )
            ProductDetailsScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Screen.Favorites.route) {
            val viewModel: FavoritesViewModel = viewModel(
                factory = FavoritesViewModelFactory(repository, application.userPreferences)
            )
            FavoritesScreen(
                viewModel = viewModel,
                onProductClick = { productId ->
                    navController.navigate(Screen.Details.createRoute(productId))
                }
            )
        }
        composable(Screen.Settings.route) {
            val viewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModelFactory(repository, application.excelImporter, application.userPreferences)
            )
            SettingsScreen(viewModel = viewModel)
        }
    }
}
