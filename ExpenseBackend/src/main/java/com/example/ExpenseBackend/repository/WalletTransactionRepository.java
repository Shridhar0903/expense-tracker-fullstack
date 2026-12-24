package com.example.ExpenseBackend.repository;

import com.example.ExpenseBackend.entity.WalletTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WalletTransactionRepository extends JpaRepository<WalletTransaction, Integer> {

    List<WalletTransaction> findByWalletIdOrderByTransactionDateDescIdDesc(Integer walletId);

    List<WalletTransaction> findByIdOrderByCreatedAtDescIdDesc(Integer userId);
    
} 
