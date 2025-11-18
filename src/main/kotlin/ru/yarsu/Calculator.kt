package ru.yarsu

import kotlin.math.pow

class Calculator {

    fun calculate(expression: String): Double {
        if (expression.isBlank()) {
            throw IllegalArgumentException("Пустое выражение")
        }

        val rpn = convertToRPN(expression)
        return evaluateRPN(rpn)
    }

    fun convertToRPN(expression: String): List<Token> {
        val output = mutableListOf<Token>()
        val operators = ArrayDeque<Token>()

        val tokens = tokenize(expression)

        if (tokens.isNotEmpty()) {
            val firstToken = tokens.first()
            if (firstToken is Token.OperatorToken && firstToken.operator !in arrayOf('+', '-')) {
                throw IllegalArgumentException("Выражение не может начинаться с оператора ${firstToken.operator}")
            }
        }

        for ((index, token) in tokens.withIndex()) {
            when (token) {
                is Token.NumberToken -> output.add(token)
                is Token.OperatorToken -> {
                    if (token.operator == '-' && isUnaryMinus(tokens, index)) {
                        operators.addLast(Token.OperatorToken('u'))
                    } else {
                        while (operators.isNotEmpty() &&
                            operators.last() is Token.OperatorToken &&
                            getPrecedence((operators.last() as Token.OperatorToken).operator) >= getPrecedence(token.operator)
                        ) {
                            output.add(operators.removeLast())
                        }
                        operators.addLast(token)
                    }
                }
                is Token.LeftParenthesis -> operators.addLast(token)
                is Token.RightParenthesis -> {
                    while (operators.isNotEmpty() && operators.last() !is Token.LeftParenthesis) {
                        output.add(operators.removeLast())
                    }
                    if (operators.isEmpty() || operators.last() !is Token.LeftParenthesis) {
                        throw IllegalArgumentException("Несогласованные скобки")
                    }
                    operators.removeLast()
                }
            }
        }

        while (operators.isNotEmpty()) {
            val operator = operators.removeLast()
            if (operator is Token.LeftParenthesis) {
                throw IllegalArgumentException("Несогласованные скобки")
            }
            output.add(operator)
        }

        return output
    }

    fun evaluateRPN(tokens: List<Token>): Double {
        if (tokens.isEmpty()) {
            throw IllegalArgumentException("Нет токенов для вычисления")
        }

        val stack = ArrayDeque<Double>()

        for (token in tokens) {
            when (token) {
                is Token.NumberToken -> stack.addLast(token.value)
                is Token.OperatorToken -> {
                    when (token.operator) {
                        'u' -> {
                            if (stack.isEmpty()) {
                                throw IllegalArgumentException("Недостаточно операндов для унарного оператора")
                            }
                            val a = stack.removeLast()
                            stack.addLast(-a)
                        }
                        else -> {
                            if (stack.size < 2) {
                                throw IllegalArgumentException("Недостаточно операндов для оператора ${token.operator}")
                            }
                            val b = stack.removeLast()
                            val a = stack.removeLast()
                            val result = when (token.operator) {
                                '+' -> a + b
                                '-' -> a - b
                                '*' -> a * b
                                '/' -> {
                                    if (b == 0.0) throw ArithmeticException("Деление на ноль")
                                    a / b
                                }
                                '^' -> a.pow(b)
                                else -> throw IllegalArgumentException("Неизвестный оператор: ${token.operator}")
                            }
                            stack.addLast(result)
                        }
                    }
                }
                else -> throw IllegalArgumentException("Недопустимый токен в RPN: $token")
            }
        }

        if (stack.size != 1) {
            throw IllegalArgumentException("Некорректное выражение")
        }

        return stack.removeLast()
    }

    fun tokenize(expression: String): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0
        val input = expression.replace(" ", "")

        if (input.isEmpty()) {
            throw IllegalArgumentException("Пустое выражение")
        }

        while (i < input.length) {
            when (val c = input[i]) {
                in '0'..'9', '.' -> {
                    val number = StringBuilder()
                    var hasDecimal = false
                    while (i < input.length && (input[i] in '0'..'9' || input[i] == '.')) {
                        if (input[i] == '.') {
                            if (hasDecimal) {
                                throw IllegalArgumentException("Неверный формат числа: несколько точек")
                            }
                            hasDecimal = true
                        }
                        number.append(input[i])
                        i++
                    }
                    tokens.add(Token.NumberToken(number.toString().toDouble()))
                    continue
                }
                '+' -> {
                    if (tokens.isEmpty() || tokens.last() is Token.OperatorToken || tokens.last() is Token.LeftParenthesis) {
                        i++
                    } else {
                        tokens.add(Token.OperatorToken(c))
                        i++
                    }
                }
                '-' -> {
                    if (tokens.isEmpty() || tokens.last() is Token.OperatorToken || tokens.last() is Token.LeftParenthesis) {
                        tokens.add(Token.OperatorToken(c))
                        i++
                    } else {
                        tokens.add(Token.OperatorToken(c))
                        i++
                    }
                }
                '*', '/', '^' -> {
                    if (tokens.isEmpty() || tokens.last() is Token.OperatorToken || tokens.last() is Token.LeftParenthesis) {
                        throw IllegalArgumentException("Оператор $c в недопустимой позиции")
                    }
                    tokens.add(Token.OperatorToken(c))
                    i++
                }
                '(' -> {
                    tokens.add(Token.LeftParenthesis)
                    i++
                }
                ')' -> {
                    tokens.add(Token.RightParenthesis)
                    i++
                }
                else -> throw IllegalArgumentException("Недопустимый символ: $c")
            }
        }

        for (j in 1 until tokens.size) {
            val prev = tokens[j - 1]
            val current = tokens[j]
            if (prev is Token.OperatorToken && current is Token.OperatorToken) {
                if (current.operator != '+' && current.operator != '-') {
                    throw IllegalArgumentException("Недопустимая последовательность операторов")
                }
            }
        }

        if (tokens.isNotEmpty() && tokens.last() is Token.OperatorToken) {
            val lastOperator = tokens.last() as Token.OperatorToken
            if (lastOperator.operator != 'u') {
                throw IllegalArgumentException("Выражение не может заканчиваться оператором")
            }
        }

        return tokens
    }

    private fun isUnaryMinus(tokens: List<Token>, index: Int): Boolean {
        val token = tokens[index]
        if (token is Token.OperatorToken && token.operator == '-') {
            if (index == 0) return true
            val prevToken = tokens[index - 1]
            return prevToken is Token.OperatorToken || prevToken is Token.LeftParenthesis
        }
        return false
    }

    private fun getPrecedence(operator: Char): Int {
        return when (operator) {
            '^' -> 3
            '*', '/' -> 2
            '+', '-' -> 1
            else -> 0
        }
    }
}
