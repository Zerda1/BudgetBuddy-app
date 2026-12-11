package com.budgetbuddy.recurring;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.YearMonth;
import java.util.List;

@Service
public class TransactionService {

    private final CompletedTransactionRepository transactions;

    public TransactionService(CompletedTransactionRepository transactions) {
        this.transactions = transactions;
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
                request.description().trim(),
                request.amount(),
                request.category().trim(),
                request.type(),
                request.transactionDate()
        );
        return CompletedTransactionResponse.from(transactions.save(transaction));
    }

    @Transactional
    public CompletedTransactionResponse update(Long id, TransactionRequest request) {
        CompletedTransaction transaction = getStandaloneTransaction(id);
        transaction.update(
                request.description().trim(),
                request.amount(),
                request.category().trim(),
                request.type(),
                request.transactionDate()
        );
        return CompletedTransactionResponse.from(transaction);
    }

    @Transactional
    public void delete(Long id) {
        transactions.delete(getStandaloneTransaction(id));
    }

    private CompletedTransaction getStandaloneTransaction(Long id) {
        CompletedTransaction transaction = transactions.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));
        if (transaction.getRecurringItemId() != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Recurring transactions must be changed through their recurring item"
            );
        }
        return transaction;
    }
}
