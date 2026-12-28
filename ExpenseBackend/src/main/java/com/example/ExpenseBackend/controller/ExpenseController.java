package com.example.ExpenseBackend.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.ExpenseBackend.entity.Expense;
import com.example.ExpenseBackend.entity.PaymentMode;
import com.example.ExpenseBackend.service.ExpenseService;

@RestController
@RequestMapping("/api/expenses")
@CrossOrigin(origins = "*")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping
    public ResponseEntity<Expense> addExpense(@RequestBody ExpenseRequest request) {
        Expense savedExpense = expenseService.addExpense(
            request.userId(),
            request.amount(),
            request.paymentMode(),
            request.category(),
            request.expenseDate(),
            request.notes()
        );
        return ResponseEntity.ok(savedExpense);  
    }

// Get expenses for a user (optional filters: mode and date range)
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Expense>> getExpenses(
            @PathVariable Integer userId,
            @RequestParam(required = false) PaymentMode mode,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        if (startDate != null && endDate != null) {
            return ResponseEntity.ok(expenseService.getExpensesByDateRange(userId, startDate, endDate));
        }
        if (mode != null) {
            return ResponseEntity.ok(expenseService.getExpensesByMode(userId, mode));
        }
        return ResponseEntity.ok(expenseService.getExpenses(userId));
    }

    // Delete an expense and refund the amount back to the wallet
    @DeleteMapping("/{expenseId}")
    public ResponseEntity<Void> deleteExpense(@PathVariable Integer expenseId) {
        expenseService.deleteExpense(expenseId);
        return ResponseEntity.noContent().build();
    }

    // JSON input format for creating an expense
    public record ExpenseRequest(
            Integer userId,
            BigDecimal amount,
            PaymentMode paymentMode,
            String category,
            LocalDate expenseDate,
            String notes
    ) {}
}

