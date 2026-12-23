package com.example.ExpenseBackend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// Maps this class to a JPA entity for the wallet transaction ledger
@Entity
// Binds this entity to the wallet_transactions table in MySQL
@Table(name = "wallet_transactions")
public class WalletTransaction {

    // Primary key for each ledger entry
    @Id
    // Delegates primary key generation to MySQL AUTO_INCREMENT
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // User who owns the wallet involved in this transaction
    @Column(name = "user_id", nullable = false)
    private Integer userId;

    // Wallet affected by this transaction (Cash or GPay wallet ID)
    @Column(name = "wallet_id", nullable = false)
    private Integer walletId;

    // Type of balance movement (TOPUP, EXPENSE, or REFUND)
    @Enumerated(EnumType.STRING)
    @Column(name = "txn_type", nullable = false, length = 20)
    private TxnType txnType;

    // Exact transaction amount using BigDecimal to avoid rounding errors
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    // Wallet balance immediately after this transaction is applied
    @Column(name = "balance_after", nullable = false, precision = 12, scale = 2)
    private BigDecimal balanceAfter;

    // Optional reference ID linking back to a related record (for example, an expense ID)
    @Column(name = "reference_id")
    private Integer referenceId;

    // Human-readable reason or note for auditability
    @Column(length = 255)
    private String remarks;

    // Timestamp managed by MySQL DEFAULT CURRENT_TIMESTAMP
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    // Returns the transaction ID
    public Integer getId() {
        return id;
    }

    // Returns the user ID
    public Integer getUserId() {
        return userId;
    }

    // Sets the user ID
    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    // Returns the wallet ID
    public Integer getWalletId() {
        return walletId;
    }

    // Sets the wallet ID
    public void setWalletId(Integer walletId) {
        this.walletId = walletId;
    }

    // Returns the transaction type
    public TxnType getTxnType() {
        return txnType;
    }

    // Sets the transaction type
    public void setTxnType(TxnType txnType) {
        this.txnType = txnType;
    }

    // Returns the transaction amount
    public BigDecimal getAmount() {
        return amount;
    }

    // Sets the transaction amount
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    // Returns the balance after this transaction
    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    // Sets the balance after this transaction
    public void setBalanceAfter(BigDecimal balanceAfter) {
        this.balanceAfter = balanceAfter;
    }

    // Returns the optional reference ID
    public Integer getReferenceId() {
        return referenceId;
    }

    // Sets the optional reference ID
    public void setReferenceId(Integer referenceId) {
        this.referenceId = referenceId;
    }

    // Returns the remarks
    public String getRemarks() {
        return remarks;
    }

    // Sets the remarks
    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    // Read-only getter for the database-generated creation timestamp
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
