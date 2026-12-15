package com.cl0udly.calcflutuante

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val CloseButtonRed = Color(0xFFE53935)

private enum class ActiveOverlayPanel {
    NONE,
    THEME,
    ABOUT
}

private fun contrastContentColor(background: Color): Color {
    return if (background.luminance() > 0.5f) {
        Color(0xFF1B242B)
    } else {
        Color(0xFFF4F6FA)
    }
}

@Composable
fun FloatingCalculatorContent(
    state: CalcState,
    themeConfig: CalculatorThemeConfig,
    transparency: Float,
    minimized: Boolean,
    copied: Boolean,
    onDigit: (Char) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (Operator) -> Unit,
    onEquals: () -> Unit,
    onPercent: () -> Unit,
    onToggleSign: () -> Unit,
    onClear: () -> Unit,
    onClearHistory: () -> Unit,
    onSelectHistoryItem: (HistoryItem) -> Unit,
    onBackspace: () -> Unit,
    onCopy: () -> Unit,
    onDrag: (dx: Float, dy: Float) -> Unit,
    onResize: (dx: Float, dy: Float) -> Unit,
    onResizeEdge: (dx: Float, dy: Float, fromLeft: Boolean, fromTop: Boolean) -> Unit,
    onMinimize: () -> Unit,
    onRestore: () -> Unit,
    onClose: () -> Unit,
    availableUpdate: UpdateInfo?,
    checkingUpdate: Boolean,
    downloadingUpdate: Boolean,
    downloadProgress: Int,
    updateFeedback: String?,
    autoUpdateEnabled: Boolean,
    onAutoUpdateEnabledChange: (Boolean) -> Unit,
    onCheckUpdate: () -> Unit,
    onInstallUpdate: (UpdateInfo) -> Unit,
    onDismissUpdate: () -> Unit,
    onOpenGitHub: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onReportFeedback: () -> Unit,
    onTransparencyChange: (Float) -> Unit,
    onThemeChange: (CalculatorThemeConfig) -> Unit
) {
    val clampedTransparency = transparency.coerceIn(0f, 1f)
    val windowAlpha = (1f - clampedTransparency).coerceIn(0f, 1f)
    val keyAlpha = windowAlpha
    val headerAlpha = windowAlpha.coerceAtLeast(0.88f)
    val headerContentColor = contrastContentColor(themeConfig.header)
    val backgroundContentColor = contrastContentColor(themeConfig.background)

    if (minimized) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        onDrag(dragAmount.x, dragAmount.y)
                    }
                }
                .clickable { onRestore() }
                .border(1.5.dp, themeConfig.keyAccent, CircleShape),
            shape = CircleShape,
            color = themeConfig.background.copy(alpha = windowAlpha.coerceAtLeast(0.25f)),
            shadowElevation = if (windowAlpha > 0.2f) 6.dp else 0.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "=",
                    color = themeConfig.keyAccent,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        return
    }

    var menuExpanded by remember { mutableStateOf(false) }
    var activePanel by remember { mutableStateOf(ActiveOverlayPanel.NONE) }
    val historyScroll = rememberScrollState()

    LaunchedEffect(state.history.size) {
        historyScroll.animateScrollTo(historyScroll.maxValue)
    }

    val surfaceAlpha = if (activePanel == ActiveOverlayPanel.NONE) windowAlpha else 0.98f

    Box(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .border(
                    1.dp,
                    backgroundContentColor.copy(alpha = if (surfaceAlpha > 0.05f) 0.16f else 0.24f),
                    RoundedCornerShape(18.dp)
                ),
            shape = RoundedCornerShape(18.dp),
            color = themeConfig.background.copy(alpha = surfaceAlpha),
            shadowElevation = if (surfaceAlpha > 0.2f) 8.dp else 0.dp
        ) {
            when (activePanel) {
                ActiveOverlayPanel.NONE -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(themeConfig.header.copy(alpha = headerAlpha))
                                .padding(horizontal = 4.dp)
                                .pointerInput(Unit) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        onDrag(dragAmount.x, dragAmount.y)
                                    }
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = { menuExpanded = !menuExpanded },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Opções",
                                    tint = headerContentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            CompactOpacitySlider(
                                opacity = windowAlpha,
                                activeColor = themeConfig.keyAccent,
                                inactiveColor = headerContentColor.copy(alpha = 0.35f),
                                onOpacityChange = { newOpacity ->
                                    onTransparencyChange((1f - newOpacity).coerceIn(0f, 1f))
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 10.dp)
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        menuExpanded = false
                                        onMinimize()
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Remove,
                                        contentDescription = "Minimizar",
                                        tint = headerContentColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        menuExpanded = false
                                        onClose()
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Fechar",
                                        tint = CloseButtonRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.32f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(themeConfig.display.copy(alpha = windowAlpha))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .horizontalScroll(historyScroll),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    state.history.forEach { item ->
                                        Text(
                                            text = item.expression,
                                            color = themeConfig.displayText.copy(alpha = 0.65f),
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .clickable { onSelectHistoryItem(item) }
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = onCopy,
                                        modifier = Modifier.size(22.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (copied) Icons.Default.Check else Icons.Default.ContentCopy,
                                            contentDescription = "Copiar resultado",
                                            tint = themeConfig.displayText.copy(alpha = 0.70f),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    IconButton(
                                        onClick = onClearHistory,
                                        modifier = Modifier.size(22.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteSweep,
                                            contentDescription = "Limpar histórico",
                                            tint = themeConfig.displayText.copy(alpha = 0.70f),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }

                            if (state.expression.isNotEmpty()) {
                                Text(
                                    text = state.expression,
                                    color = themeConfig.displayText.copy(alpha = 0.75f),
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            AutoSizingDisplayText(
                                text = state.display,
                                color = themeConfig.displayText,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .padding(end = 6.dp, bottom = 2.dp)
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.68f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            // Linha 1: Limpar (C), Porcentagem (%), Apagar (Backspace) [keyFunction] + Dividir (÷) [keyOperator]
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                CalcKey("C", themeConfig.keyFunction, themeConfig.keyFunctionText, keyAlpha, Modifier.weight(1f), onClear)
                                CalcKey("%", themeConfig.keyFunction, themeConfig.keyFunctionText, keyAlpha, Modifier.weight(1f), onPercent)
                                Button(
                                    onClick = onBackspace,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(0.dp),
                                    elevation = ButtonDefaults.buttonElevation(
                                        defaultElevation = 0.dp,
                                        pressedElevation = 0.dp
                                    ),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = themeConfig.keyFunction.copy(alpha = keyAlpha),
                                        contentColor = themeConfig.keyFunctionText
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                                        contentDescription = "Apagar",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                CalcKey("÷", themeConfig.keyOperator, themeConfig.keyOperatorText, keyAlpha, Modifier.weight(1f)) {
                                    onOperator(Operator.DIVIDE)
                                }
                            }

                            // Linha 2: 7, 8, 9 [keyNumber] + Multiplicar (×) [keyOperator]
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                CalcKey("7", themeConfig.keyNumber, themeConfig.keyNumberText, keyAlpha, Modifier.weight(1f)) { onDigit('7') }
                                CalcKey("8", themeConfig.keyNumber, themeConfig.keyNumberText, keyAlpha, Modifier.weight(1f)) { onDigit('8') }
                                CalcKey("9", themeConfig.keyNumber, themeConfig.keyNumberText, keyAlpha, Modifier.weight(1f)) { onDigit('9') }
                                CalcKey("×", themeConfig.keyOperator, themeConfig.keyOperatorText, keyAlpha, Modifier.weight(1f)) {
                                    onOperator(Operator.MULTIPLY)
                                }
                            }

                            // Linha 3: 4, 5, 6 [keyNumber] + Subtrair (−) [keyOperator]
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                CalcKey("4", themeConfig.keyNumber, themeConfig.keyNumberText, keyAlpha, Modifier.weight(1f)) { onDigit('4') }
                                CalcKey("5", themeConfig.keyNumber, themeConfig.keyNumberText, keyAlpha, Modifier.weight(1f)) { onDigit('5') }
                                CalcKey("6", themeConfig.keyNumber, themeConfig.keyNumberText, keyAlpha, Modifier.weight(1f)) { onDigit('6') }
                                CalcKey("−", themeConfig.keyOperator, themeConfig.keyOperatorText, keyAlpha, Modifier.weight(1f)) {
                                    onOperator(Operator.SUBTRACT)
                                }
                            }

                            // Linha 4: 1, 2, 3 [keyNumber] + Adicionar (+) [keyOperator]
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                CalcKey("1", themeConfig.keyNumber, themeConfig.keyNumberText, keyAlpha, Modifier.weight(1f)) { onDigit('1') }
                                CalcKey("2", themeConfig.keyNumber, themeConfig.keyNumberText, keyAlpha, Modifier.weight(1f)) { onDigit('2') }
                                CalcKey("3", themeConfig.keyNumber, themeConfig.keyNumberText, keyAlpha, Modifier.weight(1f)) { onDigit('3') }
                                CalcKey("+", themeConfig.keyOperator, themeConfig.keyOperatorText, keyAlpha, Modifier.weight(1f)) {
                                    onOperator(Operator.ADD)
                                }
                            }

                            // Linha 5: ±, 0, . [keyNumber] + Igual (=) [keyAccent]
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                CalcKey("±", themeConfig.keyNumber, themeConfig.keyNumberText, keyAlpha, Modifier.weight(1f), onToggleSign)
                                CalcKey("0", themeConfig.keyNumber, themeConfig.keyNumberText, keyAlpha, Modifier.weight(1f)) { onDigit('0') }
                                CalcKey(".", themeConfig.keyNumber, themeConfig.keyNumberText, keyAlpha, Modifier.weight(1f), onDecimal)
                                CalcKey("=", themeConfig.keyAccent, themeConfig.keyAccentText, keyAlpha, Modifier.weight(1f), onEquals)
                            }
                        }
                    }
                }

                ActiveOverlayPanel.THEME -> {
                    ThemePanel(
                        currentTheme = themeConfig,
                        onSelectTheme = onThemeChange,
                        onDrag = onDrag,
                        onDismiss = { activePanel = ActiveOverlayPanel.NONE }
                    )
                }

                ActiveOverlayPanel.ABOUT -> {
                    AboutPanel(
                        themeConfig = themeConfig,
                        availableUpdate = availableUpdate,
                        checkingUpdate = checkingUpdate,
                        downloadingUpdate = downloadingUpdate,
                        downloadProgress = downloadProgress,
                        updateFeedback = updateFeedback,
                        autoUpdateEnabled = autoUpdateEnabled,
                        onAutoUpdateEnabledChange = onAutoUpdateEnabledChange,
                        onCheckUpdate = onCheckUpdate,
                        onInstallUpdate = onInstallUpdate,
                        onDismissUpdate = onDismissUpdate,
                        onOpenGitHub = onOpenGitHub,
                        onOpenPrivacyPolicy = onOpenPrivacyPolicy,
                        onReportFeedback = onReportFeedback,
                        onDrag = onDrag,
                        onMinimize = onMinimize,
                        onDismiss = { activePanel = ActiveOverlayPanel.NONE }
                    )
                }
            }
        }

        // Menu interno renderizado no próprio overlay (evita BadTokenException de Popup em Service)
        if (menuExpanded && activePanel == ActiveOverlayPanel.NONE) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        menuExpanded = false
                    }
            ) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 10.dp, top = 42.dp)
                        .widthIn(min = 136.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 10.dp,
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    )
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Text(
                            text = "Cores",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    menuExpanded = false
                                    activePanel = ActiveOverlayPanel.THEME
                                }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.20f)
                        )
                        Text(
                            text = "Sobre",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    menuExpanded = false
                                    activePanel = ActiveOverlayPanel.ABOUT
                                }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        // Borda inferior dedicada para redimensionamento vertical (fora da área das teclas)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(10.dp)
                .padding(horizontal = 28.dp)
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        onResizeEdge(0f, dragAmount.y, false, false)
                    }
                }
        )

        // Alça de canto inferior direito isolada e fácil de acertar sem atrapalhar o pressionamento de '='
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(28.dp)
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        onResize(dragAmount.x, dragAmount.y)
                    }
                },
            contentAlignment = Alignment.BottomEnd
        ) {
            Canvas(
                modifier = Modifier
                    .padding(end = 5.dp, bottom = 5.dp)
                    .size(12.dp)
            ) {
                val gripColor = backgroundContentColor.copy(alpha = 0.55f)
                drawLine(
                    color = gripColor,
                    start = Offset(size.width * 0.35f, size.height),
                    end = Offset(size.width, size.height * 0.35f),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = gripColor,
                    start = Offset(size.width * 0.72f, size.height),
                    end = Offset(size.width, size.height * 0.72f),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
private fun CompactOpacitySlider(
    opacity: Float,
    activeColor: Color,
    inactiveColor: Color,
    onOpacityChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val clamped = opacity.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .height(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .widthIn(min = 64.dp, max = 120.dp)
                .fillMaxWidth()
                .height(22.dp)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val fraction = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        onOpacityChange(fraction)
                    }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        val fraction = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        onOpacityChange(fraction)
                    }
                }
        ) {
            val thumbRadius = 6.dp.toPx()
            val trackStart = thumbRadius
            val trackEnd = (size.width - thumbRadius).coerceAtLeast(trackStart)
            val centerY = size.height / 2f
            val thumbX = trackStart + (trackEnd - trackStart) * clamped
            val strokeWidth = 3.dp.toPx()

            drawLine(
                color = inactiveColor,
                start = Offset(trackStart, centerY),
                end = Offset(trackEnd, centerY),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
            drawLine(
                color = activeColor,
                start = Offset(trackStart, centerY),
                end = Offset(thumbX, centerY),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = Color.White,
                radius = thumbRadius,
                center = Offset(thumbX, centerY)
            )
            drawCircle(
                color = activeColor,
                radius = thumbRadius - 1.7.dp.toPx(),
                center = Offset(thumbX, centerY)
            )
        }
    }
}

