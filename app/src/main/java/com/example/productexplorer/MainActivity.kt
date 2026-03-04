package com.example.productexplorer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.productexplorer.data.api.RetrofitClient
import com.example.productexplorer.data.repository.ProductRepositoryImpl
import com.example.productexplorer.ui.dashboard.DashboardScreen
import com.example.productexplorer.ui.dashboard.DashboardViewModel
import com.example.productexplorer.ui.theme.ProductExplorerTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.productexplorer.ui.navigation.Screen
import com.example.productexplorer.ui.cart.CartScreen
import com.example.productexplorer.ui.dashboard.ProductDetailScreen
import com.example.productexplorer.ui.favorites.FavoritesScreen
import com.example.productexplorer.ui.splash.SplashScreen
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.SettingsBrightness
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var themeManager: com.example.productexplorer.data.local.ThemeManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        themeManager = com.example.productexplorer.data.local.ThemeManager(this)
        
        // Initialize Room Database and ProductStore
        val database = com.example.productexplorer.data.local.AppDatabase.getDatabase(this)
        com.example.productexplorer.data.repository.ProductStore.initialize(database.favoriteDao())

        enableEdgeToEdge()
        setContent {
            val isDarkOverride by themeManager.isDarkMode.collectAsState(initial = null)
            val scope = rememberCoroutineScope()

            ProductExplorerTheme(isDarkThemeOverride = isDarkOverride) {
                val repository = ProductRepositoryImpl(RetrofitClient.apiService)
                val dashboardViewModel: DashboardViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            @Suppress("UNCHECKED_CAST")
                            return DashboardViewModel(repository) as T
                        }
                    }
                )
                MainScreen(
                    viewModel = dashboardViewModel,
                    isDarkMode = isDarkOverride,
                    onThemeToggle = {
                        scope.launch {
                            val current = isDarkOverride
                            themeManager.setDarkMode(if (current == true) false else if (current == false) null else true)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun MainScreen(
    viewModel: DashboardViewModel,
    isDarkMode: Boolean?,
    onThemeToggle: () -> Unit
) {
    val navController = rememberNavController()
    val items = listOf(Screen.Home, Screen.Favorites, Screen.Cart)

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination
            val showBottomBar = currentDestination?.route != Screen.Splash.route

            if (showBottomBar) {
                NavigationBar {
                    items.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = null) },
                            label = { Text(screen.title) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                    
                    // Theme Toggle Item
                    NavigationBarItem(
                        icon = { 
                            Icon(
                                imageVector = when(isDarkMode) {
                                    true -> androidx.compose.material.icons.Icons.Default.DarkMode
                                    false -> androidx.compose.material.icons.Icons.Default.LightMode
                                    else -> androidx.compose.material.icons.Icons.Default.SettingsBrightness
                                }, 
                                contentDescription = "Toggle Theme"
                            ) 
                        },
                        label = { 
                            Text(
                                when(isDarkMode) {
                                    true -> "Dark"
                                    false -> "Light"
                                    else -> "Auto"
                                }
                            ) 
                        },
                        selected = false,
                        onClick = onThemeToggle
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn(animationSpec = tween(300)) },
            exitTransition = { fadeOut(animationSpec = tween(300)) }
        ) {
            composable(
                route = Screen.Splash.route,
                exitTransition = { fadeOut(animationSpec = tween(500)) }
            ) {
                SplashScreen(onVideoFinished = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                })
            }
            composable(Screen.Home.route) { 
                DashboardScreen(viewModel) { productId ->
                    navController.navigate("detail/$productId")
                } 
            }
            composable(Screen.Favorites.route) { 
                FavoritesScreen(viewModel) { productId ->
                    navController.navigate("detail/$productId")
                } 
            }
            composable(Screen.Cart.route) { CartScreen(viewModel) }
            composable(
                route = Screen.Detail.route,
                arguments = listOf(navArgument("productId") { type = NavType.IntType }),
                enterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { it },
                        animationSpec = tween(300)
                    ) + fadeIn(animationSpec = tween(300))
                },
                exitTransition = {
                    slideOutHorizontally(
                        targetOffsetX = { it },
                        animationSpec = tween(300)
                    ) + fadeOut(animationSpec = tween(300))
                },
                popEnterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { -it },
                        animationSpec = tween(300)
                    ) + fadeIn(animationSpec = tween(300))
                },
                popExitTransition = {
                    slideOutHorizontally(
                        targetOffsetX = { it },
                        animationSpec = tween(300)
                    ) + fadeOut(animationSpec = tween(300))
                }
            ) { backStackEntry ->
                val productId = backStackEntry.arguments?.getInt("productId") ?: 0
                ProductDetailScreen(
                    productId = productId,
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}