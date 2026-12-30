// file layar Detail Produk: foto besar, deskripsi & harga, tombol Pre-Order, dan daftar ulasan produk
package com.example.a0042_fleurista.ui.screens.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.a0042_fleurista.ui.components.ConfirmActionDialog
import com.example.a0042_fleurista.ui.components.LoadingView
import com.example.a0042_fleurista.ui.components.StarRatingRow
import com.example.a0042_fleurista.ui.components.formatRupiah
import com.example.a0042_fleurista.ui.screens.review.ReviewFormDialog
import com.example.a0042_fleurista.ui.viewmodel.CatalogViewModel
import com.example.a0042_fleurista.ui.viewmodel.ReviewViewModel

// halaman detail produk berdasarkan productId: Pelanggan bisa pesan/ulas, Admin bisa edit/hapus
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    productId: Int,
    isAdmin: Boolean,
    catalogViewModel: CatalogViewModel,
    reviewViewModel: ReviewViewModel,
    onBack: () -> Unit,
    onOrderClick: (Int) -> Unit
) {
    val catalogState by catalogViewModel.uiState.collectAsStateWithLifecycle()
    val reviewState by reviewViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // state untuk dialog edit/hapus produk (Admin) dan dialog tulis ulasan (Pelanggan)
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showReviewDialog by remember { mutableStateOf(false) }

    // muat detail produk & daftar kategori saat layar dibuka
    LaunchedEffect(productId) {
        if (catalogState.categories.isEmpty()) {
            catalogViewModel.loadCategories()
        }
        catalogViewModel.loadProductDetail(productId)
    }

    // dengarkan pesan error/sukses dari CatalogViewModel maupun ReviewViewModel
    LaunchedEffect(catalogState.errorMessage, catalogState.successMessage, reviewState.errorMessage, reviewState.successMessage) {
        catalogState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            catalogViewModel.clearMessages()
        }
        catalogState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            catalogViewModel.clearMessages()
        }
        reviewState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            reviewViewModel.clearMessages()
        }
        reviewState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            reviewViewModel.clearMessages()
        }
    }

    val product = catalogState.selectedProduct

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Kembali",
                            modifier = Modifier.size(30.dp)
                        )
                    }
                },
                actions = {
                    // RBAC: ikon edit dan hapus di bilah atas hanya muncul untuk Admin Toko
                    if (isAdmin && product != null) {
                        IconButton(onClick = { showEditDialog = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Produk", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Hapus Produk", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (catalogState.isLoading && product == null) {
            LoadingView(modifier = Modifier.padding(padding))
        } else if (product != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                // kartu utama berisi label kategori, nama buket, dan foto besar produk
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = product.categoryName,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = product.name,
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!product.imageUrl.isNullOrBlank()) {
                                val detailImageUrl = if (product.imageUrl.contains("images.unsplash.com") && !product.imageUrl.contains("?")) {
                                    "${product.imageUrl}?auto=format&fit=crop&w=800&q=80"
                                } else {
                                    product.imageUrl
                                }
                                AsyncImage(
                                    model = detailImageUrl,
                                    contentDescription = product.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    Icons.Default.LocalFlorist,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(64.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // kartu dusty mauve menampilkan deskripsi lengkap, harga Rupiah, dan status stok
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = product.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.94f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = formatRupiah(product.price),
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                color = Color.White.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = if (product.stock > 0) "Stok ${product.stock}" else "Habis",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // tombol "Pesan Pre-Order" hanya muncul untuk Pelanggan dan nonaktif jika stok habis
                if (!isAdmin) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Surface(
                            onClick = { if (product.stock > 0) onOrderClick(product.id) },
                            enabled = product.stock > 0,
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 4.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (product.stock > 0) "Pesan Pre-Order" else "Stok Habis",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (product.stock > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                // bagian daftar ulasan khusus untuk produk ini + tombol Tulis Ulasan bagi Pelanggan
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ulasan (${catalogState.productReviews.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (!isAdmin) {
                        OutlinedButton(
                            onClick = { showReviewDialog = true },
                            shape = RoundedCornerShape(50)
                        ) {
                            Icon(Icons.Default.RateReview, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tulis Ulasan")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                if (catalogState.productReviews.isEmpty()) {
                    Text(
                        text = "Belum ada ulasan untuk produk ini.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        catalogState.productReviews.forEach { review ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(review.userName, fontWeight = FontWeight.SemiBold)
                                        StarRatingRow(rating = review.rating, starSize = 16)
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(review.comment, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }

    // dialog edit produk khusus Admin
    if (showEditDialog && product != null) {
        ProductFormDialog(
            initial = product,
            categories = catalogState.categories,
            onDismiss = { showEditDialog = false },
            onSave = { catId, name, desc, price, stock, imageUrl ->
                catalogViewModel.saveProduct(
                    id = product.id,
                    categoryId = catId,
                    name = name,
                    description = desc,
                    priceText = price,
                    stockText = stock,
                    imageUrl = imageUrl
                ) {
                    showEditDialog = false
                }
            }
        )
    }

    // dialog konfirmasi hapus produk (NFR-03): jika berhasil hapus, kembali ke Katalog
    if (showDeleteDialog && product != null) {
        ConfirmActionDialog(
            title = "Hapus Produk?",
            message = "Apakah Anda yakin ingin menghapus \"${product.name}\"?",
            onConfirm = {
                catalogViewModel.deleteProduct(product.id) {
                    showDeleteDialog = false
                    onBack()
                }
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    // dialog tulis ulasan baru yang produknya otomatis dikunci ke produk yang sedang dibuka
    if (showReviewDialog && product != null) {
        ReviewFormDialog(
            initial = null,
            products = listOf(product),
            lockedProductId = product.id,
            onDismiss = { showReviewDialog = false },
            onSave = { prodId, rating, comment ->
                reviewViewModel.saveReview(null, prodId, rating, comment) {
                    showReviewDialog = false
                    catalogViewModel.loadProductDetail(productId)
                }
            }
        )
    }
}
