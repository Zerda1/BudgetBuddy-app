package com.budgetbuddy.savingsgoal;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * On start, money that was saved before contributions had a date gets one
 * (today), so it is taken off the account balance like every new contribution.
 */
@Component
class UndatedSavingsMigration implements ApplicationRunner {

    private final SavingsGoalService service;

    UndatedSavingsMigration(SavingsGoalService service) {
        this.service = service;
    }

    @Override
    public void run(ApplicationArguments args) {
        service.recordUndatedSavings();
    }
}
