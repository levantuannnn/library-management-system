package com.library.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit test cho {@link FineCalculator} — theo CONTRACT mục 7 và
 * {@code docs/BUSINESS_RULES.md} BR-TRẢ-01:
 * {@code late_days = max(0, ngày trả thực tế − due_date)};
 * phí = {@code late_days × fine_per_day} cho từng cuốn.
 *
 * <p>So sánh {@link BigDecimal} bằng {@code compareTo} để không phụ thuộc scale.
 */
@DisplayName("FineCalculator — phí quá hạn / số ngày trễ")
class FineCalculatorTest {

    private static final BigDecimal PER_DAY = new BigDecimal("5000");

    private static void assertMoneyEquals(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual),
                "kỳ vọng " + expected + " nhưng nhận " + actual);
    }

    @Test
    @DisplayName("overdueFine: 0 ngày trễ thì phí = 0")
    void overdueFineZeroDays() {
        assertMoneyEquals("0", FineCalculator.overdueFine(0, PER_DAY));
    }

    @Test
    @DisplayName("overdueFine: 5 ngày trễ × 5000 = 25000 (khớp seed: phiếu BR0005 trả trễ 5 ngày, phạt 25000)")
    void overdueFineFiveDays() {
        assertMoneyEquals("25000", FineCalculator.overdueFine(5, PER_DAY));
    }

    @Test
    @DisplayName("overdueFine: 1 ngày trễ = đúng fine_per_day")
    void overdueFineOneDay() {
        assertMoneyEquals("5000", FineCalculator.overdueFine(1, PER_DAY));
    }

    @Test
    @DisplayName("overdueFine: số ngày âm được chặn về 0 (không bao giờ phí âm)")
    void overdueFineNegativeDaysClampedToZero() {
        assertMoneyEquals("0", FineCalculator.overdueFine(-3, PER_DAY));
    }

    @Test
    @DisplayName("overdueFine: 13 ngày trễ × 5000 = 65000 (khớp seed: phiếu BR0004 quá hạn 13 ngày, phạt 65000/cuốn)")
    void overdueFineThirteenDays() {
        assertMoneyEquals("65000", FineCalculator.overdueFine(13, PER_DAY));
    }

    @Test
    @DisplayName("lateDays: trả đúng hạn = 0")
    void lateDaysOnDueDate() {
        LocalDate due = LocalDate.of(2026, 12, 4);
        assertEquals(0, FineCalculator.lateDays(due, due));
    }

    @Test
    @DisplayName("lateDays: trả sớm (trước hạn) = 0, không âm")
    void lateDaysEarlyReturnIsZero() {
        assertEquals(0, FineCalculator.lateDays(
                LocalDate.of(2026, 12, 4), LocalDate.of(2026, 11, 22)));
        assertEquals(0, FineCalculator.lateDays(
                LocalDate.of(2026, 12, 4), LocalDate.of(2026, 12, 3)));
    }

    @Test
    @DisplayName("lateDays: trả trễ 5 ngày (BR0005: hạn 15/11, trả 20/11)")
    void lateDaysFiveDaysLate() {
        assertEquals(5, FineCalculator.lateDays(
                LocalDate.of(2026, 11, 15), LocalDate.of(2026, 11, 20)));
    }

    @Test
    @DisplayName("lateDays: trả trễ 1 ngày = 1")
    void lateDaysOneDayLate() {
        assertEquals(1, FineCalculator.lateDays(
                LocalDate.of(2026, 11, 19), LocalDate.of(2026, 11, 20)));
    }
}
