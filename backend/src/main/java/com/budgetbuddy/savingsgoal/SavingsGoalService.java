package com.budgetbuddy.savingsgoal;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class SavingsGoalService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final SavingsGoalRepository goals;
    private final SavingsContributionRepository contributions;
    private final Clock clock;

    public SavingsGoalService(SavingsGoalRepository goals, SavingsContributionRepository contributions, Clock clock) {
        this.goals = goals;
        this.contributions = contributions;
        this.clock = clock;
    }

    /** All money put aside for goals, with the day it left the account balance. */
    @Transactional(readOnly = true)
    public List<SavingsContribution> contributions() {
        return contributions.findAll();
    }

    /** Gives money saved before contributions were dated a date (today), once. */
    @Transactional
    public void recordUndatedSavings() {
        LocalDate today = LocalDate.now(clock);
        goals.findAll().forEach(goal -> goal.recordUndatedSavings(today));
    }

    @Transactional(readOnly = true)
    public List<SavingsGoalResponse> list() {
        return goals.findAllByOrderByTargetDateAsc().stream().map(this::toResponse).toList();
    }

    @Transactional
    public SavingsGoalResponse create(SavingsGoalRequest request) {
        SavingsGoal goal = new SavingsGoal(request.name().trim(), request.targetAmount(), request.targetDate());
        return toResponse(goals.save(goal));
    }

    @Transactional
    public SavingsGoalResponse update(Long id, SavingsGoalRequest request) {
        SavingsGoal goal = getGoal(id);
        goal.update(request.name().trim(), request.targetAmount(), request.targetDate());
        return toResponse(goal);
    }

    @Transactional
    public void delete(Long id) {
        goals.delete(getGoal(id));
    }

    @Transactional
    public SavingsGoalResponse addContribution(Long id, SavingsContributionRequest request) {
        SavingsGoal goal = getGoal(id);
        goal.addContribution(request.amount(), LocalDate.now(clock));
        return toResponse(goal);
    }

    private SavingsGoalResponse toResponse(SavingsGoal goal) {
        BigDecimal remaining = goal.getTargetAmount().subtract(goal.getSavedAmount()).max(BigDecimal.ZERO);
        int percent = goal.getSavedAmount()
                .multiply(HUNDRED)
                .divide(goal.getTargetAmount(), 0, RoundingMode.DOWN)
                .min(HUNDRED)
                .intValue();
        return new SavingsGoalResponse(
                goal.getId(),
                goal.getName(),
                goal.getTargetAmount(),
                goal.getTargetDate(),
                goal.getSavedAmount(),
                remaining,
                percent,
                monthlyAmountNeeded(goal, remaining),
                remaining.signum() == 0
        );
    }

    /**
     * Splits the remaining amount over the months from the current month until
     * the target month (at least one month) and rounds up to whole cents, so
     * saving this amount every month reaches the goal on time.
     */
    private BigDecimal monthlyAmountNeeded(SavingsGoal goal, BigDecimal remaining) {
        long months = Math.max(1, ChronoUnit.MONTHS.between(
                YearMonth.now(clock),
                YearMonth.from(goal.getTargetDate())
        ));
        return remaining.divide(BigDecimal.valueOf(months), 2, RoundingMode.UP);
    }

    private SavingsGoal getGoal(Long id) {
        return goals.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sparziel nicht gefunden."));
    }
}
