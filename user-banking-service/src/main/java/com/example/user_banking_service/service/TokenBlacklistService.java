package com.example.user_banking_service.service;

import org.springframework.stereotype.Service;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenBlacklistService {
    private final Set<String> blacklistedTokens = ConcurrentHashMap.newKeySet();

    public void addToBlacklist(String token) {
        // Limpiar "Bearer " si está presente
        String cleanToken = token.replace("Bearer ", "");
        blacklistedTokens.add(cleanToken);
        System.out.println("Token added to blacklist: " + cleanToken);
    }

    public boolean isBlacklisted(String token) {
        String cleanToken = token.replace("Bearer ", "");
        return blacklistedTokens.contains(cleanToken);
    }

    public void removeFromBlacklist(String token) {
        String cleanToken = token.replace("Bearer ", "");
        blacklistedTokens.remove(cleanToken);
    }
}
