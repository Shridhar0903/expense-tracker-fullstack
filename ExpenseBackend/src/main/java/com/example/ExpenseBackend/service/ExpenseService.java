package com.example.ExpenseBackend.service;

import com.example.ExpenseBackend.entity.Expense;
import com.example.ExpenseBackend.entity.PaymentMode;
import com.example.ExpenseBackend.entity.TxnType;
import com.example.ExpenseBackend.entity.Wallet;
import com.example.ExpenseBackend.entity.WalletTransaction;
import com.example.ExpenseBackend.repository.ExpenseRepository;
import com.example.ExpenseBackend.repository.WalletRepository;
import com.example.ExpenseBackend.repository.WalletTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// Service layer handling expense creation, filtering, and atomic wallet deduction/refunds
@Service
public class ExpenseService {

    // Repository to save and query expense records
    private final ExpenseRepository expenseRepository;
    // Repository to read and update Cash/GPay wallet balances
    private final WalletRepository walletRepository;
    // Repository to write audit ledger entries for every balance movement
    private final WalletTransactionRepository transactionRepository;

    // Constructor injection supplies required repositories from Spring container
    public ExpenseService(ExpenseRepository expenseRepository,
                          WalletRepository walletRepository,
                          WalletTransactionRepository transactionRepository) {
        this.expenseRepository = expenseRepository;
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
    }

    // Adds an expense, deducts from the matching wallet, and logs an EXPENSE ledger entry
    @Transactional
    public Expense addExpense(Integer userId,
                              BigDecimal amount,
                              PaymentMode paymentMode,
                              String category,
                              LocalDate expenseDate,
                              String notes) {
        // Reject null, zero, or negative expense amounts
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Expense amount must be greater than zero");
        }

        // Fetch the user's wallet for the selected payment mode (CASH or GPAY)
        Wallet wallet = walletRepository.findByIdAndMode(userId, paymentMode)
                .orElseThrow(() -> new IllegalStateException("Wallet not found for mode: " + paymentMode));

        // Block expenses that exceed available balance in that wallet
        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient balance in " + paymentMode + " wallet");
        }

        // Deduct the exact expense amount and persist updated wallet balance
        BigDecimal newBalance = wallet.getBalance().subtract(amount);
        wallet.setBalance(newBalance);
        walletRepository.save(wallet);

        // Create and save the expense record
        Expense expense = new Expense();
        expense.setUserId(userId);
        expense.setAmount(amount);
        expense.setPaymentMode(paymentMode);
        expense.setCategory(category);
        expense.setExpenseDate(expenseDate != null ? expenseDate : LocalDate.now());
        expense.setNotes(notes);
        Expense savedExpense = expenseRepository.save(expense);

        // Record an audit ledger entry linked to the saved expense ID
        WalletTransaction txn = new WalletTransaction();
        txn.setUserId(userId);
        txn.setWalletId(wallet.getId());
        txn.setTxnType(TxnType.EXPENSE);
        txn.setAmount(amount);
        txn.setBalanceAfter(newBalance);
        txn.setReferenceId(savedExpense.getId());
        txn.setRemarks("Expense: " + category);
        transactionRepository.save(txn);

        return savedExpense;
    }

    // Deletes an expense and refunds the amount back to the original wallet atomically
    @Transactional
    public void deleteExpense(Integer expenseId) {
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new IllegalArgumentException("Expense not found: " + expenseId));

        Wallet wallet = walletRepository.findByIdAndMode(expense.getUserId(), expense.getPaymentMode())
                .orElseThrow(() -> new IllegalStateException("Wallet not found for refund"));

        // Refund the deleted expense back into the wallet balance
        BigDecimal newBalance = wallet.getBalance().add(expense.getAmount());
        wallet.setBalance(newBalance);
        walletRepository.save(wallet);

        // Log a REFUND transaction so audit history stays balanced
        WalletTransaction txn = new WalletTransaction();
        txn.setUserId(expense.getUserId());
        txn.setWalletId(wallet.getId());
        txn.setTxnType(TxnType.REFUND);
        txn.setAmount(expense.getAmount());
        txn.setBalanceAfter(newBalance);
        txn.setReferenceId(expense.getId());
        txn.setRemarks("Refund for deleted expense #" + expense.getId());
        transactionRepository.save(txn);

        expenseRepository.delete(expense);
    }

    // Returns all expenses for a user, newest first
    public List<Expense> getExpenses(Integer userId) {
        return expenseRepository.findByUserIdOrderByExpenseDateDescIdDesc(userId);
    }

    // Returns expenses filtered by payment mode (CASH or GPAY)
    public List<Expense> getExpensesByMode(Integer userId, PaymentMode paymentMode) {
        return expenseRepository.findByUserIdAndPaymentModeOrderByExpenseDateDescIdDesc(userId, paymentMode);
    }

    // Returns expenses within an inclusive date range
    public List<Expense> getExpensesByDateRange(Integer userId, LocalDate startDate, LocalDate endDate) {
        return expenseRepository.findByUserIdAndExpenseDateBetweenOrderByExpenseDateDescIdDesc(
                userId, startDate, endDate);
    }
}