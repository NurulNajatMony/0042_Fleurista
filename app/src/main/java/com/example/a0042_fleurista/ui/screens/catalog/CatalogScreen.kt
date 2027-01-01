// file layar Katalog Produk utama (CRUDS 2): sapaan user, pencarian, hero banner, filter kategori, & grid 2 kolom
package com.example.a0042_fleurista.ui.screens.catalog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.a0042_fleurista.domain.model.Category
import com.example.a0042_fleurista.domain.model.Product
import com.example.a0042_fleurista.ui.components.ConfirmActionDialog
import com.example.a0042_fleurista.ui.components.EmptyStateView
import com.example.a0042_fleurista.ui.components.LoadingView
import com.example.a0042_fleurista.ui.components.SearchInputBar
import com.example.a0042_fleurista.ui.components.formatRupiah
import com.example.a0042_fleurista.ui.theme.RosePrimary
import com.example.a0042_fleurista.ui.theme.RosePrimaryDeep
import com.example.a0042_fleurista.ui.viewmodel.CatalogViewModel

// URL foto buket cadangan untuk hero banner jika daftar produk belum punya gambar (versi ringkas agar scroll ringan)
private const val HERO_BOUQUET_URL = "https://images.unsplash.com/photo-1561181286-d3fee7d55364?auto=format&fit=crop&w=500&q=80"

// memperkecil resolusi unduhan foto Unsplash agar tampilan Katalog lebih ringan & scroll tidak berat
private fun optimizeImageUrl(url: String): String {
    return if (url.contains("images.unsplash.com") && !url.contains("?")) {
        "$url?auto=format&fit=crop&w=500&q=80"
    } else {
        url
    }
}

