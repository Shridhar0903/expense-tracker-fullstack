package com.example.ExpenseBackend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

// Maps this class to a JPA entity representing an expense record
@Entity
// Explicitly binds this entity to the expenses table in MySQL
@Table(name = "expenses")
public class Expense {

    // Primary key for each expense entry
    @Id
    // Uses MySQL AUTO_INCREMENT to assign the primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // ID of the user who recorded this expense
    @Column(name = "user_id", nullable = false)
    private Integer userId;

    // Exact expense amount using BigDecimal to prevent floating-point rounding issues
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    // Wallet channel from which this expense is deducted (CASH or GPAY)
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_mode", nullable = false, length = 20)
    private PaymentMode paymentMode;

    // Category label for filtering and reports (e.g., Food, Travel)
    @Column(nullable = false, length = 60)
    private String category;

    // Date on which the expense occurred (no time component)
    @Column(name = "expense_date", nullable = false)
    private LocalDate expenseDate;

    // Optional extra context for the expense
    @Column(length = 255)
    private String notes;

    // Creation timestamp managed by MySQL DEFAULT CURRENT_TIMESTAMP
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    // Returns the expense ID
    public Integer getId() {
        return id;
    }

    // Returns the user ID associated with this expense
    public Integer getUserId() {
        return userId;
    }

    // Sets the user ID associated with this expense
    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    // Returns the expense amount
    public BigDecimal getAmount() {
        return amount;
    }

    // Sets the expense amount
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    // Returns the payment mode used for this expense
    public PaymentMode getPaymentMode() {
        return paymentMode;
    }

    // Sets the payment mode used for this expense
    public void setPaymentMode(PaymentMode paymentMode) {
        this.paymentMode = paymentMode;
    }

    // Returns the expense category
    public String getCategory() {
        return category;
    }

    // Sets the expense category
    public void setCategory(String category) {
        this.category = category;
    }

    // Returns the expense date
    public LocalDate getExpenseDate() {
        return expenseDate;
    }

    // Sets the expense date
    public void setExpenseDate(LocalDate expenseDate) {
        this.expenseDate = expenseDate;
    }

    // Returns optional notes for this expense
    public String getNotes() {
        return notes;
    }

    // Sets optional notes for this expense
    public void setNotes(String notes) {
        this.notes = notes;
    }

    // Read-only getter for the database-generated creation timestamp
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}