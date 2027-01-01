// file layar Daftar & Kelola Kategori Produk (CRUDS 1: cari, tambah, ubah, hapus)
package com.example.a0042_fleurista.ui.screens.catalog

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.a0042_fleurista.domain.model.Category
import com.example.a0042_fleurista.ui.components.ConfirmActionDialog
import com.example.a0042_fleurista.ui.components.EmptyStateView
import com.example.a0042_fleurista.ui.components.LoadingView
import com.example.a0042_fleurista.ui.components.SearchInputBar
import com.example.a0042_fleurista.ui.viewmodel.CatalogViewModel

// halaman Kategori: Pelanggan hanya bisa melihat & mencari, Admin bisa tambah/ubah/hapus (RBAC)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryScreen(
    isAdmin: Boolean,
    catalogViewModel: CatalogViewModel,
    onBack: () -> Unit
) {
    val uiState by catalogViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // state untuk dialog tambah/edit kategori dan konfirmasi hapus
    var showFormDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<Category?>(null) }
    var deletingCategory by remember { mutableStateOf<Category?>(null) }

    // muat seluruh daftar kategori dari GET /api/categories saat layar dibuka
    LaunchedEffect(Unit) {
        catalogViewModel.loadCategories("")
    }

    // tampilkan pesan error (termasuk 409 jika kategori masih punya produk) atau sukses di Snackbar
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kategori Produk") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        floatingActionButton = {
            // RBAC: tombol tambah kategori (+) hanya muncul bagi Admin Toko
            if (isAdmin) {
                FloatingActionButton(
                    onClick = {
                        editingCategory = null
                        showFormDialog = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Kategori")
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
            // kolom pencarian kategori real-time (?search=...)
            SearchInputBar(
                value = uiState.categorySearch,
                onValueChange = { catalogViewModel.loadCategories(it) },
                placeholder = "Cari kategori buket...",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            if (uiState.isLoading && uiState.categories.isEmpty()) {
                LoadingView()
            } else if (uiState.categories.isEmpty()) {
                EmptyStateView(
                    title = "Kategori Tidak Ditemukan",
                    subtitle = "Belum ada kategori yang cocok dengan kata kunci pencarian."
                )
            } else {
                // daftar kartu kategori beserta tombol edit & hapus bagi Admin
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.categories, key = { it.id }) { category ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(category.name, style = MaterialTheme.typography.titleMedium)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        category.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (isAdmin) {
                                    IconButton(onClick = {
                                        editingCategory = category
                                        showFormDialog = true
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit Kategori", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = { deletingCategory = category }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Hapus Kategori", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // dialog tambah / ubah data kategori (khusus Admin)
    if (showFormDialog) {
        var name by remember(editingCategory) { mutableStateOf(editingCategory?.name.orEmpty()) }
        var description by remember(editingCategory) { mutableStateOf(editingCategory?.description.orEmpty()) }
        var formError by remember(editingCategory) { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showFormDialog = false },
            title = {
                Text(
                    text = if (editingCategory == null) "Tambah Kategori" else "Ubah Kategori",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nama Kategori") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Deskripsi Singkat") },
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
                    if (name.isBlank() || description.isBlank()) {
                        formError = "Nama kategori dan deskripsi wajib diisi."
                    } else {
                        formError = null
                        catalogViewModel.saveCategory(editingCategory?.id, name, description) {
                            showFormDialog = false
                        }
                    }
                }) {
                    Text("Simpan", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showFormDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    // dialog konfirmasi wajib sebelum menghapus kategori (NFR-03)
    deletingCategory?.let { target ->
        ConfirmActionDialog(
            title = "Hapus Kategori?",
            message = "Kategori \"${target.name}\" akan dihapus. Kategori yang masih memiliki produk tidak dapat dihapus.",
            onConfirm = {
                catalogViewModel.deleteCategory(target.id)
                deletingCategory = null
            },
            onDismiss = { deletingCategory = null }
        )
    }
}
