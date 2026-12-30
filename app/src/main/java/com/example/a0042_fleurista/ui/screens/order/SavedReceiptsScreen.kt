// file layar Nota Tersimpan (Offline .txt): daftar file nota lokal, baca isi struk, & hapus file (Bab 3.7 SRS)
package com.example.a0042_fleurista.ui.screens.order

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.a0042_fleurista.domain.model.SavedReceipt
import com.example.a0042_fleurista.ui.components.ConfirmActionDialog
import com.example.a0042_fleurista.ui.components.EmptyStateView
import com.example.a0042_fleurista.ui.viewmodel.OrderViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// halaman pembaca file nota offline .txt yang disimpan di memori internal HP lewat Java File API
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedReceiptsScreen(
    orderViewModel: OrderViewModel,
    onBack: () -> Unit
) {
    val uiState by orderViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var deletingReceipt by remember { mutableStateOf<SavedReceipt?>(null) }

    // format tanggal waktu modifikasi file nota dalam bahasa Indonesia
    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID")) }

    // baca ulang seluruh daftar file NOTA_*.txt dari folder lokal setiap layar dibuka
    LaunchedEffect(Unit) {
        orderViewModel.loadSavedReceipts()
    }

    // tampilkan pesan error atau notifikasi penghapusan file nota di Snackbar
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
        topBar = {
            TopAppBar(
                title = { Text("Nota Tersimpan (Offline .txt)") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (uiState.savedReceipts.isEmpty()) {
            EmptyStateView(
                title = "Belum Ada Nota Tersimpan",
                subtitle = "Buka Detail Pesanan lalu tekan \"Simpan Nota (.txt)\" agar bisa dibaca kapan saja secara offline.",
                modifier = Modifier.padding(padding)
            )
        } else {
            // daftar kartu file nota .txt; klik kartu untuk membuka isi struk, klik ikon sampah untuk hapus
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.savedReceipts, key = { it.fileName }) { receipt ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { orderViewModel.openSavedReceipt(receipt.fileName) },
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
                            Icon(
                                Icons.Default.Description,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(receipt.fileName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${dateFormatter.format(Date(receipt.lastModified))} • ${receipt.sizeBytes} byte",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { deletingReceipt = receipt }) {
                                Icon(Icons.Default.Delete, contentDescription = "Hapus Nota", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    // dialog pembaca isi teks struk .txt dengan font Monospace agar garis & kolom struk tetap rapi
    if (uiState.openedReceiptName != null && uiState.openedReceiptContent != null) {
        AlertDialog(
            onDismissRequest = { orderViewModel.closeSavedReceipt() },
            title = { Text(uiState.openedReceiptName.orEmpty(), fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = uiState.openedReceiptContent.orEmpty(),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    modifier = Modifier.verticalScroll(rememberScrollState())
                )
            },
            confirmButton = {
                TextButton(onClick = { orderViewModel.closeSavedReceipt() }) {
                    Text("Tutup", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // dialog konfirmasi sebelum menghapus file nota lokal (NFR-03)
    deletingReceipt?.let { target ->
        ConfirmActionDialog(
            title = "Hapus File Nota?",
            message = "File lokal \"${target.fileName}\" akan dihapus dari penyimpanan perangkat.",
            onConfirm = {
                orderViewModel.deleteSavedReceipt(target.fileName)
                deletingReceipt = null
            },
            onDismiss = { deletingReceipt = null }
        )
    }
}
