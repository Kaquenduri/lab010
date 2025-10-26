package com.example.user_banking_service.adapter.in.web;

import org.springframework.web.bind.annotation.*;

import com.example.user_banking_service.application.port.in.AuthUseCase;
import com.example.user_banking_service.dto.LoginRequest;
import com.example.user_banking_service.dto.RegisterRequest;

@RestController
@RequestMapping("/internal/auth")
public class InternalAuthController {

    private final AuthUseCase authUseCase;

    public InternalAuthController(AuthUseCase authUseCase) {
        this.authUseCase = authUseCase;
    }

    @PostMapping("/register")
    public void register(@RequestBody RegisterRequest request) {
        authUseCase.register(request.getUsername(), request.getPassword(), request.getEmail());
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginRequest request) {
        return authUseCase.login(request.getUsername(), request.getPassword());
    }

    @PostMapping("/logout")
    public void logout(@RequestHeader("Authorization") String token) {
        authUseCase.logout(token.replace("Bearer ", ""));
    }

    @GetMapping("/transfer-form")
    public String transferForm(@RequestHeader("Authorization") String token) {
        // Aquí podrías validar el JWT si quieres
        return """
            <html>
                <body>
                    <h2>Transfer Form</h2>
                    <form action='/api/transfers' method='post'>
                        From Account ID: <input type='text' name='fromAccountId'><br>
                        To Account ID: <input type='text' name='toAccountId'><br>
                        Amount: <input type='number' step='0.01' name='amount'><br>
                        <button type='submit'>Transfer</button>
                    </form>
                </body>
            </html>
        """;
    }
}
