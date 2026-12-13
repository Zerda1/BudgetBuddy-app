package com.budgetbuddy.overview;

import com.budgetbuddy.common.Period;
import com.budgetbuddy.openingbalance.OpeningBalance;
import com.budgetbuddy.openingbalance.OpeningBalanceRepository;
import com.budgetbuddy.recurring.CompletedTransaction;
import com.budgetbuddy.recurring.CompletedTransactionRepository;
import com.budgetbuddy.recurring.RecurringItemService;
import com.budgetbuddy.recurring.RecurringOccurrence;
import com.budgetbuddy.recurring.TransactionType;
import com.budgetbuddy.savingsgoal.SavingsGoalService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
        RunningBalance balance = openingBalance == null
                ? new RunningBalance(null, null, loaded)
                : new RunningBalance(openingBalance.getAmount(), openingBalance.getEffectiveDate(), loaded);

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

        // The savings rate is per month, so it is only compared for a single month.
        BigDecimal estimatedBalance = balance.atEndOf(period.to());
        BigDecimal projectedBalance = estimatedBalance == null
                ? null
                : estimatedBalance.add(plannedIncome).subtract(plannedExpenses);

        YearMonth singleMonth = period.singleMonth();
        boolean showSavings = singleMonth != null && !savingsGoals.list().isEmpty();
        BigDecimal savingsNeeded = showSavings ? savingsGoals.monthlyAmountNeededFor(singleMonth) : null;

        return new MonthlyOverviewResponse(
                singleMonth,
                period.from(),
                period.to(),
                income,
                expenses,
                income.subtract(expenses),
                balance.atStartOf(period.from()),
                estimatedBalance,
                openingBalance == null ? null : openingBalance.getEffectiveDate(),
                plannedIncome,
                plannedExpenses,
                plannedRemaining,
                openingBalance != null,
                !periodTransactions.isEmpty() || !planned.isEmpty(),
                planned.stream().map(PlannedOccurrenceResponse::from).toList(),
                overdue.stream().map(PlannedOccurrenceResponse::from).toList(),
                savingsNeeded,
                showSavings ? plannedRemaining.compareTo(savingsNeeded) >= 0 : null,
                months(period, periodTransactions, balance),
                projectedBalance,
                expensesByCategory(periodTransactions)
        );
    }

    private List<CategoryTotalResponse> expensesByCategory(List<CompletedTransaction> periodTransactions) {
        Map<String, BigDecimal> totals = new HashMap<>();
        periodTransactions.stream()
                .filter(transaction -> transaction.getType() == TransactionType.EXPENSE)
                .forEach(transaction -> totals.merge(
                        transaction.getCategory().isBlank() ? "Ohne Kategorie" : transaction.getCategory(),
                        transaction.getAmount(),
                        BigDecimal::add
                ));
        return totals.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .map(entry -> new CategoryTotalResponse(entry.getKey(), entry.getValue()))
                .toList();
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
