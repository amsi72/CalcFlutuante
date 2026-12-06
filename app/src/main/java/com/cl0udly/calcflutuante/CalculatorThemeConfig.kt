package com.cl0udly.calcflutuante

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb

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

data class ThemePreset(
    val name: String,
    val swatch: Color,
    val config: CalculatorThemeConfig
)

data class ColorChoice(
    val name: String,
    val color: Color
)

object CalculatorThemeRepository {

    private const val PREFS_NAME = "calcflutuante_prefs"
    private const val KEY_TRANSPARENCY = "transparency"
    private const val KEY_BG = "color_bg"
    private const val KEY_HEADER = "color_header"
    private const val KEY_DISPLAY = "color_display"
    private const val KEY_NUM = "color_num"
    private const val KEY_FUNC = "color_func"
    private const val KEY_OP = "color_op"
    private const val KEY_ACCENT = "color_accent"

    val presets: List<ThemePreset> = listOf(
        ThemePreset(
            name = "Grafite",
            swatch = Color(0xFF355DE0),
            config = CalculatorThemeConfig(
                background = Color(0xFF141821),
                header = Color(0xFF1C2230),
                display = Color(0xFF0E1118),
                displayText = Color(0xFFF4F6FB),
                keyNumber = Color(0xFF232938),
                keyNumberText = Color(0xFFF4F6FB),
                keyFunction = Color(0xFF2D3548),
                keyFunctionText = Color(0xFFD9E1F2),
                keyOperator = Color(0xFF355DE0),
                keyOperatorText = Color(0xFFFFFFFF),
                keyAccent = Color(0xFF2563EB),
                keyAccentText = Color(0xFFFFFFFF)
            )
        ),
        ThemePreset(
            name = "AMOLED",
            swatch = Color(0xFF00C896),
            config = CalculatorThemeConfig(
                background = Color(0xFF050608),
                header = Color(0xFF0E1116),
                display = Color(0xFF000000),
                displayText = Color(0xFFFFFFFF),
                keyNumber = Color(0xFF151921),
                keyNumberText = Color(0xFFF4F6FB),
                keyFunction = Color(0xFF1F2530),
                keyFunctionText = Color(0xFFCBD5E1),
                keyOperator = Color(0xFF00A87E),
                keyOperatorText = Color(0xFFFFFFFF),
                keyAccent = Color(0xFF00C896),
                keyAccentText = Color(0xFF041B14)
            )
        ),
        ThemePreset(
            name = "Claro",
            swatch = Color(0xFFE2E8F0),
            config = CalculatorThemeConfig(
                background = Color(0xFFF1F5F9),
                header = Color(0xFFE2E8F0),
                display = Color(0xFFFFFFFF),
                displayText = Color(0xFF0F172A),
                keyNumber = Color(0xFFFFFFFF),
                keyNumberText = Color(0xFF0F172A),
                keyFunction = Color(0xFFCBD5E1),
                keyFunctionText = Color(0xFF1E293B),
                keyOperator = Color(0xFF2563EB),
                keyOperatorText = Color(0xFFFFFFFF),
                keyAccent = Color(0xFF1D4ED8),
                keyAccentText = Color(0xFFFFFFFF)
            )
        ),
        ThemePreset(
            name = "Esmeralda",
            swatch = Color(0xFF10B981),
            config = CalculatorThemeConfig(
                background = Color(0xFF0D1F1A),
                header = Color(0xFF132D26),
                display = Color(0xFF081411),
                displayText = Color(0xFFECFDF5),
                keyNumber = Color(0xFF17382F),
                keyNumberText = Color(0xFFECFDF5),
                keyFunction = Color(0xFF1F4B3F),
                keyFunctionText = Color(0xFFA7F3D0),
                keyOperator = Color(0xFF10B981),
                keyOperatorText = Color(0xFF042118),
                keyAccent = Color(0xFF059669),
                keyAccentText = Color(0xFFFFFFFF)
            )
        ),
        ThemePreset(
            name = "Âmbar",
            swatch = Color(0xFFF59E0B),
            config = CalculatorThemeConfig(
                background = Color(0xFF1C1714),
                header = Color(0xFF29211C),
                display = Color(0xFF120E0C),
                displayText = Color(0xFFFFFBEB),
                keyNumber = Color(0xFF332922),
                keyNumberText = Color(0xFFFEF3C7),
                keyFunction = Color(0xFF45362C),
                keyFunctionText = Color(0xFFFDE68A),
                keyOperator = Color(0xFFF59E0B),
                keyOperatorText = Color(0xFF1F1300),
                keyAccent = Color(0xFFD97706),
                keyAccentText = Color(0xFFFFFFFF)
            )
        ),
        ThemePreset(
            name = "Ametista",
            swatch = Color(0xFF8B5CF6),
            config = CalculatorThemeConfig(
                background = Color(0xFF181326),
                header = Color(0xFF231C38),
                display = Color(0xFF100C1A),
                displayText = Color(0xFFF5F3FF),
                keyNumber = Color(0xFF2B2245),
                keyNumberText = Color(0xFFF5F3FF),
                keyFunction = Color(0xFF3A2E5C),
                keyFunctionText = Color(0xFFDDD6FE),
                keyOperator = Color(0xFF8B5CF6),
                keyOperatorText = Color(0xFFFFFFFF),
                keyAccent = Color(0xFF7C3AED),
                keyAccentText = Color(0xFFFFFFFF)
            )
        )
    )

