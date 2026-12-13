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
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private val LightColors = lightColorScheme(
    primary = Color(0xFF355DE0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDE4FF),
    onPrimaryContainer = Color(0xFF00174B),
    secondary = Color(0xFF565E71),
    onSecondary = Color.White,
    background = Color(0xFFF7F8FC),
    onBackground = Color(0xFF10131A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF10131A),
    surfaceVariant = Color(0xFFE7E9F2),
    onSurfaceVariant = Color(0xFF44474F),
    outline = Color(0xFFC4C7D2),
    error = Color(0xFFB3261E)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB3C5FF),
    onPrimary = Color(0xFF002B75),
    primaryContainer = Color(0xFF163C8F),
    onPrimaryContainer = Color(0xFFDDE4FF),
    secondary = Color(0xFFBEC6DC),
    onSecondary = Color(0xFF283141),
    background = Color(0xFF0B0D12),
    onBackground = Color(0xFFE7E9F2),
    surface = Color(0xFF12151C),
    onSurface = Color(0xFFE7E9F2),
    surfaceVariant = Color(0xFF1D212B),
    onSurfaceVariant = Color(0xFFA9AFBE),
    outline = Color(0xFF444A57),
    error = Color(0xFFFFB4AB)
)

private enum class ActiveView {
    CALCULATOR,
    COLORS,
    ABOUT
}

@Composable
fun CalcFlutuanteTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography(),
        content = content
    )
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
    onDrag: (Float, Float) -> Unit,
    onResize: (Float, Float) -> Unit,
    onResizeEdge: (Float, Float, Boolean, Boolean) -> Unit = { dx, dy, fromLeft, fromTop ->
        onResize(if (fromLeft) -dx else dx, if (fromTop) -dy else dy)
    },
    onMinimize: () -> Unit,
    onRestore: () -> Unit,
    onClose: () -> Unit,
    onTransparencyChange: (Float) -> Unit,
    onThemeChange: (CalculatorThemeConfig) -> Unit
) {
    CalcFlutuanteTheme(darkTheme = true) {
        if (minimized) {
            CalculatorBubble(
                accentColor = themeConfig.keyOperator,
                accentText = themeConfig.keyOperatorText,
                onRestore = onRestore,
                onDrag = onDrag
            )
        } else {
            CalculatorPanel(
                state = state,
                themeConfig = themeConfig,
                transparency = transparency,
                copied = copied,
                onDigit = onDigit,
                onDecimal = onDecimal,
                onOperator = onOperator,
                onEquals = onEquals,
                onPercent = onPercent,
                onToggleSign = onToggleSign,
                onClear = onClear,
                onClearHistory = onClearHistory,
                onSelectHistoryItem = onSelectHistoryItem,
                onBackspace = onBackspace,
                onCopy = onCopy,
                onDrag = onDrag,
                onResize = onResize,
                onResizeEdge = onResizeEdge,
                onMinimize = onMinimize,
                onClose = onClose,
                onTransparencyChange = onTransparencyChange,
                onThemeChange = onThemeChange
            )
        }
    }
}

