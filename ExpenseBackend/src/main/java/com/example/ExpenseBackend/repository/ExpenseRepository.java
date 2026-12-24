package com.example.ExpenseBackend.repository;

import com.example.ExpenseBackend.entity.Expense;
import com.example.ExpenseBackend.entity.PaymentMode;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

// Handles database queries for the expenses table
public interface ExpenseRepository extends JpaRepository<Expense, Integer> {

    // Fetches all expenses for a user, newest expense dates first
    List<Expense> findByUserIdOrderByExpenseDateDescIdDesc(Integer userId);

    // Fetches expenses for a user filtered by payment mode (CASH or GPAY)
    List<Expense> findByUserIdAndPaymentModeOrderByExpenseDateDescIdDesc(Integer userId, PaymentMode paymentMode);

    // Fetches expenses for a user within a date range (inclusive)
    List<Expense> findByUserIdAndExpenseDateBetweenOrderByExpenseDateDescIdDesc(
            Integer userId, LocalDate startDate, LocalDate endDate);
}