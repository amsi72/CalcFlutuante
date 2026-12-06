package com.cl0udly.calcflutuante

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

@Immutable
data class ColorChoice(
    val name: String,
    val color: Color
)

@Immutable
data class CalculatorThemeConfig(
    val background: Color,
    val header: Color,
    val display: Color,
    val displayText: Color,
    val keyNumber: Color,
    val keyNumberText: Color,
    val keyFunction: Color,
    val keyFunctionText: Color,
    val keyOperator: Color,
    val keyOperatorText: Color,
    val keyAccent: Color,
    val keyAccentText: Color
)

@Immutable
data class CalculatorPreset(
    val name: String,
    val swatch: Color,
    val config: CalculatorThemeConfig
)

object CalculatorThemeRepository {

    private const val PREFS_NAME = "calcflutuante_prefs"
    private const val KEY_TRANSPARENCY = "transparency_fraction"
    private const val KEY_BG = "color_bg"
    private const val KEY_DISPLAY = "color_display"
    private const val KEY_KEY_NUM = "color_key_num"
    private const val KEY_KEY_FUNC = "color_key_func"
    private const val KEY_KEY_OP = "color_key_op"
    private const val KEY_KEY_ACCENT = "color_key_accent"

    val presets: List<CalculatorPreset> = listOf(
        CalculatorPreset(
            name = "Clássico",
            swatch = Color(0xFFFF9F0A),
            config = CalculatorThemeConfig(
                background = Color(0xFF14171F),
                header = Color(0xFF1E222D),
                display = Color(0xFF10131A),
                displayText = Color(0xFFF8FAFC),
                keyNumber = Color(0xFF2B303E),
                keyNumberText = Color(0xFFF8FAFC),
                keyFunction = Color(0xFF475066),
                keyFunctionText = Color(0xFFF8FAFC),
                keyOperator = Color(0xFFFF9F0A),
                keyOperatorText = Color(0xFF141414),
                keyAccent = Color(0xFF34C759),
                keyAccentText = Color(0xFF0E1A11)
            )
        ),
        CalculatorPreset(
            name = "Claro",
            swatch = Color(0xFFF1F5F9),
            config = CalculatorThemeConfig(
                background = Color(0xFFE2E8F0),
                header = Color(0xFFCBD5E1),
                display = Color(0xFFF8FAFC),
                displayText = Color(0xFF0F172A),
                keyNumber = Color(0xFFFFFFFF),
                keyNumberText = Color(0xFF0F172A),
                keyFunction = Color(0xFFCBD5E1),
                keyFunctionText = Color(0xFF1E293B),
                keyOperator = Color(0xFF2563EB),
                keyOperatorText = Color(0xFFFFFFFF),
                keyAccent = Color(0xFF059669),
                keyAccentText = Color(0xFFFFFFFF)
            )
        ),
        CalculatorPreset(
            name = "Oceano",
            swatch = Color(0xFF0284C7),
            config = CalculatorThemeConfig(
                background = Color(0xFF0B192C),
                header = Color(0xFF132844),
                display = Color(0xFF071220),
                displayText = Color(0xFFE0F2FE),
                keyNumber = Color(0xFF1E3A5F),
                keyNumberText = Color(0xFFF0F9FF),
                keyFunction = Color(0xFF274C77),
                keyFunctionText = Color(0xFFBAE6FD),
                keyOperator = Color(0xFF0284C7),
                keyOperatorText = Color(0xFFFFFFFF),
                keyAccent = Color(0xFF06B6D4),
                keyAccentText = Color(0xFF06202A)
            )
        ),
        CalculatorPreset(
            name = "Esmeralda",
            swatch = Color(0xFF10B981),
            config = CalculatorThemeConfig(
                background = Color(0xFF0B1F1A),
                header = Color(0xFF132E27),
                display = Color(0xFF071612),
                displayText = Color(0xFFECFDF5),
                keyNumber = Color(0xFF1A3F35),
                keyNumberText = Color(0xFFECFDF5),
                keyFunction = Color(0xFF265447),
                keyFunctionText = Color(0xFFA7F3D0),
                keyOperator = Color(0xFF10B981),
                keyOperatorText = Color(0xFF052016),
                keyAccent = Color(0xFFF59E0B),
                keyAccentText = Color(0xFF1F1302)
            )
        ),
        CalculatorPreset(
            name = "Ametista",
            swatch = Color(0xFF9333EA),
            config = CalculatorThemeConfig(
                background = Color(0xFF1A1026),
                header = Color(0xFF271838),
                display = Color(0xFF120A1B),
                displayText = Color(0xFFF5F3FF),
                keyNumber = Color(0xFF332049),
                keyNumberText = Color(0xFFF5F3FF),
                keyFunction = Color(0xFF472D66),
                keyFunctionText = Color(0xFFDDD6FE),
                keyOperator = Color(0xFF9333EA),
                keyOperatorText = Color(0xFFFFFFFF),
                keyAccent = Color(0xFFEC4899),
                keyAccentText = Color(0xFFFFFFFF)
            )
        ),
        CalculatorPreset(
            name = "Terracota",
            swatch = Color(0xFFEA580C),
            config = CalculatorThemeConfig(
                background = Color(0xFF231410),
                header = Color(0xFF321D17),
                display = Color(0xFF180D0A),
                displayText = Color(0xFFFFF7ED),
                keyNumber = Color(0xFF432820),
                keyNumberText = Color(0xFFFFF7ED),
                keyFunction = Color(0xFF5C382D),
                keyFunctionText = Color(0xFFFED7AA),
                keyOperator = Color(0xFFEA580C),
                keyOperatorText = Color(0xFFFFFFFF),
                keyAccent = Color(0xFFEAB308),
                keyAccentText = Color(0xFF1C1402)
            )
        )
    )

