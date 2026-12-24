package com.example.ExpenseBackend.repository;


import com.example.ExpenseBackend.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import com.example.ExpenseBackend.entity.PaymentMode;

public interface WalletRepository extends JpaRepository<Wallet, Integer> {
    List<Wallet> findByUserId(Integer userId);

    Optional<Wallet> findByIdAndUserId(Integer userId, PaymentMode paymentMode); 
    
}
