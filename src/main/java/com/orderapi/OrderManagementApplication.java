package com.orderapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Main class to start application
@SpringBootApplication
public class OrderManagementApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(OrderManagementApplication.class, args);
        System.out.println("API started at http://localhost:8080");
    }
}