package com.example.a0042_fleurista.data.local

import android.content.Context
import com.example.a0042_fleurista.domain.model.PreOrderTransaction
import com.example.a0042_fleurista.domain.model.SavedReceipt
import java.io.File
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReceiptFileManager(private val context: Context) {

    private val receiptsDir: File
        get() {
            val dir = File(context.filesDir, "notas")
            if (!dir.exists()) dir.mkdirs()
            return dir
        }

    fun saveOrderReceipt(order: PreOrderTransaction): File {
        val safeCode = order.orderCode.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val file = File(receiptsDir, "NOTA_${safeCode}.txt")
        file.writeText(formatReceiptText(order), Charsets.UTF_8)
        return file
    }

    fun listReceipts(): List<SavedReceipt> {
        val files = receiptsDir.listFiles { file ->
            file.isFile && file.name.endsWith(".txt", ignoreCase = true)
        } ?: return emptyList()

        return files
            .sortedByDescending { it.lastModified() }
            .map { file ->
                SavedReceipt(
                    fileName = file.name,
                    lastModified = file.lastModified(),
                    sizeBytes = file.length()
                )
            }
    }

    fun readReceipt(fileName: String): String {
        val file = File(receiptsDir, fileName)
        if (!file.exists()) {
            throw IllegalStateException("File nota tidak ditemukan.")
        }
        return file.readText(Charsets.UTF_8)
    }

    fun deleteReceipt(fileName: String): Boolean {
        val file = File(receiptsDir, fileName)
        return file.exists() && file.delete()
    }

    companion object {
        fun formatReceiptText(order: PreOrderTransaction): String {
            val idLocale = Locale.forLanguageTag("id-ID")
            val currency = NumberFormat.getCurrencyInstance(idLocale)
            currency.maximumFractionDigits = 0
            val savedAt = SimpleDateFormat("dd/MM/yyyy HH:mm", idLocale).format(Date())

            return buildString {
                appendLine("========================================")
                appendLine("          NOTA PESANAN FLEURISTA        ")
                appendLine("    Buket Bunga & Gift Box UMKM UMY     ")
                appendLine("========================================")
                appendLine("Kode Nota     : ${order.orderCode}")
                appendLine("Status        : ${order.status}")
                appendLine("Tanggal Kirim : ${order.deliveryDate}")
                appendLine("Pemesan       : ${order.customerName}")
                if (order.customerPhone.isNotBlank()) {
                    appendLine("No. HP Pemesan: ${order.customerPhone}")
                }
                appendLine("----------------------------------------")
                appendLine("Produk        : ${order.productName}")
                appendLine("Jumlah        : ${order.quantity} pcs")
                appendLine("Total Harga   : ${currency.format(order.totalPrice)}")
                appendLine("----------------------------------------")
                appendLine("Alamat Tujuan : ${order.addressLabel}")
                if (order.recipientName.isNotBlank()) {
                    appendLine("Penerima      : ${order.recipientName} (${order.recipientPhone})")
                }
                appendLine("Alamat Lengkap: ${order.fullAddress}")
                appendLine("Kartu Ucapan  : ${order.greetingCardText}")
                appendLine("========================================")
                appendLine("Disimpan lokal: $savedAt")
                appendLine("Terima kasih telah memesan di Fleurista!")
            }
        }
    }
}
