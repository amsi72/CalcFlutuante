package com.cl0udly.calcflutuante

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

data class CalcTheme(
    val name: String,
    val background: Color,
    val displayBg: Color,
    val displayText: Color,
    val numberBtnBg: Color,
    val numberBtnText: Color,
    val operatorBtnBg: Color,
    val operatorBtnText: Color,
    val utilityBtnBg: Color,
    val utilityBtnText: Color,
    val accentBtnBg: Color,
    val accentBtnText: Color
)

val PresetCalcThemes = listOf(
    CalcTheme(
        name = "Escuro Clássico",
        background = Color(0xFF1A1D24),
        displayBg = Color(0xFF12141A),
        displayText = Color(0xFFF4F6FA),
        numberBtnBg = Color(0xFF282D38),
        numberBtnText = Color(0xFFF4F6FA),
        operatorBtnBg = Color(0xFF343B4A),
        operatorBtnText = Color(0xFF64B5F6),
        utilityBtnBg = Color(0xFF232833),
        utilityBtnText = Color(0xFFB0BEC5),
        accentBtnBg = Color(0xFF1E88E5),
        accentBtnText = Color(0xFFFFFFFF)
    ),
    CalcTheme(
        name = "Saturno Órbita",
        background = Color(0xFF23303D),
        displayBg = Color(0xFFCBD4CC),
        displayText = Color(0xFF1B242B),
        numberBtnBg = Color(0xFFEAE8E1),
        numberBtnText = Color(0xFF1F2A33),
        operatorBtnBg = Color(0xFF4F6B7A),
        operatorBtnText = Color(0xFFF7F6F1),
        utilityBtnBg = Color(0xFF374C59),
        utilityBtnText = Color(0xFFDCE4E8),
        accentBtnBg = Color(0xFFD9A441),
        accentBtnText = Color(0xFF1B242B)
    ),
    CalcTheme(
        name = "Claro Minimal",
        background = Color(0xFFF5F6F8),
        displayBg = Color(0xFFFFFFFF),
        displayText = Color(0xFF181C22),
        numberBtnBg = Color(0xFFE6E9EF),
        numberBtnText = Color(0xFF181C22),
        operatorBtnBg = Color(0xFFD6DFEC),
        operatorBtnText = Color(0xFF1565C0),
        utilityBtnBg = Color(0xFFDCE1E8),
        utilityBtnText = Color(0xFF455A64),
        accentBtnBg = Color(0xFF1976D2),
        accentBtnText = Color(0xFFFFFFFF)
    ),
    CalcTheme(
        name = "Esmeralda",
        background = Color(0xFF10221E),
        displayBg = Color(0xFF0A1714),
        displayText = Color(0xFFE6F4F1),
        numberBtnBg = Color(0xFF1A352F),
        numberBtnText = Color(0xFFE6F4F1),
        operatorBtnBg = Color(0xFF244A41),
        operatorBtnText = Color(0xFF69F0AE),
        utilityBtnBg = Color(0xFF162D28),
        utilityBtnText = Color(0xFF90B8AF),
        accentBtnBg = Color(0xFF00BFA5),
        accentBtnText = Color(0xFF071915)
    )
)

private val CloseButtonRed = Color(0xFFE53935)
private val CloseButtonRedContainer = Color(0x33E53935)

private fun evalExprString(expr: String): String? {
    if (expr.isBlank()) return null
    return try {
        val raw = CalculatorEngine.evaluate(expr)
        raw?.toString()
    } catch (_: Throwable) {
        null
    }
}

