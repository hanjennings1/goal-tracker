package com.techmas.goal_tracker.goal;

import com.techmas.goal_tracker.checkin.CheckInRepository;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/goals")
public class GoalController {

    private final GoalRepository goals;
    private final CheckInRepository checkIns;

    public GoalController(GoalRepository goals, CheckInRepository checkIns) {
        this.goals = goals;
        this.checkIns = checkIns;
    }

    @GetMapping
    public List<Goal> list() {
        return goals.findAllByOrderByIdAsc();
    }

    @GetMapping("/{id}")
    public Goal get(@PathVariable Long id) {
        return goals.findById(id).orElseThrow(() -> notFound(id));
    }

    @PostMapping
    public ResponseEntity<Goal> create(@Valid @RequestBody NewGoal request) {
        Goal saved = goals.save(new Goal(request.title().strip(), request.why()));
        return ResponseEntity.created(URI.create("/api/goals/" + saved.getId())).body(saved);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        Goal goal = get(id);
        checkIns.deleteByGoal(goal); // remove its check-ins first
        goals.delete(goal);
        return ResponseEntity.noContent().build();
    }

    public static ResponseStatusException notFound(Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "No goal with id " + id);
    }
}