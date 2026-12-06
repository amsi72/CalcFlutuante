package com.cl0udly.calcflutuante

import androidx.compose.runtime.Immutable
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

enum class Operator(val symbol: String) {
    ADD("+"),
    SUBTRACT("−"),
    MULTIPLY("×"),
    DIVIDE("÷")
}

@Immutable
data class CalcState(
    val display: String = "0",
    val expression: String = "",
    val accumulator: BigDecimal? = null,
    val pending: Operator? = null,
    val replaceDisplay: Boolean = true,
    val justEvaluated: Boolean = false,
    val error: Boolean = false
)

object CalculatorEngine {

    private val mathContext = MathContext(24, RoundingMode.HALF_UP)
    private const val MAX_INPUT_DIGITS = 15

    fun digit(state: CalcState, digit: Char): CalcState {
        if (!digit.isDigit()) return state
        if (state.error) {
            return CalcState(display = digit.toString(), replaceDisplay = false)
        }
        val base = if (state.replaceDisplay) "0" else state.display
        if (base.count { it.isDigit() } >= MAX_INPUT_DIGITS) return state
        val next = when {
            base == "0" -> digit.toString()
            base == "-0" -> "-$digit"
            else -> base + digit
        }
        return state.copy(
            display = next,
            replaceDisplay = false,
            justEvaluated = false
        )
    }

    fun decimal(state: CalcState): CalcState {
        if (state.error) {
            return CalcState(display = "0.", replaceDisplay = false)
        }
        if (state.replaceDisplay) {
            return state.copy(display = "0.", replaceDisplay = false, justEvaluated = false)
        }
        if (state.display.contains('.')) return state
        return state.copy(
            display = state.display + ".",
            replaceDisplay = false,
            justEvaluated = false
        )
    }

    fun operator(state: CalcState, operator: Operator): CalcState {
        if (state.error) return state
        val current = parse(state.display)
        var accumulator = state.accumulator
        var display = state.display

        if (state.pending != null && !state.replaceDisplay) {
            val result = calculate(accumulator ?: BigDecimal.ZERO, current, state.pending)
                ?: return errorState("Divisão por zero")
            accumulator = result
            display = format(result)
        } else if (state.pending == null || accumulator == null) {
            accumulator = current
            display = format(current)
        }

        val safeAccumulator = accumulator ?: current
        return state.copy(
            display = display,
            expression = "${format(safeAccumulator)} ${operator.symbol}",
            accumulator = safeAccumulator,
            pending = operator,
            replaceDisplay = true,
            justEvaluated = false
        )
    }

    fun equals(state: CalcState): CalcState {
        if (state.error) return state
        val current = parse(state.display)
        val operator = state.pending
        if (operator == null) {
            val formatted = format(current)
            return state.copy(
                display = formatted,
                expression = "$formatted =",
                replaceDisplay = true,
                justEvaluated = true
            )
        }

        val accumulator = state.accumulator ?: BigDecimal.ZERO
        val result = calculate(accumulator, current, operator)
            ?: return errorState("Divisão por zero")
        return state.copy(
            display = format(result),
            expression = "${format(accumulator)} ${operator.symbol} ${format(current)} =",
            accumulator = result,
            pending = null,
            replaceDisplay = true,
            justEvaluated = true
        )
    }

    fun percent(state: CalcState): CalcState {
        if (state.error) return state
        val current = parse(state.display)
        val accumulator = state.accumulator
        val operator = state.pending
        val result = if (
            accumulator != null &&
            operator != null &&
            (operator == Operator.ADD || operator == Operator.SUBTRACT) &&
            !state.replaceDisplay
        ) {
            accumulator.multiply(current, mathContext).divide(BigDecimal(100), mathContext)
        } else {
            current.divide(BigDecimal(100), mathContext)
        }
        val formatted = format(result)
        return state.copy(
            display = formatted,
            expression = if (operator == null) "$formatted%" else state.expression,
            replaceDisplay = operator == null,
            justEvaluated = operator == null
        )
    }

    fun toggleSign(state: CalcState): CalcState {
        if (state.error) return CalcState()
        val display = state.display
        val toggled = when {
            display.startsWith("-") -> display.removePrefix("-")
            display == "0" || display == "0." -> display
            else -> "-$display"
        }
        return state.copy(display = toggled, justEvaluated = false)
    }

    fun backspace(state: CalcState): CalcState {
        if (state.error) return CalcState()
        if (state.replaceDisplay) {
            return state.copy(
                display = "0",
                expression = "",
                replaceDisplay = true,
                justEvaluated = false
            )
        }
        val dropped = state.display.dropLast(1)
        val next = when (dropped) {
            "", "-", "-0" -> "0"
            else -> dropped
        }
        return state.copy(display = next, justEvaluated = false)
    }

    fun clear(): CalcState = CalcState()

    private fun calculate(
        left: BigDecimal,
        right: BigDecimal,
        operator: Operator
    ): BigDecimal? = when (operator) {
        Operator.ADD -> left.add(right, mathContext)
        Operator.SUBTRACT -> left.subtract(right, mathContext)
        Operator.MULTIPLY -> left.multiply(right, mathContext)
        Operator.DIVIDE -> {
            if (right.signum() == 0) null
            else left.divide(right, mathContext)
        }
    }

    private fun parse(display: String): BigDecimal {
        val cleaned = when {
            display.isBlank() -> "0"
            display == "-" || display == "-." -> "0"
            display.endsWith(".") -> display.dropLast(1)
            else -> display
        }.replace("−", "-")
        return try {
            BigDecimal(cleaned)
        } catch (_: NumberFormatException) {
            BigDecimal.ZERO
        }
    }

    private fun format(value: BigDecimal): String {
        val normalized = value
            .round(MathContext(16, RoundingMode.HALF_UP))
            .stripTrailingZeros()
        val plain = if (normalized.scale() < 0) {
            normalized.setScale(0).toPlainString()
        } else {
            normalized.toPlainString()
        }
        if (plain == "-0") return "0"
        return if (plain.length > 18) {
            normalized.toString().replace("E", "e")
        } else {
            plain
        }
    }

    private fun errorState(message: String): CalcState = CalcState(
        display = "Erro",
        expression = message,
        replaceDisplay = true,
        error = true
    )
}
