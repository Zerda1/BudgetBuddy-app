package com.budgetbuddy.insights;

import com.budgetbuddy.category.CategoryRules;
import com.budgetbuddy.recurring.CompletedTransaction;
import com.budgetbuddy.recurring.CompletedTransactionRepository;
import com.budgetbuddy.recurring.RecurringItemRepository;
import com.budgetbuddy.recurring.TransactionType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Finds recurring payments that are not set up yet and unusually high spending
 * per category (#8). Only data already in BudgetBuddy is used.
 */
@Service
public class InsightService {

    private final CompletedTransactionRepository transactions;
    private final RecurringItemRepository recurringItems;
    private final InsightDismissalRepository dismissals;

    public InsightService(
            CompletedTransactionRepository transactions,
            RecurringItemRepository recurringItems,
            InsightDismissalRepository dismissals
    ) {
        this.transactions = transactions;
        this.recurringItems = recurringItems;
        this.dismissals = dismissals;
    }

    @Transactional(readOnly = true)
    public InsightsResponse insights(YearMonth month) {
        List<CompletedTransaction> upToMonthEnd =
                transactions.findByTransactionDateLessThanOrderByTransactionDateAsc(month.plusMonths(1).atDay(1));
        long monthsWithData = upToMonthEnd.stream()
                .map(transaction -> YearMonth.from(transaction.getTransactionDate()))
                .distinct()
                .count();
        if (monthsWithData < 2) {
            return new InsightsResponse(false, List.of(), List.of());
        }
        return new InsightsResponse(true, recurringPayments(month, upToMonthEnd), unusualSpending(month, upToMonthEnd));
    }

    @Transactional
    public void dismiss(String key) {
        if (!dismissals.existsByInsightKey(key)) {
            dismissals.save(new InsightDismissal(key));
        }
    }

    private List<InsightsResponse.RecurringPaymentHint> recurringPayments(
            YearMonth month,
            List<CompletedTransaction> upToMonthEnd
    ) {
        LocalDate from = month.minusMonths(InsightRules.LOOKBACK_MONTHS - 1L).atDay(1);
        Set<String> setUp = recurringItems.findAll().stream()
                .map(item -> groupKey(item.getType(), item.getDescription()))
                .collect(Collectors.toSet());

        Map<String, List<CompletedTransaction>> groups = upToMonthEnd.stream()
                .filter(transaction -> transaction.getRecurringItemId() == null)
                .filter(transaction -> !transaction.getTransactionDate().isBefore(from))
                .filter(transaction -> !CategoryRules.key(transaction.getDescription()).isEmpty())
                .collect(Collectors.groupingBy(
                        transaction -> groupKey(transaction.getType(), transaction.getDescription()),
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        List<InsightsResponse.RecurringPaymentHint> hints = new ArrayList<>();
        groups.forEach((group, items) -> {
            String key = "recurring:" + group;
            if (setUp.contains(group) || dismissals.existsByInsightKey(key)) {
                return;
            }
            BigDecimal typical = median(items.stream().map(CompletedTransaction::getAmount).toList());
            BigDecimal tolerance = typical.multiply(InsightRules.AMOUNT_TOLERANCE);
            List<CompletedTransaction> similar = items.stream()
                    .filter(item -> item.getAmount().subtract(typical).abs().compareTo(tolerance) <= 0)
                    .sorted(Comparator.comparing(CompletedTransaction::getTransactionDate))
                    .toList();
            if (similar.size() < InsightRules.MIN_OCCURRENCES || !roughlyMonthly(similar)) {
                return;
            }
            CompletedTransaction last = similar.get(similar.size() - 1);
            hints.add(new InsightsResponse.RecurringPaymentHint(
                    key,
                    last.getDescription(),
                    last.getType(),
                    last.getCategory(),
                    typical.setScale(2, RoundingMode.HALF_UP),
                    similar.size(),
                    similar.get(0).getTransactionDate(),
                    last.getTransactionDate()
            ));
        });
        return hints;
    }

    private List<InsightsResponse.SpendingHint> unusualSpending(
            YearMonth month,
            List<CompletedTransaction> upToMonthEnd
    ) {
        Map<String, BigDecimal> current = expensesByCategory(month, upToMonthEnd);
        Map<String, BigDecimal> previous = expensesByCategory(month.minusMonths(1), upToMonthEnd);
        List<InsightsResponse.SpendingHint> hints = new ArrayList<>();
        current.forEach((category, amount) -> {
            BigDecimal before = previous.getOrDefault(category, BigDecimal.ZERO);
            String key = "spending:" + category + ":" + month;
            if (before.signum() <= 0
                    || amount.compareTo(before.multiply(InsightRules.MIN_INCREASE_RATIO)) <= 0
                    || amount.subtract(before).compareTo(InsightRules.MIN_INCREASE_AMOUNT) < 0
                    || dismissals.existsByInsightKey(key)) {
                return;
            }
            int percent = amount.subtract(before)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(before, 0, RoundingMode.HALF_UP)
                    .intValue();
            hints.add(new InsightsResponse.SpendingHint(key, category, amount, before, percent));
        });
        hints.sort(Comparator.comparing(InsightsResponse.SpendingHint::increasePercent).reversed());
        return hints;
    }

    private Map<String, BigDecimal> expensesByCategory(YearMonth month, List<CompletedTransaction> all) {
        Map<String, BigDecimal> sums = new TreeMap<>();
        all.stream()
                .filter(transaction -> transaction.getType() == TransactionType.EXPENSE)
                .filter(transaction -> YearMonth.from(transaction.getTransactionDate()).equals(month))
                .forEach(transaction -> sums.merge(
                        transaction.getCategory().isBlank() ? "Ohne Kategorie" : transaction.getCategory(),
                        transaction.getAmount(),
                        BigDecimal::add
                ));
        return sums;
    }

    private static boolean roughlyMonthly(List<CompletedTransaction> sorted) {
        for (int i = 1; i < sorted.size(); i++) {
            long days = ChronoUnit.DAYS.between(
                    sorted.get(i - 1).getTransactionDate(),
                    sorted.get(i).getTransactionDate()
            );
            if (days < InsightRules.MIN_GAP_DAYS || days > InsightRules.MAX_GAP_DAYS) {
                return false;
            }
        }
        return true;
    }

    private static BigDecimal median(List<BigDecimal> amounts) {
        List<BigDecimal> sorted = amounts.stream().sorted().toList();
        int middle = sorted.size() / 2;
        if (sorted.size() % 2 == 1) {
            return sorted.get(middle);
        }
        return sorted.get(middle - 1).add(sorted.get(middle)).divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
    }

    private static String groupKey(TransactionType type, String description) {
        return type + ":" + CategoryRules.key(description);
    }
}
