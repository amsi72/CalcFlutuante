package com.cl0udly.calcflutuante

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
    onBackspace: () -> Unit,
    onCopy: () -> Unit,
    onDrag: (Float, Float) -> Unit,
    onResize: (Float, Float) -> Unit,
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
                onBackspace = onBackspace,
                onCopy = onCopy,
                onDrag = onDrag,
                onResize = onResize,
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
    onBackspace: () -> Unit,
    onCopy: () -> Unit,
    onDrag: (Float, Float) -> Unit,
    onResize: (Float, Float) -> Unit,
    onMinimize: () -> Unit,
    onClose: () -> Unit,
    onTransparencyChange: (Float) -> Unit,
    onThemeChange: (CalculatorThemeConfig) -> Unit
) {
    var showColorEditor by remember { mutableStateOf(false) }
    val headerText = CalculatorThemeRepository.contrastTextFor(themeConfig.header)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = themeConfig.background,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, headerText.copy(alpha = 0.22f))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                CalculatorHeader(
                    headerColor = themeConfig.header,
                    headerText = headerText,
                    accentColor = themeConfig.keyOperator,
                    colorEditorOpen = showColorEditor,
                    onToggleColorEditor = { showColorEditor = !showColorEditor },
                    onDrag = onDrag,
                    onMinimize = onMinimize,
                    onClose = onClose
                )

                OpacitySliderBar(
                    transparency = transparency,
                    headerColor = themeConfig.header,
                    textColor = headerText,
                    accentColor = themeConfig.keyOperator,
                    onTransparencyChange = onTransparencyChange
                )

                if (showColorEditor) {
                    ColorCustomizationPanel(
                        themeConfig = themeConfig,
                        textColor = CalculatorThemeRepository.contrastTextFor(themeConfig.background),
                        onThemeChange = onThemeChange,
                        onDone = { showColorEditor = false },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                } else {
                    CalculatorDisplay(
                        state = state,
                        displayColor = themeConfig.display,
                        displayText = themeConfig.displayText,
                        copied = copied,
                        onCopy = onCopy,
                        modifier = Modifier.weight(0.32f)
                    )
                    CalculatorKeypad(
                        themeConfig = themeConfig,
                        onDigit = onDigit,
                        onDecimal = onDecimal,
                        onOperator = onOperator,
                        onEquals = onEquals,
                        onPercent = onPercent,
                        onToggleSign = onToggleSign,
                        onClear = onClear,
                        onBackspace = onBackspace,
                        modifier = Modifier.weight(0.68f)
                    )
                }
            }

            ResizeHandle(
                tint = headerText.copy(alpha = 0.55f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(3.dp),
                onResize = onResize
            )
        }
    }
}

@Composable
private fun CalculatorHeader(
    headerColor: Color,
    headerText: Color,
    accentColor: Color,
    colorEditorOpen: Boolean,
    onToggleColorEditor: () -> Unit,
    onDrag: (Float, Float) -> Unit,
    onMinimize: () -> Unit,
    onClose: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .background(headerColor)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDrag(dragAmount.x, dragAmount.y)
                }
            }
            .padding(start = 10.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "CalcFlutuante",
            color = headerText.copy(alpha = 0.85f),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(if (colorEditorOpen) accentColor else headerText.copy(alpha = 0.12f))
                .clickable(onClick = onToggleColorEditor)
                .padding(horizontal = 7.dp, vertical = 3.dp)
                .semantics { contentDescription = "Personalizar cores" }
        ) {
            Text(
                text = if (colorEditorOpen) "Teclado" else "Cores",
                color = if (colorEditorOpen) {
                    CalculatorThemeRepository.contrastTextFor(accentColor)
                } else {
                    headerText
                },
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.width(2.dp))
        WindowControl(
            label = "–",
            tint = headerText,
            description = "Minimizar",
            onClick = onMinimize
        )
        WindowControl(
            label = "✕",
            tint = headerText,
            description = "Fechar calculadora",
            onClick = onClose
        )
    }
}

@Composable
private fun OpacitySliderBar(
    transparency: Float,
    headerColor: Color,
    textColor: Color,
    accentColor: Color,
    onTransparencyChange: (Float) -> Unit
) {
    val percent = (transparency * 100f).roundToInt().coerceIn(0, 90)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp)
            .background(headerColor.copy(alpha = 0.85f))
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Opac.",
            color = textColor.copy(alpha = 0.72f),
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium
        )
        Slider(
            value = transparency,
            onValueChange = { onTransparencyChange(it.coerceIn(0f, 0.90f)) },
            valueRange = 0f..0.90f,
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = accentColor,
                inactiveTrackColor = textColor.copy(alpha = 0.25f)
            ),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 6.dp)
                .semantics { contentDescription = "Controle deslizante de opacidade" }
        )
        Text(
            text = "$percent%",
            color = textColor.copy(alpha = 0.85f),
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
            modifier = Modifier.width(26.dp)
        )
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
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Text(text = label, color = tint.copy(alpha = 0.85f), fontSize = 13.sp)
    }
}

@Composable
private fun CalculatorDisplay(
    state: CalcState,
    displayColor: Color,
    displayText: Color,
    copied: Boolean,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(displayColor)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = state.expression.ifBlank { " " },
                color = displayText.copy(alpha = 0.65f),
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )
            if (!state.error) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(displayText.copy(alpha = 0.12f))
                        .clickable(onClick = onCopy)
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (copied) "copiado" else "copiar",
                        color = if (copied) Color(0xFF22C55E) else displayText.copy(alpha = 0.8f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.CenterEnd
        ) {
            val length = state.display.length.coerceAtLeast(1)
            val fontSize = (maxWidth.value / (length * 0.62f))
                .coerceIn(16f, 44f)
                .sp
            Text(
                text = state.display,
                color = if (state.error) Color(0xFFEF4444) else displayText,
                fontSize = fontSize,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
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

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 8.dp, top = 6.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                row.forEach { key ->
                    KeyButton(
                        key = key,
                        themeConfig = themeConfig,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun KeyButton(
    key: KeySpec,
    themeConfig: CalculatorThemeConfig,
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
            .clip(RoundedCornerShape(11.dp))
            .background(background)
            .clickable(onClick = key.action),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = key.label,
            color = foreground,
            fontSize = if (key.kind == KeyKind.ACCENT) 20.sp else 18.sp,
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
