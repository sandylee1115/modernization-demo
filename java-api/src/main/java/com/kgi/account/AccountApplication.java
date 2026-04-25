package com.kgi.account;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot 應用程式主程式
 * 對應 .NET Core 的 Program.cs
 * 凱基銀行帳戶查詢 API (Java/Spring Boot 版本)
 */
@SpringBootApplication
public class AccountApplication {
    
    public static void main(String[] args) {
        System.out.println("凱基銀行帳戶查詢 API (Java/Spring Boot) 正在啟動...");
        SpringApplication.run(AccountApplication.class, args);
        System.out.println("API 端點：http://localhost:8080");
        System.out.println("測試：curl http://localhost:8080/api/account/ACC001/balance");
    }
}
