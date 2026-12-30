package com.kazemieh.vajehban

import android.content.Intent
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.kazemieh.vajehban.composeapp.App

class MainActivity : AppCompatActivity() {
    private var exportBody: String? = null
    private val saveDocument = registerForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        val body = exportBody
        exportBody = null
        if (uri != null) lifecycleScope.launch {
            val saved = withContext(Dispatchers.IO) {
                try {
                    requireNotNull(body)
                    requireNotNull(contentResolver.openOutputStream(uri, "wt")).bufferedWriter().use { it.write(body) }
                    true
                } catch (_: Exception) {
                    false
                }
            }
            Toast.makeText(this@MainActivity, if (saved) R.string.file_success else R.string.file_failure, Toast.LENGTH_SHORT).show()
        }
    }

    private val microphonePermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
        Toast.makeText(this, if (allowed) R.string.mic_ready else R.string.mic_blocked, Toast.LENGTH_LONG).show()
    }

    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
        if (allowed) ReviewAlarm.refresh(this)
        else Toast.makeText(this, R.string.alarm_blocked, Toast.LENGTH_LONG).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        val sharedText = extractSharedText(intent)
        setContent {
            App(
                initialSharedText = sharedText,
                onExport = { name, body ->
                    exportBody = body
                    saveDocument.launch(name)
                },
                prepareMicrophone = {
                    val permission = android.Manifest.permission.RECORD_AUDIO
                    val allowed = checkSelfPermission(permission) == android.content.pm.PackageManager.PERMISSION_GRANTED
                    if (!allowed) microphonePermission.launch(permission)
                    allowed
                },
                onSchedule = { enabled, _, _ ->
                    if (enabled && android.os.Build.VERSION.SDK_INT >= 33) {
                        notificationPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                    } else ReviewAlarm.refresh(this)
                },
            ) { dark ->
                val bars = androidx.core.view.WindowCompat.getInsetsController(window, window.decorView)
                bars.isAppearanceLightStatusBars = !dark
                bars.isAppearanceLightNavigationBars = !dark
            }
        }
    }

    private fun extractSharedText(intent: Intent?): String? {
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            return intent.getStringExtra(Intent.EXTRA_TEXT)?.trim()?.takeIf { it.isNotEmpty() }
        }
        return null
    }
}
