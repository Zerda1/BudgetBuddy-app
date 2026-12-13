package com.budgetbuddy.overview;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

/**
 * One calendar month inside the selected period. At the edges of a custom
 * period, {@code from} and {@code to} only cover the selected days.
 *
 * @param startBalance balance at the start of {@code from}; equals the previous row's
 *                     end balance; null before the opening date
 * @param endBalance   balance at the end of {@code to}; null before the opening date
 */
public record MonthBalanceResponse(
        YearMonth month,
        LocalDate from,
        LocalDate to,
        BigDecimal startBalance,
        BigDecimal income,
        BigDecimal expenses,
        BigDecimal endBalance
) {
}
