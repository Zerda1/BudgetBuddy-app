package com.budgetbuddy.overview;

import com.budgetbuddy.openingbalance.OpeningBalance;
import com.budgetbuddy.openingbalance.OpeningBalanceRepository;
import com.budgetbuddy.recurring.CompletedTransaction;
import com.budgetbuddy.recurring.CompletedTransactionRepository;
import com.budgetbuddy.recurring.RecurringItem;
import com.budgetbuddy.recurring.RecurringItemService;
import com.budgetbuddy.recurring.TransactionType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class MonthlyOverviewService {

    private final OpeningBalanceRepository openingBalances;
    private final CompletedTransactionRepository transactions;
    private final RecurringItemService recurringItems;

    public MonthlyOverviewService(
            OpeningBalanceRepository openingBalances,
            CompletedTransactionRepository transactions,
            RecurringItemService recurringItems
    ) {
        this.openingBalances = openingBalances;
        this.transactions = transactions;
        this.recurringItems = recurringItems;
    }

    @Transactional(readOnly = true)
    public MonthlyOverviewResponse getOverview(YearMonth month) {
        LocalDate monthStart = month.atDay(1);
        LocalDate monthEnd = month.plusMonths(1).atDay(1);
        List<CompletedTransaction> monthTransactions = transactions
                .findByTransactionDateGreaterThanEqualAndTransactionDateLessThan(monthStart, monthEnd);

        BigDecimal income = sum(monthTransactions, TransactionType.INCOME);
        BigDecimal expenses = sum(monthTransactions, TransactionType.EXPENSE);
        List<RecurringItem> planned = recurringItems.findPlannedBetween(monthStart, monthEnd);
        BigDecimal plannedIncome = planned.stream()
                .filter(item -> item.getType() == TransactionType.INCOME)
                .map(RecurringItem::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal plannedExpenses = planned.stream()
                .filter(item -> item.getType() == TransactionType.EXPENSE)
                .map(RecurringItem::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        OpeningBalance openingBalance = openingBalances.findById(1L).orElse(null);
        BigDecimal estimatedBalance = openingBalance == null
                ? null
                : transactions.findByTransactionDateGreaterThanEqual(openingBalance.getEffectiveDate()).stream()
                        .map(transaction -> signedAmount(transaction.getAmount(), transaction.getType()))
                        .reduce(openingBalance.getAmount(), BigDecimal::add);

        return new MonthlyOverviewResponse(
                month,
                income,
                expenses,
                income.subtract(expenses),
                estimatedBalance,
                plannedIncome,
                plannedExpenses,
                income.add(plannedIncome).subtract(expenses).subtract(plannedExpenses),
                openingBalance != null,
                !monthTransactions.isEmpty() || !planned.isEmpty(),
                planned.stream().map(PlannedOccurrenceResponse::from).toList()
        );
    }

    private BigDecimal sum(List<CompletedTransaction> transactions, TransactionType type) {
        return transactions.stream()
                .filter(transaction -> transaction.getType() == type)
                .map(CompletedTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal signedAmount(BigDecimal amount, TransactionType type) {
        return type == TransactionType.INCOME ? amount : amount.negate();
    }
}
