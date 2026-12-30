// file pengatur navigasi antar halaman (Navigation Compose), Bottom Bar 4 menu, dan izin notifikasi FCM
package com.example.a0042_fleurista.navigation

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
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

// model internal untuk satu item tab di Bottom Navigation Bar
private data class BottomNavTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

// daftar 4 menu utama Bottom Navigation sesuai SRS (Katalog, Pesanan, Ulasan, Profil)
private val BOTTOM_TABS = listOf(
    BottomNavTab(NavRoutes.CATALOG, "Katalog", Icons.Default.LocalFlorist),
    BottomNavTab(NavRoutes.ORDERS, "Pesanan", Icons.AutoMirrored.Filled.ReceiptLong),
    BottomNavTab(NavRoutes.REVIEWS, "Ulasan", Icons.Default.Star),
    BottomNavTab(NavRoutes.PROFILE, "Profil", Icons.Default.Person)
)

// grafik navigasi utama aplikasi yang menghubungkan semua ViewModel, sesi login, Bottom Bar, dan seluruh layar
@Composable
fun FleuristaNavGraph(
    container: AppContainer,
    pendingOrderId: Int?,
    onPendingOrderConsumed: () -> Unit
) {
    // buat 5 ViewModel utama menggunakan factory agar setiap layar berbagi state yang konsisten
    val factory = FleuristaViewModelFactory(container)
    val authViewModel: AuthViewModel = viewModel(factory = factory)
    val catalogViewModel: CatalogViewModel = viewModel(factory = factory)
    val orderViewModel: OrderViewModel = viewModel(factory = factory)
    val profileViewModel: ProfileViewModel = viewModel(factory = factory)
    val reviewViewModel: ReviewViewModel = viewModel(factory = factory)

    // pantau status sesi login dari DataStore secara reaktif
    val session by authViewModel.session.collectAsStateWithLifecycle()

    // tampilkan layar loading sebentar saat DataStore pertama kali dibaca
    if (session == null) {
        LoadingView()
        return
    }

    val currentSession = session!!
    val navController = rememberNavController()
    // pantau rute halaman yang sedang aktif saat ini
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // launcher sistem Android untuk meminta izin POST_NOTIFICATIONS (Android 13+)
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {}

    // bereaksi setiap kali status login berubah (login baru atau logout / sesi kedaluwarsa)
    LaunchedEffect(currentSession.isLoggedIn) {
        if (currentSession.isLoggedIn) {
            // minta izin notifikasi di Android 13 ke atas agar notif FCM bisa tampil
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            // pastikan token FCM perangkat sudah tersinkron ke backend
            authViewModel.syncFcmToken()
            // arahkan dari halaman Login/Register ke Katalog dan bersihkan backstack
            if (currentRoute == NavRoutes.LOGIN || currentRoute == NavRoutes.REGISTER) {
                navController.navigate(NavRoutes.CATALOG) {
                    popUpTo(0) { inclusive = true }
                }
            }
        } else {
            // jika belum login atau baru logout, paksa kembali ke layar Login
            if (currentRoute != NavRoutes.LOGIN && currentRoute != NavRoutes.REGISTER) {
                navController.navigate(NavRoutes.LOGIN) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }

    // tangani deep-link notifikasi FCM: jika user mengetuk notif pesanan, langsung buka halaman Detail Pesanan
    LaunchedEffect(currentSession.isLoggedIn, pendingOrderId) {
        if (currentSession.isLoggedIn && pendingOrderId != null && pendingOrderId > 0) {
            navController.navigate(NavRoutes.orderDetail(pendingOrderId))
            onPendingOrderConsumed()
        }
    }

    // Bottom Navigation hanya tampil di 4 halaman utama saat user sudah login
    val showBottomBar = currentSession.isLoggedIn && BOTTOM_TABS.any { it.route == currentRoute }
    // informasi role dan ID user untuk pengaturan hak akses UI (RBAC: Admin vs Pelanggan)
    val isAdmin = currentSession.user?.isAdmin == true
    val currentUserId = currentSession.user?.id ?: 0

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                Column {
                    // garis pemisah tipis antara konten layar dan Bottom Navigation Bar
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        BOTTOM_TABS.forEach { tab ->
                            val isSelected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = {
                                    // pindah tab tanpa menumpuk riwayat layar berulang-ulang
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        // titik indikator kecil warna dusty rose di atas ikon tab yang sedang aktif
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isSelected) MaterialTheme.colorScheme.primary
                                                    else Color.Transparent
                                                )
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Icon(tab.icon, contentDescription = tab.label)
                                    }
                                },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = Color.Transparent,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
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
            // peta semua layar aplikasi: layar awal Katalog jika sudah login, atau Login jika belum
            NavHost(
                navController = navController,
                startDestination = if (currentSession.isLoggedIn) NavRoutes.CATALOG else NavRoutes.LOGIN
            ) {
                // layar masuk (Login)
                composable(NavRoutes.LOGIN) {
                    LoginScreen(
                        authViewModel = authViewModel,
                        onNavigateToRegister = { navController.navigate(NavRoutes.REGISTER) }
                    )
                }

                // layar daftar akun pelanggan baru (Register)
                composable(NavRoutes.REGISTER) {
                    RegisterScreen(
                        authViewModel = authViewModel,
                        onBackToLogin = { navController.popBackStack() }
                    )
                }

                // layar utama 1: Katalog Produk Buket & Gift Box (CRUDS 2)
                composable(NavRoutes.CATALOG) {
                    CatalogScreen(
                        isAdmin = isAdmin,
                        userName = currentSession.user?.name.orEmpty(),
                        catalogViewModel = catalogViewModel,
                        onProductClick = { productId ->
                            navController.navigate(NavRoutes.productDetail(productId))
                        },
                        onOpenCategories = {
                            navController.navigate(NavRoutes.CATEGORIES)
                        }
                    )
                }

                // layar kelola & daftar Kategori Produk (CRUDS 1)
                composable(NavRoutes.CATEGORIES) {
                    CategoryScreen(
                        isAdmin = isAdmin,
                        catalogViewModel = catalogViewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                // layar detail satu produk beserta ulasan dan tombol pesan pre-order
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

                // layar formulir pembuatan pre-order baru (pilih alamat, jumlah, tanggal kirim, ucapan)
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
                            // setelah pesanan berhasil dibuat, langsung buka Detail Pesanan dan tutup form
                            navController.navigate(NavRoutes.orderDetail(orderId)) {
                                popUpTo(NavRoutes.CATALOG)
                            }
                        }
                    )
                }

                // layar utama 2: Daftar Pesanan Pre-Order (CRUDS 3)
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

                // layar Detail Pesanan (update status Admin, edit/batal Pelanggan, tulis ulasan, & simpan nota .txt)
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

                // layar daftar & pembaca file Nota Lokal (.txt) secara offline
                composable(NavRoutes.SAVED_RECEIPTS) {
                    SavedReceiptsScreen(
                        orderViewModel = orderViewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                // layar utama 3: Daftar Ulasan & Rating Produk (CRUDS 5)
                composable(NavRoutes.REVIEWS) {
                    ReviewsScreen(
                        currentUserId = currentUserId,
                        isAdmin = isAdmin,
                        reviewViewModel = reviewViewModel
                    )
                }

                // layar utama 4: Profil Pengguna & Buku Alamat Pengiriman (CRUDS 4)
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
