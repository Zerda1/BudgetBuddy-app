package com.budgetbuddy.recurring;

import com.budgetbuddy.category.CategorySuggestionService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.YearMonth;
import java.util.List;

@Service
public class TransactionService {

    private final CompletedTransactionRepository transactions;
    private final CategorySuggestionService categorySuggestions;

    public TransactionService(
            CompletedTransactionRepository transactions,
            CategorySuggestionService categorySuggestions
    ) {
        this.transactions = transactions;
        this.categorySuggestions = categorySuggestions;
    }

    @Transactional(readOnly = true)
    public List<CompletedTransactionResponse> list(YearMonth month) {
        return transactions
                .findByRecurringItemIdIsNullAndTransactionDateGreaterThanEqualAndTransactionDateLessThanOrderByTransactionDateDesc(
                        month.atDay(1),
                        month.plusMonths(1).atDay(1)
                )
                .stream()
                .map(CompletedTransactionResponse::from)
                .toList();
    }

    @Transactional
    public CompletedTransactionResponse create(TransactionRequest request) {
        CompletedTransaction transaction = new CompletedTransaction(
                description(request),
                request.amount(),
                TransactionCategories.validate(request.type(), request.category()),
                request.type(),
                request.transactionDate()
        );
        categorySuggestions.remember(transaction.getType(), transaction.getDescription(), transaction.getCategory());
        return CompletedTransactionResponse.from(transactions.save(transaction));
    }

    @Transactional
    public CompletedTransactionResponse update(Long id, TransactionRequest request) {
        CompletedTransaction transaction = getStandaloneTransaction(id);
        String category = TransactionCategories.validate(request.type(), request.category());
        transaction.update(
                description(request),
                request.amount(),
                category,
                request.type(),
                request.transactionDate()
        );
        categorySuggestions.remember(transaction.getType(), transaction.getDescription(), transaction.getCategory());
        return CompletedTransactionResponse.from(transaction);
    }

    @Transactional
    public void delete(Long id) {
        transactions.delete(getStandaloneTransaction(id));
    }

    public TransactionCategoriesResponse categories() {
        return new TransactionCategoriesResponse(TransactionCategories.EXPENSE, TransactionCategories.INCOME);
    }

    private String description(TransactionRequest request) {
        return request.description() == null ? "" : request.description().trim();
    }

    private CompletedTransaction getStandaloneTransaction(Long id) {
        CompletedTransaction transaction = transactions.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Buchung nicht gefunden."));
        if (transaction.getRecurringItemId() != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Abgeschlossene Fälligkeiten werden über ihre wiederkehrende Position verwaltet."
            );
        }
        return transaction;
    }
}
