package com.example.ExpenseBackend.repository;


import com.example.ExpenseBackend.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import com.example.ExpenseBackend.entity.PaymentMode;

public interface WalletRepository extends JpaRepository<Wallet, Integer> {
    List<Wallet> findByUserId(Integer userId);

    Optional<Wallet> findByIdAndMode(Integer userId, PaymentMode paymentMode); 
    
}
