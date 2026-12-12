package com.budgetbuddy.recurring;

import java.util.List;

public record TransactionCategoriesResponse(List<String> expense, List<String> income) {
}