// halaman beranda Katalog: Pelanggan melihat/mencari buket, Admin mendapat tombol tambah/edit/hapus (RBAC)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    isAdmin: Boolean,
    userName: String = "",
    catalogViewModel: CatalogViewModel,
    onProductClick: (Int) -> Unit,
    onOpenCategories: () -> Unit
) {
    val uiState by catalogViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // state dialog tambah/edit produk dan dialog konfirmasi hapus produk (khusus Admin)
    var showProductForm by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var deletingProduct by remember { mutableStateOf<Product?>(null) }

    // muat kategori dan produk dari server setiap kali halaman Katalog pertama dibuka
    LaunchedEffect(Unit) {
        catalogViewModel.loadCatalog()
    }

    // tampilkan Snackbar saat ada pesan error atau notifikasi sukses CRUD
    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            catalogViewModel.clearMessages()
        }
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            catalogViewModel.clearMessages()
        }
    }

    // pecah daftar produk menjadi pasangan 2 item per baris untuk tampilan grid 2 kolom
    val productRows = remember(uiState.products) { uiState.products.chunked(2) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            // RBAC (FR-AUTH-05): tombol tambah produk (+) hanya ditampilkan untuk Admin Toko
            if (isAdmin) {
                FloatingActionButton(
                    onClick = {
                        editingProduct = null
                        showProductForm = true
                    },
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Produk")
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. header sapaan "Halo, <Nama>" beserta lencana peran
            item {
                CatalogGreetingHeader(
                    userName = userName,
                    isAdmin = isAdmin
                )
            }

            // 2. kolom pencarian produk real-time (memanggil GET /api/products?search=...)
            item {
                SearchInputBar(
                    value = uiState.productSearch,
                    onValueChange = { catalogViewModel.updateProductSearch(it) },
                    placeholder = "Cari buket atau gift box..."
                )
            }

            // 3. hero banner gradasi dusty mauve dengan foto buket unggulan
            item {
                CatalogHeroBanner(
                    isAdmin = isAdmin,
                    imageUrl = uiState.products.firstOrNull()?.imageUrl ?: HERO_BOUQUET_URL,
                    onActionClick = {
                        if (isAdmin) {
                            editingProduct = null
                            showProductForm = true
                        } else {
                            catalogViewModel.selectCategoryFilter(null)
                        }
                    }
                )
            }

            // 4. deretan kartu filter Kategori secara horizontal + tombol menuju layar CRUDS Kategori
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Kategori kami",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    TextButton(onClick = onOpenCategories) {
                        Text(
                            text = if (isAdmin) "Kelola" else "Lihat semua",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // chip kategori pertama "Semua" untuk menghapus filter kategori
                    item {
                        CategoryTile(
                            name = "Semua",
                            imageUrl = uiState.products.firstOrNull()?.imageUrl,
                            selected = uiState.selectedCategoryId == null,
                            onClick = { catalogViewModel.selectCategoryFilter(null) }
                        )
                    }
                    // daftar chip kategori dinamis dari database MySQL
                    items(uiState.categories, key = { it.id }) { category ->
                        val previewImg = uiState.products.firstOrNull { it.categoryId == category.id }?.imageUrl
                        CategoryTile(
                            name = category.name,
                            imageUrl = previewImg,
                            selected = uiState.selectedCategoryId == category.id,
                            onClick = { catalogViewModel.selectCategoryFilter(category.id) }
                        )
                    }
                }
            }

            // 5. judul bagian koleksi produk & total jumlah produk hasil filter
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isAdmin) "Kelola Katalog" else "Koleksi Terbaru",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${uiState.products.size} produk",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 6. konten daftar produk: tampilkan loading, empty state, atau grid 2 kolom
            if (uiState.isLoading && uiState.products.isEmpty()) {
                item {
                    LoadingView(modifier = Modifier.height(180.dp))
                }
            } else if (uiState.products.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "Belum Ada Produk",
                        subtitle = "Coba ubah kata kunci pencarian atau pilih kategori lain."
                    )
                }
            } else {
                // pakai key stabil berdasarkan ID produk pertama agar scroll tidak berat/rekomposisi ulang
                items(productRows, key = { pair -> pair.first().id }) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        pair.forEach { product ->
                            ProductGridCard(
                                product = product,
                                isAdmin = isAdmin,
                                modifier = Modifier.weight(1f),
                                onClick = { onProductClick(product.id) },
                                onEdit = {
                                    editingProduct = product
                                    showProductForm = true
                                },
                                onDelete = { deletingProduct = product }
                            )
                        }
                        // tambahkan ruang kosong di kolom kanan jika baris terakhir hanya berisi 1 produk
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    // tampilkan dialog formulir tambah/ubah produk ketika dipicu Admin
    if (showProductForm) {
        ProductFormDialog(
            initial = editingProduct,
            categories = uiState.categories,
            onDismiss = { showProductForm = false },
            onSave = { catId, name, desc, price, stock, imageUrl ->
                catalogViewModel.saveProduct(
                    id = editingProduct?.id,
                    categoryId = catId,
                    name = name,
                    description = desc,
                    priceText = price,
                    stockText = stock,
                    imageUrl = imageUrl
                ) {
                    showProductForm = false
                }
            }
        )
    }

    // dialog konfirmasi wajib sebelum menghapus produk (NFR-03)
    deletingProduct?.let { target ->
        ConfirmActionDialog(
            title = "Hapus Produk?",
            message = "Produk \"${target.name}\" akan dihapus dari katalog. Produk yang pernah dipesan tidak dapat dihapus.",
            onConfirm = {
                catalogViewModel.deleteProduct(target.id)
                deletingProduct = null
            },
            onDismiss = { deletingProduct = null }
        )
    }
}

