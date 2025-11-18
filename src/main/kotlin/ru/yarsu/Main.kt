package ru.yarsu

fun main() {
    val calculator = Calculator()

    println("Калькулятор с обратной польской нотацией")
    println("Поддерживаемые операции: +, -, *, /, ^, скобки")
    println("Введите 'exit' для выхода")

    // Используем System.console() для корректной работы в консоли
    val console = System.console()

    while (true) {
        print("Введите выражение: ")

        // Явно считываем с консоли
        val input = if (console != null) {
            console.readLine()?.trim() ?: continue
        } else {
            readLine()?.trim() ?: continue
        }

        when {
            input.isEmpty() -> {
                println("Пустой ввод, попробуйте снова")
                continue
            }
            input.equals("exit", ignoreCase = true) -> {
                println("Выход из программы")
                return
            }
            else -> {
                try {
                    val result = calculator.calculate(input)
                    println("Результат: $result")

                    // Демонстрация RPN
                    val rpn = calculator.convertToRPN(input)
                    println("RPN: ${rpn.joinToString(" ") { formatToken(it) }}")
                } catch (e: Exception) {
                    println("Ошибка: ${e.message}")
                    println("Пожалуйста, введите корректное выражение")
                }
            }
        }
        println()
    }
}

private fun formatToken(token: Token): String {
    return when (token) {
        is Token.NumberToken -> token.value.toString()
        is Token.OperatorToken -> token.operator.toString()
        is Token.LeftParenthesis -> "("
        is Token.RightParenthesis -> ")"
    }
}