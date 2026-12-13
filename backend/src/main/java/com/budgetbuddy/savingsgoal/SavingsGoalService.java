package com.budgetbuddy.savingsgoal;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class SavingsGoalService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final SavingsGoalRepository goals;
    private final Clock clock;

    public SavingsGoalService(SavingsGoalRepository goals, Clock clock) {
        this.goals = goals;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<SavingsGoalResponse> list() {
        return goals.findAllByOrderByTargetDateAsc().stream().map(this::toResponse).toList();
    }

    @Transactional
    public SavingsGoalResponse create(SavingsGoalRequest request) {
        SavingsGoal goal = new SavingsGoal(request.name().trim(), request.targetAmount(), request.targetDate());
        if (request.savedAmount() != null) {
            goal.setSavedAmount(request.savedAmount());
        }
        return toResponse(goals.save(goal));
    }

    @Transactional
    public SavingsGoalResponse update(Long id, SavingsGoalRequest request) {
        SavingsGoal goal = getGoal(id);
        // A goal whose date has passed can still be renamed without moving the date.
        if (!request.targetDate().equals(goal.getTargetDate())) {
            }
        goal.update(request.name().trim(), request.targetAmount(), request.targetDate());
        if (request.savedAmount() != null) {
            goal.setSavedAmount(request.savedAmount());
        }
        return toResponse(goal);
    }

    @Transactional
    public void delete(Long id) {
        goals.delete(getGoal(id));
    }

    @Transactional
    public SavingsGoalResponse addContribution(Long id, SavingsContributionRequest request) {
        SavingsGoal goal = getGoal(id);
        goal.addContribution(request.amount());
        return toResponse(goal);
    }

    /**
     * Sums the monthly amounts still needed for goals that are not reached yet
     * and whose target month is not before the selected month.
     */
    @Transactional(readOnly = true)
    public BigDecimal monthlyAmountNeededFor(YearMonth month) {
        return goals.findAll().stream()
                .filter(goal -> !YearMonth.from(goal.getTargetDate()).isBefore(month))
                .map(this::toResponse)
                .filter(goal -> !goal.reached())
                .map(SavingsGoalResponse::monthlyAmountNeeded)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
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
