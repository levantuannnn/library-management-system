package com.library.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Tinh phi qua han / so ngay tre. Khong chua gia tri cau hinh (perDay lay tu system_settings). */
public final class FineCalculator {

    private FineCalculator() {
    }

    /** Phi qua han = so ngay tre * phi/ngay. lateDays <= 0 thi phi = 0. */
    public static BigDecimal overdueFine(int lateDays, BigDecimal perDay) {
        if (lateDays <= 0 || perDay == null) {
            return BigDecimal.ZERO;
        }
        return perDay.multiply(BigDecimal.valueOf(lateDays));
    }

    /** So ngay tre = max(0, ngay tra thuc te - due_date). */
    public static int lateDays(LocalDate due, LocalDate returned) {
        if (due == null || returned == null) {
            return 0;
        }
        long days = ChronoUnit.DAYS.between(due, returned);
        return (int) Math.max(0, days);
    }
}
