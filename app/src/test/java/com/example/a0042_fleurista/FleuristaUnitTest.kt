package com.example.a0042_fleurista

import com.example.a0042_fleurista.data.local.ReceiptFileManager
import com.example.a0042_fleurista.domain.model.PreOrderTransaction
import com.example.a0042_fleurista.domain.model.User
import com.example.a0042_fleurista.ui.components.formatRupiah
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FleuristaUnitTest {

    @Test
    fun userRoleCheck_identifiesAdminAndCustomer() {
        val admin = User(1, "Admin", "admin@fleurista.id", "0812", "admin")
        val customer = User(2, "Pelanggan", "pelanggan@fleurista.id", "0821", "customer")
        assertTrue(admin.isAdmin)
        assertFalse(customer.isAdmin)
    }

    @Test
    fun receiptFormatter_containsOrderDetails() {
        val order = PreOrderTransaction(
            id = 1,
            orderCode = "FLR-001",
            userId = 2,
            customerName = "Nurul Najat Mony",
            customerPhone = "082198765432",
            productId = 1,
            productName = "Buket Mawar Pink Pastel",
            addressId = 1,
            addressLabel = "Rumah",
            recipientName = "Nurul Najat Mony",
            recipientPhone = "082198765432",
            fullAddress = "Jl. Brawijaya No. 42, Bantul",
            quantity = 2,
            deliveryDate = "2026-12-20",
            greetingCardText = "Selamat Ulang Tahun!",
            totalPrice = 300000.0,
            status = "Pending"
        )
        val text = ReceiptFileManager.formatReceiptText(order)
        assertTrue(text.contains("FLR-001"))
        assertTrue(text.contains("Buket Mawar Pink Pastel"))
        assertTrue(text.contains("Selamat Ulang Tahun!"))
        assertTrue(text.contains("2 pcs"))
    }

    @Test
    fun formatRupiah_formatsIndonesianCurrency() {
        val formatted = formatRupiah(150000.0)
        assertTrue(formatted.contains("150"))
    }
}
