package com.cl0udly.calcflutuante

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

@Immutable
data class CalculatorThemeConfig(
    val name: String,
    val backgroundColor: Color,
    val displayBackgroundColor: Color,
    val displayTextColor: Color,
    val numberButtonColor: Color,
    val numberTextColor: Color,
    val operatorButtonColor: Color,
    val operatorTextColor: Color,
    val actionButtonColor: Color,
    val actionTextColor: Color,
    val equalsButtonColor: Color,
    val equalsTextColor: Color
)

data class CalculatorThemePreset(
    val id: String,
    val config: CalculatorThemeConfig
)

object CalculatorThemeRepository {
    private const val PREFS_NAME = "calcflutuante_prefs"
    private const val KEY_TRANSPARENCY = "window_transparency"
    private const val KEY_THEME_NAME = "theme_name"
    private const val KEY_BG = "color_bg"
    private const val KEY_DISPLAY_BG = "color_display_bg"
    private const val KEY_DISPLAY_TEXT = "color_display_text"
    private const val KEY_NUM_BG = "color_num_bg"
    private const val KEY_NUM_TEXT = "color_num_text"
    private const val KEY_OP_BG = "color_op_bg"
    private const val KEY_OP_TEXT = "color_op_text"
    private const val KEY_ACT_BG = "color_act_bg"
    private const val KEY_ACT_TEXT = "color_act_text"
    private const val KEY_EQ_BG = "color_eq_bg"
    private const val KEY_EQ_TEXT = "color_eq_text"

    val presets: List<CalculatorThemePreset> = listOf(
        CalculatorThemePreset(
            id = "saturno_orbita",
            config = CalculatorThemeConfig(
                name = "Saturno Órbita",
                backgroundColor = Color(0xFF23303D),
                displayBackgroundColor = Color(0xFFCBD4CC),
                displayTextColor = Color(0xFF1B242B),
                numberButtonColor = Color(0xFFEAE8E1),
                numberTextColor = Color(0xFF1F2A33),
                operatorButtonColor = Color(0xFF4F6B7A),
                operatorTextColor = Color(0xFFF7F6F1),
                actionButtonColor = Color(0xFF6E5A4F),
                actionTextColor = Color(0xFFF7F6F1),
                equalsButtonColor = Color(0xFFD9A441),
                equalsTextColor = Color(0xFF1B242B)
            )
        ),
        CalculatorThemePreset(
            id = "escuro_classico",
            config = CalculatorThemeConfig(
                name = "Escuro Clássico",
                backgroundColor = Color(0xFF1A1D24),
                displayBackgroundColor = Color(0xFF12141A),
                displayTextColor = Color(0xFFF4F6FA),
                numberButtonColor = Color(0xFF282D38),
                numberTextColor = Color(0xFFF4F6FA),
                operatorButtonColor = Color(0xFF343B4A),
                operatorTextColor = Color(0xFF64B5F6),
                actionButtonColor = Color(0xFF3E3548),
                actionTextColor = Color(0xFFCE93D8),
                equalsButtonColor = Color(0xFF1E88E5),
                equalsTextColor = Color(0xFFFFFFFF)
            )
        ),
        CalculatorThemePreset(
            id = "claro_minimal",
            config = CalculatorThemeConfig(
                name = "Claro Minimal",
                backgroundColor = Color(0xFFF5F6F8),
                displayBackgroundColor = Color(0xFFFFFFFF),
                displayTextColor = Color(0xFF181C22),
                numberButtonColor = Color(0xFFE6E9EF),
                numberTextColor = Color(0xFF181C22),
                operatorButtonColor = Color(0xFFD6DFEC),
                operatorTextColor = Color(0xFF1565C0),
                actionButtonColor = Color(0xFFE8DCE6),
                actionTextColor = Color(0xFF6A1B9A),
                equalsButtonColor = Color(0xFF1976D2),
                equalsTextColor = Color(0xFFFFFFFF)
            )
        ),
        CalculatorThemePreset(
            id = "esmeralda",
            config = CalculatorThemeConfig(
                name = "Esmeralda",
                backgroundColor = Color(0xFF10221E),
                displayBackgroundColor = Color(0xFF0A1714),
                displayTextColor = Color(0xFFE6F4F1),
                numberButtonColor = Color(0xFF1A352F),
                numberTextColor = Color(0xFFE6F4F1),
                operatorButtonColor = Color(0xFF244A41),
                operatorTextColor = Color(0xFF69F0AE),
                actionButtonColor = Color(0xFF2E4035),
                actionTextColor = Color(0xFFA5D6A7),
                equalsButtonColor = Color(0xFF00BFA5),
                equalsTextColor = Color(0xFF071915)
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
        val name = prefs.getString(KEY_THEME_NAME, null) ?: return default
        return CalculatorThemeConfig(
            name = name,
            backgroundColor = Color(prefs.getInt(KEY_BG, default.backgroundColor.toArgb())),
            displayBackgroundColor = Color(prefs.getInt(KEY_DISPLAY_BG, default.displayBackgroundColor.toArgb())),
            displayTextColor = Color(prefs.getInt(KEY_DISPLAY_TEXT, default.displayTextColor.toArgb())),
            numberButtonColor = Color(prefs.getInt(KEY_NUM_BG, default.numberButtonColor.toArgb())),
            numberTextColor = Color(prefs.getInt(KEY_NUM_TEXT, default.numberTextColor.toArgb())),
            operatorButtonColor = Color(prefs.getInt(KEY_OP_BG, default.operatorButtonColor.toArgb())),
            operatorTextColor = Color(prefs.getInt(KEY_OP_TEXT, default.operatorTextColor.toArgb())),
            actionButtonColor = Color(prefs.getInt(KEY_ACT_BG, default.actionButtonColor.toArgb())),
            actionTextColor = Color(prefs.getInt(KEY_ACT_TEXT, default.actionTextColor.toArgb())),
            equalsButtonColor = Color(prefs.getInt(KEY_EQ_BG, default.equalsButtonColor.toArgb())),
            equalsTextColor = Color(prefs.getInt(KEY_EQ_TEXT, default.equalsTextColor.toArgb()))
        )
    }

    fun saveTheme(context: Context, config: CalculatorThemeConfig) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME_NAME, config.name)
            .putInt(KEY_BG, config.backgroundColor.toArgb())
            .putInt(KEY_DISPLAY_BG, config.displayBackgroundColor.toArgb())
            .putInt(KEY_DISPLAY_TEXT, config.displayTextColor.toArgb())
            .putInt(KEY_NUM_BG, config.numberButtonColor.toArgb())
            .putInt(KEY_NUM_TEXT, config.numberTextColor.toArgb())
            .putInt(KEY_OP_BG, config.operatorButtonColor.toArgb())
            .putInt(KEY_OP_TEXT, config.operatorTextColor.toArgb())
            .putInt(KEY_ACT_BG, config.actionButtonColor.toArgb())
            .putInt(KEY_ACT_TEXT, config.actionTextColor.toArgb())
            .putInt(KEY_EQ_BG, config.equalsButtonColor.toArgb())
            .putInt(KEY_EQ_TEXT, config.equalsTextColor.toArgb())
            .apply()
    }
}
