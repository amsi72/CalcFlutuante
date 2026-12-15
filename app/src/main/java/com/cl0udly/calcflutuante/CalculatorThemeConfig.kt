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
            id = "escuro_classico",
            name = "Escuro Clássico",
            config = CalculatorThemeConfig(
                background = Color(0xFF1A1D24),
                header = Color(0xFF14171D),
                display = Color(0xFF12141A),
                displayText = Color(0xFFF4F6FA),
                keyNumber = Color(0xFF282D38),
                keyNumberText = Color(0xFFF4F6FA),
                keyFunction = Color(0xFF3E3548),
                keyFunctionText = Color(0xFFCE93D8),
                keyOperator = Color(0xFF343B4A),
                keyOperatorText = Color(0xFF64B5F6),
                keyAccent = Color(0xFF1E88E5),
                keyAccentText = Color(0xFFFFFFFF)
            )
        ),
        CalculatorThemePreset(
            id = "amoled",
            name = "AMOLED",
            config = CalculatorThemeConfig(
                background = Color(0xFF000000),
                header = Color(0xFF000000),
                display = Color(0xFF0A0A0A),
                displayText = Color(0xFFFFFFFF),
                keyNumber = Color(0xFF141414),
                keyNumberText = Color(0xFFFFFFFF),
                keyFunction = Color(0xFF1E1E1E),
                keyFunctionText = Color(0xFFB0BEC5),
                keyOperator = Color(0xFF12221B),
                keyOperatorText = Color(0xFF00E676),
                keyAccent = Color(0xFF00C853),
                keyAccentText = Color(0xFF000000)
            )
        ),
        CalculatorThemePreset(
            id = "claro_minimal",
            name = "Claro Minimal",
            config = CalculatorThemeConfig(
                background = Color(0xFFF5F6F8),
                header = Color(0xFFEBEEF2),
                display = Color(0xFFFFFFFF),
                displayText = Color(0xFF181C22),
                keyNumber = Color(0xFFE6E9EF),
                keyNumberText = Color(0xFF181C22),
                keyFunction = Color(0xFFE8DCE6),
                keyFunctionText = Color(0xFF6A1B9A),
                keyOperator = Color(0xFFD6DFEC),
                keyOperatorText = Color(0xFF1565C0),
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
                keyFunction = Color(0xFF2E4035),
                keyFunctionText = Color(0xFFA5D6A7),
                keyOperator = Color(0xFF244A41),
                keyOperatorText = Color(0xFF69F0AE),
                keyAccent = Color(0xFF00BFA5),
                keyAccentText = Color(0xFF071915)
            )
        )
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
