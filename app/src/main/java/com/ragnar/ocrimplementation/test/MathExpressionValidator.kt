package com.ragnar.ocrimplementation.test

import net.objecthunter.exp4j.ExpressionBuilder
import kotlin.math.abs

class MathExpressionValidator {

    fun validateExpression(
        recognizedText: String,
        expectedExpression: String,
        expectedAnswer: Double
    ): Boolean {
        // First, try to match the expression directly
        if (normalizeExpression(recognizedText) == normalizeExpression(expectedExpression)) {
            return true
        }

        // If expression doesn't match, try to evaluate both and compare results
        val recognizedResult = evaluateExpression(recognizedText)
        val expectedResult = evaluateExpression(expectedExpression)

        return when {
            recognizedResult != null && expectedResult != null -> {
                abs(recognizedResult - expectedResult) < 0.001
            }
            recognizedResult != null -> {
                abs(recognizedResult - expectedAnswer) < 0.001
            }
            else -> false
        }
    }

    private fun normalizeExpression(expression: String): String {
        return expression
            .replace("\\s+".toRegex(), "")
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("–", "-")
            .toLowerCase()
    }

    private fun evaluateExpression(expression: String): Double? {
        return try {
            val cleanExpression = cleanExpressionForEvaluation(expression)
            if (cleanExpression.isBlank()) return null

            val expr = ExpressionBuilder(cleanExpression).build()
            expr.evaluate()
        } catch (e: Exception) {
            // If evaluation fails, try to extract numbers and simple operations
            trySimpleEvaluation(expression)
        }
    }

    private fun cleanExpressionForEvaluation(expression: String): String {
        return expression
            .replace("\\s+".toRegex(), "")
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("–", "-")
            .replace("=.*".toRegex(), "") // Remove everything after equals sign
            .replace("[^0-9+\\-*/.()]+".toRegex(), "") // Remove non-mathematical characters
    }

    private fun trySimpleEvaluation(expression: String): Double? {
        return try {
            // Extract numbers and operators
            val cleanExpr = expression.replace("[^0-9+\\-*/\\s]".toRegex(), "")

            // Handle simple cases like "3 + 4", "10 - 5", etc.
            val parts = cleanExpr.split("\\s+".toRegex()).filter { it.isNotBlank() }

            when {
                parts.size == 3 -> {
                    val num1 = parts[0].toDoubleOrNull() ?: return null
                    val operator = parts[1]
                    val num2 = parts[2].toDoubleOrNull() ?: return null

                    when (operator) {
                        "+" -> num1 + num2
                        "-" -> num1 - num2
                        "*" -> num1 * num2
                        "/" -> if (num2 != 0.0) num1 / num2 else null
                        else -> null
                    }
                }
                parts.size == 1 -> {
                    // Single number
                    parts[0].toDoubleOrNull()
                }
                else -> null
            }
        } catch (e: Exception) {
            null
        }
    }

    fun getExpressionSimilarity(recognized: String, expected: String): Double {
        val normalizedRecognized = normalizeExpression(recognized)
        val normalizedExpected = normalizeExpression(expected)

        // Simple similarity calculation based on character matching
        val maxLength = maxOf(normalizedRecognized.length, normalizedExpected.length)
        if (maxLength == 0) return 1.0

        var matches = 0
        val minLength = minOf(normalizedRecognized.length, normalizedExpected.length)

        for (i in 0 until minLength) {
            if (normalizedRecognized[i] == normalizedExpected[i]) {
                matches++
            }
        }

        return matches.toDouble() / maxLength
    }
}