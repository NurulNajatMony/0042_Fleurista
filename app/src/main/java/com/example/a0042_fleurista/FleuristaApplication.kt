// file Application utama untuk menyiapkan AppContainer dan channel notifikasi saat aplikasi mulai
package com.example.a0042_fleurista

import android.app.Application
import com.example.a0042_fleurista.service.NotificationHelper

// kelas aplikasi yang pertama kali dijalankan sistem Android sebelum Activity terbuka
class FleuristaApplication : Application() {
    // container global yang bisa diakses MainActivity maupun FirebaseMessagingService
    lateinit var container: AppContainer
        private set

    // menginisialisasi seluruh dependensi dan mendaftarkan channel notifikasi FCM
    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.ensureChannel(this)
    }
}