@Composable
private fun AutoSizingDisplayText(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    minFontSizeSp: Float = 20f,
    maxFontSizeSp: Float = 42f
) {
    val safeText = text.ifEmpty { "0" }
    val displayScroll = rememberScrollState()
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

    LaunchedEffect(safeText) {
        displayScroll.scrollTo(displayScroll.maxValue)
    }

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.BottomEnd
    ) {
        val availWidthPx = constraints.maxWidth
        val availHeightPx = constraints.maxHeight

        val fittedFontSizeSp = remember(
            safeText,
            availWidthPx,
            availHeightPx,
            density.density,
            density.fontScale
        ) {
            if (availWidthPx <= 0 || availHeightPx <= 0) {
                minFontSizeSp
            } else {
                val heightCapSp = with(density) {
                    (availHeightPx * 0.78f).toSp().value
                }.coerceIn(minFontSizeSp, maxFontSizeSp)

                val baseStyle = TextStyle(
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )

                var candidateSp = heightCapSp
                val initialWidth = textMeasurer.measure(
                    text = safeText,
                    style = baseStyle.copy(fontSize = candidateSp.sp),
                    maxLines = 1,
                    softWrap = false
                ).size.width

                if (initialWidth > availWidthPx && initialWidth > 0) {
                    val ratio = availWidthPx.toFloat() / initialWidth.toFloat()
                    candidateSp = (candidateSp * ratio * 0.96f)
                        .coerceIn(minFontSizeSp, heightCapSp)

                    var attempts = 0
                    while (attempts < 3 && candidateSp > minFontSizeSp) {
                        val measuredWidth = textMeasurer.measure(
                            text = safeText,
                            style = baseStyle.copy(fontSize = candidateSp.sp),
                            maxLines = 1,
                            softWrap = false
                        ).size.width
                        if (measuredWidth <= availWidthPx) break
                        candidateSp = (candidateSp - 1.5f).coerceAtLeast(minFontSizeSp)
                        attempts++
                    }
                }
                candidateSp
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(displayScroll),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = safeText,
                color = color,
                fontSize = fittedFontSizeSp.sp,
                lineHeight = (fittedFontSizeSp * 1.1f).sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.End
            )
        }
    }
}

