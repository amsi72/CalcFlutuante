package com.cl0udly.calcflutuante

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
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.service.quicksettings.TileService
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

class FloatingCalculatorService : Service(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    private lateinit var lifecycleRegistry: LifecycleRegistry
    private lateinit var savedStateRegistryController: SavedStateRegistryController
    private lateinit var windowManager: WindowManager
    private val store = ViewModelStore()

    private var overlayView: ComposeView? = null
    private lateinit var windowParams: WindowManager.LayoutParams

    private val minimizedState = mutableStateOf(false)
    private val transparencyState = mutableFloatStateOf(0f)
    private val availableUpdateState = mutableStateOf<UpdateInfo?>(null)
    private val checkingUpdateState = mutableStateOf(false)
    private val downloadingUpdateState = mutableStateOf(false)
    private val downloadProgressState = mutableIntStateOf(0)
    private val updateFeedbackState = mutableStateOf<String?>(null)
    private val autoCheckEnabledState = mutableStateOf(false)
    private val themeState = mutableStateOf(CalculatorThemeRepository.presets.first().config)

    private var savedWidth = 0
    private var savedHeight = 0

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    override val viewModelStore: ViewModelStore
        get() = store

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WindowManager::class.java)
        lifecycleRegistry = LifecycleRegistry(this)
        savedStateRegistryController = SavedStateRegistryController.create(this)
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.currentState = Lifecycle.State.CREATED

        transparencyState.floatValue = CalculatorThemeRepository.loadTransparency(this)
        themeState.value = CalculatorThemeRepository.loadTheme(this)
        autoCheckEnabledState.value = UpdateChecker.isAutoCheckEnabled(this)

        createNotificationChannel()
        startForegroundNotification()

        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        showOverlay()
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
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        val view = overlayView ?: return
        windowParams.width = min(windowParams.width, screenWidth())
        windowParams.height = min(windowParams.height, screenHeight())
        clampWindow()
        windowManager.updateViewLayout(view, windowParams)
    }

    override fun onDestroy() {
        overlayView?.let { view ->
            try {
                windowManager.removeView(view)
            } catch (_: Exception) {
            }
            view.disposeComposition()
        }
        overlayView = null
        if (this::lifecycleRegistry.isInitialized) {
            lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        }
        store.clear()
        setRunning(false)
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    private fun showOverlay() {
        if (overlayView != null) return
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }

        val screenWidth = screenWidth()
        val screenHeight = screenHeight()
        val minWidth = dp(165)
        val minHeight = dp(245)
        val width = min(dp(330), max(minWidth, screenWidth - dp(24)))
        val height = min(dp(500), max(minHeight, screenHeight - dp(72)))

        windowParams = WindowManager.LayoutParams(
            width,
            height,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = max(0, screenWidth - width - dp(12))
            y = max(dp(40), (screenHeight - height) / 3)
            alpha = 1f
            title = "CalcFlutuante"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_NEVER
            }
        }

        val view = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@FloatingCalculatorService)
            setViewTreeViewModelStoreOwner(this@FloatingCalculatorService)
            setViewTreeSavedStateRegistryOwner(this@FloatingCalculatorService)
            setContent {
                CalcFlutuanteTheme {
                    val service = this@FloatingCalculatorService
                    var calcState by remember { mutableStateOf(CalcState()) }
                    var copied by remember { mutableStateOf(false) }
                    val scope = rememberCoroutineScope()
                    val clipboard = remember {
                        service.getSystemService(ClipboardManager::class.java)
                    }
                    val minimized by minimizedState
                    val transparency by transparencyState
                    val availableUpdate by availableUpdateState
                    val checkingUpdate by checkingUpdateState
                    val downloadingUpdate by downloadingUpdateState
                    val downloadProgress by downloadProgressState
                    val updateFeedback by updateFeedbackState
                    val autoCheckEnabled by autoCheckEnabledState

                    LaunchedEffect(autoCheckEnabled) {
                        if (autoCheckEnabled && UpdateChecker.shouldAutoCheck(this@FloatingCalculatorService)) {
                            UpdateChecker.markAutoChecked(this@FloatingCalculatorService)
                            when (val res = UpdateChecker.checkForUpdate(BuildConfig.VERSION_NAME)) {
                                is UpdateCheckResult.Available -> {
                                    availableUpdateState.value = res.info
                                }
                                else -> Unit
                            }
                        }
                    }
                    val themeConfig by themeState

                    FloatingCalculatorContent(
                        state = calcState,
                        themeConfig = themeConfig,
                        transparency = transparency,
                        minimized = minimized,
                        copied = copied,
                        onDigit = { calcState = CalculatorEngine.digit(calcState, it) },
                        onDecimal = { calcState = CalculatorEngine.decimal(calcState) },
                        onOperator = { calcState = CalculatorEngine.operator(calcState, it) },
                        onEquals = { calcState = CalculatorEngine.equals(calcState) },
                        onPercent = { calcState = CalculatorEngine.percent(calcState) },
                        onToggleSign = { calcState = CalculatorEngine.toggleSign(calcState) },
                        onClear = { calcState = CalculatorEngine.clear(calcState) },
                        onClearHistory = { calcState = CalculatorEngine.clearHistory(calcState) },
                        onSelectHistoryItem = { item ->
                            calcState = CalculatorEngine.applyHistoryResult(calcState, item.result)
                        },
                        onBackspace = { calcState = CalculatorEngine.backspace(calcState) },
                        onCopy = {
                            if (!calcState.error) {
                                val textToCopy = CalculatorEngine.formatCopyText(calcState)
                                clipboard?.setPrimaryClip(
                                    ClipData.newPlainText("CalcFlutuante", textToCopy)
                                )
                                copied = true
                                scope.launch {
                                    delay(1300)
                                    copied = false
                                }
                            }
                        },
                        onDrag = ::moveBy,
                        onResize = ::resizeBy,
                        onResizeEdge = ::resizeFromEdge,
                        onMinimize = ::minimizeWindow,
                        onRestore = ::restoreWindow,
                        onClose = { stopSelf() },
                        availableUpdate = availableUpdate,
                        checkingUpdate = checkingUpdate,
                        downloadingUpdate = downloadingUpdate,
                        downloadProgress = downloadProgress,
                        updateFeedback = updateFeedback,
                        autoCheckEnabled = autoCheckEnabled,
                        onAutoCheckChange = { enabled ->
                            autoCheckEnabledState.value = enabled
                            UpdateChecker.setAutoCheckEnabled(this@FloatingCalculatorService, enabled)
                        },
                        onCheckUpdate = {
                            if (!checkingUpdateState.value && !downloadingUpdateState.value) {
                                scope.launch {
                                    checkingUpdateState.value = true
                                    updateFeedbackState.value = "Verificando atualizações..."
                                    when (val res = UpdateChecker.checkForUpdate(BuildConfig.VERSION_NAME)) {
                                        is UpdateCheckResult.Available -> {
                                            availableUpdateState.value = res.info
                                            updateFeedbackState.value = "Nova versão v${res.info.latestVersion} disponível!"
                                        }
                                        is UpdateCheckResult.UpToDate -> {
                                            availableUpdateState.value = null
                                            updateFeedbackState.value = "Você já está na versão mais recente (v${BuildConfig.VERSION_NAME})."
                                        }
                                        is UpdateCheckResult.Error -> {
                                            updateFeedbackState.value = res.message
                                        }
                                    }
                                    checkingUpdateState.value = false
                                }
                            }
                        },
                        onInstallUpdate = { info ->
                            if (!downloadingUpdateState.value) {
                                scope.launch {
                                    downloadingUpdateState.value = true
                                    downloadProgressState.intValue = 0
                                    updateFeedbackState.value = "Baixando v${info.latestVersion}..."
                                    val downloadResult = UpdateChecker.downloadApk(
                                        context = this@FloatingCalculatorService,
                                        info = info,
                                        onProgress = { pct -> downloadProgressState.intValue = pct }
                                    )
                                    downloadingUpdateState.value = false
                                    downloadResult.fold(
                                        onSuccess = { apkFile ->
                                            when (val installRes = UpdateChecker.installApk(this@FloatingCalculatorService, apkFile)) {
                                                is ApkInstallResult.Started -> {
                                                    updateFeedbackState.value = "Instalador iniciado para v${info.latestVersion}."
                                                }
                                                is ApkInstallResult.PermissionRequired -> {
                                                    updateFeedbackState.value = "Permita instalar apps desconhecidos e toque em Atualizar novamente."
                                                }
                                                is ApkInstallResult.Error -> {
                                                    updateFeedbackState.value = installRes.message
                                                }
                                            }
                                        },
                                        onFailure = { err ->
                                            updateFeedbackState.value = err.message ?: "Falha ao baixar atualização."
                                        }
                                    )
                                }
                            }
                        },
                        onDismissUpdate = { availableUpdateState.value = null },
                        onOpenGitHub = { openGitHubRepo() },
                        onOpenPrivacyPolicy = { openPrivacyPolicy() },
                        onReportFeedback = { openFeedbackEmail() },
                        onTransparencyChange = ::updateTransparency,
                        onThemeChange = ::updateTheme
                    )
                }
            }
        }

        try {
            windowManager.addView(view, windowParams)
        } catch (_: Exception) {
            view.disposeComposition()
            stopSelf()
            return
        }
        overlayView = view
        lifecycleRegistry.currentState = Lifecycle.State.RESUMED
        setRunning(true)
    }

    private fun moveBy(dx: Float, dy: Float) {
        val view = overlayView ?: return
        val newX = (windowParams.x + dx.roundToInt())
            .coerceIn(0, max(0, screenWidth() - windowParams.width))
        val newY = (windowParams.y + dy.roundToInt())
            .coerceIn(0, max(0, screenHeight() - windowParams.height))
        if (newX == windowParams.x && newY == windowParams.y) return
        windowParams.x = newX
        windowParams.y = newY
        windowManager.updateViewLayout(view, windowParams)
    }

    private fun resizeBy(dx: Float, dy: Float) {
        resizeFromEdge(dx = dx, dy = dy, fromLeft = false, fromTop = false)
    }

    private fun resizeFromEdge(
        dx: Float,
        dy: Float,
        fromLeft: Boolean,
        fromTop: Boolean
    ) {
        val view = overlayView ?: return
        val minWidth = dp(165)
        val minHeight = dp(245)
        val oldWidth = windowParams.width
        val oldHeight = windowParams.height

        val deltaW = if (fromLeft) -dx.roundToInt() else dx.roundToInt()
        val deltaH = if (fromTop) -dy.roundToInt() else dy.roundToInt()

        val newWidth = (oldWidth + deltaW).coerceIn(minWidth, max(minWidth, screenWidth()))
        val newHeight = (oldHeight + deltaH).coerceIn(minHeight, max(minHeight, screenHeight()))

        val appliedW = newWidth - oldWidth
        val appliedH = newHeight - oldHeight

        if (appliedW == 0 && appliedH == 0) return

        windowParams.width = newWidth
        windowParams.height = newHeight

        if (fromLeft && appliedW != 0) {
            windowParams.x = (windowParams.x - appliedW)
                .coerceIn(0, max(0, screenWidth() - newWidth))
        }
        if (fromTop && appliedH != 0) {
            windowParams.y = (windowParams.y - appliedH)
                .coerceIn(0, max(0, screenHeight() - newHeight))
        }

        clampWindow()
        windowManager.updateViewLayout(view, windowParams)
    }

    private fun minimizeWindow() {
        if (minimizedState.value) return
        val view = overlayView ?: return
        savedWidth = windowParams.width
        savedHeight = windowParams.height
        minimizedState.value = true
        val size = dp(64)
        windowParams.width = size
        windowParams.height = size
        clampWindow()
        windowManager.updateViewLayout(view, windowParams)
    }

    private fun restoreWindow() {
        if (!minimizedState.value) return
        val view = overlayView ?: return
        minimizedState.value = false
        windowParams.width = max(savedWidth, dp(165))
        windowParams.height = max(savedHeight, dp(245))
        clampWindow()
        windowManager.updateViewLayout(view, windowParams)
    }

    private fun updateTransparency(value: Float) {
        val clamped = value.coerceIn(0f, 0.85f)
        if (abs(clamped - transparencyState.floatValue) < 0.005f) return
        transparencyState.floatValue = clamped
        if (windowParams.alpha != 1f) {
            windowParams.alpha = 1f
            overlayView?.let { windowManager.updateViewLayout(it, windowParams) }
        }
        CalculatorThemeRepository.saveTransparency(this, clamped)
    }

    private fun updateTheme(config: CalculatorThemeConfig) {
        themeState.value = config
        CalculatorThemeRepository.saveTheme(this, config)
    }

    private fun openGitHubRepo() {
        val repoUrl = "https://github.com/amsi72/CalcFlutuante"
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(repoUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        } catch (_: Exception) {
        }
    }

    private fun openPrivacyPolicy() {
        val privacyUrl = "https://amsi72.github.io/CalcFlutuante/privacy.html"
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(privacyUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        } catch (_: Exception) {
        }
    }

    private fun openFeedbackEmail() {
        val subject = "CalcFlutuante v${BuildConfig.VERSION_NAME} - Sugestão / Erro"
        val mailtoUri = Uri.parse(
            "mailto:calc@111072.xyz?subject=${Uri.encode(subject)}"
        )
        try {
            val sendToIntent = Intent(Intent.ACTION_SENDTO, mailtoUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(sendToIntent)
        } catch (_: Exception) {
            try {
                val fallbackIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "message/rfc822"
                    putExtra(Intent.EXTRA_EMAIL, arrayOf("calc@111072.xyz"))
                    putExtra(Intent.EXTRA_SUBJECT, subject)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                startActivity(Intent.createChooser(fallbackIntent, "Enviar sugestão ou erro").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                })
            } catch (_: Exception) {
            }
        }
    }

    private fun clampWindow() {
        windowParams.x = windowParams.x
            .coerceIn(0, max(0, screenWidth() - windowParams.width))
        windowParams.y = windowParams.y
            .coerceIn(0, max(0, screenHeight() - windowParams.height))
    }

    private fun screenWidth(): Int = resources.displayMetrics.widthPixels

    private fun screenHeight(): Int = resources.displayMetrics.heightPixels

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun createNotificationChannel() {
        val manager = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.notification_channel_description)
            setShowBadge(false)
            enableLights(false)
            enableVibration(false)
            setSound(null, null)
            lockscreenVisibility = Notification.VISIBILITY_SECRET
        }
        manager.createNotificationChannel(channel)
    }

    private fun startForegroundNotification() {
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun buildNotification(): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            1,
            Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = PendingIntent.getService(
            this,
            2,
            Intent(this, FloatingCalculatorService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_calculator_tile)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(getString(R.string.notification_text))
            .setContentIntent(openIntent)
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setVisibility(NotificationCompat.VISIBILITY_SECRET)
            .addAction(
                R.drawable.ic_calculator_tile,
                getString(R.string.notification_action_close),
                stopIntent
            )
            .build()
    }

    companion object {
        const val ACTION_STOP = "com.cl0udly.calcflutuante.action.STOP"
        private const val CHANNEL_ID = "calcflutuante_overlay"
        private const val NOTIFICATION_ID = 4107

        private val _isRunning = MutableStateFlow(false)
        val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

        fun start(context: Context) {
            ContextCompat.startForegroundService(
                context,
                Intent(context, FloatingCalculatorService::class.java)
            )
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, FloatingCalculatorService::class.java))
        }

        fun toggle(context: Context) {
            if (_isRunning.value) stop(context) else start(context)
        }
    }

    private fun setRunning(running: Boolean) {
        if (_isRunning.value == running) return
        _isRunning.value = running
        try {
            TileService.requestListeningState(
                this,
                ComponentName(this, CalculatorTileService::class.java)
            )
        } catch (_: Exception) {
        }
    }
}
