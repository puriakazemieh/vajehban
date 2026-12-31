package com.kazemieh.vajehban

import android.content.Intent
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.kazemieh.vajehban.composeapp.App
import com.kazemieh.vajehban.composeapp.navigation.Screen

class MainActivity : AppCompatActivity() {
    private val incoming = Channel<Screen>(Channel.BUFFERED)
    private val incomingScreens = incoming.receiveAsFlow()

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        launchScreen(intent)?.let { screen ->
            setIntent(intent)
            incoming.trySend(screen)
        }
    }

    private fun launchScreen(intent: Intent): Screen? = when (intent.action) {
        Intent.ACTION_PROCESS_TEXT -> Screen.QuickWord(intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.take(2048)?.toString().orEmpty())
        WordWidget.OPEN -> when (intent.getStringExtra("kind")) {
            "daily" -> Screen.WordOfDay
            "review" -> Screen.ReviewSession()
            else -> Screen.QuickWord()
        }
        else -> null
    }

    private var bookFile: ((String) -> Unit)? = null
    private val openBook = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val callback = bookFile
        bookFile = null
        if (uri != null && callback != null) lifecycleScope.launch {
            val text = withContext(Dispatchers.IO) {
                runCatching {
                    contentResolver.openInputStream(uri)?.use { com.kazemieh.vajehban.storage.readBookText(it) }
                }.getOrNull()
            }
            if (text == null) Toast.makeText(this@MainActivity, R.string.book_failed, Toast.LENGTH_LONG).show()
            else callback(text)
        }
    }

    private var wordFile: ((String) -> Unit)? = null
    private val openWords = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val callback = wordFile
        wordFile = null
        if (uri != null && callback != null) lifecycleScope.launch {
            val text = withContext(Dispatchers.IO) {
                runCatching {
                    contentResolver.openInputStream(uri)?.use { input ->
                        val buffer = ByteArray(8192)
                        val bytes = java.io.ByteArrayOutputStream()
                        while (true) {
                            val count = input.read(buffer)
                            if (count < 0) break
                            require(bytes.size() + count <= com.kazemieh.vajehban.common.MAX_TEXT_IMPORT_BYTES)
                            bytes.write(buffer, 0, count)
                        }
                        com.kazemieh.vajehban.common.decodeTextImport(bytes.toByteArray())
                    }
                }.getOrNull()
            }
            if (text == null) Toast.makeText(this@MainActivity, R.string.import_failed, Toast.LENGTH_LONG).show()
            else callback(text)
        }
    }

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
        val firstScreen = launchScreen(intent)
        setContent {
            App(
                initialSharedText = sharedText,
                initialScreen = firstScreen,
                incomingScreens = incomingScreens,
                onPermissions = {
                    val settings = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        android.net.Uri.fromParts("package", packageName, null))
                    try {
                        startActivity(settings)
                    } catch (_: android.content.ActivityNotFoundException) {
                        Toast.makeText(this, R.string.permissions_unavailable, Toast.LENGTH_LONG).show()
                    }
                },
                onPinWidget = { kind, meaning -> WordWidget.request(this, kind, meaning) },
                onPickBook = { callback ->
                    bookFile = callback
                    openBook.launch(arrayOf("text/plain", "application/epub+zip", "application/octet-stream"))
                },
                onPickWords = { callback ->
                    wordFile = callback
                    openWords.launch(arrayOf("text/*", "application/octet-stream"))
                },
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
