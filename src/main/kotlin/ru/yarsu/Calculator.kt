package ru.yarsu

import kotlin.math.pow

class Calculator {

    fun calculate(expression: String): Double {
        val rpn = convertToRPN(expression)
        return evaluateRPN(rpn)
    }

    // Преобразование в обратную польскую нотацию (алгоритм сортировочной станции)
    fun convertToRPN(expression: String): List<Token> {
        val output = mutableListOf<Token>()
        val operators = ArrayDeque<Token>()

        val tokens = tokenize(expression)

        for (token in tokens) {
            when (token) {
                is Token.NumberToken -> output.add(token)
                is Token.OperatorToken -> {
                    while (operators.isNotEmpty() &&
                        operators.last() is Token.OperatorToken &&
                        getPrecedence((operators.last() as Token.OperatorToken).operator) >= getPrecedence(token.operator)) {
                        output.add(operators.removeLast())
                    }
                    operators.addLast(token)
                }
                is Token.LeftParenthesis -> operators.addLast(token)
                is Token.RightParenthesis -> {
                    while (operators.isNotEmpty() && operators.last() !is Token.LeftParenthesis) {
                        output.add(operators.removeLast())
                    }
                    if (operators.isEmpty() || operators.last() !is Token.LeftParenthesis) {
                        throw IllegalArgumentException("Несогласованные скобки")
                    }
                    operators.removeLast() // Убираем левую скобку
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

    // Вычисление выражения в RPN формате
    fun evaluateRPN(tokens: List<Token>): Double {
        val stack = ArrayDeque<Double>()

        for (token in tokens) {
            when (token) {
                is Token.NumberToken -> stack.addLast(token.value)
                is Token.OperatorToken -> {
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
                else -> throw IllegalArgumentException("Недопустимый токен в RPN: $token")
            }
        }

        if (stack.size != 1) {
            throw IllegalArgumentException("Некорректное выражение")
        }

        return stack.removeLast()
    }

    // Разбивка строки на токены
    fun tokenize(expression: String): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0
        val input = expression.replace(" ", "")

        while (i < input.length) {
            when (val c = input[i]) {
                in '0'..'9', '.' -> {
                    val number = StringBuilder()
                    while (i < input.length && (input[i] in '0'..'9' || input[i] == '.')) {
                        number.append(input[i])
                        i++
                    }
                    tokens.add(Token.NumberToken(number.toString().toDouble()))
                    continue
                }
                '+', '-', '*', '/', '^' -> tokens.add(Token.OperatorToken(c))
                '(' -> tokens.add(Token.LeftParenthesis)
                ')' -> tokens.add(Token.RightParenthesis)
                else -> throw IllegalArgumentException("Недопустимый символ: $c")
            }
            i++
        }

        return tokens
    }

    // Получение приоритета операторов
    private fun getPrecedence(operator: Char): Int {
        return when (operator) {
            '^' -> 3
            '*', '/' -> 2
            '+', '-' -> 1
            else -> 0
        }
    }
}