@Composable
private fun CalculatorPanel(
    state: CalcState,
    themeConfig: CalculatorThemeConfig,
    transparency: Float,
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
    onDrag: (Float, Float) -> Unit,
    onResize: (Float, Float) -> Unit,
    onResizeEdge: (Float, Float, Boolean, Boolean) -> Unit = { dx, dy, fromLeft, fromTop ->
        onResize(if (fromLeft) -dx else dx, if (fromTop) -dy else dy)
    },
    onMinimize: () -> Unit,
    onClose: () -> Unit,
    onTransparencyChange: (Float) -> Unit,
    onThemeChange: (CalculatorThemeConfig) -> Unit
) {
    var activeView by remember { mutableStateOf(ActiveView.CALCULATOR) }
    var menuExpanded by remember { mutableStateOf(false) }
    val headerText = CalculatorThemeRepository.contrastTextFor(themeConfig.header)
    val bgText = CalculatorThemeRepository.contrastTextFor(themeConfig.background)
    val surfaceAlpha = (1f - transparency).coerceIn(0.15f, 1f)
    // Mantém a barra superior e os textos ligeiramente mais nítidos mesmo em transparência alta
    val headerAlpha = (surfaceAlpha + 0.14f).coerceIn(0.28f, 1f)
    val effectiveTheme = remember(themeConfig, surfaceAlpha, headerAlpha) {
        themeConfig.copy(
            background = themeConfig.background.copy(alpha = surfaceAlpha),
            header = themeConfig.header.copy(alpha = headerAlpha),
            display = themeConfig.display.copy(alpha = surfaceAlpha),
            keyNumber = themeConfig.keyNumber.copy(alpha = surfaceAlpha),
            keyFunction = themeConfig.keyFunction.copy(alpha = surfaceAlpha),
            keyOperator = themeConfig.keyOperator.copy(alpha = (surfaceAlpha + 0.08f).coerceIn(0.22f, 1f)),
            keyAccent = themeConfig.keyAccent.copy(alpha = (surfaceAlpha + 0.08f).coerceIn(0.22f, 1f))
        )
    }

    val edgeSlopPx = with(LocalDensity.current) { 16.dp.toPx() }
    var activeLeftEdge by remember { mutableStateOf(false) }
    var activeRightEdge by remember { mutableStateOf(false) }
    var activeTopEdge by remember { mutableStateOf(false) }
    var activeBottomEdge by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        activeLeftEdge = offset.x <= edgeSlopPx
                        activeRightEdge = offset.x >= (w - edgeSlopPx)
                        activeTopEdge = offset.y <= edgeSlopPx
                        activeBottomEdge = offset.y >= (h - edgeSlopPx)
                    },
                    onDragEnd = {
                        activeLeftEdge = false
                        activeRightEdge = false
                        activeTopEdge = false
                        activeBottomEdge = false
                    },
                    onDragCancel = {
                        activeLeftEdge = false
                        activeRightEdge = false
                        activeTopEdge = false
                        activeBottomEdge = false
                    },
                    onDrag = { change, dragAmount ->
                        val fromH = activeLeftEdge || activeRightEdge
                        val fromV = activeTopEdge || activeBottomEdge
                        if (fromH || fromV) {
                            change.consume()
                            val dx = if (fromH) dragAmount.x else 0f
                            val dy = if (fromV) dragAmount.y else 0f
                            onResizeEdge(dx, dy, activeLeftEdge, activeTopEdge)
                        }
                    }
                )
            },
        color = effectiveTheme.background,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, headerText.copy(alpha = 0.30f))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                CalculatorHeader(
                    headerColor = effectiveTheme.header,
                    headerText = headerText,
                    accentColor = themeConfig.keyOperator,
                    transparency = transparency,
                    onTransparencyChange = onTransparencyChange,
                    onToggleMenu = { menuExpanded = !menuExpanded },
                    onDrag = onDrag,
                    onMinimize = onMinimize,
                    onClose = onClose
                )

                when (activeView) {
                    ActiveView.CALCULATOR -> {
                        CalculatorDisplay(
                            state = state,
                            displayColor = effectiveTheme.display,
                            displayText = effectiveTheme.displayText,
                            accentColor = themeConfig.keyOperator,
                            copied = copied,
                            onCopy = onCopy,
                            onSelectHistoryItem = onSelectHistoryItem,
                            onClearHistory = onClearHistory,
                            modifier = Modifier.weight(0.38f)
                        )
                        CalculatorKeypad(
                            themeConfig = effectiveTheme,
                            onDigit = onDigit,
                            onDecimal = onDecimal,
                            onOperator = onOperator,
                            onEquals = onEquals,
                            onPercent = onPercent,
                            onToggleSign = onToggleSign,
                            onClear = onClear,
                            onBackspace = onBackspace,
                            modifier = Modifier.weight(0.62f)
                        )
                    }

                    ActiveView.COLORS -> {
                        ColorCustomizationPanel(
                            themeConfig = themeConfig,
                            textColor = bgText,
                            onThemeChange = onThemeChange,
                            onDone = { activeView = ActiveView.CALCULATOR },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        )
                    }

                    ActiveView.ABOUT -> {
                        AboutPanel(
                            surfaceColor = themeConfig.display,
                            textColor = bgText,
                            accentColor = themeConfig.keyOperator,
                            accentText = themeConfig.keyOperatorText,
                            onBack = { activeView = ActiveView.CALCULATOR },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        )
                    }
                }
            }

            // Menu suspenso de 3 pontos alinhado à esquerda (afastado de minimizar/fechar)
            if (menuExpanded) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { menuExpanded = false }
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(top = 34.dp, start = 8.dp)
                        .width(142.dp),
                    color = themeConfig.header,
                    shape = RoundedCornerShape(12.dp),
                    shadowElevation = 6.dp,
                    border = BorderStroke(1.dp, headerText.copy(alpha = 0.25f))
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        DropdownMenuRow(
                            label = "Cores",
                            textColor = headerText,
                            selected = activeView == ActiveView.COLORS,
                            accentColor = themeConfig.keyOperator,
                            onClick = {
                                menuExpanded = false
                                activeView = ActiveView.COLORS
                            }
                        )
                        HorizontalDivider(
                            color = headerText.copy(alpha = 0.14f),
                            thickness = 0.8.dp
                        )
                        DropdownMenuRow(
                            label = "Sobre",
                            textColor = headerText,
                            selected = activeView == ActiveView.ABOUT,
                            accentColor = themeConfig.keyOperator,
                            onClick = {
                                menuExpanded = false
                                activeView = ActiveView.ABOUT
                            }
                        )
                    }
                }
            }

            // Leve negrito/destaque na extremidade direita sem sobrepor o botão '='
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(vertical = 26.dp, end = 1.dp)
                    .width(3.dp)
                    .fillMaxHeight(0.45f)
                    .clip(RoundedCornerShape(2.dp))
                    .background(headerText.copy(alpha = 0.42f))
            )
        }
    }
}

@Composable
private fun DropdownMenuRow(
    label: String,
    textColor: Color,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp)
    ) {
        Text(
            text = label,
            color = if (selected) accentColor else textColor,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun CalculatorHeader(
    headerColor: Color,
    headerText: Color,
    accentColor: Color,
    transparency: Float,
    onTransparencyChange: (Float) -> Unit,
    onToggleMenu: () -> Unit,
    onDrag: (Float, Float) -> Unit,
    onMinimize: () -> Unit,
    onClose: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .background(headerColor)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDrag(dragAmount.x, dragAmount.y)
                }
            }
    ) {
        val compact = maxWidth < 220.dp
        val barHeight = if (compact) 28.dp else 34.dp
        val controlSize = if (compact) 22.dp else 26.dp
        val controlFont = if (compact) 12.sp else 14.sp
        val sliderWidth = if (compact) 40.dp else 56.dp

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .padding(horizontal = if (compact) 2.dp else 4.dp)
        ) {
            // Menu de 3 pontos na esquerda, afastado de minimizar/fechar
            Box(
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                WindowControl(
                    label = "⋮",
                    tint = headerText,
                    description = "Mais opções",
                    size = controlSize,
                    fontSize = controlFont,
                    onClick = onToggleMenu
                )
            }

            // Controle deslizante discreto (bolinha) centralizado na barra superior
            Box(
                modifier = Modifier.align(Alignment.Center)
            ) {
                DiscreteOpacityControl(
                    transparency = transparency,
                    textColor = headerText,
                    accentColor = accentColor,
                    trackWidth = sliderWidth,
                    onTransparencyChange = onTransparencyChange
                )
            }

            // Controles de janela na direita
            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically
            ) {
                WindowControl(
                    label = "–",
                    tint = headerText,
                    description = "Minimizar",
                    size = controlSize,
                    fontSize = controlFont,
                    onClick = onMinimize
                )

                WindowControl(
                    label = "✕",
                    tint = headerText,
                    description = "Fechar calculadora",
                    size = controlSize,
                    fontSize = controlFont,
                    onClick = onClose
                )
            }
        }
    }
}

