// file Activity utama yang memuat Jetpack Compose dan menangkap deep-link order_id dari notifikasi FCM
package com.example.a0042_fleurista

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.a0042_fleurista.navigation.FleuristaNavGraph
import com.example.a0042_fleurista.service.NotificationHelper
import com.example.a0042_fleurista.ui.theme._0042_FLEURISTATheme

// titik masuk utama tampilan aplikasi Android Fleurista
class MainActivity : ComponentActivity() {

    // menyimpan ID pesanan sementara ketika aplikasi dibuka lewat ketukan notifikasi FCM
    private var pendingOrderId by mutableStateOf<Int?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // aktifkan tampilan layar penuh (edge-to-edge) hingga belakang status bar
        enableEdgeToEdge()
        // cek apakah aplikasi diluncurkan dari klik notifikasi FCM
        pendingOrderId = extractOrderId(intent)

        // ambil AppContainer tunggal dari kelas FleuristaApplication
        val container = (application as FleuristaApplication).container

        // pasang antarmuka Jetpack Compose dengan tema warna floral Fleurista
        setContent {
            _0042_FLEURISTATheme {
                FleuristaNavGraph(
                    container = container,
                    pendingOrderId = pendingOrderId,
                    // reset pendingOrderId setelah navigasi ke Detail Pesanan selesai dieksekusi
                    onPendingOrderConsumed = { pendingOrderId = null }
                )
            }
        }
    }

    // dipanggil jika aplikasi sudah berjalan lalu user mengetuk notifikasi FCM baru (singleTop)
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val orderId = extractOrderId(intent)
        if (orderId != null) {
            pendingOrderId = orderId
        }
    }

    // membaca extra "order_id" baik yang dikirim sebagai Int (foreground) maupun String (background FCM)
    private fun extractOrderId(intent: Intent?): Int? {
        if (intent == null) return null
        val intExtra = intent.getIntExtra(NotificationHelper.EXTRA_ORDER_ID, -1)
        if (intExtra > 0) return intExtra
        val stringExtra = intent.getStringExtra(NotificationHelper.EXTRA_ORDER_ID)?.toIntOrNull()
        return stringExtra?.takeIf { it > 0 }
    }
}
