package com.kazemieh.vajehban

import android.app.Activity
import android.app.KeyguardManager
import android.content.Intent
import android.view.WindowManager
import androidx.compose.runtime.mutableStateOf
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
    private val preferences by lazy {
        org.koin.core.context.GlobalContext.get().get<com.kazemieh.vajehban.preferences.VajehbanPreferences>()
    }
    private val incoming = Channel<Screen>(Channel.BUFFERED)
    private val incomingScreens = incoming.receiveAsFlow()
    private val incomingShares = Channel<String>(Channel.BUFFERED)

    private val locked = mutableStateOf(false)
    private var unlocking = false
    private val unlockResult = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        unlocking = false
        if (result.resultCode == Activity.RESULT_OK) locked.value = false
    }

    @Suppress("DEPRECATION")
    private fun unlockApp() {
        if (unlocking) return
        val keyguard = getSystemService(KeyguardManager::class.java)
        val request = keyguard.createConfirmDeviceCredentialIntent(getString(R.string.app_lock_title), null)
        if (request == null) {
            Toast.makeText(this, R.string.app_lock_setup, Toast.LENGTH_LONG).show()
            return
        }
        unlocking = true
        unlockResult.launch(request)
    }

    private fun enableAppLock(enabled: Boolean) {
        if (enabled && !getSystemService(KeyguardManager::class.java).isDeviceSecure) {
            Toast.makeText(this, R.string.app_lock_setup, Toast.LENGTH_LONG).show()
            return
        }
        preferences.update { it.copy(appLock = enabled) }
        protectWindow(enabled)
    }

    private fun protectWindow(enabled: Boolean) {
        if (enabled) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        else window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
    }

    override fun onStop() {
        if (!unlocking && preferences.snapshot.value.appLock) locked.value = true
        super.onStop()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        extractSharedText(intent)?.let { incomingShares.trySend(it) }
        launchScreen(intent)?.let { screen ->
            setIntent(intent)
            incoming.trySend(screen)
        }
    }

    private fun launchScreen(intent: Intent): Screen? = when (intent.action) {
        QUICK_ADD -> Screen.QuickWord()
        Intent.ACTION_PROCESS_TEXT -> Screen.QuickWord(intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.take(2048)?.toString().orEmpty())
        ReviewAlarm.OPEN -> when (intent.getStringExtra(ReviewAlarm.DESTINATION)) {
            "lesson" -> Screen.Lessons
            "streak" -> Screen.StatsDashboard
            "weekly" -> Screen.StatsDetail("WEEK")
            else -> Screen.ReviewSession()
        }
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
                    readPickedBook(uri)
                }.getOrNull()
            }
            if (text == null) Toast.makeText(this@MainActivity,
                if (android.os.Build.VERSION.SDK_INT >= 35) R.string.book_failed_pdf else R.string.book_failed,
                Toast.LENGTH_LONG).show()
            else callback(text)
        }
    }

    private var wordFile: ((String) -> Unit)? = null
    private val openWords = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val callback = wordFile
        wordFile = null
        if (uri != null && callback != null) lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val name = contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
                        null, null, null)?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
                    if (name?.endsWith(".apkg", ignoreCase = true) == true) {
                        readAnkiPackage(uri)
                    } else {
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
                    }
                }
            }
            val text = result.getOrNull()
            if (text == null) {
                Toast.makeText(this@MainActivity,
                    if (result.exceptionOrNull() is UnsupportedAnkiPackage) R.string.import_anki_version else R.string.import_failed,
                    Toast.LENGTH_LONG).show()
            } else callback(text)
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

    private var notificationAccess: Boolean? = null

    override fun onResume() {
        super.onResume()
        val allowed = getSystemService(android.app.NotificationManager::class.java).areNotificationsEnabled()
        if (allowed != notificationAccess) ReviewAlarm.refresh(this)
        notificationAccess = allowed
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        locked.value = preferences.snapshot.value.appLock
        protectWindow(locked.value)
        publishQuickAddShortcut()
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
                sharedTexts = incomingShares.receiveAsFlow(),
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
                pdfBooks = android.os.Build.VERSION.SDK_INT >= 35,
                epubBooks = true,
                onPickBook = { callback ->
                    bookFile = callback
                    val types = listOf("text/plain", "application/epub+zip", "application/octet-stream")
                    openBook.launch((if (android.os.Build.VERSION.SDK_INT >= 35) types + "application/pdf" else types).toTypedArray())
                },
                onPickWords = { callback ->
                    wordFile = callback
                    openWords.launch(arrayOf("text/*", "application/json", "application/octet-stream", "application/zip", "application/x-anki", "application/vnd.anki"))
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
                onAppLock = ::enableAppLock,
                onWeeklyReport = { enabled ->
                    preferences.update { it.copy(weeklyReportNotification = enabled) }
                    ReviewAlarm.refresh(this)
                    if (enabled && android.os.Build.VERSION.SDK_INT >= 33 && notificationAccess != true) {
                        notificationPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                    }
                },
                extendedReminders = true,
                onSchedule = { enabled, _, _ ->
                    ReviewAlarm.refresh(this)
                    if (enabled && android.os.Build.VERSION.SDK_INT >= 33) {
                        notificationPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                    }
                },
            ) { dark ->
                val bars = androidx.core.view.WindowCompat.getInsetsController(window, window.decorView)
                bars.isAppearanceLightStatusBars = !dark
                bars.isAppearanceLightNavigationBars = !dark
            }
            if (locked.value) {
                androidx.compose.material3.MaterialTheme {
                    androidx.compose.material3.AlertDialog(
                        onDismissRequest = {},
                        title = { androidx.compose.material3.Text(getString(R.string.app_lock_title)) },
                        confirmButton = {
                            androidx.compose.material3.TextButton(::unlockApp) {
                                androidx.compose.material3.Text(getString(R.string.app_unlock))
                            }
                        },
                        properties = androidx.compose.ui.window.DialogProperties(
                            dismissOnBackPress = false,
                            dismissOnClickOutside = false,
                            securePolicy = androidx.compose.ui.window.SecureFlagPolicy.SecureOn,
                        ),
                    )
                }
            }
        }
    }

    private fun publishQuickAddShortcut() {
        if (android.os.Build.VERSION.SDK_INT < 25) return
        val shortcuts = getSystemService(android.content.pm.ShortcutManager::class.java)
        if (shortcuts.dynamicShortcuts.any { it.id == "quick_add" }) return
        val shortcut = android.content.pm.ShortcutInfo.Builder(this, "quick_add")
            .setShortLabel(getString(R.string.widget_add))
            .setIcon(android.graphics.drawable.Icon.createWithResource(this, R.mipmap.ic_launcher))
            .setIntent(Intent(this, MainActivity::class.java).setAction(QUICK_ADD))
            .build()
        runCatching { shortcuts.addDynamicShortcuts(listOf(shortcut)) }
    }

    companion object {
        private const val QUICK_ADD = "com.kazemieh.vajehban.QUICK_ADD"
    }

    private fun extractSharedText(intent: Intent?): String? {
        if (intent?.action == Intent.ACTION_SEND && intent.type?.startsWith("text/") == true) {
            return intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.take(2048)?.toString()?.trim()?.takeIf { it.isNotEmpty() }
        }
        return null
    }
}
