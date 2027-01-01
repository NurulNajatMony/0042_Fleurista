// file layar Ulasan & Rating Produk (CRUDS 5): pencarian, filter bintang 1-5, & dialog tulis/edit ulasan
package com.example.a0042_fleurista.ui.screens.review

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.a0042_fleurista.ui.theme.RosePrimary
import com.example.a0042_fleurista.ui.theme.RosePrimaryDeep
import com.example.a0042_fleurista.ui.viewmodel.ReviewViewModel
import java.util.Locale

// layar utama tab Ulasan (Admin bisa moderasi hapus, Pelanggan kelola ulasannya sendiri)
@Composable
fun ReviewsScreen(
    currentUserId: Int,
    isAdmin: Boolean,
    reviewViewModel: ReviewViewModel
) {
    val uiState by reviewViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // state dialog tambah/ubah ulasan dan konfirmasi hapus ulasan
    var showFormDialog by remember { mutableStateOf(false) }
    var editingReview by remember { mutableStateOf<ProductReview?>(null) }
    var deletingReview by remember { mutableStateOf<ProductReview?>(null) }

    // hitung rata-rata bintang dari daftar ulasan yang sedang tampil untuk header ringkasan
    val avgRating = remember(uiState.reviews) {
        if (uiState.reviews.isEmpty()) 0.0
        else uiState.reviews.map { it.rating }.average()
    }

    // muat daftar ulasan & daftar produk dari API saat layar dibuka
    LaunchedEffect(Unit) {
        reviewViewModel.loadReviewsAndProducts()
    }

    // tampilkan Snackbar error/sukses dari ReviewViewModel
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
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            // RBAC: hanya Pelanggan yang bisa menulis ulasan baru (Admin hanya moderasi hapus)
            if (!isAdmin) {
                FloatingActionButton(
                    onClick = {
                        editingReview = null
                        showFormDialog = true
                    },
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tulis Ulasan")
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. header gradasi dusty mauve menampilkan jumlah ulasan & skor rata-rata bintang
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    shadowElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(RosePrimaryDeep, RosePrimary, Color(0xFFC98B98))
                                )
                            )
                            .padding(horizontal = 18.dp, vertical = 18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isAdmin) "Moderasi Ulasan" else "Ulasan & Rating",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${uiState.reviews.size} ulasan dari pelanggan",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White.copy(alpha = 0.22f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD166),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = String.format(Locale.US, "%.1f", avgRating),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // 2. kolom pencarian ulasan berdasarkan nama produk atau isi komentar (?search=...)
            item {
                SearchInputBar(
                    value = uiState.searchQuery,
                    onValueChange = { reviewViewModel.updateSearch(it) },
                    placeholder = "Cari produk atau komentar ulasan..."
                )
            }

            // 3. deretan chip filter rating bintang (Semua, 5★ sampai 1★ -> ?rating=...)
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = uiState.selectedRating == null,
                            onClick = { reviewViewModel.selectRatingFilter(null) },
                            label = { Text("Semua") },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White,
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        )
                    }
                    items(listOf(5, 4, 3, 2, 1)) { star ->
                        FilterChip(
                            selected = uiState.selectedRating == star,
                            onClick = { reviewViewModel.selectRatingFilter(star) },
                            label = { Text("$star ★") },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White,
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        )
                    }
                }
            }

            // 4. daftar kartu ulasan pelanggan
            if (uiState.isLoading && uiState.reviews.isEmpty()) {
                item { LoadingView(modifier = Modifier.height(180.dp)) }
            } else if (uiState.reviews.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "Belum Ada Ulasan",
                        subtitle = "Jadilah yang pertama memberikan ulasan untuk buket Fleurista."
                    )
                }
            } else {
                items(uiState.reviews, key = { it.id }) { review ->
                    // cek kepemilikan ulasan untuk menentukan izin tombol Edit & Hapus (RBAC)
                    val isOwner = review.userId == currentUserId
                    val reviewerInitial = review.userName.firstOrNull()?.uppercaseChar()?.toString() ?: "P"
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = reviewerInitial,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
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
                                }
                                // tombol Edit hanya untuk pemilik ulasan; tombol Hapus untuk pemilik atau Admin (moderasi)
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
                            Spacer(modifier = Modifier.height(8.dp))
                            StarRatingRow(rating = review.rating, starSize = 18)
                            Spacer(modifier = Modifier.height(6.dp))
                            // kotak isi komentar ulasan
                            Surface(
                                color = MaterialTheme.colorScheme.background,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = review.comment,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // dialog tambah/edit ulasan pelanggan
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

    // dialog konfirmasi wajib sebelum menghapus ulasan (NFR-03)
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

// dialog form pakai-ulang untuk menambah atau mengubah ulasan produk (juga dipanggil dari ProductDetail & OrderDetail)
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
    var formError by remember(initial, lockedProductId) { mutableStateOf<String?>(null) }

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
                // jika produk tidak dikunci (dari tab Ulasan), tampilkan dropdown pemilih produk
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
                    // jika produk dikunci (saat edit atau dari halaman Detail Produk/Pesanan), tampilkan teks saja
                    Text("Produk: $selectedProductName", fontWeight = FontWeight.SemiBold)
                }

                // pemilih rating interaktif 1 sampai 5 bintang
                Column {
                    Text("Rating Bintang ($rating / 5)", style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    StarRatingRow(
                        rating = rating,
                        onRatingSelected = { rating = it },
                        starSize = 32
                    )
                }

                // kolom komentar ulasan
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Komentar Ulasan") },
                    placeholder = { Text("Bagikan pengalaman Anda mengenai buket ini...") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                formError?.let { err ->
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                when {
                    initial == null && selectedProductId <= 0 -> {
                        formError = "Silakan pilih produk yang ingin diulas."
                    }
                    rating !in 1..5 -> {
                        formError = "Pilih rating bintang antara 1 sampai 5."
                    }
                    comment.isBlank() -> {
                        formError = "Komentar ulasan tidak boleh kosong."
                    }
                    else -> {
                        formError = null
                        onSave(selectedProductId, rating, comment)
                    }
                }
            }) {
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
