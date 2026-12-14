package com.example.a0042_fleurista.ui.screens.review

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.a0042_fleurista.domain.model.Product
import com.example.a0042_fleurista.domain.model.ProductReview
import com.example.a0042_fleurista.ui.components.ConfirmActionDialog
import com.example.a0042_fleurista.ui.components.EmptyStateView
import com.example.a0042_fleurista.ui.components.LoadingView
import com.example.a0042_fleurista.ui.components.SearchInputBar
import com.example.a0042_fleurista.ui.components.StarRatingRow
import com.example.a0042_fleurista.ui.viewmodel.ReviewViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewsScreen(
    currentUserId: Int,
    isAdmin: Boolean,
    reviewViewModel: ReviewViewModel
) {
    val uiState by reviewViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showFormDialog by remember { mutableStateOf(false) }
    var editingReview by remember { mutableStateOf<ProductReview?>(null) }
    var deletingReview by remember { mutableStateOf<ProductReview?>(null) }

    LaunchedEffect(Unit) {
        reviewViewModel.loadReviewsAndProducts()
    }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            reviewViewModel.clearMessages()
        }
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            reviewViewModel.clearMessages()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isAdmin) "Moderasi Ulasan Produk" else "Ulasan & Rating Produk",
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        },
        floatingActionButton = {
            if (!isAdmin) {
                FloatingActionButton(
                    onClick = {
                        editingReview = null
                        showFormDialog = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tulis Ulasan")
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            SearchInputBar(
                value = uiState.searchQuery,
                onValueChange = { reviewViewModel.updateSearch(it) },
                placeholder = "Cari produk atau kata kunci komentar...",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = uiState.selectedRating == null,
                        onClick = { reviewViewModel.selectRatingFilter(null) },
                        label = { Text("Semua") }
                    )
                }
                items(listOf(5, 4, 3, 2, 1)) { star ->
                    FilterChip(
                        selected = uiState.selectedRating == star,
                        onClick = { reviewViewModel.selectRatingFilter(star) },
                        label = { Text("$star Bintang") }
                    )
                }
            }

            if (uiState.isLoading && uiState.reviews.isEmpty()) {
                LoadingView()
            } else if (uiState.reviews.isEmpty()) {
                EmptyStateView(
                    title = "Belum Ada Ulasan",
                    subtitle = "Jadilah yang pertama memberikan ulasan untuk buket Fleurista."
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.reviews, key = { it.id }) { review ->
                        val isOwner = review.userId == currentUserId
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = review.productName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "Oleh ${review.userName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (!isAdmin && isOwner) {
                                            IconButton(onClick = {
                                                editingReview = review
                                                showFormDialog = true
                                            }) {
                                                Icon(Icons.Default.Edit, contentDescription = "Edit Ulasan", tint = MaterialTheme.colorScheme.primary)
                                            }
                                        }
                                        if (isAdmin || isOwner) {
                                            IconButton(onClick = { deletingReview = review }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Hapus Ulasan", tint = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                StarRatingRow(rating = review.rating, starSize = 18)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(review.comment, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        ReviewFormDialog(
            initial = editingReview,
            products = uiState.products,
            lockedProductId = editingReview?.productId,
            onDismiss = { showFormDialog = false },
            onSave = { prodId, rating, comment ->
                reviewViewModel.saveReview(editingReview?.id, prodId, rating, comment) {
                    showFormDialog = false
                }
            }
        )
    }

    deletingReview?.let { target ->
        ConfirmActionDialog(
            title = "Hapus Ulasan?",
            message = "Ulasan untuk \"${target.productName}\" oleh ${target.userName} akan dihapus.",
            onConfirm = {
                reviewViewModel.deleteReview(target.id)
                deletingReview = null
            },
            onDismiss = { deletingReview = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewFormDialog(
    initial: ProductReview?,
    products: List<Product>,
    lockedProductId: Int? = null,
    onDismiss: () -> Unit,
    onSave: (Int, Int, String) -> Unit
) {
    var selectedProductId by remember {
        mutableIntStateOf(lockedProductId ?: initial?.productId ?: products.firstOrNull()?.id ?: 0)
    }
    var productExpanded by remember { mutableStateOf(false) }
    var rating by remember { mutableIntStateOf(initial?.rating ?: 5) }
    var comment by remember { mutableStateOf(initial?.comment.orEmpty()) }

    val selectedProductName = products.firstOrNull { it.id == selectedProductId }?.name
        ?: initial?.productName
        ?: "Pilih Produk"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "Tulis Ulasan Produk" else "Ubah Ulasan",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (lockedProductId == null) {
                    ExposedDropdownMenuBox(
                        expanded = productExpanded,
                        onExpandedChange = { productExpanded = !productExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedProductName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Produk") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = productExpanded) },
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = productExpanded,
                            onDismissRequest = { productExpanded = false }
                        ) {
                            products.forEach { prod ->
                                DropdownMenuItem(
                                    text = { Text(prod.name) },
                                    onClick = {
                                        selectedProductId = prod.id
                                        productExpanded = false
                                    }
                                )
                            }
                        }
                    }
                } else {
                    Text("Produk: $selectedProductName", fontWeight = FontWeight.SemiBold)
                }

                Column {
                    Text("Rating Bintang ($rating / 5)", style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    StarRatingRow(
                        rating = rating,
                        onRatingSelected = { rating = it },
                        starSize = 32
                    )
                }

                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Komentar Ulasan") },
                    placeholder = { Text("Bagikan pengalaman Anda mengenai buket ini...") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(selectedProductId, rating, comment) }) {
                Text("Kirim", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
