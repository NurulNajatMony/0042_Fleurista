// file ViewModel MVVM untuk transaksi pesanan pre-order, ubah status, dan baca nota .txt offline
package com.example.a0042_fleurista.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0042_fleurista.data.repository.OrderRepository
import com.example.a0042_fleurista.data.repository.ProfileRepository
import com.example.a0042_fleurista.domain.model.DeliveryAddress
import com.example.a0042_fleurista.domain.model.PreOrderTransaction
import com.example.a0042_fleurista.domain.model.SavedReceipt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// menampung state layar Daftar Pesanan, Buat Pesanan, Detail Pesanan, dan Nota Tersimpan (.txt)
data class OrderUiState(
    val isLoading: Boolean = false,
    val orders: List<PreOrderTransaction> = emptyList(),
    val selectedOrder: PreOrderTransaction? = null,
    val searchQuery: String = "",
    val selectedStatus: String = "Semua",
    val addresses: List<DeliveryAddress> = emptyList(),
    val savedReceipts: List<SavedReceipt> = emptyList(),
    val openedReceiptName: String? = null,
    val openedReceiptContent: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

// mengelola seluruh alur CRUDS 3 (Pre-Order) dan pengelolaan file nota offline .txt
class OrderViewModel(
    private val orderRepository: OrderRepository,
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderUiState())
    val uiState: StateFlow<OrderUiState> = _uiState.asStateFlow()

    // mengambil daftar pesanan dari server sesuai kata kunci pencarian dan filter status aktif
    fun loadOrders() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            orderRepository.getOrders(
                search = _uiState.value.searchQuery,
                status = _uiState.value.selectedStatus
            ).fold(
                onSuccess = { list ->
                    _uiState.update { it.copy(isLoading = false, orders = list) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    // memperbarui teks pencarian pesanan lalu memuat ulang daftar dari API
    fun updateSearch(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadOrders()
    }

    // mengganti chip filter status (Semua/Pending/Diproses/Selesai/Dibatalkan) lalu muat ulang daftar
    fun updateStatusFilter(status: String) {
        _uiState.update { it.copy(selectedStatus = status) }
        loadOrders()
    }

    // memuat detail lengkap satu pesanan berdasarkan ID untuk layar OrderDetailScreen
    fun loadOrderDetail(orderId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            orderRepository.getOrderById(orderId).fold(
                onSuccess = { order ->
                    _uiState.update { it.copy(isLoading = false, selectedOrder = order) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    // mengambil daftar alamat milik pelanggan agar bisa dipilih di form pembuatan pre-order
    fun loadAddressesForOrder() {
        viewModelScope.launch {
            profileRepository.getAddresses().fold(
                onSuccess = { list ->
                    _uiState.update { it.copy(addresses = list) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(errorMessage = err.message) }
                }
            )
        }
    }

    // memvalidasi form checkout lalu mengirim pesanan baru ke POST /api/orders
    fun createOrder(
        productId: Int,
        addressId: Int?,
        quantity: Int,
        maxStock: Int,
        deliveryDate: String,
        greetingCardText: String,
        onCreated: (Int) -> Unit
    ) {
        // validasi alamat tujuan wajib dipilih
        if (addressId == null || addressId <= 0) {
            _uiState.update { it.copy(errorMessage = "Silakan pilih atau tambah alamat pengiriman terlebih dahulu.") }
            return
        }
        // validasi jumlah pesanan minimal 1 dan tidak melebihi stok tersedia
        if (quantity < 1 || quantity > maxStock) {
            _uiState.update { it.copy(errorMessage = "Jumlah pesanan harus antara 1 sampai $maxStock.") }
            return
        }
        // validasi tanggal pengiriman wajib diisi
        if (deliveryDate.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Tanggal kirim wajib diisi (contoh: 2026-12-20).") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            orderRepository.createOrder(
                productId = productId,
                addressId = addressId,
                quantity = quantity,
                deliveryDate = deliveryDate.trim(),
                // jika catatan kartu ucapan kosong, simpan tanda "-"
                greetingCardText = greetingCardText.trim().ifBlank { "-" }
            ).fold(
                onSuccess = { created ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedOrder = created,
                            successMessage = "Pesanan ${created.orderCode} berhasil dibuat."
                        )
                    }
                    loadOrders()
                    // arahkan pengguna ke Detail Pesanan yang baru saja terbuat
                    onCreated(created.id)
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    // dipakai Admin Toko untuk mengganti status pesanan (Pending/Diproses/Selesai/Dibatalkan)
    fun updateOrderStatusByAdmin(orderId: Int, newStatus: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            orderRepository.updateOrderStatus(orderId, newStatus).fold(
                onSuccess = { updated ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedOrder = updated,
                            successMessage = "Status pesanan diubah menjadi $newStatus."
                        )
                    }
                    loadOrders()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    // dipakai Pelanggan untuk mengubah tanggal kirim & kartu ucapan saat pesanan masih Pending
    fun updatePendingOrderByCustomer(orderId: Int, deliveryDate: String, greetingCardText: String, onDone: () -> Unit) {
        if (deliveryDate.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Tanggal kirim wajib diisi.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            orderRepository.updateCustomerOrder(
                id = orderId,
                deliveryDate = deliveryDate.trim(),
                greetingCardText = greetingCardText.trim().ifBlank { "-" }
            ).fold(
                onSuccess = { updated ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedOrder = updated,
                            successMessage = "Jadwal dan kartu ucapan berhasil diperbarui."
                        )
                    }
                    loadOrders()
                    onDone()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    // dipakai Pelanggan untuk membatalkan pesanan Pending (stok produk otomatis dikembalikan di server)
    fun cancelOrderByCustomer(orderId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            orderRepository.updateCustomerOrder(id = orderId, status = "Dibatalkan").fold(
                onSuccess = { updated ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedOrder = updated,
                            successMessage = "Pesanan dibatalkan dan stok produk telah dikembalikan."
                        )
                    }
                    loadOrders()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    // menghapus pesanan dari server (biasanya setelah konfirmasi dialog hapus NFR-03)
    fun deleteOrder(orderId: Int, onDeleted: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            orderRepository.deleteOrder(orderId).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedOrder = null,
                            successMessage = "Pesanan berhasil dihapus."
                        )
                    }
                    loadOrders()
                    onDeleted()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    // menyimpan nota transaksi ke penyimpanan internal HP dalam format NOTA_<kode>.txt (Bab 3.7 SRS)
    fun saveReceiptTxt(order: PreOrderTransaction) {
        orderRepository.saveReceiptToLocal(order).fold(
            onSuccess = { fileName ->
                _uiState.update {
                    it.copy(
                        savedReceipts = orderRepository.listSavedReceipts(),
                        successMessage = "Nota disimpan ke memori lokal: $fileName"
                    )
                }
            },
            onFailure = { err ->
                _uiState.update { it.copy(errorMessage = err.message) }
            }
        )
    }

    // memuat daftar file nota .txt lokal yang tersimpan di HP secara offline
    fun loadSavedReceipts() {
        _uiState.update { it.copy(savedReceipts = orderRepository.listSavedReceipts()) }
    }

    // membaca isi satu file nota .txt untuk ditampilkan di dialog pratinjau offline
    fun openSavedReceipt(fileName: String) {
        orderRepository.readSavedReceipt(fileName).fold(
            onSuccess = { text ->
                _uiState.update {
                    it.copy(openedReceiptName = fileName, openedReceiptContent = text)
                }
            },
            onFailure = { err ->
                _uiState.update { it.copy(errorMessage = err.message) }
            }
        )
    }

    // menutup dialog pratinjau isi file nota .txt
    fun closeSavedReceipt() {
        _uiState.update { it.copy(openedReceiptName = null, openedReceiptContent = null) }
    }

    // menghapus satu file nota .txt dari memori internal HP
    fun deleteSavedReceipt(fileName: String) {
        if (orderRepository.deleteSavedReceipt(fileName)) {
            _uiState.update {
                it.copy(
                    savedReceipts = orderRepository.listSavedReceipts(),
                    successMessage = "File nota $fileName dihapus."
                )
            }
        }
    }

    // membersihkan pesan Snackbar error & sukses
    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
