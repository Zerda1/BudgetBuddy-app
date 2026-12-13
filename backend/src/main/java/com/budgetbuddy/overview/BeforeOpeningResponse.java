package com.budgetbuddy.overview;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Completed transactions dated before the opening date. The opening balance
 * already contains them, so the estimated balance leaves them out. The page
 * shows them so that nobody wonders why, for example, imported older
 * expenses do not lower the balance.
 *
 * @param count    number of such transactions
 * @param net      income minus expenses of these transactions
 * @param earliest date of the oldest one
 */
public record BeforeOpeningResponse(int count, BigDecimal net, LocalDate earliest) {
}
