package shopcalc;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CalculatorTest {
    @Test
    void scoreOfFive() {
        assertEquals(12, Calculator.score(5));
    }

    @Test
    void scoreOfZero() {
        assertEquals(1, Calculator.score(0));
    }

    @Test
    void scoreOfNegative() {
        assertEquals(-5, Calculator.score(-3));
    }
}