    val backgroundOptions: List<ColorChoice> = listOf(
        ColorChoice("Preto AMOLED", Color(0xFF050608)),
        ColorChoice("Grafite", Color(0xFF141821)),
        ColorChoice("Azul Noite", Color(0xFF0F172A)),
        ColorChoice("Verde Floresta", Color(0xFF0D1F1A)),
        ColorChoice("Roxo Escuro", Color(0xFF181326)),
        ColorChoice("Café", Color(0xFF1C1714)),
        ColorChoice("Cinza Claro", Color(0xFFF1F5F9)),
        ColorChoice("Branco Gelo", Color(0xFFFFFFFF))
    )

    val displayOptions: List<ColorChoice> = listOf(
        ColorChoice("Preto Puro", Color(0xFF000000)),
        ColorChoice("Obsidiana", Color(0xFF0E1118)),
        ColorChoice("Ardósia", Color(0xFF1E293B)),
        ColorChoice("Verde Escuro", Color(0xFF081411)),
        ColorChoice("Azul Petróleo", Color(0xFF0C2233)),
        ColorChoice("Branco", Color(0xFFFFFFFF)),
        ColorChoice("Creme", Color(0xFFFEFCE8)),
        ColorChoice("Menta Suave", Color(0xFFECFDF5))
    )

    val numberKeyOptions: List<ColorChoice> = listOf(
        ColorChoice("Carvão", Color(0xFF151921)),
        ColorChoice("Ardósia", Color(0xFF232938)),
        ColorChoice("Cinza Médio", Color(0xFF334155)),
        ColorChoice("Marinho", Color(0xFF1E3A5F)),
        ColorChoice("Musgo", Color(0xFF17382F)),
        ColorChoice("Ameixa", Color(0xFF2B2245)),
        ColorChoice("Branco", Color(0xFFFFFFFF)),
        ColorChoice("Areia", Color(0xFFE2E8F0))
    )

    val functionKeyOptions: List<ColorChoice> = listOf(
        ColorChoice("Aço Escuro", Color(0xFF2D3548)),
        ColorChoice("Cinza Chumbo", Color(0xFF3F4756)),
        ColorChoice("Prata", Color(0xFFCBD5E1)),
        ColorChoice("Azul Acinzentado", Color(0xFF334E68)),
        ColorChoice("Verde Sálvia", Color(0xFF1F4B3F)),
        ColorChoice("Vinho", Color(0xFF4C1D3D)),
        ColorChoice("Bronze", Color(0xFF45362C)),
        ColorChoice("Lavanda", Color(0xFFDDD6FE))
    )