    val backgroundOptions: List<ColorChoice> = listOf(
        ColorChoice("Grafite", Color(0xFF14171F)),
        ColorChoice("Preto", Color(0xFF090A0D)),
        ColorChoice("Claro", Color(0xFFE2E8F0)),
        ColorChoice("Marinho", Color(0xFF0B192C)),
        ColorChoice("Floresta", Color(0xFF0B1F1A)),
        ColorChoice("Roxo", Color(0xFF1A1026)),
        ColorChoice("Café", Color(0xFF231410))
    )

    val displayOptions: List<ColorChoice> = listOf(
        ColorChoice("Escuro", Color(0xFF10131A)),
        ColorChoice("Branco", Color(0xFFF8FAFC)),
        ColorChoice("Menta", Color(0xFFD1FAE5)),
        ColorChoice("Âmbar", Color(0xFFFEF3C7)),
        ColorChoice("Azul", Color(0xFF071220)),
        ColorChoice("Verde", Color(0xFF071612)),
        ColorChoice("Violeta", Color(0xFF120A1B))
    )

    val numberKeyOptions: List<ColorChoice> = listOf(
        ColorChoice("Cinza", Color(0xFF2B303E)),
        ColorChoice("Branco", Color(0xFFFFFFFF)),
        ColorChoice("Azul", Color(0xFF1E3A5F)),
        ColorChoice("Verde", Color(0xFF1A3F35)),
        ColorChoice("Roxo", Color(0xFF332049)),
        ColorChoice("Areia", Color(0xFFFEF3C7)),
        ColorChoice("Carvão", Color(0xFF181A20))
    )

    val functionKeyOptions: List<ColorChoice> = listOf(
        ColorChoice("Ardósia", Color(0xFF475066)),
        ColorChoice("Prata", Color(0xFFCBD5E1)),
        ColorChoice("Ciano", Color(0xFF0E7490)),
        ColorChoice("Índigo", Color(0xFF3730A3)),
        ColorChoice("Oliva", Color(0xFF3F6212)),
        ColorChoice("Vinho", Color(0xFF881337)),
        ColorChoice("Cobre", Color(0xFF7C2D12))
    )

