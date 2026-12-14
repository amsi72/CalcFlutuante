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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Remove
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
import androidx.compose.material3.Surface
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
    onCheckUpdate: () -> Unit,
    onInstallUpdate: (UpdateInfo) -> Unit,
    onDismissUpdate: () -> Unit,
    onOpenGitHub: () -> Unit,
    onReportFeedback: () -> Unit,
    onTransparencyChange: (Float) -> Unit,
    onThemeChange: (CalculatorThemeConfig) -> Unit
) {
    val windowAlpha = (1f - transparency.coerceIn(0f, 0.85f)).coerceIn(0.15f, 1f)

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
                .border(1.5.dp, themeConfig.equalsButtonColor, CircleShape),
            shape = CircleShape,
            color = themeConfig.backgroundColor.copy(alpha = windowAlpha),
            shadowElevation = 6.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "=",
                    color = themeConfig.equalsButtonColor,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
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
            color = themeConfig.backgroundColor.copy(alpha = windowAlpha),
            shadowElevation = 8.dp
        ) {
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
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                onDrag(dragAmount.x, dragAmount.y)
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
                                    tint = themeConfig.displayTextColor.copy(alpha = 0.85f),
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
                            color = themeConfig.displayTextColor.copy(alpha = 0.85f),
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
                                .background(themeConfig.displayTextColor.copy(alpha = 0.10f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Remove,
                                contentDescription = "Minimizar",
                                tint = themeConfig.displayTextColor,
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
                        .background(themeConfig.displayBackgroundColor.copy(alpha = (windowAlpha + 0.04f).coerceAtMost(1f)))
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
                                    color = themeConfig.displayTextColor.copy(alpha = 0.65f),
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
                                    tint = themeConfig.displayTextColor.copy(alpha = 0.70f),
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
                                    tint = themeConfig.displayTextColor.copy(alpha = 0.70f),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    if (state.expression.isNotEmpty()) {
                        Text(
                            text = state.expression,
                            color = themeConfig.displayTextColor.copy(alpha = 0.75f),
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
                        color = themeConfig.displayTextColor,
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
                    // Linha 1: Limpar (C), Porcentagem (%), Apagar (Backspace) [cor ações] + Dividir (÷) [cor operadores]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        CalcKey("C", themeConfig.actionButtonColor, themeConfig.actionTextColor, Modifier.weight(1f), onClear)
                        CalcKey("%", themeConfig.actionButtonColor, themeConfig.actionTextColor, Modifier.weight(1f), onPercent)
                        Button(
                            onClick = onBackspace,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = themeConfig.actionButtonColor,
                                contentColor = themeConfig.actionTextColor
                            )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Backspace,
                                contentDescription = "Apagar",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        CalcKey("÷", themeConfig.operatorButtonColor, themeConfig.operatorTextColor, Modifier.weight(1f)) {
                            onOperator(Operator.DIVIDE)
                        }
                    }

                    // Linha 2: 7, 8, 9 [cor números] + Multiplicar (×) [cor operadores]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        CalcKey("7", themeConfig.numberButtonColor, themeConfig.numberTextColor, Modifier.weight(1f)) { onDigit('7') }
                        CalcKey("8", themeConfig.numberButtonColor, themeConfig.numberTextColor, Modifier.weight(1f)) { onDigit('8') }
                        CalcKey("9", themeConfig.numberButtonColor, themeConfig.numberTextColor, Modifier.weight(1f)) { onDigit('9') }
                        CalcKey("×", themeConfig.operatorButtonColor, themeConfig.operatorTextColor, Modifier.weight(1f)) {
                            onOperator(Operator.MULTIPLY)
                        }
                    }

                    // Linha 3: 4, 5, 6 [cor números] + Subtrair (−) [cor operadores]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        CalcKey("4", themeConfig.numberButtonColor, themeConfig.numberTextColor, Modifier.weight(1f)) { onDigit('4') }
                        CalcKey("5", themeConfig.numberButtonColor, themeConfig.numberTextColor, Modifier.weight(1f)) { onDigit('5') }
                        CalcKey("6", themeConfig.numberButtonColor, themeConfig.numberTextColor, Modifier.weight(1f)) { onDigit('6') }
                        CalcKey("−", themeConfig.operatorButtonColor, themeConfig.operatorTextColor, Modifier.weight(1f)) {
                            onOperator(Operator.SUBTRACT)
                        }
                    }

                    // Linha 4: 1, 2, 3 [cor números] + Adicionar (+) [cor operadores]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        CalcKey("1", themeConfig.numberButtonColor, themeConfig.numberTextColor, Modifier.weight(1f)) { onDigit('1') }
                        CalcKey("2", themeConfig.numberButtonColor, themeConfig.numberTextColor, Modifier.weight(1f)) { onDigit('2') }
                        CalcKey("3", themeConfig.numberButtonColor, themeConfig.numberTextColor, Modifier.weight(1f)) { onDigit('3') }
                        CalcKey("+", themeConfig.operatorButtonColor, themeConfig.operatorTextColor, Modifier.weight(1f)) {
                            onOperator(Operator.ADD)
                        }
                    }

                    // Linha 5: ±, 0, . [cor números] + Igual (=) [cor destaque própria, botão inteiro livre]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        CalcKey("±", themeConfig.numberButtonColor, themeConfig.numberTextColor, Modifier.weight(1f), onToggleSign)
                        CalcKey("0", themeConfig.numberButtonColor, themeConfig.numberTextColor, Modifier.weight(1f)) { onDigit('0') }
                        CalcKey(".", themeConfig.numberButtonColor, themeConfig.numberTextColor, Modifier.weight(1f), onDecimal)
                        CalcKey("=", themeConfig.equalsButtonColor, themeConfig.equalsTextColor, Modifier.weight(1f), onEquals)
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
                val gripColor = themeConfig.displayTextColor.copy(alpha = 0.50f)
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

    if (showThemeDialog) {
        ThemeAndOpacityDialog(
            currentTheme = themeConfig,
            transparency = transparency,
            onSelectTheme = onThemeChange,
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
private fun ThemeAndOpacityDialog(
    currentTheme: CalculatorThemeConfig,
    transparency: Float,
    onSelectTheme: (CalculatorThemeConfig) -> Unit,
    onTransparencyChange: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    val opacityPercent = ((1f - transparency.coerceIn(0f, 0.85f)) * 100).toInt()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Cores e Opacidade",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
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
                CalculatorThemeRepository.presets.forEach { preset ->
                    val config = preset.config
                    val selected = config.name == currentTheme.name
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectTheme(config) },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.35f)
                        ),
                        color = config.backgroundColor
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = config.name,
                                color = config.numberTextColor,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(Modifier.size(14.dp).clip(CircleShape).background(config.displayBackgroundColor))
                                Box(Modifier.size(14.dp).clip(CircleShape).background(config.operatorButtonColor))
                                Box(Modifier.size(14.dp).clip(CircleShape).background(config.actionButtonColor))
                                Box(Modifier.size(14.dp).clip(CircleShape).background(config.equalsButtonColor))
                            }
                        }
                    }
                }

                HorizontalDivider()

                Text(
                    text = "Opacidade da janela: $opacityPercent%",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Slider(
                    value = 1f - transparency.coerceIn(0f, 0.85f),
                    onValueChange = { newOpacity ->
                        onTransparencyChange((1f - newOpacity).coerceIn(0f, 0.85f))
                    },
                    valueRange = 0.15f..1.0f
                )
            }
        },
        confirmButton = {}
    )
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
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Calculadora flutuante para Android com janela redimensionável, histórico contínuo e temas personalizáveis.",
                    fontSize = 13.sp
                )

                // Lista limpa com ícones de contorno sem borda/caixa de botão
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AboutActionRow(
                        label = "Contribuir no GitHub",
                        onClick = onOpenGitHub,
                        leadingIcon = { tint -> GitHubOutlineIcon(tint = tint) }
                    )

                    AboutActionRow(
                        label = "Enviar sugestão ou erro",
                        onClick = onReportFeedback,
                        vector = Icons.Outlined.Email
                    )

                    AboutActionRow(
                        label = when {
                            downloadingUpdate -> "Baixando atualização ($downloadProgress%)..."
                            checkingUpdate -> "Verificando atualizações..."
                            else -> "Verificar atualização"
                        },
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
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Nova versão v${availableUpdate.latestVersion}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Atualizar",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clickable { onInstallUpdate(availableUpdate) }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                            Text(
                                text = "Ignorar",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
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

@Composable
private fun AboutActionRow(
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    vector: ImageVector? = null,
    leadingIcon: (@Composable (Color) -> Unit)? = null
) {
    val contentColor = if (enabled) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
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
        val iconTint = MaterialTheme.colorScheme.onSurfaceVariant
        if (leadingIcon != null) {
            leadingIcon(iconTint)
        } else if (vector != null) {
            Icon(
                imageVector = vector,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = contentColor
        )
    }
}

@Composable
private fun GitHubOutlineIcon(tint: Color) {
    Canvas(modifier = Modifier.size(22.dp)) {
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
