package com.example.EFEMS.controller;

import com.example.EFEMS.entity.Budget;
import com.example.EFEMS.repository.BudgetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/budgets")
@CrossOrigin(origins = "http://localhost:5173")
public class BudgetController {

    @Autowired
    private BudgetRepository budgetRepository;

    @GetMapping
    public List<Budget> getAllBudgets() {
        return budgetRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<Budget> createBudget(@RequestBody Budget budget) {
        if(budget.getSpentBudget() == null) {
            budget.setSpentBudget(0.0);
        }
        return ResponseEntity.ok(budgetRepository.save(budget));
    }
}