@Composable
private fun CalcKey(
    label: String,
    bgColor: Color,
    textColor: Color,
    keyAlpha: Float,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxHeight(),
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(0.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = bgColor.copy(alpha = keyAlpha),
            contentColor = textColor
        )
    ) {
        Text(
            text = label,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun ThemePanel(
    currentTheme: CalculatorThemeConfig,
    onSelectTheme: (CalculatorThemeConfig) -> Unit,
    onDrag: (dx: Float, dy: Float) -> Unit,
    onDismiss: () -> Unit
) {
    val headerContentColor = contrastContentColor(currentTheme.header)
    val contentColor = contrastContentColor(currentTheme.background)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(currentTheme.header)
                .padding(horizontal = 10.dp)
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        onDrag(dragAmount.x, dragAmount.y)
                    }
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Cores",
                color = headerContentColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Voltar para a calculadora",
                    tint = headerContentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CalculatorThemeRepository.presets.forEach { preset ->
                    val config = preset.config
                    val selected = config == currentTheme
                    val presetTextColor = contrastContentColor(config.background)
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectTheme(config) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) config.keyAccent else contentColor.copy(alpha = 0.25f)
                        ),
                        color = config.background
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(config.keyOperator)
                            )
                            Text(
                                text = preset.name,
                                color = presetTextColor,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            ColorSwatchGroup(
                title = "Fundo da janela",
                colors = CalculatorThemeRepository.backgroundSwatches,
                selectedColor = currentTheme.background,
                labelColor = contentColor,
                onSelect = { selected ->
                    val adjustedHeader = if (selected == Color.Black) {
                        Color.Black
                    } else if (selected.luminance() > 0.5f) {
                        Color(
                            red = (selected.red * 0.94f).coerceIn(0f, 1f),
                            green = (selected.green * 0.94f).coerceIn(0f, 1f),
                            blue = (selected.blue * 0.94f).coerceIn(0f, 1f),
                            alpha = 1f
                        )
                    } else {
                        Color(
                            red = (selected.red * 0.80f).coerceIn(0f, 1f),
                            green = (selected.green * 0.80f).coerceIn(0f, 1f),
                            blue = (selected.blue * 0.80f).coerceIn(0f, 1f),
                            alpha = 1f
                        )
                    }
                    onSelectTheme(
                        currentTheme.copy(
                            background = selected,
                            header = adjustedHeader
                        )
                    )
                }
            )

            ColorSwatchGroup(
                title = "Display (visor)",
                colors = CalculatorThemeRepository.displaySwatches,
                selectedColor = currentTheme.display,
                labelColor = contentColor,
                onSelect = { selected ->
                    onSelectTheme(
                        currentTheme.copy(
                            display = selected,
                            displayText = contrastContentColor(selected)
                        )
                    )
                }
            )

            ColorSwatchGroup(
                title = "Teclas numéricas (0–9)",
                colors = CalculatorThemeRepository.numberKeySwatches,
                selectedColor = currentTheme.keyNumber,
                labelColor = contentColor,
                onSelect = { selected ->
                    onSelectTheme(
                        currentTheme.copy(
                            keyNumber = selected,
                            keyNumberText = contrastContentColor(selected)
                        )
                    )
                }
            )

            ColorSwatchGroup(
                title = "Teclas de função (C, ⌫, %)",
                colors = CalculatorThemeRepository.functionKeySwatches,
                selectedColor = currentTheme.keyFunction,
                labelColor = contentColor,
                onSelect = { selected ->
                    onSelectTheme(
                        currentTheme.copy(
                            keyFunction = selected,
                            keyFunctionText = contrastContentColor(selected)
                        )
                    )
                }
            )

            ColorSwatchGroup(
                title = "Operadores (+, −, ×, ÷)",
                colors = CalculatorThemeRepository.operatorKeySwatches,
                selectedColor = currentTheme.keyOperator,
                labelColor = contentColor,
                onSelect = { selected ->
                    onSelectTheme(
                        currentTheme.copy(
                            keyOperator = selected,
                            keyOperatorText = contrastContentColor(selected)
                        )
                    )
                }
            )

            ColorSwatchGroup(
                title = "Tecla igual (=)",
                colors = CalculatorThemeRepository.accentKeySwatches,
                selectedColor = currentTheme.keyAccent,
                labelColor = contentColor,
                onSelect = { selected ->
                    onSelectTheme(
                        currentTheme.copy(
                            keyAccent = selected,
                            keyAccentText = contrastContentColor(selected)
                        )
                    )
                }
            )
        }
    }
}