@Composable
fun FloatingCalculatorContent(
    versionName: String = "1.0.3",
    initialTheme: CalcTheme = PresetCalcThemes[1],
    initialOpacity: Float = 0.96f,
    onThemeChanged: (CalcTheme) -> Unit = {},
    onOpacityChanged: (Float) -> Unit = {},
    onDragWindow: (dx: Float, dy: Float) -> Unit = { _, _ -> },
    onResizeWindow: (dw: Float, dh: Float) -> Unit = { _, _ -> },
    onMinimize: () -> Unit = {},
    onClose: () -> Unit = {},
    onCheckAndInstallUpdate: (suspend (onProgress: (String) -> Unit) -> String)? = null
) {
    var currentTheme by remember { mutableStateOf(initialTheme) }
    var opacity by remember { mutableFloatStateOf(initialOpacity.coerceIn(0.35f, 1.0f)) }
    var menuExpanded by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    var expression by remember { mutableStateOf("") }
    var historyLines by remember { mutableStateOf(listOf<String>()) }
    var resultText by remember { mutableStateOf("0") }
    var justEvaluated by remember { mutableStateOf(false) }

    val clipboardManager = LocalClipboardManager.current
    val historyScroll = rememberScrollState()

    LaunchedEffect(historyLines.size) {
        historyScroll.animateScrollTo(historyScroll.maxValue)
    }

    fun appendToken(token: String) {
        val isOperator = token in listOf("+", "-", "×", "÷", "%")
        if (justEvaluated) {
            expression = if (isOperator) resultText + token else token
            justEvaluated = false
        } else {
            expression += token
        }
        val preview = evalExprString(expression)
        if (preview != null) {
            resultText = preview
        }
    }

    fun handleClear() {
        expression = ""
        resultText = "0"
        justEvaluated = false
    }

    fun handleClearAll() {
        expression = ""
        historyLines = emptyList()
        resultText = "0"
        justEvaluated = false
    }

    fun handleBackspace() {
        if (justEvaluated) {
            justEvaluated = false
            return
        }
        if (expression.isNotEmpty()) {
            expression = expression.dropLast(1)
            resultText = if (expression.isEmpty()) {
                "0"
            } else {
                evalExprString(expression) ?: resultText
            }
        }
    }

    fun handleEquals() {
        if (expression.isBlank()) return
        val evaluated = evalExprString(expression) ?: "Erro"
        historyLines = historyLines + "$expression = $evaluated"
        resultText = evaluated
        justEvaluated = true
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(18.dp)),
            shape = RoundedCornerShape(18.dp),
            color = currentTheme.background.copy(alpha = opacity),
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 8.dp, top = 8.dp, end = 8.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp)
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                onDragWindow(dragAmount.x, dragAmount.y)
                            }
                        },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Box {
                            IconButton(
                                onClick = { menuExpanded = true },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Opções",
                                    tint = currentTheme.displayText.copy(alpha = 0.85f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Cores") },
                                    onClick = {
                                        menuExpanded = false
                                        showThemeDialog = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Sobre") },
                                    onClick = {
                                        menuExpanded = false
                                        showAboutDialog = true
                                    }
                                )
                            }
                        }

                        Text(
                            text = "CalcFlutuante",
                            color = currentTheme.displayText.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = onMinimize,
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(currentTheme.displayText.copy(alpha = 0.10f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Remove,
                                contentDescription = "Minimizar",
                                tint = currentTheme.displayText,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(CloseButtonRedContainer)
                                .border(1.dp, CloseButtonRed.copy(alpha = 0.65f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Fechar",
                                tint = CloseButtonRed,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.32f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(currentTheme.displayBg.copy(alpha = (opacity + 0.04f).coerceAtMost(1f)))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                val textToCopy = if (expression.isNotBlank() && !justEvaluated) {
                                    "$expression = $resultText"
                                } else {
                                    resultText
                                }
                                clipboardManager.setText(AnnotatedString(textToCopy))
                            },
                            modifier = Modifier.size(22.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copiar resultado",
                                tint = currentTheme.displayText.copy(alpha = 0.65f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(
                            onClick = { handleClearAll() },
                            modifier = Modifier.size(22.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Limpar histórico",
                                tint = currentTheme.displayText.copy(alpha = 0.65f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(historyScroll),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        historyLines.forEach { line ->
                            Text(
                                text = line,
                                color = currentTheme.displayText.copy(alpha = 0.60f),
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (expression.isNotEmpty()) {
                            Text(
                                text = expression,
                                color = currentTheme.displayText.copy(alpha = 0.85f),
                                fontSize = 14.sp,
                                fontFamily = FontFamily.Monospace,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Text(
                        text = resultText,
                        color = currentTheme.displayText,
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
                        CalcKey("C", currentTheme.utilityBtnBg, currentTheme.utilityBtnText, Modifier.weight(1f)) { handleClear() }
                        CalcKey("%", currentTheme.utilityBtnBg, currentTheme.utilityBtnText, Modifier.weight(1f)) { appendToken("%") }
                        Button(
                            onClick = { handleBackspace() },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = currentTheme.utilityBtnBg,
                                contentColor = currentTheme.utilityBtnText
                            )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Backspace,
                                contentDescription = "Apagar",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        CalcKey("÷", currentTheme.operatorBtnBg, currentTheme.operatorBtnText, Modifier.weight(1f)) { appendToken("÷") }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        CalcKey("7", currentTheme.numberBtnBg, currentTheme.numberBtnText, Modifier.weight(1f)) { appendToken("7") }
                        CalcKey("8", currentTheme.numberBtnBg, currentTheme.numberBtnText, Modifier.weight(1f)) { appendToken("8") }
                        CalcKey("9", currentTheme.numberBtnBg, currentTheme.numberBtnText, Modifier.weight(1f)) { appendToken("9") }
                        CalcKey("×", currentTheme.operatorBtnBg, currentTheme.operatorBtnText, Modifier.weight(1f)) { appendToken("×") }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        CalcKey("4", currentTheme.numberBtnBg, currentTheme.numberBtnText, Modifier.weight(1f)) { appendToken("4") }
                        CalcKey("5", currentTheme.numberBtnBg, currentTheme.numberBtnText, Modifier.weight(1f)) { appendToken("5") }
                        CalcKey("6", currentTheme.numberBtnBg, currentTheme.numberBtnText, Modifier.weight(1f)) { appendToken("6") }
                        CalcKey("-", currentTheme.operatorBtnBg, currentTheme.operatorBtnText, Modifier.weight(1f)) { appendToken("-") }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        CalcKey("1", currentTheme.numberBtnBg, currentTheme.numberBtnText, Modifier.weight(1f)) { appendToken("1") }
                        CalcKey("2", currentTheme.numberBtnBg, currentTheme.numberBtnText, Modifier.weight(1f)) { appendToken("2") }
                        CalcKey("3", currentTheme.numberBtnBg, currentTheme.numberBtnText, Modifier.weight(1f)) { appendToken("3") }
                        CalcKey("+", currentTheme.operatorBtnBg, currentTheme.operatorBtnText, Modifier.weight(1f)) { appendToken("+") }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CalcKey("(", currentTheme.utilityBtnBg, currentTheme.utilityBtnText, Modifier.weight(0.75f)) { appendToken("(") }
                        CalcKey(")", currentTheme.utilityBtnBg, currentTheme.utilityBtnText, Modifier.weight(0.75f)) { appendToken(")") }
                        CalcKey("0", currentTheme.numberBtnBg, currentTheme.numberBtnText, Modifier.weight(1f)) { appendToken("0") }
                        CalcKey(".", currentTheme.numberBtnBg, currentTheme.numberBtnText, Modifier.weight(0.75f)) { appendToken(".") }
                        CalcKey("=", currentTheme.accentBtnBg, currentTheme.accentBtnText, Modifier.weight(1f)) { handleEquals() }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(28.dp)
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        onResizeWindow(dragAmount.x, dragAmount.y)
                    }
                },
            contentAlignment = Alignment.BottomEnd
        ) {
            val gripColor = currentTheme.displayText.copy(alpha = 0.55f)
            Canvas(
                modifier = Modifier
                    .padding(end = 5.dp, bottom = 5.dp)
                    .size(12.dp)
            ) {
                drawLine(
                    color = gripColor,
                    start = Offset(size.width * 0.35f, size.height),
                    end = Offset(size.width, size.height * 0.35f),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = gripColor,
                    start = Offset(size.width * 0.70f, size.height),
                    end = Offset(size.width, size.height * 0.70f),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }

    if (showThemeDialog) {
        ThemeAndOpacityDialog(
            currentTheme = currentTheme,
            opacity = opacity,
            onSelectTheme = { selected ->
                currentTheme = selected
                onThemeChanged(selected)
            },
            onOpacityChange = { newValue ->
                opacity = newValue
                onOpacityChanged(newValue)
            },
            onDismiss = { showThemeDialog = false }
        )
    }

    if (showAboutDialog) {
        AboutDialog(
            versionName = versionName,
            onCheckAndInstallUpdate = onCheckAndInstallUpdate,
            onDismiss = { showAboutDialog = false }
        )
    }
}

@Composable
fun FloatingCalculatorWindow(
    versionName: String = "1.0.3",
    initialTheme: CalcTheme = PresetCalcThemes[1],
    initialOpacity: Float = 0.96f,
    onThemeChanged: (CalcTheme) -> Unit = {},
    onOpacityChanged: (Float) -> Unit = {},
    onDragWindow: (dx: Float, dy: Float) -> Unit = { _, _ -> },
    onResizeWindow: (dw: Float, dh: Float) -> Unit = { _, _ -> },
    onMinimize: () -> Unit = {},
    onClose: () -> Unit = {},
    onCheckAndInstallUpdate: (suspend (onProgress: (String) -> Unit) -> String)? = null
) {
    FloatingCalculatorContent(
        versionName = versionName,
        initialTheme = initialTheme,
        initialOpacity = initialOpacity,
        onThemeChanged = onThemeChanged,
        onOpacityChanged = onOpacityChanged,
        onDragWindow = onDragWindow,
        onResizeWindow = onResizeWindow,
        onMinimize = onMinimize,
        onClose = onClose,
        onCheckAndInstallUpdate = onCheckAndInstallUpdate
    )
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
private fun ThemeAndOpacityDialog(
    currentTheme: CalcTheme,
    opacity: Float,
    onSelectTheme: (CalcTheme) -> Unit,
    onOpacityChange: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Cores e Opacidade", fontWeight = FontWeight.Bold)
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Voltar para a calculadora"
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Temas predefinidos:", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                PresetCalcThemes.forEach { preset ->
                    val selected = preset.name == currentTheme.name
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectTheme(preset) },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.35f)
                        ),
                        color = preset.background
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = preset.name,
                                color = preset.numberBtnText,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(Modifier.size(12.dp).clip(CircleShape).background(preset.utilityBtnBg))
                                Box(Modifier.size(12.dp).clip(CircleShape).background(preset.operatorBtnBg))
                                Box(Modifier.size(12.dp).clip(CircleShape).background(preset.accentBtnBg))
                            }
                        }
                    }
                }

                HorizontalDivider()

                Text(
                    text = "Opacidade da janela: ${(opacity * 100).toInt()}%",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Slider(
                    value = opacity,
                    onValueChange = { onOpacityChange(it.coerceIn(0.35f, 1.0f)) },
                    valueRange = 0.35f..1.0f,
                    colors = SliderDefaults.colors()
                )
            }
        },
        confirmButton = {}
    )
}

@Composable
private fun AboutActionItem(
    icon: ImageVector,
    label: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
        )
    }
}

@Composable
private fun AboutDialog(
    versionName: String,
    onCheckAndInstallUpdate: (suspend (onProgress: (String) -> Unit) -> String)?,
    onDismiss: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    var updateStatus by remember { mutableStateOf<String?>(null) }
    var isChecking by remember { mutableStateOf(false) }

    val changelogEntries = remember {
        listOf(
            "v1.0.3" to listOf(
                "Novo ícone adaptativo com identidade visual Saturno Órbita.",
                "Alça de redimensionamento isolada no canto inferior direito sem interferir nas teclas.",
                "Separação visual das teclas em três grupos: operadores básicos, igual e funções de limpeza/porcentagem.",
                "Navegação superior por ícone de retorno e ações limpas na tela Sobre."
            ),
            "v1.0.2" to listOf(
                "Atualização visual do aplicativo e inclusão do tema Saturno Órbita.",
                "Destaque em vermelho no botão de fechar (X)."
            ),
            "v1.0.1" to listOf(
                "Atualização direta sobre instalações existentes mantendo temas e preferências.",
                "Verificação e instalação interna de atualizações centralizada na tela Sobre."
            ),
            "v1.0.0" to listOf(
                "Lançamento inicial com janela sobreposta redimensionável, histórico contínuo, temas e opacidade."
            )
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Sobre o CalcFlutuante", fontWeight = FontWeight.Bold)
                    Text(
                        text = "Versão $versionName",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Voltar para a calculadora"
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Calculadora flutuante para Android com janela redimensionável, histórico contínuo e temas personalizáveis.",
                    fontSize = 13.sp
                )

                AboutActionItem(
                    icon = Icons.Outlined.Code,
                    label = "Contribuir no GitHub",
                    onClick = { uriHandler.openUri("https://github.com/amsi72/CalcFlutuante") }
                )

                AboutActionItem(
                    icon = Icons.Outlined.Email,
                    label = "Contato por e-mail",
                    onClick = { uriHandler.openUri("mailto:calc@111072.xyz?subject=Feedback%20CalcFlutuante%20v$versionName") }
                )

                if (onCheckAndInstallUpdate != null) {
                    AboutActionItem(
                        icon = Icons.Outlined.SystemUpdate,
                        label = if (isChecking) "Verificando atualizações..." else "Verificar atualização",
                        enabled = !isChecking,
                        onClick = {
                            if (!isChecking) {
                                isChecking = true
                                updateStatus = "Verificando atualizações..."
                                scope.launch {
                                    updateStatus = onCheckAndInstallUpdate { progress ->
                                        updateStatus = progress
                                    }
                                    isChecking = false
                                }
                            }
                        }
                    )
                }

                if (updateStatus != null) {
                    Text(
                        text = updateStatus!!,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                HorizontalDivider()

                Text("Histórico de Versões", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                changelogEntries.forEach { (ver, notes) ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(ver, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        notes.forEach { note ->
                            Text("• $note", fontSize = 12.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {}
    )
}
