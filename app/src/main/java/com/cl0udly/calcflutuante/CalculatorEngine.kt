package com.cl0udly.calcflutuante

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

object CalculatorEngine {

    fun evaluateSafe(rawExpression: String): String? {
        val cleaned = rawExpression
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace(" ", "")
            .trim()
        if (cleaned.isEmpty()) return null
        return try {
            val tokens = tokenize(cleaned)
            if (tokens.isEmpty()) return null
            val rpn = toRpn(tokens)
            val value = evalRpn(rpn)
            formatNumber(value)
        } catch (_: Exception) {
            null
        }
    }

    private sealed interface Token {
        data class Number(val value: BigDecimal) : Token
        data class Op(val symbol: String) : Token
        data object LParen : Token
        data object RParen : Token
    }

    private fun tokenize(expr: String): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0
        while (i < expr.length) {
            val c = expr[i]
            when {
                c.isDigit() || c == '.' -> {
                    val start = i
                    var dotCount = 0
                    while (i < expr.length && (expr[i].isDigit() || expr[i] == '.')) {
                        if (expr[i] == '.') dotCount++
                        i++
                    }
                    if (dotCount > 1) throw IllegalArgumentException("Invalid number")
                    val numStr = expr.substring(start, i)
                    if (numStr == ".") throw IllegalArgumentException("Incomplete decimal")
                    tokens.add(Token.Number(BigDecimal(numStr)))
                }
                c == '(' -> {
                    tokens.add(Token.LParen)
                    i++
                }
                c == ')' -> {
                    tokens.add(Token.RParen)
                    i++
                }
                c in charArrayOf('+', '-', '*', '/', '%') -> {
                    val prevIsValue = tokens.lastOrNull() is Token.Number || tokens.lastOrNull() is Token.RParen
                    if (c == '-' && !prevIsValue) {
                        if (i + 1 < expr.length && (expr[i + 1].isDigit() || expr[i + 1] == '.')) {
                            val start = i
                            i++
                            var dotCount = 0
                            while (i < expr.length && (expr[i].isDigit() || expr[i] == '.')) {
                                if (expr[i] == '.') dotCount++
                                i++
                            }
                            if (dotCount > 1) throw IllegalArgumentException("Invalid number")
                            val numStr = expr.substring(start, i)
                            if (numStr == "-.") throw IllegalArgumentException("Incomplete decimal")
                            tokens.add(Token.Number(BigDecimal(numStr)))
                        } else {
                            tokens.add(Token.Number(BigDecimal.ZERO))
                            tokens.add(Token.Op("-"))
                            i++
                        }
                    } else if (c == '+' && !prevIsValue) {
                        i++
                    } else {
                        tokens.add(Token.Op(c.toString()))
                        i++
                    }
                }
                else -> throw IllegalArgumentException("Unexpected character: $c")
            }
        }
        return tokens
    }

    private fun precedence(op: String): Int = when (op) {
        "+", "-" -> 1
        "*", "/", "%" -> 2
        else -> 0
    }

    private fun toRpn(tokens: List<Token>): List<Token> {
        val output = mutableListOf<Token>()
        val stack = ArrayDeque<Token>()
        for (token in tokens) {
            when (token) {
                is Token.Number -> output.add(token)
                is Token.Op -> {
                    while (stack.isNotEmpty()) {
                        val top = stack.last()
                        if (top is Token.Op && precedence(top.symbol) >= precedence(token.symbol)) {
                            output.add(stack.removeLast())
                        } else {
                            break
                        }
                    }
                    stack.addLast(token)
                }
                is Token.LParen -> stack.addLast(token)
                is Token.RParen -> {
                    var foundLParen = false
                    while (stack.isNotEmpty()) {
                        val popped = stack.removeLast()
                        if (popped is Token.LParen) {
                            foundLParen = true
                            break
                        }
                        output.add(popped)
                    }
                    if (!foundLParen) throw IllegalArgumentException("Mismatched parentheses")
                }
            }
        }
        while (stack.isNotEmpty()) {
            val popped = stack.removeLast()
            if (popped is Token.LParen || popped is Token.RParen) {
                throw IllegalArgumentException("Unclosed parentheses")
            }
            output.add(popped)
        }
        return output
    }

    private fun evalRpn(rpn: List<Token>): BigDecimal {
        val stack = ArrayDeque<BigDecimal>()
        val mc = MathContext(15, RoundingMode.HALF_UP)
        for (token in rpn) {
            when (token) {
                is Token.Number -> stack.addLast(token.value)
                is Token.Op -> {
                    if (stack.size < 2) throw IllegalArgumentException("Insufficient operands")
                    val b = stack.removeLast()
                    val a = stack.removeLast()
                    val res = when (token.symbol) {
                        "+" -> a.add(b, mc)
                        "-" -> a.subtract(b, mc)
                        "*" -> a.multiply(b, mc)
                        "/" -> {
                            if (b.compareTo(BigDecimal.ZERO) == 0) {
                                throw ArithmeticException("Division by zero")
                            }
                            a.divide(b, 10, RoundingMode.HALF_UP)
                        }
                        "%" -> {
                            if (b.compareTo(BigDecimal.ZERO) == 0) {
                                throw ArithmeticException("Modulo by zero")
                            }
                            a.remainder(b, mc)
                        }
                        else -> throw IllegalArgumentException("Unknown operator")
                    }
                    stack.addLast(res)
                }
                else -> Unit
            }
        }
        if (stack.size != 1) throw IllegalArgumentException("Invalid expression")
        return stack.last()
    }

    private fun formatNumber(value: BigDecimal): String {
        val stripped = value.stripTrailingZeros()
        val normalized = if (stripped.scale() < 0) {
            BigDecimal(stripped.toPlainString())
        } else {
            stripped
        }
        return normalized.toPlainString()
    }
}
