package com.example.a0042_fleurista.navigation

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a0042_fleurista.AppContainer
import com.example.a0042_fleurista.ui.components.LoadingView
import com.example.a0042_fleurista.ui.screens.auth.LoginScreen
import com.example.a0042_fleurista.ui.screens.auth.RegisterScreen
import com.example.a0042_fleurista.ui.screens.catalog.CatalogScreen
import com.example.a0042_fleurista.ui.screens.catalog.CategoryScreen
import com.example.a0042_fleurista.ui.screens.catalog.ProductDetailScreen
import com.example.a0042_fleurista.ui.screens.order.CreateOrderScreen
import com.example.a0042_fleurista.ui.screens.order.OrderDetailScreen
import com.example.a0042_fleurista.ui.screens.order.OrdersScreen
import com.example.a0042_fleurista.ui.screens.order.SavedReceiptsScreen
import com.example.a0042_fleurista.ui.screens.profile.ProfileScreen
import com.example.a0042_fleurista.ui.screens.review.ReviewsScreen
import com.example.a0042_fleurista.ui.viewmodel.AuthViewModel
import com.example.a0042_fleurista.ui.viewmodel.CatalogViewModel
import com.example.a0042_fleurista.ui.viewmodel.FleuristaViewModelFactory
import com.example.a0042_fleurista.ui.viewmodel.OrderViewModel
import com.example.a0042_fleurista.ui.viewmodel.ProfileViewModel
import com.example.a0042_fleurista.ui.viewmodel.ReviewViewModel

private data class BottomNavTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val BOTTOM_TABS = listOf(
    BottomNavTab(NavRoutes.CATALOG, "Katalog", Icons.Default.LocalFlorist),
    BottomNavTab(NavRoutes.ORDERS, "Pesanan", Icons.AutoMirrored.Filled.ReceiptLong),
    BottomNavTab(NavRoutes.REVIEWS, "Ulasan", Icons.Default.Star),
    BottomNavTab(NavRoutes.PROFILE, "Profil", Icons.Default.Person)
)

