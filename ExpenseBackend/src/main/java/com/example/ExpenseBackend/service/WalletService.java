package com.example.ExpenseBackend.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ExpenseBackend.entity.PaymentMode;
import com.example.ExpenseBackend.entity.TxnType;
import com.example.ExpenseBackend.entity.Wallet;
import com.example.ExpenseBackend.entity.WalletTransaction;
import com.example.ExpenseBackend.repository.WalletRepository;
import com.example.ExpenseBackend.repository.WalletTransactionRepository;

@Service
public class WalletService {

    private final WalletRepository walletRepository;

    private final WalletTransactionRepository transactionRepository;

    public WalletService(WalletRepository walletRepository, WalletTransactionRepository transactionRepository) {
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
    }

    //Returns  all wallets (Cash and Gpay)belonging to the given user
    public List<Wallet> getUserWallets(Integer userId) {
        return walletRepository.findByUserId(userId);
    }

    // Finds an existing wallet for (userId, mode), or creates a new 0.00 wallet if missing
    @Transactional
    public Wallet getOrCreateWallet(Integer userId, PaymentMode mode) {
        return walletRepository.findByIdAndMode(userId, mode)
                .orElseGet(() -> {
                    Wallet wallet = new Wallet();
                    wallet.setUserId(userId);
                    wallet.setMode(mode);
                    wallet.setBalance(BigDecimal.ZERO);
                    return walletRepository.save(wallet);
                });
    }

    // Adds money to a user's wallet and records a TOPUP entry in the ledger atomically
    @Transactional
    public Wallet topUpWallet(Integer userId, PaymentMode mode, BigDecimal amount, String remarks) {
        // Reject null, zero, or negative top-up amounts
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Top-up amount must be greater than zero");
        }

        // Load existing wallet or initialize a new one starting at 0.00
        Wallet wallet = getOrCreateWallet(userId, mode);
        // Compute updated balance safely using BigDecimal arithmetic
        BigDecimal newBalance = wallet.getBalance().add(amount);
        wallet.setBalance(newBalance);
        Wallet savedWallet = walletRepository.save(wallet);

        // Save an audit ledger entry proving why and how much the balance increased
        WalletTransaction txn = new WalletTransaction();
        txn.setUserId(userId);
        txn.setWalletId(savedWallet.getId());
        txn.setTxnType(TxnType.TOPUP);
        txn.setAmount(amount);
        txn.setBalanceAfter(newBalance);
        txn.setRemarks(remarks != null && !remarks.isBlank() ? remarks : "Wallet top-up");
        transactionRepository.save(txn);

        return savedWallet;
    }

    // Returns the complete transaction history for a specific wallet, newest first
    public List<WalletTransaction> getWalletTransactions(Integer walletId) {
        return transactionRepository.findByIdOrderByCreatedAtDescIdDesc(walletId);
    }

    
    
}