// header sapaan di bagian atas Katalog berisi avatar inisial, nama user, dan ikon bunga Fleurista
@Composable
private fun CatalogGreetingHeader(
    userName: String,
    isAdmin: Boolean
) {
    val firstName = userName.trim().substringBefore(" ").ifBlank {
        if (isAdmin) "Admin" else "Pelanggan"
    }
    val initial = firstName.firstOrNull()?.uppercaseChar()?.toString() ?: "F"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // avatar lingkaran berisi huruf inisial nama depan user
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Halo, $firstName",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isAdmin) "Panel Admin Toko • Fleurista" else "Selamat datang di Fleurista",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // lencana ikon bunga di sudut kanan atas
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp
        ) {
            Box(
                modifier = Modifier.size(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.LocalFlorist,
                    contentDescription = "Fleurista",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// banner utama bergaya floral dengan gradasi rose mauve, tagline, tombol aksi cepat, dan foto buket
@Composable
private fun CatalogHeroBanner(
    isAdmin: Boolean,
    imageUrl: String,
    onActionClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(142.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(RosePrimaryDeep, RosePrimary, Color(0xFFC98B98))
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 18.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (isAdmin) "Kelola Katalog\nFleurista" else "Buat Harimu\nLebih Mekar",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isAdmin) {
                            "Atur stok & harga buket dengan mudah"
                        } else {
                            "Pre-order buket segar & gift box"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                        color = Color.White.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        onClick = onActionClick,
                        shape = RoundedCornerShape(50),
                        color = Color.White
                    ) {
                        Text(
                            text = if (isAdmin) "+ Tambah Produk" else "Lihat Koleksi",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    AsyncImage(
                        model = optimizeImageUrl(imageUrl),
                        contentDescription = "Buket Unggulan",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

// kartu kotak kecil untuk setiap pilihan filter kategori di barisan horizontal
@Composable
private fun CategoryTile(
    name: String,
    imageUrl: String?,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(86.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.size(82.dp),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            // beri bingkai tebal warna primary saat kategori sedang terpilih
            border = if (selected) {
                BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
            } else {
                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            },
            shadowElevation = if (selected) 3.dp else 1.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center
            ) {
                if (!imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = optimizeImageUrl(imageUrl),
                        contentDescription = name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.LocalFlorist,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

// kartu satu produk di grid 2 kolom: foto, lencana rating, nama, harga Rupiah, stok, & tombol Admin
@Composable
private fun ProductGridCard(
    product: Product,
    isAdmin: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // bingkai foto persegi produk (dimuat via Coil dari image_url)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
            ) {
                if (!product.imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = optimizeImageUrl(product.imageUrl),
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.LocalFlorist,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(38.dp)
                            .align(Alignment.Center)
                    )
                }

                // lencana rata-rata bintang rating jika produk sudah memiliki ulasan
                if (product.reviewCount > 0) {
                    Surface(
                        color = Color.White.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFD99B3D),
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = " ${product.avgRating}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // informasi teks nama produk, harga, sisa stok, dan aksi edit/hapus khusus Admin
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 10.dp)
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatRupiah(product.price),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Stok ${product.stock}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (product.stock > 0) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                    )
                }

                // tombol edit dan hapus di kartu produk hanya muncul untuk peran Admin Toko
                if (isAdmin) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        IconButton(onClick = onEdit, modifier = Modifier.size(30.dp)) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Edit Produk",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Hapus Produk",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// dialog formulir tambah/ubah produk (dipakai di CatalogScreen dan ProductDetailScreen khusus Admin)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductFormDialog(
    initial: Product?,
    categories: List<Category>,
    onDismiss: () -> Unit,
    onSave: (Int, String, String, String, String, String) -> Unit
) {
    // isi nilai awal dari produk yang sedang diedit, atau kosong jika tambah produk baru
    var selectedCategoryId by remember {
        mutableIntStateOf(initial?.categoryId ?: categories.firstOrNull()?.id ?: 0)
    }
    var categoryExpanded by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var description by remember { mutableStateOf(initial?.description.orEmpty()) }
    var price by remember { mutableStateOf(initial?.price?.toLong()?.toString().orEmpty()) }
    var stock by remember { mutableStateOf(initial?.stock?.toString().orEmpty()) }
    var imageUrl by remember { mutableStateOf(initial?.imageUrl.orEmpty()) }
    // pesan error validasi langsung di dalam dialog agar langsung terbaca pengguna (NFR-08)
    var formError by remember(initial) { mutableStateOf<String?>(null) }

    val selectedCategoryName = categories.firstOrNull { it.id == selectedCategoryId }?.name
        ?: "Pilih Kategori"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "Tambah Buket / Gift Box" else "Ubah Data Produk",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // dropdown pemilih kategori produk
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = !categoryExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedCategoryName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Kategori") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.name) },
                                onClick = {
                                    selectedCategoryId = cat.id
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                // input nama, deskripsi, harga (angka), stok (angka), dan URL foto produk
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Produk") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Deskripsi Produk") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Harga (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = stock,
                    onValueChange = { stock = it },
                    label = { Text("Jumlah Stok") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    label = { Text("URL Foto Produk (Opsional)") },
                    singleLine = true,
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
                val parsedPrice = price.trim().toDoubleOrNull()
                val parsedStock = stock.trim().toIntOrNull()
                when {
                    selectedCategoryId <= 0 || name.isBlank() || description.isBlank() -> {
                        formError = "Kategori, nama produk, dan deskripsi wajib diisi."
                    }
                    parsedPrice == null || parsedPrice < 0.0 || parsedStock == null || parsedStock < 0 -> {
                        formError = "Harga dan stok harus berupa angka 0 atau lebih."
                    }
                    else -> {
                        formError = null
                        onSave(selectedCategoryId, name, description, price, stock, imageUrl)
                    }
                }
            }) {
                Text("Simpan", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
