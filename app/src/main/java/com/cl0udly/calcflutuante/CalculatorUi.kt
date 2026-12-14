package com.cl0udly.calcflutuante

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val CloseButtonRed = Color(0xFFE53935)
private val CloseButtonRedContainer = Color(0x33E53935)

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
    onResizeEdge: (dx: Float, dy: Float, fromLeft: Boolean, fromTop: Boolean) -> Unit,
    onMinimize: () -> Unit,
    onRestore: () -> Unit,
    onClose: () -> Unit,
    availableUpdate: UpdateInfo?,
    checkingUpdate: Boolean,
    downloadingUpdate: Boolean,
    downloadProgress: Int,
    updateFeedback: String?,
    onCheckUpdate: () -> Unit,
    onInstallUpdate: (UpdateInfo) -> Unit,
    onDismissUpdate: () -> Unit,
    onOpenGitHub: () -> Unit,
    onReportFeedback: () -> Unit,
    onTransparencyChange: (Float) -> Unit,
    onThemeChange: (CalculatorThemeConfig) -> Unit
) {
    val windowAlpha = (1f - transparency).coerceIn(0.15f, 1f)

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
                .clickable(onClick = onRestore),
            shape = CircleShape,
            color = themeConfig.keyAccent.copy(alpha = windowAlpha.coerceAtLeast(0.75f)),
            shadowElevation = 6.dp,
            border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.25f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Calculate,
                    contentDescription = "Restaurar calculadora",
                    tint = themeConfig.keyAccentText,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        return
    }

    var menuExpanded by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val historyScroll = rememberScrollState()
    LaunchedEffect(state.history.size) {
        historyScroll.animateScrollTo(historyScroll.maxValue)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(18.dp)),
            shape = RoundedCornerShape(18.dp),
            color = themeConfig.background.copy(alpha = windowAlpha),
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 8.dp, top = 8.dp, end = 8.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Barra superior arrastável
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(themeConfig.header.copy(alpha = windowAlpha))
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                onDrag(dragAmount.x, dragAmount.y)
                            }
                        }
                        .padding(horizontal = 4.dp),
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
                                    tint = themeConfig.displayText.copy(alpha = 0.85f),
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
                            color = themeConfig.displayText.copy(alpha = 0.88f),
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
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(themeConfig.displayText.copy(alpha = 0.12f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Remove,
                                contentDescription = "Minimizar",
                                tint = themeConfig.displayText,
                                modifier = Modifier.size(15.dp)
                            )
                        }

                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(CloseButtonRedContainer)
                                .border(1.dp, CloseButtonRed.copy(alpha = 0.7f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Fechar",
                                tint = CloseButtonRed,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }

                // Visor com histórico e ações rápidas
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.32f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(themeConfig.display.copy(alpha = (windowAlpha + 0.06f).coerceAtMost(1f)))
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

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = onCopy,
                                modifier = Modifier.size(22.dp)
                            ) {
                                Icon(
                                    imageVector = if (copied) Icons.Default.Check else Icons.Default.ContentCopy,
                                    contentDescription = "Copiar",
                                    tint = if (copied) themeConfig.keyAccent else themeConfig.displayText.copy(alpha = 0.7f),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            IconButton(
                                onClick = onClearHistory,
                                modifier = Modifier.size(22.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteSweep,
                                    contentDescription = "Limpar histórico",
                                    tint = themeConfig.displayText.copy(alpha = 0.7f),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    if (state.expression.isNotEmpty()) {
                        Text(
                            text = state.expression,
                            color = themeConfig.displayText.copy(alpha = 0.72f),
                            fontSize = 13.sp,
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
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Teclado com separação de cores em três grupos:
                // 1) Funções (C, %, apagar, ±): keyFunction
                // 2) Operadores básicos (÷, ×, −, +): keyOperator
                // 3) Igual (=): keyAccent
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
                        CalcKey("±", themeConfig.keyFunction, themeConfig.keyFunctionText, Modifier.weight(1f), onToggleSign)
                        CalcKey("0", themeConfig.keyNumber, themeConfig.keyNumberText, Modifier.weight(1f)) { onDigit('0') }
                        CalcKey(".", themeConfig.keyNumber, themeConfig.keyNumberText, Modifier.weight(1f), onDecimal)
                        CalcKey("=", themeConfig.keyAccent, themeConfig.keyAccentText, Modifier.weight(1f), onEquals)
                    }
                }
            }
        }

        // Alça de redimensionamento isolada no canto inferior direito (fora da área clicável das teclas)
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
            val gripColor = themeConfig.displayText.copy(alpha = 0.55f)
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
        ThemeAndTransparencyDialog(
            themeConfig = themeConfig,
            transparency = transparency,
            onThemeChange = onThemeChange,
            onTransparencyChange = onTransparencyChange,
            onDismiss = { showThemeDialog = false }
        )
    }

    if (showAboutDialog) {
        AboutDialog(
            availableUpdate = availableUpdate,
            checkingUpdate = checkingUpdate,
            downloadingUpdate = downloadingUpdate,
            downloadProgress = downloadProgress,
            updateFeedback = updateFeedback,
            onCheckUpdate = onCheckUpdate,
            onInstallUpdate = onInstallUpdate,
            onDismissUpdate = onDismissUpdate,
            onOpenGitHub = onOpenGitHub,
            onReportFeedback = onReportFeedback,
            onDismiss = { showAboutDialog = false }
        )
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
private fun ThemeAndTransparencyDialog(
    themeConfig: CalculatorThemeConfig,
    transparency: Float,
    onThemeChange: (CalculatorThemeConfig) -> Unit,
    onTransparencyChange: (Float) -> Unit,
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
                Text("Cores e Transparência", fontWeight = FontWeight.Bold)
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
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Temas predefinidos:", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                CalculatorThemeRepository.presets.forEach { preset ->
                    val selected = preset.config == themeConfig
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onThemeChange(preset.config) },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.35f)
                        ),
                        color = preset.config.background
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
                                color = preset.config.keyNumberText,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(Modifier.size(12.dp).clip(CircleShape).background(preset.config.keyFunction))
                                Box(Modifier.size(12.dp).clip(CircleShape).background(preset.config.keyOperator))
                                Box(Modifier.size(12.dp).clip(CircleShape).background(preset.config.keyAccent))
                            }
                        }
                    }
                }

                HorizontalDivider()

                Text(
                    text = "Transparência: ${(transparency * 100).toInt()}%",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Slider(
                    value = transparency,
                    onValueChange = onTransparencyChange,
                    valueRange = 0f..0.85f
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
    availableUpdate: UpdateInfo?,
    checkingUpdate: Boolean,
    downloadingUpdate: Boolean,
    downloadProgress: Int,
    updateFeedback: String?,
    onCheckUpdate: () -> Unit,
    onInstallUpdate: (UpdateInfo) -> Unit,
    onDismissUpdate: () -> Unit,
    onOpenGitHub: () -> Unit,
    onReportFeedback: () -> Unit,
    onDismiss: () -> Unit
) {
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
                "Verificação de atualizações centralizada na tela Sobre."
            ),
            "v1.0.0" to listOf(
                "Lançamento inicial com janela sobreposta redimensionável, histórico contínuo, temas e transparência."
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
                        text = "Versão ${BuildConfig.VERSION_NAME}",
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
                    onClick = onOpenGitHub
                )

                AboutActionItem(
                    icon = Icons.Outlined.Email,
                    label = "Contato por e-mail",
                    onClick = onReportFeedback
                )

                AboutActionItem(
                    icon = Icons.Outlined.SystemUpdate,
                    label = when {
                        downloadingUpdate -> "Baixando atualização ($downloadProgress%)..."
                        checkingUpdate -> "Verificando atualizações..."
                        else -> "Verificar atualização"
                    },
                    enabled = !checkingUpdate && !downloadingUpdate,
                    onClick = onCheckUpdate
                )

                if (downloadingUpdate) {
                    LinearProgressIndicator(
                        progress = { (downloadProgress / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (availableUpdate != null && !downloadingUpdate) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onInstallUpdate(availableUpdate) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Atualizar para v${availableUpdate.latestVersion}", fontSize = 12.sp)
                        }
                        TextButton(onClick = onDismissUpdate) {
                            Text("Depois", fontSize = 12.sp)
                        }
                    }
                }

                if (!updateFeedback.isNullOrBlank()) {
                    Text(
                        text = updateFeedback,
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
