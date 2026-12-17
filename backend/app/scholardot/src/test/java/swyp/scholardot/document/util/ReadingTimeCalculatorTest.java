package swyp.scholardot.document.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReadingTimeCalculatorTest {

    @Test
    void combinesTextMathAndImageTime() {
        // 27,000자 / 900 = 30분, 수식 6 × 0.5 = 3분, 이미지 5 × 0.3 = 1.5분 → 34.5 → 35분
        assertEquals(35, ReadingTimeCalculator.estimateMinutes(27_000, 6, 5, 900, 0.5, 0.3));
    }

    @Test
    void roundsUpAndHasMinimumOfOneMinute() {
        assertEquals(1, ReadingTimeCalculator.estimateMinutes(100, 0, 0, 900, 0.5, 0.3));
        assertEquals(2, ReadingTimeCalculator.estimateMinutes(901, 0, 0, 900, 0.5, 0.3));
    }

    @Test
    void returnsZeroForEmptyDocument() {
        assertEquals(0, ReadingTimeCalculator.estimateMinutes(0, 0, 0, 900, 0.5, 0.3));
    }

    @Test
    void ignoresTextTermWhenSpeedIsInvalid() {
        assertEquals(3, ReadingTimeCalculator.estimateMinutes(10_000, 6, 0, 0, 0.5, 0.3));
    }
}
