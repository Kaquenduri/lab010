package com.example.user_banking_service.adapter.in.web;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/test")
public class TestController {

    @GetMapping("/health")
    public String health() {
        return "User Banking Service is running!";
    }

    @PostMapping("/simple")
    public String simple(@RequestBody String data) {
        return "Received: " + data;
    }
}

