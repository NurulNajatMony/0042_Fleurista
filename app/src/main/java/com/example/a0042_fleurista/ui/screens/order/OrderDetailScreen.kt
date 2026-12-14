package com.example.a0042_fleurista.ui.screens.order

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.a0042_fleurista.domain.model.Product
import com.example.a0042_fleurista.ui.components.ConfirmActionDialog
import com.example.a0042_fleurista.ui.components.LoadingView
import com.example.a0042_fleurista.ui.components.StatusBadge
import com.example.a0042_fleurista.ui.components.formatRupiah
import com.example.a0042_fleurista.ui.screens.review.ReviewFormDialog
import com.example.a0042_fleurista.ui.viewmodel.OrderViewModel
import com.example.a0042_fleurista.ui.viewmodel.ReviewViewModel

private val ADMIN_STATUS_OPTIONS = listOf("Pending", "Diproses", "Selesai", "Dibatalkan")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OrderDetailScreen(
    orderId: Int,
    isAdmin: Boolean,
    orderViewModel: OrderViewModel,
    reviewViewModel: ReviewViewModel,
    onBack: () -> Unit,
    onOpenSavedReceipts: () -> Unit
) {
    val uiState by orderViewModel.uiState.collectAsStateWithLifecycle()
    val reviewState by reviewViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showEditPendingDialog by remember { mutableStateOf(false) }
    var showCancelDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showReviewDialog by remember { mutableStateOf(false) }

    LaunchedEffect(orderId) {
        orderViewModel.loadOrderDetail(orderId)
    }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage, reviewState.errorMessage, reviewState.successMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            orderViewModel.clearMessages()
        }
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            orderViewModel.clearMessages()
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

    val order = uiState.selectedOrder

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(order?.orderCode ?: "Detail Pesanan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = onOpenSavedReceipts) {
                        Icon(Icons.Default.Description, contentDescription = "Nota Tersimpan")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (uiState.isLoading && order == null) {
            LoadingView(modifier = Modifier.padding(padding))
        } else if (order != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = order.orderCode,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            StatusBadge(status = order.status)
                        }
                        HorizontalDivider()
                        DetailRow("Produk", order.productName)
                        DetailRow("Jumlah", "${order.quantity} pcs")
                        DetailRow("Total Harga", formatRupiah(order.totalPrice))
                        DetailRow("Tanggal Kirim", order.deliveryDate)
                        DetailRow("Pemesan", "${order.customerName} (${order.customerPhone})")
                        DetailRow("Penerima", "${order.recipientName} (${order.recipientPhone})")
                        DetailRow("Alamat (${order.addressLabel})", order.fullAddress)
                        DetailRow("Kartu Ucapan", order.greetingCardText)
                    }
                }

                Button(
                    onClick = { orderViewModel.saveReceiptTxt(order) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Simpan Nota (.txt)", fontWeight = FontWeight.Bold)
                }

                if (isAdmin) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Ubah Status Pesanan (Admin)", style = MaterialTheme.typography.titleMedium)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ADMIN_STATUS_OPTIONS.forEach { statusOption ->
                                    FilterChip(
                                        selected = order.status == statusOption,
                                        onClick = {
                                            if (order.status != statusOption) {
                                                orderViewModel.updateOrderStatusByAdmin(order.id, statusOption)
                                            }
                                        },
                                        label = { Text(statusOption) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedButton(
                                onClick = { showDeleteDialog = true },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Hapus Data Pesanan")
                            }
                        }
                    }
                } else {
                    if (order.status == "Pending") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showEditPendingDialog = true },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Ubah")
                            }
                            OutlinedButton(
                                onClick = { showCancelDialog = true },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Cancel, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Batalkan")
                            }
                        }
                    }

                    if (order.status == "Pending" || order.status == "Dibatalkan") {
                        OutlinedButton(
                            onClick = { showDeleteDialog = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Hapus Pesanan")
                        }
                    }

                    if (order.status == "Selesai") {
                        Button(
                            onClick = { showReviewDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(Icons.Default.RateReview, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Tulis Ulasan Produk", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showEditPendingDialog && order != null) {
        var newDate by remember(order) { mutableStateOf(order.deliveryDate) }
        var newCard by remember(order) { mutableStateOf(order.greetingCardText) }

        AlertDialog(
            onDismissRequest = { showEditPendingDialog = false },
            title = { Text("Ubah Pesanan Pending", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newDate,
                        onValueChange = { newDate = it },
                        label = { Text("Tanggal Kirim (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newCard,
                        onValueChange = { newCard = it },
                        label = { Text("Pesan Kartu Ucapan") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    orderViewModel.updatePendingOrderByCustomer(order.id, newDate, newCard) {
                        showEditPendingDialog = false
                    }
                }) {
                    Text("Simpan", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditPendingDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showCancelDialog && order != null) {
        ConfirmActionDialog(
            title = "Batalkan Pesanan?",
            message = "Pesanan ${order.orderCode} akan dibatalkan dan stok produk akan dikembalikan otomatis.",
            confirmText = "Ya, Batalkan",
            onConfirm = {
                orderViewModel.cancelOrderByCustomer(order.id)
                showCancelDialog = false
            },
            onDismiss = { showCancelDialog = false }
        )
    }

    if (showDeleteDialog && order != null) {
        ConfirmActionDialog(
            title = "Hapus Pesanan?",
            message = "Pesanan ${order.orderCode} akan dihapus dari riwayat transaksi.",
            onConfirm = {
                orderViewModel.deleteOrder(order.id) {
                    showDeleteDialog = false
                    onBack()
                }
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    if (showReviewDialog && order != null) {
        val reviewProduct = Product(
            id = order.productId,
            categoryId = 0,
            name = order.productName,
            description = "",
            price = order.productPrice,
            stock = 0
        )
        ReviewFormDialog(
            initial = null,
            products = listOf(reviewProduct),
            lockedProductId = order.productId,
            onDismiss = { showReviewDialog = false },
            onSave = { prodId, rating, comment ->
                reviewViewModel.saveReview(null, prodId, rating, comment) {
                    showReviewDialog = false
                }
            }
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value.ifBlank { "-" },
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
