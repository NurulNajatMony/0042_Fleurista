// file layar Profil Pengguna & Buku Alamat Pengiriman khusus Pelanggan (CRUDS 4)
package com.example.a0042_fleurista.ui.screens.profile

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.a0042_fleurista.domain.model.DeliveryAddress
import com.example.a0042_fleurista.domain.model.User
import com.example.a0042_fleurista.ui.components.ConfirmActionDialog
import com.example.a0042_fleurista.ui.components.EmptyStateView
import com.example.a0042_fleurista.ui.components.SearchInputBar
import com.example.a0042_fleurista.ui.theme.RosePrimary
import com.example.a0042_fleurista.ui.theme.RosePrimaryDeep
import com.example.a0042_fleurista.ui.viewmodel.ProfileViewModel

// layar utama tab Profil (Admin hanya lihat/ubah profil & logout; Pelanggan ditambah CRUDS 4 Buku Alamat)
@Composable
fun ProfileScreen(
    fallbackUser: User?,
    profileViewModel: ProfileViewModel,
    onOpenCategories: () -> Unit,
    onOpenSavedReceipts: () -> Unit,
    onLogoutConfirmed: () -> Unit
) {
    val uiState by profileViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // state untuk dialog edit profil, dialog alamat, konfirmasi hapus alamat, dan konfirmasi logout
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showAddressDialog by remember { mutableStateOf(false) }
    var editingAddress by remember { mutableStateOf<DeliveryAddress?>(null) }
    var deletingAddress by remember { mutableStateOf<DeliveryAddress?>(null) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    // muat data profil terbaru & buku alamat dari server saat tab Profil dibuka
    LaunchedEffect(Unit) {
        profileViewModel.loadProfileAndAddresses()
    }

    // tampilkan Snackbar jika ada error (termasuk 409 alamat masih dipakai pesanan) atau sukses
    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            profileViewModel.clearMessages()
        }
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            profileViewModel.clearMessages()
        }
    }

    // gunakan data profil terbaru dari server, atau fallback dari DataStore jika masih memuat
    val user = uiState.profile ?: fallbackUser
    val initial = user?.name?.trim()?.firstOrNull()?.uppercaseChar()?.toString() ?: "F"

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. kartu header profil gradasi rose mauve berisi avatar inisial, nama, email, no HP, & badge role
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(RosePrimaryDeep, RosePrimary, Color(0xFFC98B98))
                                )
                            )
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(74.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.94f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initial,
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = user?.name ?: "-",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = user?.email ?: "-",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Text(
                            text = user?.phone ?: "-",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = Color.White.copy(alpha = 0.24f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = if (user?.isAdmin == true) "Admin Toko" else "Pelanggan",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // 2. baris tombol aksi akun: Edit Profil & Keluar (Logout dengan dialog konfirmasi)
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { showEditProfileDialog = true },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit Profil")
                    }
                    OutlinedButton(
                        onClick = { showLogoutDialog = true },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Keluar")
                    }
                }
            }

            // 3. bagian Buku Alamat Pengiriman (CRUDS 4) — RBAC: hanya tampil untuk Pelanggan, disembunyikan bagi Admin
            if (user?.isAdmin != true) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Buku Alamat",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        TextButton(onClick = {
                            editingAddress = null
                            showAddressDialog = true
                        }) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Tambah")
                        }
                    }
                }

                // kolom pencarian alamat (?search=...)
                item {
                    SearchInputBar(
                        value = uiState.addressSearch,
                        onValueChange = { profileViewModel.updateAddressSearch(it) },
                        placeholder = "Cari label alamat atau penerima..."
                    )
                }

                if (uiState.addresses.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = "Belum Ada Alamat Tersimpan",
                            subtitle = "Tambahkan alamat rumah, kos, atau kampus untuk memudahkan pemesanan pre-order."
                        )
                    }
                } else {
                    // daftar kartu alamat milik pelanggan beserta tombol Edit dan Hapus
                    items(uiState.addresses, key = { it.id }) { addr ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(addr.label, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${addr.recipientName} (${addr.recipientPhone})",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = addr.fullAddress,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = {
                                    editingAddress = addr
                                    showAddressDialog = true
                                }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit Alamat", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { deletingAddress = addr }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Hapus Alamat", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // dialog ubah nama lengkap dan nomor HP user (PUT /api/auth/profile)
    if (showEditProfileDialog && user != null) {
        var name by remember(user) { mutableStateOf(user.name) }
        var phone by remember(user) { mutableStateOf(user.phone) }
        var formError by remember(user) { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = { Text("Ubah Profil Akun", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nama Lengkap") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Nomor HP") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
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
                    if (name.isBlank() || phone.isBlank()) {
                        formError = "Nama lengkap dan nomor telepon wajib diisi."
                    } else {
                        formError = null
                        profileViewModel.updateProfile(name, phone) {
                            showEditProfileDialog = false
                        }
                    }
                }) {
                    Text("Simpan", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    // dialog tambah / ubah alamat pengiriman
    if (showAddressDialog) {
        AddressFormDialog(
            initial = editingAddress,
            onDismiss = { showAddressDialog = false },
            onSave = { label, recName, recPhone, fullAddr ->
                profileViewModel.saveAddress(editingAddress?.id, label, recName, recPhone, fullAddr) {
                    showAddressDialog = false
                }
            }
        )
    }

    // dialog konfirmasi wajib sebelum menghapus alamat (NFR-03)
    deletingAddress?.let { target ->
        ConfirmActionDialog(
            title = "Hapus Alamat?",
            message = "Alamat \"${target.label}\" akan dihapus. Alamat yang terikat transaksi pesanan tidak dapat dihapus.",
            onConfirm = {
                profileViewModel.deleteAddress(target.id)
                deletingAddress = null
            },
            onDismiss = { deletingAddress = null }
        )
    }

    // dialog konfirmasi wajib sebelum logout (hapus sesi DataStore & token FCM di server)
    if (showLogoutDialog) {
        ConfirmActionDialog(
            title = "Keluar dari Akun?",
            message = "Sesi login dan token notifikasi FCM perangkat akan dihapus.",
            confirmText = "Keluar",
            onConfirm = {
                showLogoutDialog = false
                onLogoutConfirmed()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }
}

// dialog form pakai-ulang untuk menambah atau mengubah alamat pengiriman (juga dipanggil dari CreateOrderScreen)
@Composable
fun AddressFormDialog(
    initial: DeliveryAddress?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var label by remember(initial) { mutableStateOf(initial?.label.orEmpty()) }
    var recipientName by remember(initial) { mutableStateOf(initial?.recipientName.orEmpty()) }
    var recipientPhone by remember(initial) { mutableStateOf(initial?.recipientPhone.orEmpty()) }
    var fullAddress by remember(initial) { mutableStateOf(initial?.fullAddress.orEmpty()) }
    var formError by remember(initial) { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "Tambah Alamat Pengiriman" else "Ubah Alamat Pengiriman",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Label (Rumah, Kos, Kampus)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = recipientName,
                    onValueChange = { recipientName = it },
                    label = { Text("Nama Penerima") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = recipientPhone,
                    onValueChange = { recipientPhone = it },
                    label = { Text("No. HP Penerima") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = fullAddress,
                    onValueChange = { fullAddress = it },
                    label = { Text("Alamat Lengkap") },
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
                if (label.isBlank() || recipientName.isBlank() || recipientPhone.isBlank() || fullAddress.isBlank()) {
                    formError = "Semua kolom alamat pengiriman wajib diisi."
                } else {
                    formError = null
                    onSave(label, recipientName, recipientPhone, fullAddress)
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
