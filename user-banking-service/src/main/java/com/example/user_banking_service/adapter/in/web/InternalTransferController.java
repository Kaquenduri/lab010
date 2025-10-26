package com.example.user_banking_service.adapter.in.web;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.example.user_banking_service.application.port.in.SendMoneyUseCase;
import com.example.user_banking_service.domain.Transfer;
import com.example.user_banking_service.dto.TransferRequest;
import com.example.user_banking_service.service.TokenBlacklistService;

@RestController
@RequestMapping("/internal/transfers")  // Endpoint interno para transferencias
public class InternalTransferController {

    private final SendMoneyUseCase sendMoneyUseCase;
    private final TokenBlacklistService tokenBlacklistService;

    public InternalTransferController(SendMoneyUseCase sendMoneyUseCase, TokenBlacklistService tokenBlacklistService) {
        this.sendMoneyUseCase = sendMoneyUseCase;
        this.tokenBlacklistService = tokenBlacklistService;
    }

    @PostMapping
    public ResponseEntity<?> transfer(@RequestBody TransferRequest request,
                            @RequestHeader("Authorization") String token) {
        // Validar que el token no esté en blacklist
        if (tokenBlacklistService.isBlacklisted(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body("Token has been invalidated. Please login again.");
        }
        
        // Aquí podrías validar el JWT si tuvieras JwtUtil.validateToken(token)
        Transfer transfer = sendMoneyUseCase.sendMoney(
                request.getFromAccountId(),
                request.getToAccountId(),
                request.getAmount()
        );
        
        return ResponseEntity.ok(transfer);
    }
}
