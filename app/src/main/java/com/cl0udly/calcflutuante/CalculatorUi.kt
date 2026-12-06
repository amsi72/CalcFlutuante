package com.cl0udly.calcflutuante

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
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

private val OverlayBackground = Color(0xFF12151C)
private val OverlayHeader = Color(0xFF1B1F28)
private val OverlayDisplay = Color(0xFF161922)
private val KeyNumber = Color(0xFF252A35)
private val KeyFunction = Color(0xFF323846)
private val KeyOperator = Color(0xFF293858)
private val KeyAccent = Color(0xFF4C7DFF)
private val OverlayText = Color(0xFFF4F6FB)
private val OverlayTextDim = Color(0xFF9AA3B5)
private val OverlayBorder = Color(0x33FFFFFF)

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
    onCycleOpacity: () -> Unit
) {
    CalcFlutuanteTheme(darkTheme = true) {
        if (minimized) {
            CalculatorBubble(onRestore = onRestore, onDrag = onDrag)
        } else {
            CalculatorPanel(
                state = state,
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
                onCycleOpacity = onCycleOpacity
            )
        }
    }
}

@Composable
private fun CalculatorPanel(
    state: CalcState,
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
    onCycleOpacity: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = OverlayBackground,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, OverlayBorder)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                CalculatorHeader(
                    onDrag = onDrag,
                    onMinimize = onMinimize,
                    onClose = onClose,
                    onCycleOpacity = onCycleOpacity
                )
                CalculatorDisplay(
                    state = state,
                    copied = copied,
                    onCopy = onCopy,
                    modifier = Modifier.weight(0.34f)
                )
                CalculatorKeypad(
                    onDigit = onDigit,
                    onDecimal = onDecimal,
                    onOperator = onOperator,
                    onEquals = onEquals,
                    onPercent = onPercent,
                    onToggleSign = onToggleSign,
                    onClear = onClear,
                    onBackspace = onBackspace,
                    modifier = Modifier.weight(0.66f)
                )
            }
            ResizeHandle(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp),
                onResize = onResize
            )
        }
    }
}

@Composable
private fun CalculatorHeader(
    onDrag: (Float, Float) -> Unit,
    onMinimize: () -> Unit,
    onClose: () -> Unit,
    onCycleOpacity: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(38.dp)
            .background(OverlayHeader)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDrag(dragAmount.x, dragAmount.y)
                }
            }
            .padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "☁",
            color = Color(0xFF9CB6FF),
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "CalcFlutuante",
            color = OverlayTextDim,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        WindowControl(label = "◐", description = "Alterar opacidade", onClick = onCycleOpacity)
        WindowControl(label = "–", description = "Minimizar", onClick = onMinimize)
        WindowControl(label = "✕", description = "Fechar calculadora", onClick = onClose)
    }
}

@Composable
private fun WindowControl(
    label: String,
    description: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Text(text = label, color = OverlayTextDim, fontSize = 14.sp)
    }
}

@Composable
private fun CalculatorDisplay(
    state: CalcState,
    copied: Boolean,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(OverlayDisplay)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = state.expression.ifBlank { " " },
                color = OverlayTextDim,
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
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x1AFFFFFF))
                        .clickable(onClick = onCopy)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (copied) "copiado" else "copiar",
                        color = if (copied) Color(0xFF7BD88F) else OverlayTextDim,
                        fontSize = 9.sp
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.CenterEnd
        ) {
            val length = state.display.length.coerceAtLeast(1)
            val fontSize = (maxWidth.value / (length * 0.62f))
                .coerceIn(16f, 46f)
                .sp
            Text(
                text = state.display,
                color = if (state.error) Color(0xFFFF8A80) else OverlayText,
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
    val rows = listOf(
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

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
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
    modifier: Modifier = Modifier
) {
    val background = when (key.kind) {
        KeyKind.NUMBER -> KeyNumber
        KeyKind.FUNCTION -> KeyFunction
        KeyKind.OPERATOR -> KeyOperator
        KeyKind.ACCENT -> KeyAccent
    }
    val foreground = when (key.kind) {
        KeyKind.OPERATOR -> Color(0xFFB8C8FF)
        KeyKind.ACCENT -> Color.White
        else -> OverlayText
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(background)
            .clickable(onClick = key.action),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = key.label,
            color = foreground,
            fontSize = if (key.kind == KeyKind.ACCENT) 20.sp else 18.sp,
            fontWeight = if (key.kind == KeyKind.ACCENT) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun CalculatorBubble(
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
        color = KeyAccent,
        shape = CircleShape,
        border = BorderStroke(1.dp, Color(0x66FFFFFF))
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "=",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ResizeHandle(
    modifier: Modifier = Modifier,
    onResize: (Float, Float) -> Unit
) {
    val tint = Color(0x80FFFFFF)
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
