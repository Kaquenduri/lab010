package com.example.user_banking_service.application.service;


import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import com.example.user_banking_service.domain.User;
import com.example.user_banking_service.application.port.in.AuthUseCase;
import com.example.user_banking_service.application.port.out.UserRepositoryPort;
import com.example.user_banking_service.service.TokenBlacklistService;

@Service
public class AuthUseCaseImpl implements AuthUseCase {
    private final UserRepositoryPort userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final TokenBlacklistService tokenBlacklistService;

    public AuthUseCaseImpl(UserRepositoryPort userRepository, TokenBlacklistService tokenBlacklistService /*, JwtUtil jwtUtil*/) {
        this.userRepository = userRepository;
        this.tokenBlacklistService = tokenBlacklistService;
        // this.jwtUtil = jwtUtil;
    }

    @Override
    public String login(String username, String password) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new IllegalArgumentException("Invalid password");
        }
        // Generar token único con timestamp
        long timestamp = System.currentTimeMillis();
        return "jwt-token-" + username + "-" + timestamp; // Token único cada vez
    }

    @Override
    public void register(String username, String password, String email) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("User already exists");
        }
        String hashedPassword = passwordEncoder.encode(password);
        User newUser = new User(null, username, hashedPassword, email); // Dejar que JPA genere el ID
        userRepository.save(newUser);
    }

    @Override
    public void logout(String token) {
        // Invalidar token agregándolo a la blacklist
        tokenBlacklistService.addToBlacklist(token);
        System.out.println("Token invalidated: " + token);
    }
}
