package com.techmas.goal_tracker.checkin;

import com.techmas.goal_tracker.goal.Goal;
import com.techmas.goal_tracker.goal.GoalController;
import com.techmas.goal_tracker.goal.GoalRepository;
import jakarta.validation.Valid;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/goals/{goalId}/check-ins")
public class CheckInController {

    private final GoalRepository goals;
    private final CheckInRepository checkIns;

    public CheckInController(GoalRepository goals, CheckInRepository checkIns) {
        this.goals = goals;
        this.checkIns = checkIns;
    }

    @GetMapping
    public List<CheckIn> list(@PathVariable Long goalId) {
        return checkIns.findByGoalOrderByWeekOfDesc(findGoal(goalId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CheckIn create(@PathVariable Long goalId, @Valid @RequestBody NewCheckIn request) {
        Goal goal = findGoal(goalId);
        LocalDate day = request.date() != null ? request.date() : LocalDate.now();
        LocalDate weekOf = day.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        if (checkIns.existsByGoalAndWeekOf(goal, weekOf)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Already checked in for the week of " + weekOf);
        }
        return checkIns.save(new CheckIn(goal, weekOf, request.onTrack(), request.note()));
    }

    private Goal findGoal(Long goalId) {
        return goals.findById(goalId).orElseThrow(() -> GoalController.notFound(goalId));
    }
}