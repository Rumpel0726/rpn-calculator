package ru.yarsu

sealed class Token {
    data class NumberToken(val value: Double) : Token()
    data class OperatorToken(val operator: Char) : Token()
    object LeftParenthesis : Token()
    object RightParenthesis : Token()
}
