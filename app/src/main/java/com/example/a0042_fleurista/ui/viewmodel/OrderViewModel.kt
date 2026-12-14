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

class OrderViewModel(
    private val orderRepository: OrderRepository,
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderUiState())
    val uiState: StateFlow<OrderUiState> = _uiState.asStateFlow()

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

    fun updateSearch(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadOrders()
    }

    fun updateStatusFilter(status: String) {
        _uiState.update { it.copy(selectedStatus = status) }
        loadOrders()
    }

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

    fun createOrder(
        productId: Int,
        addressId: Int?,
        quantity: Int,
        maxStock: Int,
        deliveryDate: String,
        greetingCardText: String,
        onCreated: (Int) -> Unit
    ) {
        if (addressId == null || addressId <= 0) {
            _uiState.update { it.copy(errorMessage = "Silakan pilih atau tambah alamat pengiriman terlebih dahulu.") }
            return
        }
        if (quantity < 1 || quantity > maxStock) {
            _uiState.update { it.copy(errorMessage = "Jumlah pesanan harus antara 1 sampai $maxStock.") }
            return
        }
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
                    onCreated(created.id)
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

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

    fun loadSavedReceipts() {
        _uiState.update { it.copy(savedReceipts = orderRepository.listSavedReceipts()) }
    }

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

    fun closeSavedReceipt() {
        _uiState.update { it.copy(openedReceiptName = null, openedReceiptContent = null) }
    }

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

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