@Composable
private fun DiscreteOpacityControl(
    transparency: Float,
    textColor: Color,
    accentColor: Color,
    trackWidth: androidx.compose.ui.unit.Dp = 56.dp,
    onTransparencyChange: (Float) -> Unit
) {
    var dragging by remember { mutableStateOf(false) }
    var dragFraction by remember(transparency) {
        mutableFloatStateOf((transparency / 0.85f).coerceIn(0f, 1f))
    }
    val percent = ((dragFraction * 85f).roundToInt()).coerceIn(0, 85)
    val density = LocalDensity.current
    val thumbSize = 11.dp
    val thumbSizePx = with(density) { thumbSize.toPx() }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.semantics { contentDescription = "Opacidade da janela" }
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .width(trackWidth)
                .height(22.dp)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val widthPx = size.width.toFloat().coerceAtLeast(1f)
                        val fraction = (offset.x / widthPx).coerceIn(0f, 1f)
                        dragFraction = fraction
                        onTransparencyChange(fraction * 0.85f)
                    }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { dragging = true },
                        onDragEnd = { dragging = false },
                        onDragCancel = { dragging = false }
                    ) { change, dragAmount ->
                        change.consume()
                        val widthPx = size.width.toFloat().coerceAtLeast(1f)
                        val next = (dragFraction + (dragAmount / widthPx)).coerceIn(0f, 1f)
                        dragFraction = next
                        onTransparencyChange(next * 0.85f)
                    }
                },
            contentAlignment = Alignment.CenterStart
        ) {
            val maxTravelPx = (constraints.maxWidth.toFloat() - thumbSizePx).coerceAtLeast(0f)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .clip(CircleShape)
                    .background(textColor.copy(alpha = 0.25f))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(dragFraction.coerceIn(0.02f, 1f))
                    .height(2.5.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
            Box(
                modifier = Modifier
                    .offset { IntOffset((dragFraction * maxTravelPx).roundToInt(), 0) }
                    .size(thumbSize)
                    .clip(CircleShape)
                    .background(accentColor)
                    .border(1.2.dp, textColor.copy(alpha = 0.85f), CircleShape)
            )
        }

        if (dragging) {
            Spacer(modifier = Modifier.width(5.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(accentColor)
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "$percent%",
                    color = CalculatorThemeRepository.contrastTextFor(accentColor),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun AboutPanel(
    surfaceColor: Color,
    textColor: Color,
    accentColor: Color,
    accentText: Color,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(surfaceColor.copy(alpha = 0.72f))
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.amsi72),
                contentDescription = "Logo Amsi72",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "CalcFlutuante",
                color = textColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "Versão ${BuildConfig.VERSION_NAME}",
                color = textColor.copy(alpha = 0.80f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = "Desenvolvido por Amsi72",
                color = accentColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "© 2026 Amsi72.\nTodos os direitos reservados.",
                color = textColor.copy(alpha = 0.72f),
                fontSize = 10.sp,
                lineHeight = 14.sp,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(accentColor)
                .clickable(onClick = onBack)
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Voltar ao teclado",
                color = accentText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ColorCustomizationPanel(
    themeConfig: CalculatorThemeConfig,
    textColor: Color,
    onThemeChange: (CalculatorThemeConfig) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Paletas prontas",
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CalculatorThemeRepository.presets.forEach { preset ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(preset.config.background)
                        .border(1.dp, textColor.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                        .clickable { onThemeChange(preset.config) }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(preset.swatch)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = preset.name,
                            color = preset.config.displayText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        ColorRowSelector(
            title = "Fundo da janela",
            options = CalculatorThemeRepository.backgroundOptions,
            selected = themeConfig.background,
            textColor = textColor,
            onSelect = { chosen ->
                onThemeChange(
                    themeConfig.copy(
                        background = chosen,
                        header = CalculatorThemeRepository.headerFor(chosen)
                    )
                )
            }
        )

        ColorRowSelector(
            title = "Display (visor)",
            options = CalculatorThemeRepository.displayOptions,
            selected = themeConfig.display,
            textColor = textColor,
            onSelect = { chosen ->
                onThemeChange(
                    themeConfig.copy(
                        display = chosen,
                        displayText = CalculatorThemeRepository.contrastTextFor(chosen)
                    )
                )
            }
        )

        ColorRowSelector(
            title = "Teclas numéricas (0–9)",
            options = CalculatorThemeRepository.numberKeyOptions,
            selected = themeConfig.keyNumber,
            textColor = textColor,
            onSelect = { chosen ->
                onThemeChange(
                    themeConfig.copy(
                        keyNumber = chosen,
                        keyNumberText = CalculatorThemeRepository.contrastTextFor(chosen)
                    )
                )
            }
        )

        ColorRowSelector(
            title = "Teclas de função (C, ⌫, %)",
            options = CalculatorThemeRepository.functionKeyOptions,
            selected = themeConfig.keyFunction,
            textColor = textColor,
            onSelect = { chosen ->
                onThemeChange(
                    themeConfig.copy(
                        keyFunction = chosen,
                        keyFunctionText = CalculatorThemeRepository.contrastTextFor(chosen)
                    )
                )
            }
        )

        ColorRowSelector(
            title = "Operadores (+, −, ×, ÷)",
            options = CalculatorThemeRepository.operatorKeyOptions,
            selected = themeConfig.keyOperator,
            textColor = textColor,
            onSelect = { chosen ->
                onThemeChange(
                    themeConfig.copy(
                        keyOperator = chosen,
                        keyOperatorText = CalculatorThemeRepository.contrastTextFor(chosen)
                    )
                )
            }
        )

        ColorRowSelector(
            title = "Tecla igual (=)",
            options = CalculatorThemeRepository.accentKeyOptions,
            selected = themeConfig.keyAccent,
            textColor = textColor,
            onSelect = { chosen ->
                onThemeChange(
                    themeConfig.copy(
                        keyAccent = chosen,
                        keyAccentText = CalculatorThemeRepository.contrastTextFor(chosen)
                    )
                )
            }
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(themeConfig.keyAccent)
                .clickable(onClick = onDone)
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Concluir e voltar ao teclado",
                color = themeConfig.keyAccentText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ColorRowSelector(
    title: String,
    options: List<ColorChoice>,
    selected: Color,
    textColor: Color,
    onSelect: (Color) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            color = textColor.copy(alpha = 0.85f),
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            options.forEach { option ->
                val isSelected = option.color == selected
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(option.color)
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) textColor else textColor.copy(alpha = 0.35f),
                            shape = CircleShape
                        )
                        .clickable { onSelect(option.color) }
                        .semantics { contentDescription = "$title: ${option.name}" }
                )
            }
        }
    }
}

@Composable
private fun WindowControl(
    label: String,
    tint: Color,
    description: String,
    size: androidx.compose.ui.unit.Dp = 26.dp,
    fontSize: androidx.compose.ui.unit.TextUnit = 14.sp,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Text(text = label, color = tint.copy(alpha = 0.9f), fontSize = fontSize)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CalculatorDisplay(
    state: CalcState,
    displayColor: Color,
    displayText: Color,
    accentColor: Color,
    copied: Boolean,
    onCopy: () -> Unit,
    onSelectHistoryItem: (HistoryItem) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sequenceItems = state.history
    val historyScrollState = rememberScrollState()

    LaunchedEffect(sequenceItems.size) {
        if (sequenceItems.isNotEmpty()) {
            historyScrollState.scrollTo(historyScrollState.maxValue)
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .background(displayColor)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        val compactDisplay = maxHeight < 105.dp || maxWidth < 210.dp
        val historyFont = if (compactDisplay) 9.sp else 11.sp
        val exprFont = if (compactDisplay) 9.sp else 11.sp
        val badgeFont = if (compactDisplay) 7.5.sp else 8.5.sp
        // Reserva ~40% da altura do display para a sequência (até ~2 linhas visíveis no modo reduzido)
        val maxHistoryHeight = (maxHeight * 0.42f).coerceAtLeast(if (compactDisplay) 16.dp else 22.dp)

        Column(modifier = Modifier.fillMaxSize()) {
            if (sequenceItems.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = maxHistoryHeight),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(displayText.copy(alpha = 0.10f))
                            .clickable(onClick = onClearHistory)
                            .padding(
                                horizontal = if (compactDisplay) 4.dp else 6.dp,
                                vertical = if (compactDisplay) 1.dp else 2.dp
                            )
                            .semantics { contentDescription = "Apagar histórico" }
                    ) {
                        Text(
                            text = "limpar",
                            color = displayText.copy(alpha = 0.65f),
                            fontSize = badgeFont,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.width(if (compactDisplay) 4.dp else 6.dp))

                    // Quebra de linha automática ao preencher a largura do display;
                    // rola verticalmente apenas quando ultrapassar o limite máximo de linhas
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(historyScrollState)
                    ) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(if (compactDisplay) 3.dp else 4.dp, Alignment.End),
                            verticalArrangement = Arrangement.spacedBy(if (compactDisplay) 1.dp else 2.dp)
                        ) {
                            sequenceItems.forEach { item ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .clickable { onSelectHistoryItem(item) }
                                        .padding(horizontal = 2.dp, vertical = 0.5.dp)
                                ) {
                                    Text(
                                        text = item.expression,
                                        color = displayText.copy(alpha = 0.82f),
                                        fontSize = historyFont,
                                        lineHeight = historyFont,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(
                    color = displayText.copy(alpha = 0.12f),
                    thickness = 0.5.dp,
                    modifier = Modifier.padding(vertical = if (compactDisplay) 1.5.dp else 3.dp)
                )
            }

            // Expressão ativa + botão copiar
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = state.expression.ifBlank { " " },
                    color = displayText.copy(alpha = 0.65f),
                    fontSize = exprFont,
                    lineHeight = exprFont,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f)
                )
                if (!state.error) {
                    Spacer(modifier = Modifier.width(if (compactDisplay) 5.dp else 8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(displayText.copy(alpha = 0.12f))
                            .clickable(onClick = onCopy)
                            .padding(
                                horizontal = if (compactDisplay) 5.dp else 7.dp,
                                vertical = if (compactDisplay) 1.dp else 2.dp
                            )
                    ) {
                        Text(
                            text = if (copied) "copiado" else "copiar",
                            color = if (copied) Color(0xFF22C55E) else displayText.copy(alpha = 0.8f),
                            fontSize = badgeFont,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Número principal / total: escala proporcionalmente e mantém altura mínima garantida para exibir o resultado de '='
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .heightIn(min = 22.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                val length = state.display.length.coerceAtLeast(1)
                val byWidth = maxWidth.value / (length * 0.64f)
                val byHeight = maxHeight.value * 0.78f
                val maxFont = if (sequenceItems.isNotEmpty()) 36f else 44f
                val fontSize = minOf(byWidth, byHeight)
                    .coerceIn(11f, maxFont)
                    .sp
                Text(
                    text = state.display,
                    color = if (state.error) Color(0xFFEF4444) else displayText,
                    fontSize = fontSize,
                    lineHeight = fontSize,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private enum class KeyKind {
    NUMBER,
    FUNCTION,
    OPERATOR,
    ACCENT
}

private data class KeySpec(
    val label: String,
    val kind: KeyKind,
    val action: () -> Unit
)

@Composable
private fun CalculatorKeypad(
    themeConfig: CalculatorThemeConfig,
    onDigit: (Char) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (Operator) -> Unit,
    onEquals: () -> Unit,
    onPercent: () -> Unit,
    onToggleSign: () -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rows = remember(
        onClear,
        onBackspace,
        onPercent,
        onOperator,
        onDigit,
        onToggleSign,
        onDecimal,
        onEquals
    ) {
        listOf(
            listOf(
                KeySpec("C", KeyKind.FUNCTION, onClear),
                KeySpec("⌫", KeyKind.FUNCTION, onBackspace),
                KeySpec("%", KeyKind.FUNCTION, onPercent),
                KeySpec("÷", KeyKind.OPERATOR) { onOperator(Operator.DIVIDE) }
            ),
            listOf(
                KeySpec("7", KeyKind.NUMBER) { onDigit('7') },
                KeySpec("8", KeyKind.NUMBER) { onDigit('8') },
                KeySpec("9", KeyKind.NUMBER) { onDigit('9') },
                KeySpec("×", KeyKind.OPERATOR) { onOperator(Operator.MULTIPLY) }
            ),
            listOf(
                KeySpec("4", KeyKind.NUMBER) { onDigit('4') },
                KeySpec("5", KeyKind.NUMBER) { onDigit('5') },
                KeySpec("6", KeyKind.NUMBER) { onDigit('6') },
                KeySpec("−", KeyKind.OPERATOR) { onOperator(Operator.SUBTRACT) }
            ),
            listOf(
                KeySpec("1", KeyKind.NUMBER) { onDigit('1') },
                KeySpec("2", KeyKind.NUMBER) { onDigit('2') },
                KeySpec("3", KeyKind.NUMBER) { onDigit('3') },
                KeySpec("+", KeyKind.OPERATOR) { onOperator(Operator.ADD) }
            ),
            listOf(
                KeySpec("±", KeyKind.NUMBER, onToggleSign),
                KeySpec("0", KeyKind.NUMBER) { onDigit('0') },
                KeySpec(".", KeyKind.NUMBER, onDecimal),
                KeySpec("=", KeyKind.ACCENT, onEquals)
            )
        )
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth()
    ) {
        val compactKeys = maxHeight < 180.dp || maxWidth < 210.dp
        val pad = if (compactKeys) 4.dp else 8.dp
        val gap = if (compactKeys) 3.dp else 6.dp
        val corner = if (compactKeys) 7.dp else 11.dp
        val keyHeightApprox = ((maxHeight.value - pad.value * 2 - gap.value * 4) / 5f).coerceAtLeast(16f)
        val keyWidthApprox = ((maxWidth.value - pad.value * 2 - gap.value * 3) / 4f).coerceAtLeast(24f)
        val baseFont = (minOf(keyHeightApprox * 0.48f, keyWidthApprox * 0.42f)).coerceIn(10f, 18f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = pad, end = pad, top = gap, bottom = pad),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    row.forEach { key ->
                        KeyButton(
                            key = key,
                            themeConfig = themeConfig,
                            cornerRadius = corner,
                            fontSize = if (key.kind == KeyKind.ACCENT) (baseFont + 1.5f).sp else baseFont.sp,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KeyButton(
    key: KeySpec,
    themeConfig: CalculatorThemeConfig,
    cornerRadius: androidx.compose.ui.unit.Dp = 11.dp,
    fontSize: androidx.compose.ui.unit.TextUnit = 18.sp,
    modifier: Modifier = Modifier
) {
    val background = when (key.kind) {
        KeyKind.NUMBER -> themeConfig.keyNumber
        KeyKind.FUNCTION -> themeConfig.keyFunction
        KeyKind.OPERATOR -> themeConfig.keyOperator
        KeyKind.ACCENT -> themeConfig.keyAccent
    }
    val foreground = when (key.kind) {
        KeyKind.NUMBER -> themeConfig.keyNumberText
        KeyKind.FUNCTION -> themeConfig.keyFunctionText
        KeyKind.OPERATOR -> themeConfig.keyOperatorText
        KeyKind.ACCENT -> themeConfig.keyAccentText
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(background)
            .clickable(onClick = key.action),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = key.label,
            color = foreground,
            fontSize = fontSize,
            lineHeight = fontSize,
            fontWeight = if (key.kind == KeyKind.ACCENT || key.kind == KeyKind.OPERATOR) {
                FontWeight.Bold
            } else {
                FontWeight.Medium
            }
        )
    }
}

@Composable
private fun CalculatorBubble(
    accentColor: Color,
    accentText: Color,
    onRestore: () -> Unit,
    onDrag: (Float, Float) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { onRestore() }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDrag(dragAmount.x, dragAmount.y)
                }
            },
        color = accentColor,
        shape = CircleShape,
        border = BorderStroke(1.dp, accentText.copy(alpha = 0.4f))
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "=",
                color = accentText,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun DropdownMenuRow(
    label: String,
    textColor: Color,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp)
    ) {
        Text(
            text = label,
            color = if (selected) accentColor else textColor,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun CalculatorHeader(
    headerColor: Color,
    headerText: Color,
    accentColor: Color,
    transparency: Float,
    onTransparencyChange: (Float) -> Unit,
    onToggleMenu: () -> Unit,
    onDrag: (Float, Float) -> Unit,
    onMinimize: () -> Unit,
    onClose: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .background(headerColor)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDrag(dragAmount.x, dragAmount.y)
                }
            }
    ) {
        val compact = maxWidth < 220.dp
        val barHeight = if (compact) 28.dp else 34.dp
        val controlSize = if (compact) 22.dp else 26.dp
        val controlFont = if (compact) 12.sp else 14.sp
        val sliderWidth = if (compact) 40.dp else 56.dp

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .padding(horizontal = if (compact) 2.dp else 4.dp)
        ) {
            // Menu de 3 pontos na esquerda, afastado de minimizar/fechar
            Box(
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                WindowControl(
                    label = "⋮",
                    tint = headerText,
                    description = "Mais opções",
                    size = controlSize,
                    fontSize = controlFont,
                    onClick = onToggleMenu
                )
            }

            // Controle deslizante discreto (bolinha) centralizado na barra superior
            Box(
                modifier = Modifier.align(Alignment.Center)
            ) {
                DiscreteOpacityControl(
                    transparency = transparency,
                    textColor = headerText,
                    accentColor = accentColor,
                    trackWidth = sliderWidth,
                    onTransparencyChange = onTransparencyChange
                )
            }

            // Controles de janela na direita
            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically
            ) {
                WindowControl(
                    label = "–",
                    tint = headerText,
                    description = "Minimizar",
                    size = controlSize,
                    fontSize = controlFont,
                    onClick = onMinimize
                )

                WindowControl(
                    label = "✕",
                    tint = headerText,
                    description = "Fechar calculadora",
                    size = controlSize,
                    fontSize = controlFont,
                    onClick = onClose
                )
            }
        }
    }
}

@Composable
private fun DiscreteOpacityControl(
    transparency: Float,
    textColor: Color,
    accentColor: Color,
    trackWidth: androidx.compose.ui.unit.Dp = 56.dp,
    onTransparencyChange: (Float) -> Unit
) {
    var dragging by remember { mutableStateOf(false) }
    var dragFraction by remember(transparency) {
        mutableFloatStateOf((transparency / 0.85f).coerceIn(0f, 1f))
    }
    val percent = ((dragFraction * 85f).roundToInt()).coerceIn(0, 85)
    val density = LocalDensity.current
    val thumbSize = 11.dp
    val thumbSizePx = with(density) { thumbSize.toPx() }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.semantics { contentDescription = "Opacidade da janela" }
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .width(trackWidth)
                .height(22.dp)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val widthPx = size.width.toFloat().coerceAtLeast(1f)
                        val fraction = (offset.x / widthPx).coerceIn(0f, 1f)
                        dragFraction = fraction
                        onTransparencyChange(fraction * 0.85f)
                    }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { dragging = true },
                        onDragEnd = { dragging = false },
                        onDragCancel = { dragging = false }
                    ) { change, dragAmount ->
                        change.consume()
                        val widthPx = size.width.toFloat().coerceAtLeast(1f)
                        val next = (dragFraction + (dragAmount / widthPx)).coerceIn(0f, 1f)
                        dragFraction = next
                        onTransparencyChange(next * 0.85f)
                    }
                },
            contentAlignment = Alignment.CenterStart
        ) {
            val maxTravelPx = (constraints.maxWidth.toFloat() - thumbSizePx).coerceAtLeast(0f)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .clip(CircleShape)
                    .background(textColor.copy(alpha = 0.25f))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(dragFraction.coerceIn(0.02f, 1f))
                    .height(2.5.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
            Box(
                modifier = Modifier
                    .offset { IntOffset((dragFraction * maxTravelPx).roundToInt(), 0) }
                    .size(thumbSize)
                    .clip(CircleShape)
                    .background(accentColor)
                    .border(1.2.dp, textColor.copy(alpha = 0.85f), CircleShape)
            )
        }

        if (dragging) {
            Spacer(modifier = Modifier.width(5.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(accentColor)
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "$percent%",
                    color = CalculatorThemeRepository.contrastTextFor(accentColor),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun AboutPanel(
    surfaceColor: Color,
    textColor: Color,
    accentColor: Color,
    accentText: Color,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(surfaceColor.copy(alpha = 0.72f))
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.amsi72),
                contentDescription = "Logo Amsi72",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "CalcFlutuante",
                color = textColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "Versão ${BuildConfig.VERSION_NAME}",
                color = textColor.copy(alpha = 0.80f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = "Desenvolvido por Amsi72",
                color = accentColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "© 2026 Amsi72.\nTodos os direitos reservados.",
                color = textColor.copy(alpha = 0.72f),
                fontSize = 10.sp,
                lineHeight = 14.sp,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(accentColor)
                .clickable(onClick = onBack)
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Voltar ao teclado",
                color = accentText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ColorCustomizationPanel(
    themeConfig: CalculatorThemeConfig,
    textColor: Color,
    onThemeChange: (CalculatorThemeConfig) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Paletas prontas",
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CalculatorThemeRepository.presets.forEach { preset ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(preset.config.background)
                        .border(1.dp, textColor.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                        .clickable { onThemeChange(preset.config) }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(preset.swatch)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = preset.name,
                            color = preset.config.displayText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        ColorRowSelector(
            title = "Fundo da janela",
            options = CalculatorThemeRepository.backgroundOptions,
            selected = themeConfig.background,
            textColor = textColor,
            onSelect = { chosen ->
                onThemeChange(
                    themeConfig.copy(
                        background = chosen,
                        header = CalculatorThemeRepository.headerFor(chosen)
                    )
                )
            }
        )

        ColorRowSelector(
            title = "Display (visor)",
            options = CalculatorThemeRepository.displayOptions,
            selected = themeConfig.display,
            textColor = textColor,
            onSelect = { chosen ->
                onThemeChange(
                    themeConfig.copy(
                        display = chosen,
                        displayText = CalculatorThemeRepository.contrastTextFor(chosen)
                    )
                )
            }
        )

        ColorRowSelector(
            title = "Teclas numéricas (0–9)",
            options = CalculatorThemeRepository.numberKeyOptions,
            selected = themeConfig.keyNumber,
            textColor = textColor,
            onSelect = { chosen ->
                onThemeChange(
                    themeConfig.copy(
                        keyNumber = chosen,
                        keyNumberText = CalculatorThemeRepository.contrastTextFor(chosen)
                    )
                )
            }
        )

        ColorRowSelector(
            title = "Teclas de função (C, ⌫, %)",
            options = CalculatorThemeRepository.functionKeyOptions,
            selected = themeConfig.keyFunction,
            textColor = textColor,
            onSelect = { chosen ->
                onThemeChange(
                    themeConfig.copy(
                        keyFunction = chosen,
                        keyFunctionText = CalculatorThemeRepository.contrastTextFor(chosen)
                    )
                )
            }
        )

        ColorRowSelector(
            title = "Operadores (+, −, ×, ÷)",
            options = CalculatorThemeRepository.operatorKeyOptions,
            selected = themeConfig.keyOperator,
            textColor = textColor,
            onSelect = { chosen ->
                onThemeChange(
                    themeConfig.copy(
                        keyOperator = chosen,
                        keyOperatorText = CalculatorThemeRepository.contrastTextFor(chosen)
                    )
                )
            }
        )

        ColorRowSelector(
            title = "Tecla igual (=)",
            options = CalculatorThemeRepository.accentKeyOptions,
            selected = themeConfig.keyAccent,
            textColor = textColor,
            onSelect = { chosen ->
                onThemeChange(
                    themeConfig.copy(
                        keyAccent = chosen,
                        keyAccentText = CalculatorThemeRepository.contrastTextFor(chosen)
                    )
                )
            }
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(themeConfig.keyAccent)
                .clickable(onClick = onDone)
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Concluir e voltar ao teclado",
                color = themeConfig.keyAccentText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ColorRowSelector(
    title: String,
    options: List<ColorChoice>,
    selected: Color,
    textColor: Color,
    onSelect: (Color) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            color = textColor.copy(alpha = 0.85f),
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            options.forEach { option ->
                val isSelected = option.color == selected
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(option.color)
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) textColor else textColor.copy(alpha = 0.35f),
                            shape = CircleShape
                        )
                        .clickable { onSelect(option.color) }
                        .semantics { contentDescription = "$title: ${option.name}" }
                )
            }
        }
    }
}

@Composable
private fun WindowControl(
    label: String,
    tint: Color,
    description: String,
    size: androidx.compose.ui.unit.Dp = 26.dp,
    fontSize: androidx.compose.ui.unit.TextUnit = 14.sp,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Text(text = label, color = tint.copy(alpha = 0.9f), fontSize = fontSize)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CalculatorDisplay(
    state: CalcState,
    displayColor: Color,
    displayText: Color,
    accentColor: Color,
    copied: Boolean,
    onCopy: () -> Unit,
    onSelectHistoryItem: (HistoryItem) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sequenceItems = state.history
    val historyScrollState = rememberScrollState()

    LaunchedEffect(sequenceItems.size) {
        if (sequenceItems.isNotEmpty()) {
            historyScrollState.scrollTo(historyScrollState.maxValue)
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .background(displayColor)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        val compactDisplay = maxHeight < 105.dp || maxWidth < 210.dp
        val historyFont = if (compactDisplay) 9.sp else 11.sp
        val exprFont = if (compactDisplay) 9.sp else 11.sp
        val badgeFont = if (compactDisplay) 7.5.sp else 8.5.sp
        // Reserva ~40% da altura do display para a sequência (até ~2 linhas visíveis no modo reduzido)
        val maxHistoryHeight = (maxHeight * 0.42f).coerceAtLeast(if (compactDisplay) 16.dp else 22.dp)

        Column(modifier = Modifier.fillMaxSize()) {
            if (sequenceItems.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = maxHistoryHeight),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(displayText.copy(alpha = 0.10f))
                            .clickable(onClick = onClearHistory)
                            .padding(
                                horizontal = if (compactDisplay) 4.dp else 6.dp,
                                vertical = if (compactDisplay) 1.dp else 2.dp
                            )
                            .semantics { contentDescription = "Apagar histórico" }
                    ) {
                        Text(
                            text = "limpar",
                            color = displayText.copy(alpha = 0.65f),
                            fontSize = badgeFont,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.width(if (compactDisplay) 4.dp else 6.dp))

                    // Quebra de linha automática ao preencher a largura do display;
                    // rola verticalmente apenas quando ultrapassar o limite máximo de linhas
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(historyScrollState)
                    ) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(if (compactDisplay) 3.dp else 4.dp, Alignment.End),
                            verticalArrangement = Arrangement.spacedBy(if (compactDisplay) 1.dp else 2.dp)
                        ) {
                            sequenceItems.forEach { item ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .clickable { onSelectHistoryItem(item) }
                                        .padding(horizontal = 2.dp, vertical = 0.5.dp)
                                ) {
                                    Text(
                                        text = item.expression,
                                        color = displayText.copy(alpha = 0.82f),
                                        fontSize = historyFont,
                                        lineHeight = historyFont,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(
                    color = displayText.copy(alpha = 0.12f),
                    thickness = 0.5.dp,
                    modifier = Modifier.padding(vertical = if (compactDisplay) 1.5.dp else 3.dp)
                )
            }

            // Expressão ativa + botão copiar
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = state.expression.ifBlank { " " },
                    color = displayText.copy(alpha = 0.65f),
                    fontSize = exprFont,
                    lineHeight = exprFont,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f)
                )
                if (!state.error) {
                    Spacer(modifier = Modifier.width(if (compactDisplay) 5.dp else 8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(displayText.copy(alpha = 0.12f))
                            .clickable(onClick = onCopy)
                            .padding(
                                horizontal = if (compactDisplay) 5.dp else 7.dp,
                                vertical = if (compactDisplay) 1.dp else 2.dp
                            )
                    ) {
                        Text(
                            text = if (copied) "copiado" else "copiar",
                            color = if (copied) Color(0xFF22C55E) else displayText.copy(alpha = 0.8f),
                            fontSize = badgeFont,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Número principal / total: escala proporcionalmente e mantém altura mínima garantida para exibir o resultado de '='
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .heightIn(min = 22.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                val length = state.display.length.coerceAtLeast(1)
                val byWidth = maxWidth.value / (length * 0.64f)
                val byHeight = maxHeight.value * 0.78f
                val maxFont = if (sequenceItems.isNotEmpty()) 36f else 44f
                val fontSize = minOf(byWidth, byHeight)
                    .coerceIn(11f, maxFont)
                    .sp
                Text(
                    text = state.display,
                    color = if (state.error) Color(0xFFEF4444) else displayText,
                    fontSize = fontSize,
                    lineHeight = fontSize,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private enum class KeyKind {
    NUMBER,
    FUNCTION,
    OPERATOR,
    ACCENT
}

private data class KeySpec(
    val label: String,
    val kind: KeyKind,
    val action: () -> Unit
)

@Composable
private fun CalculatorKeypad(
    themeConfig: CalculatorThemeConfig,
    onDigit: (Char) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (Operator) -> Unit,
    onEquals: () -> Unit,
    onPercent: () -> Unit,
    onToggleSign: () -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rows = remember(
        onClear,
        onBackspace,
        onPercent,
        onOperator,
        onDigit,
        onToggleSign,
        onDecimal,
        onEquals
    ) {
        listOf(
            listOf(
                KeySpec("C", KeyKind.FUNCTION, onClear),
                KeySpec("⌫", KeyKind.FUNCTION, onBackspace),
                KeySpec("%", KeyKind.FUNCTION, onPercent),
                KeySpec("÷", KeyKind.OPERATOR) { onOperator(Operator.DIVIDE) }
            ),
            listOf(
                KeySpec("7", KeyKind.NUMBER) { onDigit('7') },
                KeySpec("8", KeyKind.NUMBER) { onDigit('8') },
                KeySpec("9", KeyKind.NUMBER) { onDigit('9') },
                KeySpec("×", KeyKind.OPERATOR) { onOperator(Operator.MULTIPLY) }
            ),
            listOf(
                KeySpec("4", KeyKind.NUMBER) { onDigit('4') },
                KeySpec("5", KeyKind.NUMBER) { onDigit('5') },
                KeySpec("6", KeyKind.NUMBER) { onDigit('6') },
                KeySpec("−", KeyKind.OPERATOR) { onOperator(Operator.SUBTRACT) }
            ),
            listOf(
                KeySpec("1", KeyKind.NUMBER) { onDigit('1') },
                KeySpec("2", KeyKind.NUMBER) { onDigit('2') },
                KeySpec("3", KeyKind.NUMBER) { onDigit('3') },
                KeySpec("+", KeyKind.OPERATOR) { onOperator(Operator.ADD) }
            ),
            listOf(
                KeySpec("±", KeyKind.NUMBER, onToggleSign),
                KeySpec("0", KeyKind.NUMBER) { onDigit('0') },
                KeySpec(".", KeyKind.NUMBER, onDecimal),
                KeySpec("=", KeyKind.ACCENT, onEquals)
            )
        )
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth()
    ) {
        val compactKeys = maxHeight < 180.dp || maxWidth < 210.dp
        val pad = if (compactKeys) 4.dp else 8.dp
        val gap = if (compactKeys) 3.dp else 6.dp
        val corner = if (compactKeys) 7.dp else 11.dp
        val keyHeightApprox = ((maxHeight.value - pad.value * 2 - gap.value * 4) / 5f).coerceAtLeast(16f)
        val keyWidthApprox = ((maxWidth.value - pad.value * 2 - gap.value * 3) / 4f).coerceAtLeast(24f)
        val baseFont = (minOf(keyHeightApprox * 0.48f, keyWidthApprox * 0.42f)).coerceIn(10f, 18f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = pad, end = pad, top = gap, bottom = pad),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    row.forEach { key ->
                        KeyButton(
                            key = key,
                            themeConfig = themeConfig,
                            cornerRadius = corner,
                            fontSize = if (key.kind == KeyKind.ACCENT) (baseFont + 1.5f).sp else baseFont.sp,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KeyButton(
    key: KeySpec,
    themeConfig: CalculatorThemeConfig,
    cornerRadius: androidx.compose.ui.unit.Dp = 11.dp,
    fontSize: androidx.compose.ui.unit.TextUnit = 18.sp,
    modifier: Modifier = Modifier
) {
    val background = when (key.kind) {
        KeyKind.NUMBER -> themeConfig.keyNumber
        KeyKind.FUNCTION -> themeConfig.keyFunction
        KeyKind.OPERATOR -> themeConfig.keyOperator
        KeyKind.ACCENT -> themeConfig.keyAccent
    }
    val foreground = when (key.kind) {
        KeyKind.NUMBER -> themeConfig.keyNumberText
        KeyKind.FUNCTION -> themeConfig.keyFunctionText
        KeyKind.OPERATOR -> themeConfig.keyOperatorText
        KeyKind.ACCENT -> themeConfig.keyAccentText
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(background)
            .clickable(onClick = key.action),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = key.label,
            color = foreground,
            fontSize = fontSize,
            lineHeight = fontSize,
            fontWeight = if (key.kind == KeyKind.ACCENT || key.kind == KeyKind.OPERATOR) {
                FontWeight.Bold
            } else {
                FontWeight.Medium
            }
        )
    }
}

@Composable
private fun CalculatorBubble(
    accentColor: Color,
    accentText: Color,
    onRestore: () -> Unit,
    onDrag: (Float, Float) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { onRestore() }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDrag(dragAmount.x, dragAmount.y)
                }
            },
        color = accentColor,
        shape = CircleShape,
        border = BorderStroke(1.dp, accentText.copy(alpha = 0.4f))
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "=",
                color = accentText,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ResizeHandle(
    tint: Color,
    modifier: Modifier = Modifier,
    onResize: (Float, Float) -> Unit
) {
    Box(
        modifier = modifier
            .size(32.dp)
            .semantics { contentDescription = "Redimensionar calculadora" }
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onResize(dragAmount.x, dragAmount.y)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = size.width / 5f
            for (index in 1..3) {
                drawLine(
                    color = tint,
                    start = Offset(size.width - index * step, size.height),
                    end = Offset(size.width, size.height - index * step),
                    strokeWidth = 2.2f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}
