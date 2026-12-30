// file layar Daftar Pesanan Pre-Order (CRUDS 3): pencarian, filter status, dan akses nota lokal .txt
package com.example.a0042_fleurista.ui.screens.order

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.a0042_fleurista.domain.model.PreOrderTransaction
import com.example.a0042_fleurista.ui.components.EmptyStateView
import com.example.a0042_fleurista.ui.components.LoadingView
import com.example.a0042_fleurista.ui.components.SearchInputBar
import com.example.a0042_fleurista.ui.components.StatusBadge
import com.example.a0042_fleurista.ui.components.formatRupiah
import com.example.a0042_fleurista.ui.theme.RosePrimary
import com.example.a0042_fleurista.ui.theme.RosePrimaryDeep
import com.example.a0042_fleurista.ui.viewmodel.OrderViewModel

// daftar opsi chip filter status pesanan sesuai ENUM tabel orders di database MySQL
private val ORDER_STATUS_FILTERS = listOf("Semua", "Pending", "Diproses", "Selesai", "Dibatalkan")

// layar utama tab Pesanan (Admin lihat semua pesanan masuk, Pelanggan lihat pesanan miliknya)
@Composable
fun OrdersScreen(
    isAdmin: Boolean,
    orderViewModel: OrderViewModel,
    onOrderClick: (Int) -> Unit,
    onOpenSavedReceipts: () -> Unit
) {
    val uiState by orderViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // ambil daftar pesanan terbaru dari GET /api/orders setiap kali layar dibuka
    LaunchedEffect(Unit) {
        orderViewModel.loadOrders()
    }

    // tampilkan Snackbar jika ada pesan error jaringan atau pesan sukses aksi pesanan
    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            orderViewModel.clearMessages()
        }
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            orderViewModel.clearMessages()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. header gradasi dusty mauve berisi jumlah transaksi & tombol pintas menuju Nota .txt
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
                                text = if (isAdmin) "Pesanan Masuk" else "Pesanan Saya",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${uiState.orders.size} transaksi pre-order tercatat",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                        // tombol kapsul putih untuk membuka daftar file nota lokal offline (.txt)
                        Surface(
                            onClick = onOpenSavedReceipts,
                            shape = RoundedCornerShape(50),
                            color = Color.White
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Description,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Nota .txt",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // 2. kolom pencarian pesanan berdasarkan kode nota (FLR-xxx) atau nama buket
            item {
                SearchInputBar(
                    value = uiState.searchQuery,
                    onValueChange = { orderViewModel.updateSearch(it) },
                    placeholder = "Cari kode nota atau nama buket..."
                )
            }

            // 3. deretan chip filter status (Semua, Pending, Diproses, Selesai, Dibatalkan)
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ORDER_STATUS_FILTERS) { status ->
                        FilterChip(
                            selected = uiState.selectedStatus == status,
                            onClick = { orderViewModel.updateStatusFilter(status) },
                            label = { Text(status) },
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

            // 4. daftar kartu pesanan: loading, tampilan kosong, atau daftar item transaksi
            if (uiState.isLoading && uiState.orders.isEmpty()) {
                item { LoadingView(modifier = Modifier.height(180.dp)) }
            } else if (uiState.orders.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "Belum Ada Pesanan",
                        subtitle = if (isAdmin) {
                            "Pesanan masuk dari pelanggan akan muncul di sini."
                        } else {
                            "Pilih buket favoritmu di tab Katalog untuk mulai Pre-Order."
                        }
                    )
                }
            } else {
                items(uiState.orders, key = { it.id }) { order ->
                    OrderCardItem(
                        order = order,
                        isAdmin = isAdmin,
                        onClick = { onOrderClick(order.id) }
                    )
                }
            }
        }
    }
}

// kartu ringkasan satu transaksi pesanan (kode nota, status badge, nama buket, tanggal kirim, & total harga)
@Composable
private fun OrderCardItem(
    order: PreOrderTransaction,
    isAdmin: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // baris atas: ikon pengiriman, kode pesanan (FLR-xxx), dan badge warna status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.LocalShipping,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = order.orderCode,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                StatusBadge(status = order.status)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "${order.productName} (${order.quantity}x)",
                style = MaterialTheme.typography.titleMedium
            )
            // khusus tampilan Admin: tampilkan nama pelanggan pemesan
            if (isAdmin && order.customerName.isNotBlank()) {
                Text(
                    text = "Pemesan: ${order.customerName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            // kotak lembut bawah menampilkan jadwal kirim dan total pembayaran Rupiah
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kirim: ${order.deliveryDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatRupiah(order.totalPrice),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
