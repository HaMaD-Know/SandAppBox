package com.sandappbox.data

import java.math.BigDecimal
import java.math.MathContext

/** Evaluates + − × ÷ with normal precedence; % after a number divides it by 100. */
object Calculator {
    /** Returns the result as text, or null if [expression] is incomplete or has no answer. */
    fun evaluate(expression: String): String? = try {
        val parser = Parser(expression)
        val value = parser.sum()
        if (parser.atEnd()) format(value) else null
    } catch (_: ArithmeticException) {
        null
    } catch (_: NumberFormatException) {
        null
    }

    private fun format(value: BigDecimal): String {
        val rounded = value.round(MathContext(12))
        if (rounded.signum() == 0) return "0"
        val plain = rounded.stripTrailingZeros().toPlainString()
        return if (plain.length <= 20) plain else rounded.stripTrailingZeros().toString()
    }

    private class Parser(private val text: String) {
        private var at = 0

        fun atEnd() = at == text.length

        fun sum(): BigDecimal {
            var left = product()
            while (true) {
                left = when {
                    take('+') -> left.add(product(), MathContext.DECIMAL128)
                    take('−') -> left.subtract(product(), MathContext.DECIMAL128)
                    else -> return left
                }
            }
        }

        private fun product(): BigDecimal {
            var left = number()
            while (true) {
                left = when {
                    take('×') -> left.multiply(number(), MathContext.DECIMAL128)
                    take('÷') -> left.divide(number(), MathContext.DECIMAL128)
                    else -> return left
                }
            }
        }

        private fun number(): BigDecimal {
            if (take('−')) return number().negate()
            val start = at
            while (at < text.length && (text[at].isDigit() || text[at] == '.')) at++
            // A previous result can be in scientific form, e.g. 1E+30.
            if (at > start && take('E')) {
                if (!take('+')) take('-')
                while (at < text.length && text[at].isDigit()) at++
            }
            var value = BigDecimal(text.substring(start, at))
            while (take('%')) value = value.movePointLeft(2)
            return value
        }

        private fun take(char: Char): Boolean {
            if (at < text.length && text[at] == char) {
                at++
                return true
            }
            return false
        }
    }
}
