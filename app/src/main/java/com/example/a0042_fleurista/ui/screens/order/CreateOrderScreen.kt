// file layar Formulir Buat Pesanan Pre-Order baru oleh Pelanggan (POST /api/orders)
package com.example.a0042_fleurista.ui.screens.order

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import com.example.a0042_fleurista.ui.components.LoadingView
import com.example.a0042_fleurista.ui.components.formatRupiah
import com.example.a0042_fleurista.ui.screens.profile.AddressFormDialog
import com.example.a0042_fleurista.ui.viewmodel.CatalogViewModel
import com.example.a0042_fleurista.ui.viewmodel.OrderViewModel
import com.example.a0042_fleurista.ui.viewmodel.ProfileViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// halaman checkout pre-order: atur jumlah, pilih/tambah alamat, tanggal kirim, & pesan kartu ucapan
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateOrderScreen(
    productId: Int,
    catalogViewModel: CatalogViewModel,
    orderViewModel: OrderViewModel,
    profileViewModel: ProfileViewModel,
    onBack: () -> Unit,
    onOrderCreated: (Int) -> Unit
) {
    val catalogState by catalogViewModel.uiState.collectAsStateWithLifecycle()
    val orderState by orderViewModel.uiState.collectAsStateWithLifecycle()
    val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // siapkan tanggal default H+2 hari dari hari ini (format YYYY-MM-DD) untuk memudahkan pre-order
    val defaultDate = remember {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_MONTH, 2)
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    // state lokal formulir pembuatan pesanan
    var selectedAddressId by remember { mutableStateOf<Int?>(null) }
    var quantity by remember { mutableIntStateOf(1) }
    var deliveryDate by remember { mutableStateOf(defaultDate) }
    var greetingCardText by remember { mutableStateOf("") }
    var showAddAddressDialog by remember { mutableStateOf(false) }

    // muat detail produk yang dipilih dan daftar alamat milik pelanggan saat layar dibuka
    LaunchedEffect(productId) {
        catalogViewModel.loadProductDetail(productId)
        orderViewModel.loadAddressesForOrder()
    }

    // pilih otomatis alamat pertama bila pelanggan sudah punya alamat tersimpan
    LaunchedEffect(orderState.addresses) {
        if (selectedAddressId == null && orderState.addresses.isNotEmpty()) {
            selectedAddressId = orderState.addresses.first().id
        }
    }

    // tampilkan pesan validasi/error (misal stok tidak mencukupi) di Snackbar
    LaunchedEffect(orderState.errorMessage, profileState.errorMessage) {
        orderState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            orderViewModel.clearMessages()
        }
        profileState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            profileViewModel.clearMessages()
        }
    }

    val product = catalogState.selectedProduct

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Buat Pesanan Pre-Order") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (product == null) {
            LoadingView(modifier = Modifier.padding(padding))
        } else {
            // hitung estimasi total harga secara real-time di UI (tetap dihitung ulang di backend)
            val totalPrice = product.price * quantity

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. ringkasan produk yang sedang dipesan beserta harga satuan & stok tersedia
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(product.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${formatRupiah(product.price)} / pcs • Stok tersedia: ${product.stock}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // 2. pengatur jumlah pesanan (dibatasi antara 1 sampai stok produk yang tersedia)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Jumlah Pesanan", style = MaterialTheme.typography.titleMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { if (quantity > 1) quantity-- },
                            enabled = quantity > 1
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Kurangi")
                        }
                        Text(
                            text = quantity.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        IconButton(
                            onClick = { if (quantity < product.stock) quantity++ },
                            enabled = quantity < product.stock
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Tambah")
                        }
                    }
                }

                // 3. pemilih alamat pengiriman + tombol tambah alamat cepat jika belum punya
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Alamat Pengiriman", style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(onClick = { showAddAddressDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tambah Alamat")
                    }
                }

                if (orderState.addresses.isEmpty()) {
                    Text(
                        text = "Belum ada alamat tersimpan. Tekan \"Tambah Alamat\" untuk membuat alamat tujuan.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        orderState.addresses.forEach { addr ->
                            val selected = selectedAddressId == addr.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { selectedAddressId = addr.id }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selected,
                                    onClick = { selectedAddressId = addr.id }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${addr.label} — ${addr.recipientName}", fontWeight = FontWeight.SemiBold)
                                    Text(addr.recipientPhone, style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        addr.fullAddress,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. input tanggal pengiriman / pengambilan pre-order
                OutlinedTextField(
                    value = deliveryDate,
                    onValueChange = { deliveryDate = it },
                    label = { Text("Tanggal Kirim / Ambil (YYYY-MM-DD)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // 5. input catatan kartu ucapan gratis untuk penerima buket
                OutlinedTextField(
                    value = greetingCardText,
                    onValueChange = { greetingCardText = it },
                    label = { Text("Pesan Kartu Ucapan") },
                    placeholder = { Text("Contoh: Selamat Wisuda! Semoga sukses selalu.") },
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // 6. ringkasan total pembayaran
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Total Pembayaran", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = formatRupiah(totalPrice),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // 7. tombol kirim pesanan ke API POST /api/orders (mengurangi stok & kirim notif FCM ke Admin)
                Button(
                    onClick = {
                        orderViewModel.createOrder(
                            productId = product.id,
                            addressId = selectedAddressId,
                            quantity = quantity,
                            maxStock = product.stock,
                            deliveryDate = deliveryDate,
                            greetingCardText = greetingCardText,
                            onCreated = onOrderCreated
                        )
                    },
                    enabled = !orderState.isLoading && product.stock > 0,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text("Buat Pesanan Pre-Order", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // dialog tambah alamat pengiriman baru langsung dari halaman checkout
    if (showAddAddressDialog) {
        AddressFormDialog(
            initial = null,
            onDismiss = { showAddAddressDialog = false },
            onSave = { label, recName, recPhone, fullAddr ->
                profileViewModel.saveAddress(null, label, recName, recPhone, fullAddr) {
                    showAddAddressDialog = false
                    orderViewModel.loadAddressesForOrder()
                }
            }
        )
    }
}
