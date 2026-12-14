package com.cl0udly.calcflutuante

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material3.Icon
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.roundToInt

class FloatingCalculatorService : Service(), LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    override val viewModelStore: ViewModelStore
        get() = store

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    private lateinit var windowManager: WindowManager
    private var windowView: ComposeView? = null
    private var bubbleView: ComposeView? = null

    private var windowParams: WindowManager.LayoutParams? = null
    private var bubbleParams: WindowManager.LayoutParams? = null

    private var isMinimized by mutableStateOf(false)

    companion object {
        @Volatile
        var isRunning: Boolean = false
            private set

        fun toggle(context: Context) {
            val appCtx = context.applicationContext
            val intent = Intent(appCtx, FloatingCalculatorService::class.java)
            if (isRunning) {
                appCtx.stopService(intent)
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    appCtx.startForegroundService(intent)
                } else {
                    appCtx.startService(intent)
                }
            }
        }

        private const val CHANNEL_ID = "calc_flutuante_channel"
        private const val NOTIFICATION_ID = 1001
        private const val PREFS_NAME = "calc_flutuante_prefs"
        private const val KEY_THEME_NAME = "theme_name"
        private const val KEY_OPACITY = "opacity"
        private const val KEY_WIN_W = "win_w"
        private const val KEY_WIN_H = "win_h"
        private const val KEY_WIN_X = "win_x"
        private const val KEY_WIN_Y = "win_y"
        private const val KEY_BUBBLE_X = "bubble_x"
        private const val KEY_BUBBLE_Y = "bubble_y"
        private const val GITHUB_LATEST_API = "https://api.github.com/repos/amsi72/CalcFlutuante/releases/latest"
    }

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)

        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        startForegroundServiceNotification()

        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }

        setupFloatingWindow()
        setupBubbleWindow()
        showCalculatorWindow()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (windowView == null) {
            setupFloatingWindow()
            setupBubbleWindow()
        }
        showCalculatorWindow()
        return START_STICKY
    }

    override fun onDestroy() {
        isRunning = false
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        removeViewSafely(windowView)
        removeViewSafely(bubbleView)
        store.clear()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun startForegroundServiceNotification() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "CalcFlutuante",
                NotificationManager.IMPORTANCE_LOW
            )
            manager.createNotificationChannel(channel)
        }
        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("CalcFlutuante")
            .setContentText("Calculadora flutuante ativa")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setOngoing(true)
            .build()
        startForeground(NOTIFICATION_ID, notification)
    }

    private fun overlayType(): Int {
        return WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
    }

    private fun prefs() = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun loadSavedTheme(): CalcTheme {
        val name = prefs().getString(KEY_THEME_NAME, PresetCalcThemes[1].name)
        return PresetCalcThemes.firstOrNull { it.name == name } ?: PresetCalcThemes[1]
    }

    private fun saveTheme(theme: CalcTheme) {
        prefs().edit().putString(KEY_THEME_NAME, theme.name).apply()
    }

    private fun loadSavedOpacity(): Float {
        return prefs().getFloat(KEY_OPACITY, 0.96f).coerceIn(0.35f, 1.0f)
    }

    private fun saveOpacity(opacity: Float) {
        prefs().edit().putFloat(KEY_OPACITY, opacity.coerceIn(0.35f, 1.0f)).apply()
    }

    private fun dpToPx(dp: Float): Int {
        return (dp * resources.displayMetrics.density).roundToInt()
    }

    private fun setupFloatingWindow() {
        val metrics = resources.displayMetrics
        val defaultW = (metrics.widthPixels * 0.72f).roundToInt().coerceAtLeast(dpToPx(240f))
        val defaultH = (metrics.heightPixels * 0.52f).roundToInt().coerceAtLeast(dpToPx(320f))

        val savedW = prefs().getInt(KEY_WIN_W, defaultW)
        val savedH = prefs().getInt(KEY_WIN_H, defaultH)
        val savedX = prefs().getInt(KEY_WIN_X, 0)
        val savedY = prefs().getInt(KEY_WIN_Y, dpToPx(40f))

        val params = WindowManager.LayoutParams(
            savedW,
            savedH,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = savedX
            y = savedY
        }
        windowParams = params

        val versionName = try {
            val pInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getPackageInfo(packageName, android.content.pm.PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                packageManager.getPackageInfo(packageName, 0)
            }
            pInfo.versionName ?: "1.0.3"
        } catch (_: Exception) {
            "1.0.3"
        }

        val view = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@FloatingCalculatorService)
            setViewTreeViewModelStoreOwner(this@FloatingCalculatorService)
            setViewTreeSavedStateRegistryOwner(this@FloatingCalculatorService)

            setContent {
                CalcFlutuanteTheme {
                    FloatingCalculatorContent(
                        versionName = versionName,
                        initialTheme = loadSavedTheme(),
                        initialOpacity = loadSavedOpacity(),
                        onThemeChanged = { selectedTheme: CalcTheme ->
                            saveTheme(selectedTheme)
                        },
                        onOpacityChanged = { newOpacity: Float ->
                            saveOpacity(newOpacity)
                        },
                        onDragWindow = { dx: Float, dy: Float ->
                            moveWindowBy(dx, dy)
                        },
                        onResizeWindow = { dw: Float, dh: Float ->
                            resizeWindowBy(dw, dh)
                        },
                        onMinimize = {
                            minimizeToBubble()
                        },
                        onClose = {
                            stopSelf()
                        },
                        onCheckAndInstallUpdate = { onProgress: (String) -> Unit ->
                            checkGitHubRelease(versionName, onProgress)
                        }
                    )
                }
            }
        }
        windowView = view
    }

    private fun setupBubbleWindow() {
        val sizePx = dpToPx(54f)
        val params = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = prefs().getInt(KEY_BUBBLE_X, dpToPx(16f))
            y = prefs().getInt(KEY_BUBBLE_Y, dpToPx(160f))
        }
        bubbleParams = params

        val view = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@FloatingCalculatorService)
            setViewTreeViewModelStoreOwner(this@FloatingCalculatorService)
            setViewTreeSavedStateRegistryOwner(this@FloatingCalculatorService)

            setContent {
                CalcFlutuanteTheme {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(Color(0xFFD9A441))
                            .pointerInput(Unit) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    moveBubbleBy(dragAmount.x, dragAmount.y)
                                }
                            }
                            .clickable {
                                showCalculatorWindow()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Calculate,
                            contentDescription = "Restaurar calculadora",
                            tint = Color(0xFF1B242B),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }
        bubbleView = view
    }

    private fun showCalculatorWindow() {
        isMinimized = false
        removeViewSafely(bubbleView)
        val wView = windowView
        val wParams = windowParams
        if (wView != null && wParams != null) {
            if (wView.parent == null) {
                windowManager.addView(wView, wParams)
            } else {
                windowManager.updateViewLayout(wView, wParams)
            }
        }
    }

    private fun minimizeToBubble() {
        isMinimized = true
        removeViewSafely(windowView)
        val bView = bubbleView
        val bParams = bubbleParams
        if (bView != null && bParams != null) {
            if (bView.parent == null) {
                windowManager.addView(bView, bParams)
            } else {
                windowManager.updateViewLayout(bView, bParams)
            }
        }
    }

    private fun moveWindowBy(dx: Float, dy: Float) {
        val params = windowParams ?: return
        val view = windowView ?: return
        val metrics = resources.displayMetrics
        val maxX = (metrics.widthPixels - params.width).coerceAtLeast(0)
        val maxY = (metrics.heightPixels - params.height).coerceAtLeast(0)
        params.x = (params.x + dx.roundToInt()).coerceIn(0, maxX)
        params.y = (params.y + dy.roundToInt()).coerceIn(0, maxY)
        prefs().edit().putInt(KEY_WIN_X, params.x).putInt(KEY_WIN_Y, params.y).apply()
        if (view.parent != null) {
            windowManager.updateViewLayout(view, params)
        }
    }

    private fun resizeWindowBy(dw: Float, dh: Float) {
        val params = windowParams ?: return
        val view = windowView ?: return
        val metrics = resources.displayMetrics
        val minW = dpToPx(220f)
        val minH = dpToPx(280f)
        val maxW = (metrics.widthPixels - params.x).coerceAtLeast(minW)
        val maxH = (metrics.heightPixels - params.y).coerceAtLeast(minH)
        params.width = (params.width + dw.roundToInt()).coerceIn(minW, maxW)
        params.height = (params.height + dh.roundToInt()).coerceIn(minH, maxH)
        prefs().edit().putInt(KEY_WIN_W, params.width).putInt(KEY_WIN_H, params.height).apply()
        if (view.parent != null) {
            windowManager.updateViewLayout(view, params)
        }
    }

    private fun moveBubbleBy(dx: Float, dy: Float) {
        val params = bubbleParams ?: return
        val view = bubbleView ?: return
        val metrics = resources.displayMetrics
        val maxX = (metrics.widthPixels - params.width).coerceAtLeast(0)
        val maxY = (metrics.heightPixels - params.height).coerceAtLeast(0)
        params.x = (params.x + dx.roundToInt()).coerceIn(0, maxX)
        params.y = (params.y + dy.roundToInt()).coerceIn(0, maxY)
        prefs().edit().putInt(KEY_BUBBLE_X, params.x).putInt(KEY_BUBBLE_Y, params.y).apply()
        if (view.parent != null) {
            windowManager.updateViewLayout(view, params)
        }
    }

    private fun removeViewSafely(view: ComposeView?) {
        if (view != null && view.parent != null) {
            try {
                windowManager.removeView(view)
            } catch (_: Exception) {
            }
        }
    }

    private suspend fun checkGitHubRelease(
        currentVersion: String,
        onProgress: (String) -> Unit
    ): String = withContext(Dispatchers.IO) {
        try {
            withContext(Dispatchers.Main) {
                onProgress("Consultando release no GitHub...")
            }
            val conn = (URL(GITHUB_LATEST_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("Accept", "application/vnd.github+json")
                connectTimeout = 8000
                readTimeout = 8000
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                conn.disconnect()
                return@withContext "Não foi possível consultar o GitHub (HTTP $code)."
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()

            val json = JSONObject(body)
            val latestTag = json.optString("tag_name", "").removePrefix("v").trim()
            val htmlUrl = json.optString("html_url", "https://github.com/amsi72/CalcFlutuante/releases")

            if (latestTag.isEmpty()) {
                return@withContext "Nenhuma versão publicada encontrada."
            }

            val cleanCurrent = currentVersion.removePrefix("v").trim()
            if (latestTag == cleanCurrent) {
                return@withContext "Você já está na versão mais recente ($currentVersion)."
            }

            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(htmlUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
            "Nova versão v$latestTag disponível."
        } catch (_: Exception) {
            "Falha ao verificar atualizações no GitHub."
        }
    }
}
