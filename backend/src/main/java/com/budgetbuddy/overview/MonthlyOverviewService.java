package com.budgetbuddy.overview;

import com.budgetbuddy.common.Period;
import com.budgetbuddy.openingbalance.OpeningBalance;
import com.budgetbuddy.openingbalance.OpeningBalanceRepository;
import com.budgetbuddy.recurring.CompletedTransaction;
import com.budgetbuddy.recurring.CompletedTransactionRepository;
import com.budgetbuddy.recurring.RecurringItemService;
import com.budgetbuddy.recurring.RecurringOccurrence;
import com.budgetbuddy.recurring.TransactionType;
import com.budgetbuddy.savingsgoal.SavingsContribution;
import com.budgetbuddy.savingsgoal.SavingsGoalService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Service
public class MonthlyOverviewService {

    private final OpeningBalanceRepository openingBalances;
    private final CompletedTransactionRepository transactions;
    private final RecurringItemService recurringItems;
    private final SavingsGoalService savingsGoals;
    private final Clock clock;

    public MonthlyOverviewService(
            OpeningBalanceRepository openingBalances,
            CompletedTransactionRepository transactions,
            RecurringItemService recurringItems,
            SavingsGoalService savingsGoals,
            Clock clock
    ) {
        this.openingBalances = openingBalances;
        this.transactions = transactions;
        this.recurringItems = recurringItems;
        this.savingsGoals = savingsGoals;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public MonthlyOverviewResponse getOverview(YearMonth month) {
        return getOverview(Period.ofMonth(month));
    }

    @Transactional(readOnly = true)
    public MonthlyOverviewResponse getOverview(Period period) {
        LocalDate periodStart = period.from();
        LocalDate periodEnd = period.endExclusive();
        LocalDate today = LocalDate.now(clock);
        OpeningBalance openingBalance = openingBalances.findById(1L).orElse(null);

        // One query for the period and, for the running balance, everything
        // from the opening date on.
        LocalDate loadFrom = openingBalance == null || periodStart.isBefore(openingBalance.getEffectiveDate())
                ? periodStart
                : openingBalance.getEffectiveDate();
        List<CompletedTransaction> loaded = transactions
                .findByTransactionDateGreaterThanEqualAndTransactionDateLessThan(loadFrom, periodEnd);
        List<CompletedTransaction> periodTransactions = between(loaded, periodStart, periodEnd);
        List<SavingsContribution> savings = savingsGoals.contributions();
        RunningBalance balance = openingBalance == null
                ? new RunningBalance(null, null, loaded, savings)
                : new RunningBalance(openingBalance.getAmount(), openingBalance.getEffectiveDate(), loaded, savings);

        BigDecimal income = sum(periodTransactions, TransactionType.INCOME);
        BigDecimal expenses = sum(periodTransactions, TransactionType.EXPENSE);

        List<RecurringOccurrence> openOccurrences = recurringItems.findOpenOccurrencesBefore(periodEnd);
        List<RecurringOccurrence> planned = openOccurrences.stream()
                .filter(occurrence -> !occurrence.date().isBefore(periodStart))
                .toList();
        List<RecurringOccurrence> overdue = openOccurrences.stream()
                .filter(occurrence -> occurrence.date().isBefore(periodStart) && occurrence.date().isBefore(today))
                .toList();
        BigDecimal plannedIncome = sumOccurrences(planned, TransactionType.INCOME);
        BigDecimal plannedExpenses = sumOccurrences(planned, TransactionType.EXPENSE);
        BigDecimal plannedRemaining = income.add(plannedIncome).subtract(expenses).subtract(plannedExpenses);

        BigDecimal endBalance = balance.atEndOf(period.to());

        return new MonthlyOverviewResponse(
                period.singleMonth(),
                period.from(),
                period.to(),
                income,
                expenses,
                income.subtract(expenses),
                balance.atStartOf(period.from()),
                endBalance,
                openingBalance == null ? null : openingBalance.getEffectiveDate(),
                plannedIncome,
                plannedExpenses,
                plannedRemaining,
                openingBalance != null,
                !periodTransactions.isEmpty() || !planned.isEmpty(),
                planned.stream().map(PlannedOccurrenceResponse::from).toList(),
                overdue.stream().map(PlannedOccurrenceResponse::from).toList(),
                months(period, periodTransactions, balance),
                currentBalance(openingBalance, today, savings),
                savings.stream()
                        .filter(saving -> !saving.getContributionDate().isAfter(today))
                        .map(SavingsContribution::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add),
                sumOccurrences(
                        recurringItems.findOpenOccurrencesBefore(YearMonth.from(today).plusMonths(1).atDay(1)),
                        TransactionType.EXPENSE
                )
        );
    }

    /** Balance at the end of today, whatever period is shown. */
    private BigDecimal currentBalance(OpeningBalance openingBalance, LocalDate today, List<SavingsContribution> savings) {
        if (openingBalance == null) {
            return null;
        }
        LocalDate from = openingBalance.getEffectiveDate();
        List<CompletedTransaction> untilToday = from.isAfter(today)
                ? List.of()
                : transactions.findByTransactionDateGreaterThanEqualAndTransactionDateLessThan(from, today.plusDays(1));
        return new RunningBalance(openingBalance.getAmount(), from, untilToday, savings).atEndOf(today);
    }

    /** One row per calendar month, cut to the period at its first and last month. */
    private List<MonthBalanceResponse> months(
            Period period,
            List<CompletedTransaction> periodTransactions,
            RunningBalance balance
    ) {
        List<MonthBalanceResponse> rows = new ArrayList<>();
        for (YearMonth month = YearMonth.from(period.from());
             !month.isAfter(YearMonth.from(period.to()));
             month = month.plusMonths(1)) {
            LocalDate from = month.atDay(1).isBefore(period.from()) ? period.from() : month.atDay(1);
            LocalDate to = month.atEndOfMonth().isAfter(period.to()) ? period.to() : month.atEndOfMonth();
            List<CompletedTransaction> monthTransactions = between(periodTransactions, from, to.plusDays(1));
            rows.add(new MonthBalanceResponse(
                    month,
                    from,
                    to,
                    balance.atStartOf(from),
                    sum(monthTransactions, TransactionType.INCOME),
                    sum(monthTransactions, TransactionType.EXPENSE),
                    balance.atEndOf(to)
            ));
        }
        return rows;
    }

    private List<CompletedTransaction> between(
            List<CompletedTransaction> transactions,
            LocalDate fromInclusive,
            LocalDate toExclusive
    ) {
        return transactions.stream()
                .filter(transaction -> !transaction.getTransactionDate().isBefore(fromInclusive))
                .filter(transaction -> transaction.getTransactionDate().isBefore(toExclusive))
                .toList();
    }

    private BigDecimal sum(List<CompletedTransaction> transactions, TransactionType type) {
        return transactions.stream()
                .filter(transaction -> transaction.getType() == type)
                .map(CompletedTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumOccurrences(List<RecurringOccurrence> occurrences, TransactionType type) {
        return occurrences.stream()
                .filter(occurrence -> occurrence.item().getType() == type)
                .map(occurrence -> occurrence.item().getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
