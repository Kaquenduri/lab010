package com.example.api_rest_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.example.api_rest_service.client")
public class ApiRestServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApiRestServiceApplication.class, args);
	}

}
