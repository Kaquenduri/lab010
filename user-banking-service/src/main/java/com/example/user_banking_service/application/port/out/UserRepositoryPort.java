package com.example.user_banking_service.application.port.out;



import com.example.user_banking_service.domain.User;
import java.util.Optional;

public interface UserRepositoryPort {
    Optional<User> findByUsername(String username);
    void save(User user);
}
