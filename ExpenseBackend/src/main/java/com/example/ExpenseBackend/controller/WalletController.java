package com.example.ExpenseBackend.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.ExpenseBackend.entity.PaymentMode;
import com.example.ExpenseBackend.entity.Wallet;
import com.example.ExpenseBackend.entity.WalletTransaction;
import com.example.ExpenseBackend.service.WalletService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api/wallets")
@CrossOrigin(origins = "*")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    //Get All Walletes (Cash And Gpay for all Users)
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Wallet>> getUserWallets(@PathVariable Integer userId) {
        return ResponseEntity.ok(walletService.getUserWallets(userId));
    }

    @PostMapping("/topup")
    public ResponseEntity<Wallet> topUpWallet(@RequestBody TopUpRequest request) {
        Wallet updated = walletService.topUpWallet(
                request.userId(), 
                request.mode(),
                request.amount(),
                request.remarks()
        );
        return ResponseEntity.ok(updated);

    }

    @GetMapping("/{walletId}/transactions")
    public ResponseEntity<List<WalletTransaction>> getWalletTransactions(@PathVariable Integer walletId) {
        return ResponseEntity.ok(walletService.getWalletTransactions(walletId));
    }

    // JSON input format for top-up requests
    public record TopUpRequest(
            Integer userId,
            PaymentMode mode,
            BigDecimal amount,
            String remarks
    ) {}
    

}
