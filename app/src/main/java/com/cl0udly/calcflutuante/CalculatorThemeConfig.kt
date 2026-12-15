package com.cl0udly.calcflutuante

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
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

@Immutable
data class CalculatorThemePreset(
    val id: String,
    val name: String,
    val config: CalculatorThemeConfig
)

object CalculatorThemeRepository {
    private const val PREFS_NAME = "calcflutuante_prefs"
    private const val KEY_TRANSPARENCY = "window_transparency"
    private const val KEY_BG = "theme_background"
    private const val KEY_HEADER = "theme_header"
    private const val KEY_DISPLAY = "theme_display"
    private const val KEY_DISPLAY_TEXT = "theme_display_text"
    private const val KEY_NUMBER = "theme_key_number"
    private const val KEY_NUMBER_TEXT = "theme_key_number_text"
    private const val KEY_FUNCTION = "theme_key_function"
    private const val KEY_FUNCTION_TEXT = "theme_key_function_text"
    private const val KEY_OPERATOR = "theme_key_operator"
    private const val KEY_OPERATOR_TEXT = "theme_key_operator_text"
    private const val KEY_ACCENT = "theme_key_accent"
    private const val KEY_ACCENT_TEXT = "theme_key_accent_text"

    val presets: List<CalculatorThemePreset> = listOf(
        CalculatorThemePreset(
            id = "saturno_orbita",
            name = "Saturno Órbita",
            config = CalculatorThemeConfig(
                background = Color(0xFF23303D),
                header = Color(0xFF1B2631),
                display = Color(0xFFCBD4CC),
                displayText = Color(0xFF1B242B),
                keyNumber = Color(0xFFEAE8E1),
                keyNumberText = Color(0xFF1F2A33),
                keyFunction = Color(0xFF6E5A4F),
                keyFunctionText = Color(0xFFF7F6F1),
                keyOperator = Color(0xFF4F6B7A),
                keyOperatorText = Color(0xFFF7F6F1),
                keyAccent = Color(0xFFD9A441),
                keyAccentText = Color(0xFF1B242B)
            )
        ),
        CalculatorThemePreset(
            id = "grafite",
            name = "Grafite",
            config = CalculatorThemeConfig(
                background = Color(0xFF1A1D24),
                header = Color(0xFF14171D),
                display = Color(0xFF12141A),
                displayText = Color(0xFFF4F6FA),
                keyNumber = Color(0xFF282D38),
                keyNumberText = Color(0xFFF4F6FA),
                keyFunction = Color(0xFF343B4A),
                keyFunctionText = Color(0xFFE2E8F0),
                keyOperator = Color(0xFF2962FF),
                keyOperatorText = Color(0xFFFFFFFF),
                keyAccent = Color(0xFF1976D2),
                keyAccentText = Color(0xFFFFFFFF)
            )
        ),
        CalculatorThemePreset(
            id = "amoled",
            name = "AMOLED",
            config = CalculatorThemeConfig(
                background = Color(0xFF000000),
                header = Color(0xFF0A0A0A),
                display = Color(0xFF000000),
                displayText = Color(0xFFFFFFFF),
                keyNumber = Color(0xFF16181D),
                keyNumberText = Color(0xFFFFFFFF),
                keyFunction = Color(0xFF22262E),
                keyFunctionText = Color(0xFFE2E8F0),
                keyOperator = Color(0xFF00C896),
                keyOperatorText = Color(0xFF041C15),
                keyAccent = Color(0xFF00BFA5),
                keyAccentText = Color(0xFF041C15)
            )
        ),
        CalculatorThemePreset(
            id = "claro",
            name = "Claro",
            config = CalculatorThemeConfig(
                background = Color(0xFFF5F6F8),
                header = Color(0xFFEBEEF2),
                display = Color(0xFFFFFFFF),
                displayText = Color(0xFF181C22),
                keyNumber = Color(0xFFE6E9EF),
                keyNumberText = Color(0xFF181C22),
                keyFunction = Color(0xFFD8DEE9),
                keyFunctionText = Color(0xFF1E293B),
                keyOperator = Color(0xFF2962FF),
                keyOperatorText = Color(0xFFFFFFFF),
                keyAccent = Color(0xFF1976D2),
                keyAccentText = Color(0xFFFFFFFF)
            )
        ),
        CalculatorThemePreset(
            id = "esmeralda",
            name = "Esmeralda",
            config = CalculatorThemeConfig(
                background = Color(0xFF10221E),
                header = Color(0xFF0C1A17),
                display = Color(0xFF0A1714),
                displayText = Color(0xFFE6F4F1),
                keyNumber = Color(0xFF1A352F),
                keyNumberText = Color(0xFFE6F4F1),
                keyFunction = Color(0xFF244A41),
                keyFunctionText = Color(0xFFA7F3D0),
                keyOperator = Color(0xFF00C896),
                keyOperatorText = Color(0xFF071915),
                keyAccent = Color(0xFF00A87E),
                keyAccentText = Color(0xFFFFFFFF)
            )
        ),
        CalculatorThemePreset(
            id = "ambar",
            name = "Âmbar",
            config = CalculatorThemeConfig(
                background = Color(0xFF221A14),
                header = Color(0xFF1A140F),
                display = Color(0xFF16110D),
                displayText = Color(0xFFFFF8EE),
                keyNumber = Color(0xFF33271F),
                keyNumberText = Color(0xFFFFF8EE),
                keyFunction = Color(0xFF4A372B),
                keyFunctionText = Color(0xFFFFE0B2),
                keyOperator = Color(0xFFFF9800),
                keyOperatorText = Color(0xFF1B1209),
                keyAccent = Color(0xFFEF6C00),
                keyAccentText = Color(0xFFFFFFFF)
            )
        )
    )

