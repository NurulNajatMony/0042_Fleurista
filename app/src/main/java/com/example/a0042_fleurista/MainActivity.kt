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

class MainActivity : ComponentActivity() {

    private var pendingOrderId by mutableStateOf<Int?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingOrderId = extractOrderId(intent)

        val container = (application as FleuristaApplication).container

        setContent {
            _0042_FLEURISTATheme {
                FleuristaNavGraph(
                    container = container,
                    pendingOrderId = pendingOrderId,
                    onPendingOrderConsumed = { pendingOrderId = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val orderId = extractOrderId(intent)
        if (orderId != null) {
            pendingOrderId = orderId
        }
    }

    private fun extractOrderId(intent: Intent?): Int? {
        if (intent == null) return null
        val intExtra = intent.getIntExtra(NotificationHelper.EXTRA_ORDER_ID, -1)
        if (intExtra > 0) return intExtra
        val stringExtra = intent.getStringExtra(NotificationHelper.EXTRA_ORDER_ID)?.toIntOrNull()
        return stringExtra?.takeIf { it > 0 }
    }
}