@Composable
fun FleuristaNavGraph(
    container: AppContainer,
    pendingOrderId: Int?,
    onPendingOrderConsumed: () -> Unit
) {
    val factory = FleuristaViewModelFactory(container)
    val authViewModel: AuthViewModel = viewModel(factory = factory)
    val catalogViewModel: CatalogViewModel = viewModel(factory = factory)
    val orderViewModel: OrderViewModel = viewModel(factory = factory)
    val profileViewModel: ProfileViewModel = viewModel(factory = factory)
    val reviewViewModel: ReviewViewModel = viewModel(factory = factory)

    val session by authViewModel.session.collectAsStateWithLifecycle()

    if (session == null) {
        LoadingView()
        return
    }

    val currentSession = session!!
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {}

    LaunchedEffect(currentSession.isLoggedIn) {
        if (currentSession.isLoggedIn) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            authViewModel.syncFcmToken()
            if (currentRoute == NavRoutes.LOGIN || currentRoute == NavRoutes.REGISTER) {
                navController.navigate(NavRoutes.CATALOG) {
                    popUpTo(0) { inclusive = true }
                }
            }
        } else {
            if (currentRoute != NavRoutes.LOGIN && currentRoute != NavRoutes.REGISTER) {
                navController.navigate(NavRoutes.LOGIN) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }

    LaunchedEffect(currentSession.isLoggedIn, pendingOrderId) {
        if (currentSession.isLoggedIn && pendingOrderId != null && pendingOrderId > 0) {
            navController.navigate(NavRoutes.orderDetail(pendingOrderId))
            onPendingOrderConsumed()
        }
    }

    val showBottomBar = currentSession.isLoggedIn && BOTTOM_TABS.any { it.route == currentRoute }
    val isAdmin = currentSession.user?.isAdmin == true
    val currentUserId = currentSession.user?.id ?: 0

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    BOTTOM_TABS.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            NavHost(
                navController = navController,
                startDestination = if (currentSession.isLoggedIn) NavRoutes.CATALOG else NavRoutes.LOGIN
            ) {
                composable(NavRoutes.LOGIN) {
                    LoginScreen(
                        authViewModel = authViewModel,
                        onNavigateToRegister = { navController.navigate(NavRoutes.REGISTER) }
                    )
                }

                composable(NavRoutes.REGISTER) {
                    RegisterScreen(
                        authViewModel = authViewModel,
                        onBackToLogin = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.CATALOG) {
                    CatalogScreen(
                        isAdmin = isAdmin,
                        catalogViewModel = catalogViewModel,
                        onProductClick = { productId ->
                            navController.navigate(NavRoutes.productDetail(productId))
                        },
                        onOpenCategories = {
                            navController.navigate(NavRoutes.CATEGORIES)
                        }
                    )
                }

                composable(NavRoutes.CATEGORIES) {
                    CategoryScreen(
                        isAdmin = isAdmin,
                        catalogViewModel = catalogViewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = NavRoutes.PRODUCT_DETAIL,
                    arguments = listOf(navArgument("productId") { type = NavType.IntType })
                ) { entry ->
                    val productId = entry.arguments?.getInt("productId") ?: 0
                    ProductDetailScreen(
                        productId = productId,
                        isAdmin = isAdmin,
                        catalogViewModel = catalogViewModel,
                        reviewViewModel = reviewViewModel,
                        onBack = { navController.popBackStack() },
                        onOrderClick = { id -> navController.navigate(NavRoutes.createOrder(id)) }
                    )
                }

                composable(
                    route = NavRoutes.CREATE_ORDER,
                    arguments = listOf(navArgument("productId") { type = NavType.IntType })
                ) { entry ->
                    val productId = entry.arguments?.getInt("productId") ?: 0
                    CreateOrderScreen(
                        productId = productId,
                        catalogViewModel = catalogViewModel,
                        orderViewModel = orderViewModel,
                        profileViewModel = profileViewModel,
                        onBack = { navController.popBackStack() },
                        onOrderCreated = { orderId ->
                            navController.navigate(NavRoutes.orderDetail(orderId)) {
                                popUpTo(NavRoutes.CATALOG)
                            }
                        }
                    )
                }

                composable(NavRoutes.ORDERS) {
                    OrdersScreen(
                        isAdmin = isAdmin,
                        orderViewModel = orderViewModel,
                        onOrderClick = { orderId ->
                            navController.navigate(NavRoutes.orderDetail(orderId))
                        },
                        onOpenSavedReceipts = {
                            navController.navigate(NavRoutes.SAVED_RECEIPTS)
                        }
                    )
                }

                composable(
                    route = NavRoutes.ORDER_DETAIL,
                    arguments = listOf(navArgument("orderId") { type = NavType.IntType })
                ) { entry ->
                    val orderId = entry.arguments?.getInt("orderId") ?: 0
                    OrderDetailScreen(
                        orderId = orderId,
                        isAdmin = isAdmin,
                        orderViewModel = orderViewModel,
                        reviewViewModel = reviewViewModel,
                        onBack = { navController.popBackStack() },
                        onOpenSavedReceipts = { navController.navigate(NavRoutes.SAVED_RECEIPTS) }
                    )
                }

                composable(NavRoutes.SAVED_RECEIPTS) {
                    SavedReceiptsScreen(
                        orderViewModel = orderViewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.REVIEWS) {
                    ReviewsScreen(
                        currentUserId = currentUserId,
                        isAdmin = isAdmin,
                        reviewViewModel = reviewViewModel
                    )
                }

                composable(NavRoutes.PROFILE) {
                    ProfileScreen(
                        fallbackUser = currentSession.user,
                        profileViewModel = profileViewModel,
                        onOpenCategories = { navController.navigate(NavRoutes.CATEGORIES) },
                        onOpenSavedReceipts = { navController.navigate(NavRoutes.SAVED_RECEIPTS) },
                        onLogoutConfirmed = { authViewModel.logout() }
                    )
                }
            }
        }
    }
}
