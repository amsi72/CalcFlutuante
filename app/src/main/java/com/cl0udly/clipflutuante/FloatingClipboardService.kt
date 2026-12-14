package com.cl0udly.clipflutuante

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.service.quicksettings.TileService
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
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
import kotlin.math.roundToInt

class FloatingClipboardService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var clipboardManager: ClipboardManager
    private lateinit var repository: ClipboardRepository
    private var overlayView: ComposeView? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var lifecycleOwner: OverlayLifecycleOwner? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    private var windowOpacity by mutableFloatStateOf(0.94f)
    private var windowThemeId by mutableIntStateOf(0)
    private var isInternalCopy = false

    private val clipChangedListener = ClipboardManager.OnPrimaryClipChangedListener {
        if (isInternalCopy) {
            isInternalCopy = false
            return@OnPrimaryClipChangedListener
        }
        readCurrentClipboard()
    }

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        clipboardManager = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        repository = ClipboardRepository(this)
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
        TileService.requestListeningState(this, ComponentName(this, ClipboardTileService::class.java))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (overlayView == null) {
            showOverlay()
            clipboardManager.addPrimaryClipChangedListener(clipChangedListener)
            captureWithTemporaryFocus()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        clipboardManager.removePrimaryClipChangedListener(clipChangedListener)
        removeOverlay()
        isRunning = false
        TileService.requestListeningState(this, ComponentName(this, ClipboardTileService::class.java))
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun showOverlay() {
        val metrics = resources.displayMetrics
        val defaultWidth = (300 * metrics.density).roundToInt()
        val defaultHeight = (390 * metrics.density).roundToInt()
        val saved = repository.loadWindowPrefs(defaultWidth, defaultHeight)
        windowOpacity = saved.opacity
        windowThemeId = saved.themeId

        val minWidth = (240 * metrics.density).roundToInt()
        val minHeight = (260 * metrics.density).roundToInt()
        val maxWidth = (metrics.widthPixels * 0.96f).roundToInt()
        val maxHeight = (metrics.heightPixels * 0.85f).roundToInt()

        val params = WindowManager.LayoutParams(
            saved.widthPx.coerceIn(minWidth, maxWidth),
            saved.heightPx.coerceIn(minHeight, maxHeight),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = ((metrics.widthPixels - width) / 2).coerceAtLeast(0)
            y = (metrics.heightPixels * 0.16f).roundToInt()
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        }
        layoutParams = params

        val owner = OverlayLifecycleOwner().apply { onCreate() }
        lifecycleOwner = owner

        val composeView = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setViewTreeLifecycleOwner(owner)
            setViewTreeViewModelStoreOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setContent {
                val clipItems by repository.items.collectAsState()
                FloatingClipboardContent(
                    items = clipItems,
                    opacity = windowOpacity,
                    themeId = windowThemeId,
                    onOpacityChange = { newOpacity ->
                        windowOpacity = newOpacity
                        repository.saveOpacity(newOpacity)
                    },
                    onThemeChange = { newTheme ->
                        windowThemeId = newTheme
                        repository.saveTheme(newTheme)
                    },
                    onDragWindow = { dx, dy ->
                        val p = layoutParams ?: return@FloatingClipboardContent
                        p.x = (p.x + dx.roundToInt()).coerceIn(0, (metrics.widthPixels - p.width).coerceAtLeast(0))
                        p.y = (p.y + dy.roundToInt()).coerceIn(0, (metrics.heightPixels - p.height).coerceAtLeast(0))
                        updateOverlayLayout()
                    },
                    onResizeWindow = { dx, dy ->
                        val p = layoutParams ?: return@FloatingClipboardContent
                        p.width = (p.width + dx.roundToInt()).coerceIn(minWidth, maxWidth)
                        p.height = (p.height + dy.roundToInt()).coerceIn(minHeight, maxHeight)
                        repository.saveWindowSize(p.width, p.height)
                        updateOverlayLayout()
                    },
                    onCopyItem = { item ->
                        isInternalCopy = true
                        val clip = ClipData.newPlainText("ClipFlutuante", item.text)
                        clipboardManager.setPrimaryClip(clip)
                    },
                    onCaptureCurrent = { captureWithTemporaryFocus() },
                    onAddItem = { text, pinned -> repository.addItem(text, pinned) },
                    onEditItem = { id, text -> repository.updateItem(id, text) },
                    onTogglePin = { id -> repository.togglePin(id) },
                    onDeleteItem = { id -> repository.deleteItem(id) },
                    onClearUnpinned = { repository.clearUnpinned() },
                    onSetFocusable = { focusable -> setOverlayFocusable(focusable) },
                    onClose = { stopSelf() }
                )
            }
        }

        overlayView = composeView
        windowManager.addView(composeView, params)
        owner.onResume()
    }

    private fun setOverlayFocusable(focusable: Boolean) {
        val params = layoutParams ?: return
        val newFlags = if (focusable) {
            params.flags and WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE.inv()
        } else {
            params.flags or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        }
        if (params.flags != newFlags) {
            params.flags = newFlags
            updateOverlayLayout()
        }
    }

    private fun captureWithTemporaryFocus() {
        setOverlayFocusable(true)
        overlayView?.requestFocus()
        mainHandler.postDelayed({
            readCurrentClipboard()
            setOverlayFocusable(false)
        }, 120L)
    }

    private fun readCurrentClipboard() {
        val clip = clipboardManager.primaryClip ?: return
        if (clip.itemCount > 0) {
            val text = clip.getItemAt(0).coerceToText(this)?.toString().orEmpty()
            if (text.isNotBlank()) {
                repository.addItem(text)
            }
        }
    }

    private fun updateOverlayLayout() {
        val view = overlayView ?: return
        val params = layoutParams ?: return
        if (view.isAttachedToWindow) {
            windowManager.updateViewLayout(view, params)
        }
    }

    private fun removeOverlay() {
        val view = overlayView
        if (view != null && view.isAttachedToWindow) {
            windowManager.removeView(view)
        }
        overlayView = null
        lifecycleOwner?.onDestroy()
        lifecycleOwner = null
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "ClipFlutuante",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val stopIntent = Intent(this, FloatingClipboardService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPending = PendingIntent.getService(
            this,
            0,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_tile_clip)
            .setContentTitle("ClipFlutuante ativo")
            .setContentText("Toque em Fechar para encerrar a janela flutuante.")
            .setOngoing(true)
            .addAction(0, "Fechar", stopPending)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "clip_flutuante_channel"
        private const val NOTIFICATION_ID = 1001
        const val ACTION_STOP = "com.cl0udly.clipflutuante.ACTION_STOP"

        @Volatile
        var isRunning: Boolean = false
            private set
    }
}

private class OverlayLifecycleOwner : LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    override val viewModelStore: ViewModelStore
        get() = store

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateController.savedStateRegistry

    fun onCreate() {
        savedStateController.performAttach()
        savedStateController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
    }

    fun onResume() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    fun onDestroy() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
    }
}
