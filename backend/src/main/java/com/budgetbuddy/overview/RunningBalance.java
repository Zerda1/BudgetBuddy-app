package com.budgetbuddy.overview;

import com.budgetbuddy.recurring.CompletedTransaction;
import com.budgetbuddy.recurring.TransactionType;
import com.budgetbuddy.savingsgoal.SavingsContribution;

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
 * <p>Money put aside for savings goals leaves the balance on the day it was
 * put aside, like a transfer to a sub-account; it is not an expense.
 *
 * <p>Only completed transactions dated on or after the opening date count.
 * Before the opening date there is no balance (null).
 */
class RunningBalance {

    private final BigDecimal openingAmount;
    private final LocalDate openingDate;
    private final List<CompletedTransaction> transactions;
    private final List<SavingsContribution> savings;

    /**
     * @param openingAmount balance at the start of {@code openingDate}, or null without opening balance
     * @param transactions  completed transactions; at least all from the opening date
     *                      up to the latest day that is asked for
     * @param savings       money put aside for savings goals, any date
     */
    RunningBalance(
            BigDecimal openingAmount,
            LocalDate openingDate,
            List<CompletedTransaction> transactions,
            List<SavingsContribution> savings
    ) {
        this.openingAmount = openingAmount;
        this.openingDate = openingDate;
        this.transactions = transactions;
        this.savings = savings;
    }

    /** Balance at the start of {@code day}, before that day's transactions. */
    BigDecimal atStartOf(LocalDate day) {
        if (openingAmount == null || day.isBefore(openingDate)) {
            return null;
        }
        BigDecimal afterTransactions = transactions.stream()
                .filter(transaction -> !transaction.getTransactionDate().isBefore(openingDate))
                .filter(transaction -> transaction.getTransactionDate().isBefore(day))
                .map(RunningBalance::signedAmount)
                .reduce(openingAmount, BigDecimal::add);
        return afterTransactions.subtract(savedBefore(day));
    }

    /** Money put aside for goals from the opening date until the start of {@code day}. */
    BigDecimal savedBefore(LocalDate day) {
        if (openingDate == null) {
            return BigDecimal.ZERO;
        }
        return savings.stream()
                .filter(saving -> !saving.getContributionDate().isBefore(openingDate))
                .filter(saving -> saving.getContributionDate().isBefore(day))
                .map(SavingsContribution::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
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
