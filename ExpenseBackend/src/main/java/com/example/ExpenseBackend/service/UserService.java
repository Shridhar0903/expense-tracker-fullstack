package com.example.ExpenseBackend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ExpenseBackend.entity.PaymentMode;
import com.example.ExpenseBackend.entity.User;
import com.example.ExpenseBackend.repository.UserRepository;



@Service
public class UserService {

    private final UserRepository userRepository;

    private final WalletService walletService;

    public UserService(UserRepository userRepository, WalletService walletService) {
        this.userRepository = userRepository;
        this.walletService = walletService;
    }

    //Register a new User(or returns existing user if already present)and ensures default wallets exist
    @Transactional
    public User registerOrGetUser(String name, String email){

        String normalizedEmail=normalizeEmail(email);  
        
        User user=userRepository.findByEmail(normalizedEmail).orElseGet(()->{
            User newUser=new User();
            newUser.setName(name !=null?name.trim():"");
            newUser.setEmail(normalizedEmail);
            return userRepository.save(newUser);
        });

        //Guarentee the user has Both CASH  and Gpay walltees readdy for transactions
        walletService.getOrCreateWallet(user.getId(), PaymentMode.CASH);
        walletService.getOrCreateWallet(user.getId(), PaymentMode.GPAY);

        return user;
   }

   // Fetches a user by primary key ID, throwing a clear error if not found
    public User getUserById(Integer userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));
    }

    // Fetches a user by email address (normalized)
    public User getUserByEmail(String email) {
        String normalizedEmail = normalizeEmail(email);
        return userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found with email: " + normalizedEmail));
    }

    // Lists all users for admin/testing or account switcher UI
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Trims and lowercases email; rejects blank/null values early
    private String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email must not be blank");
        }
        return email.trim().toLowerCase();
    }
}



    

    