package com.budgetbuddy.overview;

import com.budgetbuddy.recurring.CompletedTransaction;
import com.budgetbuddy.recurring.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Continuous account balance, calculated from the single opening balance.
 * The balance at the end of one day is the balance at the start of the next,
 * so every month starts with the previous month's end balance, also across
 * years. Nothing is stored: edits to past transactions change all later
 * balances at the next request.
 *
 * <p>Only completed transactions dated on or after the opening date count.
 * Before the opening date there is no balance (null).
 */
class RunningBalance {

    private final BigDecimal openingAmount;
    private final LocalDate openingDate;
    private final List<CompletedTransaction> transactions;

    /**
     * @param openingAmount balance at the start of {@code openingDate}, or null without opening balance
     * @param transactions  completed transactions; at least all from the opening date
     *                      up to the latest day that is asked for
     */
    RunningBalance(BigDecimal openingAmount, LocalDate openingDate, List<CompletedTransaction> transactions) {
        this.openingAmount = openingAmount;
        this.openingDate = openingDate;
        this.transactions = transactions;
    }

    /** Balance at the start of {@code day}, before that day's transactions. */
    BigDecimal atStartOf(LocalDate day) {
        if (openingAmount == null || day.isBefore(openingDate)) {
            return null;
        }
        return transactions.stream()
                .filter(transaction -> !transaction.getTransactionDate().isBefore(openingDate))
                .filter(transaction -> transaction.getTransactionDate().isBefore(day))
                .map(RunningBalance::signedAmount)
                .reduce(openingAmount, BigDecimal::add);
    }

    /** Balance at the end of {@code day}, after that day's transactions. */
    BigDecimal atEndOf(LocalDate day) {
        return atStartOf(day.plusDays(1));
    }

    static BigDecimal signedAmount(CompletedTransaction transaction) {
        return transaction.getType() == TransactionType.INCOME
                ? transaction.getAmount()
                : transaction.getAmount().negate();
    }
}