    val backgroundSwatches: List<Color> = listOf(
        Color(0xFF000000),
        Color(0xFF1A1D24),
        Color(0xFF1E293B),
        Color(0xFF10221E),
        Color(0xFF23192D),
        Color(0xFF221A14),
        Color(0xFFF1F5F9),
        Color(0xFFFFFFFF)
    )

    val displaySwatches: List<Color> = listOf(
        Color(0xFF000000),
        Color(0xFF12141A),
        Color(0xFF1E293B),
        Color(0xFF0A1714),
        Color(0xFF0F2937),
        Color(0xFFFFFFFF),
        Color(0xFFFFFBEB),
        Color(0xFFECFDF5)
    )

    val keyNumberSwatches: List<Color> = listOf(
        Color(0xFF16181D),
        Color(0xFF282D38),
        Color(0xFF334155),
        Color(0xFF1E3A5F),
        Color(0xFF1A352F),
        Color(0xFF312E59),
        Color(0xFFFFFFFF),
        Color(0xFFE2E8F0)
    )

    val keyFunctionSwatches: List<Color> = listOf(
        Color(0xFF222836),
        Color(0xFF475569),
        Color(0xFFCBD5E1),
        Color(0xFF335C7D),
        Color(0xFF1E5649),
        Color(0xFF5B234A),
        Color(0xFF5C4332),
        Color(0xFFE9D5FF)
    )

    val keyOperatorSwatches: List<Color> = listOf(
        Color(0xFF2962FF),
        Color(0xFF0097A7),
        Color(0xFF00C896),
        Color(0xFFFFA000),
        Color(0xFFFF5722),
        Color(0xFFFF1744),
        Color(0xFF7C4DFF),
        Color(0xFF64DD17)
    )

    val keyAccentSwatches: List<Color> = listOf(
        Color(0xFF1976D2),
        Color(0xFF00897B),
        Color(0xFF00C896),
        Color(0xFFEF6C00),
        Color(0xFFE53935),
        Color(0xFFE91E63),
        Color(0xFF7C4DFF),
        Color(0xFF1E293B)
    )

    fun loadTransparency(context: Context): Float {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getFloat(KEY_TRANSPARENCY, 0.04f).coerceIn(0f, 0.85f)
    }

    fun saveTransparency(context: Context, transparency: Float) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putFloat(KEY_TRANSPARENCY, transparency.coerceIn(0f, 0.85f))
            .apply()
    }

    fun loadTheme(context: Context): CalculatorThemeConfig {
        val default = presets.first().config
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.contains(KEY_BG)) return default
        return CalculatorThemeConfig(
            background = Color(prefs.getInt(KEY_BG, default.background.toArgb())),
            header = Color(prefs.getInt(KEY_HEADER, default.header.toArgb())),
            display = Color(prefs.getInt(KEY_DISPLAY, default.display.toArgb())),
            displayText = Color(prefs.getInt(KEY_DISPLAY_TEXT, default.displayText.toArgb())),
            keyNumber = Color(prefs.getInt(KEY_NUMBER, default.keyNumber.toArgb())),
            keyNumberText = Color(prefs.getInt(KEY_NUMBER_TEXT, default.keyNumberText.toArgb())),
            keyFunction = Color(prefs.getInt(KEY_FUNCTION, default.keyFunction.toArgb())),
            keyFunctionText = Color(prefs.getInt(KEY_FUNCTION_TEXT, default.keyFunctionText.toArgb())),
            keyOperator = Color(prefs.getInt(KEY_OPERATOR, default.keyOperator.toArgb())),
            keyOperatorText = Color(prefs.getInt(KEY_OPERATOR_TEXT, default.keyOperatorText.toArgb())),
            keyAccent = Color(prefs.getInt(KEY_ACCENT, default.keyAccent.toArgb())),
            keyAccentText = Color(prefs.getInt(KEY_ACCENT_TEXT, default.keyAccentText.toArgb()))
        )
    }

    fun saveTheme(context: Context, config: CalculatorThemeConfig) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_BG, config.background.toArgb())
            .putInt(KEY_HEADER, config.header.toArgb())
            .putInt(KEY_DISPLAY, config.display.toArgb())
            .putInt(KEY_DISPLAY_TEXT, config.displayText.toArgb())
            .putInt(KEY_NUMBER, config.keyNumber.toArgb())
            .putInt(KEY_NUMBER_TEXT, config.keyNumberText.toArgb())
            .putInt(KEY_FUNCTION, config.keyFunction.toArgb())
            .putInt(KEY_FUNCTION_TEXT, config.keyFunctionText.toArgb())
            .putInt(KEY_OPERATOR, config.keyOperator.toArgb())
            .putInt(KEY_OPERATOR_TEXT, config.keyOperatorText.toArgb())
            .putInt(KEY_ACCENT, config.keyAccent.toArgb())
            .putInt(KEY_ACCENT_TEXT, config.keyAccentText.toArgb())
            .apply()
    }
}
