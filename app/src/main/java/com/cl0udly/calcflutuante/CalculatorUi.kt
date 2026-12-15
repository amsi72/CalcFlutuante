package com.cl0udly.calcflutuante

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.scale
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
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

@OptIn(ExperimentalMaterial3Api::class)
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
    autoCheckEnabled: Boolean,
    onAutoCheckChange: (Boolean) -> Unit,
    onCheckUpdate: () -> Unit,
    onInstallUpdate: (UpdateInfo) -> Unit,
    onDismissUpdate: () -> Unit,
    onOpenGitHub: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onReportFeedback: () -> Unit,
    onTransparencyChange: (Float) -> Unit,
    onThemeChange: (CalculatorThemeConfig) -> Unit
) {
    val windowAlpha = (1f - transparency.coerceIn(0f, 0.85f)).coerceIn(0.15f, 1f)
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
            color = themeConfig.background.copy(alpha = windowAlpha),
            shadowElevation = 6.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(id = R.mipmap.ic_launcher),
                    contentDescription = "CalcFlutuante",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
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

    Box(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .border(1.dp, backgroundContentColor.copy(alpha = 0.16f), RoundedCornerShape(18.dp)),
            shape = RoundedCornerShape(18.dp),
            color = themeConfig.background.copy(alpha = windowAlpha),
            shadowElevation = 8.dp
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
                                .background(themeConfig.header.copy(alpha = (windowAlpha + 0.04f).coerceAtMost(1f)))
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

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Slider(
                                    value = 1f - transparency.coerceIn(0f, 0.85f),
                                    onValueChange = { newOpacity ->
                                        onTransparencyChange((1f - newOpacity).coerceIn(0f, 0.85f))
                                    },
                                    valueRange = 0.15f..1.0f,
                                    modifier = Modifier
                                        .widthIn(max = 110.dp)
                                        .height(18.dp),
                                    thumb = {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(themeConfig.keyAccent)
                                                .border(1.5.dp, Color.White, CircleShape)
                                        )
                                    },
                                    track = { sliderState ->
                                        SliderDefaults.Track(
                                            sliderState = sliderState,
                                            modifier = Modifier.height(3.dp),
                                            colors = SliderDefaults.colors(
                                                activeTrackColor = themeConfig.keyAccent,
                                                inactiveTrackColor = headerContentColor.copy(alpha = 0.28f)
                                            ),
                                            drawStopIndicator = null
                                        )
                                    }
                                )
                            }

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
                                .background(themeConfig.display.copy(alpha = (windowAlpha + 0.04f).coerceAtMost(1f)))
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

                            Text(
                                text = state.display,
                                color = themeConfig.displayText,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.68f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                CalcKey("C", themeConfig.keyFunction, themeConfig.keyFunctionText, Modifier.weight(1f), onClear)
                                CalcKey("%", themeConfig.keyFunction, themeConfig.keyFunctionText, Modifier.weight(1f), onPercent)
                                Button(
                                    onClick = onBackspace,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(0.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = themeConfig.keyFunction,
                                        contentColor = themeConfig.keyFunctionText
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                                        contentDescription = "Apagar",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                CalcKey("÷", themeConfig.keyOperator, themeConfig.keyOperatorText, Modifier.weight(1f)) {
                                    onOperator(Operator.DIVIDE)
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                CalcKey("7", themeConfig.keyNumber, themeConfig.keyNumberText, Modifier.weight(1f)) { onDigit('7') }
                                CalcKey("8", themeConfig.keyNumber, themeConfig.keyNumberText, Modifier.weight(1f)) { onDigit('8') }
                                CalcKey("9", themeConfig.keyNumber, themeConfig.keyNumberText, Modifier.weight(1f)) { onDigit('9') }
                                CalcKey("×", themeConfig.keyOperator, themeConfig.keyOperatorText, Modifier.weight(1f)) {
                                    onOperator(Operator.MULTIPLY)
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                CalcKey("4", themeConfig.keyNumber, themeConfig.keyNumberText, Modifier.weight(1f)) { onDigit('4') }
                                CalcKey("5", themeConfig.keyNumber, themeConfig.keyNumberText, Modifier.weight(1f)) { onDigit('5') }
                                CalcKey("6", themeConfig.keyNumber, themeConfig.keyNumberText, Modifier.weight(1f)) { onDigit('6') }
                                CalcKey("−", themeConfig.keyOperator, themeConfig.keyOperatorText, Modifier.weight(1f)) {
                                    onOperator(Operator.SUBTRACT)
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                CalcKey("1", themeConfig.keyNumber, themeConfig.keyNumberText, Modifier.weight(1f)) { onDigit('1') }
                                CalcKey("2", themeConfig.keyNumber, themeConfig.keyNumberText, Modifier.weight(1f)) { onDigit('2') }
                                CalcKey("3", themeConfig.keyNumber, themeConfig.keyNumberText, Modifier.weight(1f)) { onDigit('3') }
                                CalcKey("+", themeConfig.keyOperator, themeConfig.keyOperatorText, Modifier.weight(1f)) {
                                    onOperator(Operator.ADD)
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                CalcKey("±", themeConfig.keyNumber, themeConfig.keyNumberText, Modifier.weight(1f), onToggleSign)
                                CalcKey("0", themeConfig.keyNumber, themeConfig.keyNumberText, Modifier.weight(1f)) { onDigit('0') }
                                CalcKey(".", themeConfig.keyNumber, themeConfig.keyNumberText, Modifier.weight(1f), onDecimal)
                                CalcKey("=", themeConfig.keyAccent, themeConfig.keyAccentText, Modifier.weight(1f), onEquals)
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
                        autoCheckEnabled = autoCheckEnabled,
                        onAutoCheckChange = onAutoCheckChange,
                        onCheckUpdate = onCheckUpdate,
                        onInstallUpdate = onInstallUpdate,
                        onDismissUpdate = onDismissUpdate,
                        onOpenGitHub = onOpenGitHub,
                        onOpenPrivacyPolicy = onOpenPrivacyPolicy,
                        onReportFeedback = onReportFeedback,
                        onDrag = onDrag,
                        onDismiss = { activePanel = ActiveOverlayPanel.NONE }
                    )
                }
            }
        }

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
private fun CalcKey(
    label: String,
    bgColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxHeight(),
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = bgColor,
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Temas predefinidos:",
                color = contentColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            CalculatorThemeRepository.presets.forEach { preset ->
                val config = preset.config
                val selected = config == currentTheme
                val presetTextColor = contrastContentColor(config.background)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectTheme(config) },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) config.keyAccent else contentColor.copy(alpha = 0.30f)
                    ),
                    color = config.background
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = preset.name,
                            color = presetTextColor,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(Modifier.size(14.dp).clip(CircleShape).background(config.display))
                            Box(Modifier.size(14.dp).clip(CircleShape).background(config.keyOperator))
                            Box(Modifier.size(14.dp).clip(CircleShape).background(config.keyFunction))
                            Box(Modifier.size(14.dp).clip(CircleShape).background(config.keyAccent))
                        }
                    }
                }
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
    autoCheckEnabled: Boolean,
    onAutoCheckChange: (Boolean) -> Unit,
    onCheckUpdate: () -> Unit,
    onInstallUpdate: (UpdateInfo) -> Unit,
    onDismissUpdate: () -> Unit,
    onOpenGitHub: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onReportFeedback: () -> Unit,
    onDrag: (dx: Float, dy: Float) -> Unit,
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
                "Logo do aplicativo na tela Sobre com versão dinâmica e créditos atualizados.",
                "Controle de opacidade mantido exclusivamente na barra superior da calculadora.",
                "Opção de tema AMOLED adicionada em Cores.",
                "Verificação automática opcional de atualizações e link para Política de Privacidade."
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Image(
                    painter = painterResource(id = R.mipmap.ic_launcher),
                    contentDescription = "Logo do CalcFlutuante",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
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
                    label = "Política de Privacidade",
                    textColor = contentColor,
                    iconTint = secondaryTextColor,
                    onClick = onOpenPrivacyPolicy,
                    vector = Icons.Outlined.PrivacyTip
                )

                AboutActionRow(
                    label = "Enviar sugestão ou erro",
                    textColor = contentColor,
                    iconTint = secondaryTextColor,
                    onClick = onReportFeedback,
                    vector = Icons.Outlined.Email
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onAutoCheckChange(!autoCheckEnabled) }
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
                        checked = autoCheckEnabled,
                        onCheckedChange = onAutoCheckChange,
                        modifier = Modifier.scale(0.82f)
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

            HorizontalDivider(color = contentColor.copy(alpha = 0.20f))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.amsi72),
                    contentDescription = "AMSI72",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Feito com ",
                        color = contentColor,
                        fontSize = 12.sp
                    )
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = Color(0xFFE91E63),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = " para a comunidade",
                        color = contentColor,
                        fontSize = 12.sp
                    )
                }
                Text(
                    text = "por",
                    color = contentColor,
                    fontSize = 12.sp
                )
                Text(
                    text = "AMSI72",
                    color = contentColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                HorizontalDivider(
                    modifier = Modifier.fillMaxWidth(0.75f),
                    color = contentColor.copy(alpha = 0.35f)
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
