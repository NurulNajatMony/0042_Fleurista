// file pembantu untuk membuat channel notifikasi dan menampilkan popup notifikasi pesanan
package com.example.a0042_fleurista.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.a0042_fleurista.MainActivity
import com.example.a0042_fleurista.R

// mengelola tampilan notifikasi dan intent agar tap notifikasi membuka Detail Pesanan
object NotificationHelper {

    // ID channel notifikasi Android 8+ (wajib sama saat membuat channel dan membangun notifikasi)
    const val CHANNEL_ID = "fleurista_orders"
    // nama kunci Intent extra untuk mengirim ID pesanan ke MainActivity saat notifikasi diketuk
    const val EXTRA_ORDER_ID = "order_id"

    // membuat NotificationChannel di Android 8.0 (Oreo) ke atas agar notifikasi bisa muncul sebagai heads-up
    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Notifikasi Pesanan Fleurista",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifikasi real-time pesanan baru dan perubahan status pre-order."
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    // menampilkan notifikasi sistem saat ada pesanan baru / perubahan status dari FCM
    fun showOrderNotification(
        context: Context,
        title: String,
        body: String,
        orderId: Int?
    ) {
        // pastikan channel notifikasi sudah terdaftar sebelum menampilkan notifikasi
        ensureChannel(context)

        // di Android 13 (API 33) ke atas, cek dulu apakah user sudah mengizinkan POST_NOTIFICATIONS
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            // jika belum diizinkan, hentikan supaya tidak crash SecurityException
            if (!granted) return
        }

        // siapkan Intent ke MainActivity sambil membawa order_id agar langsung buka Detail Pesanan
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (orderId != null && orderId > 0) {
                putExtra(EXTRA_ORDER_ID, orderId)
            }
        }

        // bungkus Intent dalam PendingIntent unik berdasarkan orderId agar tiap notifikasi tidak saling menimpa
        val requestCode = orderId ?: System.currentTimeMillis().toInt()
        val pendingIntent = PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // susun tampilan notifikasi (ikon, judul, isi panjang BigText, prioritas tinggi, dan auto-hilang saat diklik)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        // tampilkan notifikasi ke status bar perangkat
        NotificationManagerCompat.from(context).notify(requestCode, notification)
    }
}