    val operatorKeyOptions: List<ColorChoice> = listOf(
        ColorChoice("Azul Royal", Color(0xFF355DE0)),
        ColorChoice("Ciano", Color(0xFF0891B2)),
        ColorChoice("Esmeralda", Color(0xFF10B981)),
        ColorChoice("Âmbar", Color(0xFFF59E0B)),
        ColorChoice("Laranja", Color(0xFFEA580C)),
        ColorChoice("Rosa", Color(0xFFE11D48)),
        ColorChoice("Violeta", Color(0xFF8B5CF6)),
        ColorChoice("Lima", Color(0xFF65A30D))
    )

    val accentKeyOptions: List<ColorChoice> = listOf(
        ColorChoice("Azul Intenso", Color(0xFF2563EB)),
        ColorChoice("Verde Vivo", Color(0xFF059669)),
        ColorChoice("Turquesa", Color(0xFF00C896)),
        ColorChoice("Dourado", Color(0xFFD97706)),
        ColorChoice("Coral", Color(0xFFDC2626)),
        ColorChoice("Magenta", Color(0xFFDB2777)),
        ColorChoice("Índigo", Color(0xFF7C3AED)),
        ColorChoice("Grafite", Color(0xFF0F172A))
    )

    fun contrastTextFor(background: Color): Color {
        return if (background.luminance() > 0.42f) {
            Color(0xFF0F172A)
        } else {
            Color(0xFFF8FAFC)
        }
    }

    fun headerFor(background: Color): Color {
        return if (background.luminance() > 0.42f) {
            Color(
                red = (background.red * 0.92f).coerceIn(0f, 1f),
                green = (background.green * 0.92f).coerceIn(0f, 1f),
                blue = (background.blue * 0.92f).coerceIn(0f, 1f),
                alpha = 1f
            )
        } else {
            Color(
                red = (background.red + 0.05f).coerceIn(0f, 1f),
                green = (background.green + 0.06f).coerceIn(0f, 1f),
                blue = (background.blue + 0.08f).coerceIn(0f, 1f),
                alpha = 1f
            )
        }
    }

    fun loadTransparency(context: Context): Float {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getFloat(KEY_TRANSPARENCY, 0f).coerceIn(0f, 0.90f)
    }

    fun saveTransparency(context: Context, value: Float) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putFloat(KEY_TRANSPARENCY, value.coerceIn(0f, 0.90f))
            .apply()
    }

    fun loadTheme(context: Context): CalculatorThemeConfig {
        val default = presets.first().config
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.contains(KEY_BG)) return default

        val bg = Color(prefs.getInt(KEY_BG, default.background.toArgb()))
        val header = Color(prefs.getInt(KEY_HEADER, headerFor(bg).toArgb()))
        val display = Color(prefs.getInt(KEY_DISPLAY, default.display.toArgb()))
        val num = Color(prefs.getInt(KEY_NUM, default.keyNumber.toArgb()))
        val func = Color(prefs.getInt(KEY_FUNC, default.keyFunction.toArgb()))
        val op = Color(prefs.getInt(KEY_OP, default.keyOperator.toArgb()))
        val accent = Color(prefs.getInt(KEY_ACCENT, default.keyAccent.toArgb()))

        return CalculatorThemeConfig(
            background = bg,
            header = header,
            display = display,
            displayText = contrastTextFor(display),
            keyNumber = num,
            keyNumberText = contrastTextFor(num),
            keyFunction = func,
            keyFunctionText = contrastTextFor(func),
            keyOperator = op,
            keyOperatorText = contrastTextFor(op),
            keyAccent = accent,
            keyAccentText = contrastTextFor(accent)
        )
    }

    fun saveTheme(context: Context, config: CalculatorThemeConfig) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_BG, config.background.toArgb())
            .putInt(KEY_HEADER, config.header.toArgb())
            .putInt(KEY_DISPLAY, config.display.toArgb())
            .putInt(KEY_NUM, config.keyNumber.toArgb())
            .putInt(KEY_FUNC, config.keyFunction.toArgb())
            .putInt(KEY_OP, config.keyOperator.toArgb())
            .putInt(KEY_ACCENT, config.keyAccent.toArgb())
            .apply()
    }
}