    val operatorKeyOptions: List<ColorChoice> = listOf(
        ColorChoice("Laranja", Color(0xFFFF9F0A)),
        ColorChoice("Azul", Color(0xFF2563EB)),
        ColorChoice("Esmeralda", Color(0xFF10B981)),
        ColorChoice("Roxo", Color(0xFF9333EA)),
        ColorChoice("Coral", Color(0xFFEA580C)),
        ColorChoice("Rosa", Color(0xFFDB2777)),
        ColorChoice("Turquesa", Color(0xFF0891B2))
    )

    val accentKeyOptions: List<ColorChoice> = listOf(
        ColorChoice("Verde", Color(0xFF34C759)),
        ColorChoice("Azul", Color(0xFF3B82F6)),
        ColorChoice("Dourado", Color(0xFFEAB308)),
        ColorChoice("Pink", Color(0xFFEC4899)),
        ColorChoice("Ciano", Color(0xFF06B6D4)),
        ColorChoice("Laranja", Color(0xFFF97316)),
        ColorChoice("Vermelho", Color(0xFFEF4444))
    )

    fun contrastTextFor(background: Color): Color {
        val luminance = (0.299f * background.red) +
            (0.587f * background.green) +
            (0.114f * background.blue)
        return if (luminance > 0.56f) Color(0xFF0F172A) else Color(0xFFF8FAFC)
    }

    fun headerFor(background: Color): Color {
        val luminance = (0.299f * background.red) +
            (0.587f * background.green) +
            (0.114f * background.blue)
        return if (luminance > 0.56f) {
            Color(
                red = (background.red * 0.90f).coerceIn(0f, 1f),
                green = (background.green * 0.90f).coerceIn(0f, 1f),
                blue = (background.blue * 0.90f).coerceIn(0f, 1f),
                alpha = 1f
            )
        } else {
            Color(
                red = (background.red + 0.05f).coerceIn(0f, 1f),
                green = (background.green + 0.05f).coerceIn(0f, 1f),
                blue = (background.blue + 0.06f).coerceIn(0f, 1f),
                alpha = 1f
            )
        }
    }

    fun loadTransparency(context: Context): Float {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getFloat(KEY_TRANSPARENCY, 0f).coerceIn(0f, 0.90f)
    }

    fun saveTransparency(context: Context, transparency: Float) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putFloat(KEY_TRANSPARENCY, transparency.coerceIn(0f, 0.90f))
            .apply()
    }

    fun loadTheme(context: Context): CalculatorThemeConfig {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val default = presets.first().config
        val bg = Color(prefs.getInt(KEY_BG, default.background.toArgb()))
        val display = Color(prefs.getInt(KEY_DISPLAY, default.display.toArgb()))
        val keyNum = Color(prefs.getInt(KEY_KEY_NUM, default.keyNumber.toArgb()))
        val keyFunc = Color(prefs.getInt(KEY_KEY_FUNC, default.keyFunction.toArgb()))
        val keyOp = Color(prefs.getInt(KEY_KEY_OP, default.keyOperator.toArgb()))
        val keyAccent = Color(prefs.getInt(KEY_KEY_ACCENT, default.keyAccent.toArgb()))

        return CalculatorThemeConfig(
            background = bg,
            header = headerFor(bg),
            display = display,
            displayText = contrastTextFor(display),
            keyNumber = keyNum,
            keyNumberText = contrastTextFor(keyNum),
            keyFunction = keyFunc,
            keyFunctionText = contrastTextFor(keyFunc),
            keyOperator = keyOp,
            keyOperatorText = contrastTextFor(keyOp),
            keyAccent = keyAccent,
            keyAccentText = contrastTextFor(keyAccent)
        )
    }

    fun saveTheme(context: Context, config: CalculatorThemeConfig) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_BG, config.background.toArgb())
            .putInt(KEY_DISPLAY, config.display.toArgb())
            .putInt(KEY_KEY_NUM, config.keyNumber.toArgb())
            .putInt(KEY_KEY_FUNC, config.keyFunction.toArgb())
            .putInt(KEY_KEY_OP, config.keyOperator.toArgb())
            .putInt(KEY_KEY_ACCENT, config.keyAccent.toArgb())
            .apply()
    }
}
