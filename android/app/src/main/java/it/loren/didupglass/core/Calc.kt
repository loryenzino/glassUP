package it.loren.didupglass.core

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Calcolatrice integrata: parser ricorsivo discendente, niente librerie.
 * Supporta + - * / % ^, parentesi, decimali con virgola o punto,
 * numeri negativi e qualche funzione (sqrt, sin, cos, tan, ln).
 */
object Calc {

    fun valuta(espressione: String): Double? {
        val input = espressione
            .replace(',', '.')
            .replace('×', '*')
            .replace('÷', '/')
            .replace('−', '-')
            .trim()
        if (input.isBlank()) return null
        return runCatching { Parser(input).parse() }.getOrNull()
    }

    fun formatta(valore: Double): String {
        if (valore.isNaN() || valore.isInfinite()) return "Errore"
        return if (abs(valore - valore.toLong()) < 1e-9) {
            valore.toLong().toString()
        } else {
            String.format(java.util.Locale.ITALIAN, "%.6f", valore)
                .trimEnd('0')
                .trimEnd('.')
        }
    }

    private class Parser(private val s: String) {
        private var i = 0

        fun parse(): Double {
            val v = expr()
            skip()
            require(i >= s.length) { "carattere inatteso" }
            return v
        }

        private fun skip() {
            while (i < s.length && s[i].isWhitespace()) i++
        }

        private fun peek(): Char? {
            skip()
            return if (i < s.length) s[i] else null
        }

        private fun expr(): Double {
            var v = term()
            while (true) {
                when (peek()) {
                    '+' -> { i++; v += term() }
                    '-' -> { i++; v -= term() }
                    else -> return v
                }
            }
        }

        private fun term(): Double {
            var v = power()
            while (true) {
                when (peek()) {
                    '*' -> { i++; v *= power() }
                    '/' -> { i++; v /= power() }
                    '%' -> { i++; v %= power() }
                    else -> return v
                }
            }
        }

        private fun power(): Double {
            val base = unary()
            if (peek() == '^') {
                i++
                return base.pow(power())
            }
            return base
        }

        private fun unary(): Double {
            return when (peek()) {
                '-' -> { i++; -unary() }
                '+' -> { i++; unary() }
                else -> atom()
            }
        }

        private fun atom(): Double {
            skip()
            // funzioni
            val resto = s.substring(i)
            for ((nome, fn) in FUNZIONI) {
                if (resto.startsWith(nome, ignoreCase = true)) {
                    i += nome.length
                    skip()
                    require(i < s.length && s[i] == '(') { "parentesi mancante" }
                    i++
                    val arg = expr()
                    require(i < s.length && s[i] == ')') { "parentesi non chiusa" }
                    i++
                    return fn(arg)
                }
            }
            if (peek() == '(') {
                i++
                val v = expr()
                require(peek() == ')') { "parentesi non chiusa" }
                i++
                return v
            }
            return number()
        }

        private fun number(): Double {
            skip()
            val start = i
            while (i < s.length && (s[i].isDigit() || s[i] == '.')) i++
            require(i > start) { "numero atteso" }
            return s.substring(start, i).toDouble()
        }
    }

    private val FUNZIONI = listOf<Pair<String, (Double) -> Double>>(
        "sqrt" to { x -> sqrt(x) },
        "sin" to { x -> sin(x) },
        "cos" to { x -> cos(x) },
        "tan" to { x -> tan(x) },
        "ln" to { x -> ln(x) },
        "abs" to { x -> abs(x) },
    )
}
