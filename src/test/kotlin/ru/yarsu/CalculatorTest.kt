package ru.yarsu

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class CalculatorTest {

    private val calculator = Calculator()

    @Test
    fun testBasicOperations() {
        assertEquals(5.0, calculator.calculate("2 + 3"))
        assertEquals(1.0, calculator.calculate("5 - 4"))
        assertEquals(6.0, calculator.calculate("2 * 3"))
        assertEquals(2.0, calculator.calculate("6 / 3"))
        assertEquals(8.0, calculator.calculate("2 ^ 3"))
    }

    @Test
    fun testComplexExpressions() {
        assertEquals(14.0, calculator.calculate("2 + 3 * 4"))
        assertEquals(20.0, calculator.calculate("(2 + 3) * 4"))
        assertEquals(10.0, calculator.calculate("2 * 3 + 4"))
        assertEquals(14.0, calculator.calculate("2 * (3 + 4)"))
    }

    @Test
    fun testExpressionWithSpaces() {
        assertEquals(5.0, calculator.calculate("  2  +  3  "))
        assertEquals(6.0, calculator.calculate("2 * 3 "))
        assertEquals(1.0, calculator.calculate(" 5 - 4 "))
    }

    @Test
    fun testDecimalNumbers() {
        assertEquals(3.5, calculator.calculate("1.5 + 2"))
        assertEquals(2.5, calculator.calculate("5.0 / 2"))
        assertEquals(0.75, calculator.calculate("0.5 * 1.5"))
    }

    @Test
    fun testOperatorPrecedence() {
        assertEquals(14.0, calculator.calculate("2 + 3 * 4")) // 2 + 12 = 14
        assertEquals(20.0, calculator.calculate("(2 + 3) * 4")) // 5 * 4 = 20
        assertEquals(10.0, calculator.calculate("2 * 3 + 4")) // 6 + 4 = 10
        assertEquals(14.0, calculator.calculate("2 * (3 + 4)")) // 2 * 7 = 14
        assertEquals(11.0, calculator.calculate("2 + 3 ^ 2")) // 2 + 9 = 11
        assertEquals(25.0, calculator.calculate("(2 + 3) ^ 2")) // 5 ^ 2 = 25
    }

    @Test
    fun testDivisionByZero() {
        assertFailsWith<ArithmeticException> {
            calculator.calculate("5 / 0")
        }
        assertFailsWith<ArithmeticException> {
            calculator.calculate("10 / (5 - 5)")
        }
    }

    @Test
    fun testNegativeResults() {
        assertEquals(-1.0, calculator.calculate("2 - 3"))
        assertEquals(-5.0, calculator.calculate("0 - 5"))
    }

    @Test
    fun testComplexNestedExpressions() {
        assertEquals(21.5, calculator.calculate("(2 + 3) * (4 + 5) / 2 - 1")) // 5 * 9 / 2 - 1 = 22.5 - 1 = 21.5
        assertEquals(26.0, calculator.calculate("2 ^ (1 + 2) * 3 + 2")) // 2^3 * 3 + 2 = 8 * 3 + 2 = 26
    }

    @Test
    fun testTokenize() {
        val tokens = calculator.tokenize("2 + 3 * (4 - 1)")

        assertEquals(9, tokens.size)

        // Проверяем типы токенов
        assertTrue(tokens[0] is Token.NumberToken)
        assertEquals(2.0, (tokens[0] as Token.NumberToken).value)

        assertTrue(tokens[1] is Token.OperatorToken)
        assertEquals('+', (tokens[1] as Token.OperatorToken).operator)

        assertTrue(tokens[2] is Token.NumberToken)
        assertEquals(3.0, (tokens[2] as Token.NumberToken).value)

        assertTrue(tokens[3] is Token.OperatorToken)
        assertEquals('*', (tokens[3] as Token.OperatorToken).operator)

        assertTrue(tokens[4] is Token.LeftParenthesis)

        assertTrue(tokens[5] is Token.NumberToken)
        assertEquals(4.0, (tokens[5] as Token.NumberToken).value)

        assertTrue(tokens[6] is Token.OperatorToken)
        assertEquals('-', (tokens[6] as Token.OperatorToken).operator)

        assertTrue(tokens[7] is Token.NumberToken)
        assertEquals(1.0, (tokens[7] as Token.NumberToken).value)

        assertTrue(tokens[8] is Token.RightParenthesis)
    }

    @Test
    fun testConvertToRPN() {
        val rpn = calculator.convertToRPN("3 + 4 * 2")
        // Ожидаемая RPN: 3 4 2 * +
        assertEquals(5, rpn.size)

        assertTrue(rpn[0] is Token.NumberToken)
        assertEquals(3.0, (rpn[0] as Token.NumberToken).value)

        assertTrue(rpn[1] is Token.NumberToken)
        assertEquals(4.0, (rpn[1] as Token.NumberToken).value)

        assertTrue(rpn[2] is Token.NumberToken)
        assertEquals(2.0, (rpn[2] as Token.NumberToken).value)

        assertTrue(rpn[3] is Token.OperatorToken)
        assertEquals('*', (rpn[3] as Token.OperatorToken).operator)

        assertTrue(rpn[4] is Token.OperatorToken)
        assertEquals('+', (rpn[4] as Token.OperatorToken).operator)
    }

    @Test
    fun testEvaluateRPN() {
        val rpn = listOf(
            Token.NumberToken(3.0),
            Token.NumberToken(4.0),
            Token.NumberToken(2.0),
            Token.OperatorToken('*'),
            Token.OperatorToken('+'),
        )
        assertEquals(11.0, calculator.evaluateRPN(rpn))
    }

    @Test
    fun testEvaluateRPNComplex() {
        val rpn = listOf(
            Token.NumberToken(3.0),
            Token.NumberToken(4.0),
            Token.NumberToken(2.0),
            Token.OperatorToken('*'),
            Token.NumberToken(1.0),
            Token.NumberToken(5.0),
            Token.OperatorToken('-'),
            Token.NumberToken(2.0),
            Token.OperatorToken('^'),
            Token.OperatorToken('/'),
            Token.OperatorToken('+'),
        )
        assertEquals(3.5, calculator.evaluateRPN(rpn))
    }

    @Test
    fun testEmptyExpression() {
        assertFailsWith<IllegalArgumentException> {
            calculator.calculate("")
        }
        assertFailsWith<IllegalArgumentException> {
            calculator.calculate("   ")
        }
    }

    @Test
    fun testSingleNumber() {
        assertEquals(5.0, calculator.calculate("5"))
        assertEquals(3.14, calculator.calculate("3.14"))
    }

    @Test
    fun testPowerOperation() {
        assertEquals(1.0, calculator.calculate("5 ^ 0"))
        assertEquals(5.0, calculator.calculate("5 ^ 1"))
        assertEquals(25.0, calculator.calculate("5 ^ 2"))
        assertEquals(0.25, calculator.calculate("2 ^ -2")) // 1/4 = 0.25
    }
}
