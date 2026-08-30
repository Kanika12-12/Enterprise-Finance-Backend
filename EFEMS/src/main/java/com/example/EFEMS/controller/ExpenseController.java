package com.example.EFEMS.controller;

import com.example.EFEMS.entity.Expense;
import com.example.EFEMS.repository.ExpenseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/expenses")
@CrossOrigin(origins = "http://localhost:5173") // React port explicitly allowed
public class ExpenseController {

    @Autowired
    private ExpenseRepository expenseRepository;

    @GetMapping
    public List<Expense> getAllExpenses() {
        return expenseRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<Expense> createExpense(@RequestBody Expense expense) {
        Expense savedExpense = expenseRepository.save(expense);
        return ResponseEntity.ok(savedExpense);
    }
    // Expense Status Update API (APPROVED / REJECTED)
    @PutMapping("/{id}/status")
    public ResponseEntity<Expense> updateExpenseStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        return expenseRepository.findById(id).map(expense -> {
            expense.setStatus(status.toUpperCase());
            Expense updatedExpense = expenseRepository.save(expense);
            return ResponseEntity.ok(updatedExpense);
        }).orElse(ResponseEntity.notFound().build());
    }
    // Dashboard Summary Stats API
    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getExpenseSummary() {
        List<Expense> allExpenses = expenseRepository.findAll();

        double totalSpent = allExpenses.stream()
                .filter(e -> "APPROVED".equalsIgnoreCase(e.getStatus()))
                .mapToDouble(Expense::getAmount)
                .sum();

        long pendingCount = allExpenses.stream()
                .filter(e -> "PENDING".equalsIgnoreCase(e.getStatus()))
                .count();

        long approvedCount = allExpenses.stream()
                .filter(e -> "APPROVED".equalsIgnoreCase(e.getStatus()))
                .count();

        long rejectedCount = allExpenses.stream()
                .filter(e -> "REJECTED".equalsIgnoreCase(e.getStatus()))
                .count();

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalSpent", totalSpent);
        summary.put("totalClaims", allExpenses.size());
        summary.put("pendingCount", pendingCount);
        summary.put("approvedCount", approvedCount);
        summary.put("rejectedCount", rejectedCount);

        return ResponseEntity.ok(summary);
    }
}