@Composable
private fun ColorSwatchGroup(
    title: String,
    colors: List<Color>,
    selectedColor: Color,
    labelColor: Color,
    onSelect: (Color) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            color = labelColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            colors.forEach { swatch ->
                val isSelected = swatch == selectedColor
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(swatch)
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) labelColor else labelColor.copy(alpha = 0.28f),
                            shape = CircleShape
                        )
                        .clickable { onSelect(swatch) }
                )
            }
        }
    }
}

@Composable
private fun AboutPanel(
    themeConfig: CalculatorThemeConfig,
    availableUpdate: UpdateInfo?,
    checkingUpdate: Boolean,
    downloadingUpdate: Boolean,
    downloadProgress: Int,
    updateFeedback: String?,
    autoUpdateEnabled: Boolean,
    onAutoUpdateEnabledChange: (Boolean) -> Unit,
    onCheckUpdate: () -> Unit,
    onInstallUpdate: (UpdateInfo) -> Unit,
    onDismissUpdate: () -> Unit,
    onOpenGitHub: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onReportFeedback: () -> Unit,
    onDrag: (dx: Float, dy: Float) -> Unit,
    onMinimize: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val formattedVersion = remember(context) { context.formatAppVersionNameAndCode() }
    val headerContentColor = contrastContentColor(themeConfig.header)
    val contentColor = contrastContentColor(themeConfig.background)
    val secondaryTextColor = contentColor.copy(alpha = 0.78f)

    val changelogEntries = remember {
        listOf(
            "v1.0.4" to listOf(
                "Logo estilizado do aplicativo e versão dinâmica com código na tela Sobre.",
                "Controle deslizante discreto de transparência exclusivo na barra superior da tela principal, com teclas totalmente transparentes.",
                "Tema AMOLED e personalização de cores por grupo em tempo real na tela Cores.",
                "Verificação automática diária opcional, atualização interna direta e link para a política de privacidade na tela Sobre."
            ),
            "v1.0.3" to listOf(
                "Novo ícone adaptativo detalhado inspirado no tema Saturno Órbita.",
                "Alça de redimensionamento isolada no canto inferior direito sem interferir nas teclas.",
                "Cores separadas para operadores, igual e ações (C, %, apagar).",
                "Navegação por seta de retorno na barra superior e opções limpas na tela Sobre."
            ),
            "v1.0.2" to listOf(
                "Atualização interna no aplicativo com acompanhamento de progresso.",
                "Menu superior simplificado com acesso direto a Cores e Sobre."
            ),
            "v1.0.1" to listOf(
                "Acesso ao repositório GitHub, contato por e-mail e histórico de versões na tela Sobre."
            ),
            "v1.0" to listOf(
                "Lançamento inicial com janela flutuante redimensionável, histórico contínuo e temas."
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(themeConfig.background.copy(alpha = 0.96f))
            .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(themeConfig.header)
                .padding(horizontal = 10.dp)
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        onDrag(dragAmount.x, dragAmount.y)
                    }
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Sobre",
                color = headerContentColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = onMinimize,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Minimizar",
                        tint = headerContentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Voltar para a calculadora",
                        tint = headerContentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_about_logo),
                    contentDescription = "Logo do CalcFlutuante",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(92.dp)
                )
                Text(
                    text = "CalcFlutuante",
                    color = contentColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Versão $formattedVersion",
                    color = secondaryTextColor,
                    fontSize = 12.sp
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                AboutActionRow(
                    label = "GitHub",
                    textColor = contentColor,
                    iconTint = secondaryTextColor,
                    onClick = onOpenGitHub,
                    leadingIcon = { tint -> GitHubOutlineIcon(tint = tint) }
                )

                AboutActionRow(
                    label = "Enviar sugestão ou erro",
                    textColor = contentColor,
                    iconTint = secondaryTextColor,
                    onClick = onReportFeedback,
                    vector = Icons.Outlined.Email
                )

                AboutActionRow(
                    label = "Política de privacidade",
                    textColor = contentColor,
                    iconTint = secondaryTextColor,
                    onClick = onOpenPrivacyPolicy,
                    vector = Icons.Outlined.Policy
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onAutoUpdateEnabledChange(!autoUpdateEnabled) }
                        .padding(vertical = 4.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Verificação automática",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = contentColor,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = autoUpdateEnabled,
                        onCheckedChange = onAutoUpdateEnabledChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = contrastContentColor(themeConfig.keyAccent),
                            checkedTrackColor = themeConfig.keyAccent
                        )
                    )
                }

                AboutActionRow(
                    label = when {
                        downloadingUpdate -> "Baixando atualização ($downloadProgress%)..."
                        checkingUpdate -> "Verificando atualizações..."
                        else -> "Verificar atualização"
                    },
                    textColor = contentColor,
                    iconTint = secondaryTextColor,
                    enabled = !checkingUpdate && !downloadingUpdate,
                    onClick = onCheckUpdate,
                    vector = Icons.Outlined.SystemUpdate
                )
            }

            if (availableUpdate != null && !downloadingUpdate) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(themeConfig.keyAccent.copy(alpha = 0.22f))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Nova versão v${availableUpdate.latestVersion}",
                        color = contentColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Atualizar",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = themeConfig.keyAccent,
                            modifier = Modifier
                                .clickable { onInstallUpdate(availableUpdate) }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                        Text(
                            text = "Ignorar",
                            fontSize = 12.sp,
                            color = secondaryTextColor,
                            modifier = Modifier
                                .clickable { onDismissUpdate() }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            if (updateFeedback != null) {
                Text(
                    text = updateFeedback,
                    fontSize = 12.sp,
                    color = themeConfig.keyAccent
                )
            }

            HorizontalDivider(color = contentColor.copy(alpha = 0.20f))

            Text(
                text = "Histórico de Versões",
                color = contentColor,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
            changelogEntries.forEach { (ver, notes) ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = ver,
                        color = contentColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    notes.forEach { note ->
                        Text(
                            text = "• $note",
                            color = secondaryTextColor,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.amsi72),
                    contentDescription = "Amsi72",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                )
                Text(
                    text = "Feito com ❤️ para a comunidade por",
                    color = contentColor,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "AMSI72",
                    color = contentColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 24.dp),
                    color = contentColor.copy(alpha = 0.55f)
                )
                Text(
                    text = "© 2026 Amsi72.",
                    color = secondaryTextColor,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Todos os direitos reservados.",
                    color = secondaryTextColor,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun AboutActionRow(
    label: String,
    textColor: Color,
    iconTint: Color,
    onClick: () -> Unit,
    enabled: Boolean = true,
    vector: ImageVector? = null,
    leadingIcon: (@Composable (Color) -> Unit)? = null
) {
    val effectiveTextColor = if (enabled) {
        textColor
    } else {
        textColor.copy(alpha = 0.45f)
    }
    val effectiveIconTint = if (enabled) {
        iconTint
    } else {
        iconTint.copy(alpha = 0.45f)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (leadingIcon != null) {
            leadingIcon(effectiveIconTint)
        } else if (vector != null) {
            Icon(
                imageVector = vector,
                contentDescription = null,
                tint = effectiveIconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = effectiveTextColor
        )
    }
}

@Composable
private fun GitHubOutlineIcon(tint: Color) {
    Canvas(modifier = Modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round)
        val path = Path().apply {
            moveTo(w * 0.36f, h * 0.86f)
            lineTo(w * 0.36f, h * 0.72f)
            cubicTo(w * 0.22f, h * 0.75f, w * 0.19f, h * 0.65f, w * 0.19f, h * 0.65f)
            cubicTo(w * 0.16f, h * 0.59f, w * 0.13f, h * 0.57f, w * 0.13f, h * 0.57f)
            moveTo(w * 0.36f, h * 0.72f)
            cubicTo(w * 0.24f, h * 0.69f, w * 0.20f, h * 0.59f, w * 0.20f, h * 0.48f)
            cubicTo(w * 0.20f, h * 0.41f, w * 0.23f, h * 0.35f, w * 0.27f, h * 0.31f)
            lineTo(w * 0.25f, h * 0.19f)
            lineTo(w * 0.37f, h * 0.24f)
            cubicTo(w * 0.45f, h * 0.22f, w * 0.55f, h * 0.22f, w * 0.63f, h * 0.24f)
            lineTo(w * 0.75f, h * 0.19f)
            lineTo(w * 0.73f, h * 0.31f)
            cubicTo(w * 0.77f, h * 0.35f, w * 0.80f, h * 0.41f, w * 0.80f, h * 0.48f)
            cubicTo(w * 0.80f, h * 0.59f, w * 0.76f, h * 0.69f, w * 0.64f, h * 0.72f)
            lineTo(w * 0.64f, h * 0.86f)
        }
        drawPath(path = path, color = tint, style = stroke)
    }
}
