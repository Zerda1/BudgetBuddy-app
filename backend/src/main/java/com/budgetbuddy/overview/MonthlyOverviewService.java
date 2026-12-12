package com.budgetbuddy.overview;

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
        LocalDate monthStart = month.atDay(1);
        LocalDate monthEnd = month.plusMonths(1).atDay(1);
        LocalDate today = LocalDate.now(clock);
        List<CompletedTransaction> monthTransactions = transactions
                .findByTransactionDateGreaterThanEqualAndTransactionDateLessThan(monthStart, monthEnd);

        BigDecimal income = sum(monthTransactions, TransactionType.INCOME);
        BigDecimal expenses = sum(monthTransactions, TransactionType.EXPENSE);

        List<RecurringOccurrence> openOccurrences = recurringItems.findOpenOccurrencesBefore(monthEnd);
        List<RecurringOccurrence> planned = openOccurrences.stream()
                .filter(occurrence -> !occurrence.date().isBefore(monthStart))
                .toList();
        List<RecurringOccurrence> overdue = openOccurrences.stream()
                .filter(occurrence -> occurrence.date().isBefore(monthStart) && occurrence.date().isBefore(today))
                .toList();
        BigDecimal plannedIncome = sumOccurrences(planned, TransactionType.INCOME);
        BigDecimal plannedExpenses = sumOccurrences(planned, TransactionType.EXPENSE);
        BigDecimal plannedRemaining = income.add(plannedIncome).subtract(expenses).subtract(plannedExpenses);

        OpeningBalance openingBalance = openingBalances.findById(1L).orElse(null);
        BigDecimal estimatedBalance = estimatedBalance(openingBalance, monthEnd);

        boolean hasSavingsGoals = !savingsGoals.list().isEmpty();
        BigDecimal savingsNeeded = hasSavingsGoals ? savingsGoals.monthlyAmountNeededFor(month) : null;

        return new MonthlyOverviewResponse(
                month,
                income,
                expenses,
                income.subtract(expenses),
                estimatedBalance,
                openingBalance == null ? null : openingBalance.getEffectiveDate(),
                plannedIncome,
                plannedExpenses,
                plannedRemaining,
                openingBalance != null,
                !monthTransactions.isEmpty() || !planned.isEmpty(),
                planned.stream().map(PlannedOccurrenceResponse::from).toList(),
                overdue.stream().map(PlannedOccurrenceResponse::from).toList(),
                savingsNeeded,
                hasSavingsGoals ? plannedRemaining.compareTo(savingsNeeded) >= 0 : null
        );
    }

    /**
     * Opening balance plus completed transactions dated on or after the opening
     * date and before {@code monthEnd}. Later transactions do not count. Returns
     * null when there is no opening balance or the month ends before it applies.
     */
    private BigDecimal estimatedBalance(OpeningBalance openingBalance, LocalDate monthEnd) {
        if (openingBalance == null || !openingBalance.getEffectiveDate().isBefore(monthEnd)) {
            return null;
        }
        return transactions
                .findByTransactionDateGreaterThanEqualAndTransactionDateLessThan(
                        openingBalance.getEffectiveDate(),
                        monthEnd
                )
                .stream()
                .map(transaction -> signedAmount(transaction.getAmount(), transaction.getType()))
                .reduce(openingBalance.getAmount(), BigDecimal::add);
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

    private BigDecimal signedAmount(BigDecimal amount, TransactionType type) {
        return type == TransactionType.INCOME ? amount : amount.negate();
    }
}
