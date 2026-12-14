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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showReviewDialog by remember { mutableStateOf(false) }

    LaunchedEffect(productId) {
        if (catalogState.categories.isEmpty()) {
            catalogViewModel.loadCategories()
        }
        catalogViewModel.loadProductDetail(productId)
    }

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
        topBar = {
            TopAppBar(
                title = { Text("Detail Produk") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    if (isAdmin && product != null) {
                        IconButton(onClick = { showEditDialog = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Produk")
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
                    .padding(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                ) {
                    if (!product.imageUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = product.imageUrl,
                            contentDescription = product.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = product.categoryName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(text = product.name, style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatRupiah(product.price),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (product.stock > 0) "Stok tersedia: ${product.stock}" else "Stok habis",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (product.stock > 0) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(text = "Deskripsi", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = product.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (!isAdmin) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = { onOrderClick(product.id) },
                        enabled = product.stock > 0,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(Icons.Default.ShoppingBag, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (product.stock > 0) "Pesan Pre-Order" else "Stok Sedang Habis",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ulasan Produk (${catalogState.productReviews.size})",
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (!isAdmin) {
                        OutlinedButton(onClick = { showReviewDialog = true }) {
                            Icon(Icons.Default.RateReview, contentDescription = null)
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
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(review.userName, fontWeight = FontWeight.SemiBold)
                                        StarRatingRow(rating = review.rating, starSize = 16)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(review.comment, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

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
