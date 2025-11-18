package ru.yarsu

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CalculatorTest {

    private val calculator = Calculator()

    @Test
    fun `test tokenize simple expression`() {
        val tokens = calculator.tokenize("2+3")
        assertEquals(3, tokens.size)
        assertEquals(Token.NumberToken(2.0), tokens[0])
        assertEquals(Token.OperatorToken('+'), tokens[1])
        assertEquals(Token.NumberToken(3.0), tokens[2])
    }

    @Test
    fun `test tokenize with decimals`() {
        val tokens = calculator.tokenize("2.5+3.7")
        assertEquals(3, tokens.size)
        assertEquals(Token.NumberToken(2.5), tokens[0])
        assertEquals(Token.OperatorToken('+'), tokens[1])
        assertEquals(Token.NumberToken(3.7), tokens[2])
    }

    @Test
    fun `test tokenize with parentheses`() {
        val tokens = calculator.tokenize("(2+3)*4")
        assertEquals(7, tokens.size)
    }

    @Test
    fun `test convert to RPN simple`() {
        val rpn = calculator.convertToRPN("2+3")
        assertEquals(3, rpn.size)
        assertEquals(Token.NumberToken(2.0), rpn[0])
        assertEquals(Token.NumberToken(3.0), rpn[1])
        assertEquals(Token.OperatorToken('+'), rpn[2])
    }

    @Test
    fun `test convert to RPN with precedence`() {
        val rpn = calculator.convertToRPN("2+3*4")
        val expected = listOf(
            Token.NumberToken(2.0),
            Token.NumberToken(3.0),
            Token.NumberToken(4.0),
            Token.OperatorToken('*'),
            Token.OperatorToken('+'),
        )
        assertEquals(expected, rpn)
    }

    @Test
    fun `test convert to RPN with parentheses`() {
        val rpn = calculator.convertToRPN("(2+3)*4")
        val expected = listOf(
            Token.NumberToken(2.0),
            Token.NumberToken(3.0),
            Token.OperatorToken('+'),
            Token.NumberToken(4.0),
            Token.OperatorToken('*'),
        )
        assertEquals(expected, rpn)
    }

    @Test
    fun `test evaluate RPN simple`() {
        val tokens = listOf(
            Token.NumberToken(2.0),
            Token.NumberToken(3.0),
            Token.OperatorToken('+'),
        )
        assertEquals(5.0, calculator.evaluateRPN(tokens))
    }

    @Test
    fun `test evaluate RPN complex`() {
        val tokens = listOf(
            Token.NumberToken(2.0),
            Token.NumberToken(3.0),
            Token.NumberToken(4.0),
            Token.OperatorToken('*'),
            Token.OperatorToken('+'),
        )
        assertEquals(14.0, calculator.evaluateRPN(tokens))
    }

    @Test
    fun `test full calculation simple`() {
        assertEquals(5.0, calculator.calculate("2+3"))
        assertEquals(6.0, calculator.calculate("2*3"))
        assertEquals(14.0, calculator.calculate("2+3*4"))
    }

    @Test
    fun `test full calculation with parentheses`() {
        assertEquals(20.0, calculator.calculate("(2+3)*4"))
        assertEquals(14.0, calculator.calculate("2*(3+4)"))
    }

    @Test
    fun `test full calculation with exponent`() {
        assertEquals(8.0, calculator.calculate("2^3"))
        assertEquals(11.0, calculator.calculate("2+3^2"))
    }

    @Test
    fun `test division by zero`() {
        assertFailsWith<ArithmeticException> {
            calculator.calculate("5/0")
        }
    }

    @Test
    fun `test invalid parentheses`() {
        assertFailsWith<IllegalArgumentException> {
            calculator.calculate("(2+3")
        }
    }

    @Test
    fun `test invalid expression`() {
        assertFailsWith<IllegalArgumentException> {
            calculator.calculate("2++3")
        }
    }
}
