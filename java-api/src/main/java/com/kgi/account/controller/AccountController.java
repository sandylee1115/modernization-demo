package com.kgi.account.controller;

import com.kgi.account.model.AccountBalance;
import com.kgi.account.model.ErrorResponse;
import com.kgi.account.model.Transaction;
import com.kgi.account.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 帳戶控制器
 * 對應 .NET Core 的 AccountController 類別
 * 提供帳戶餘額和交易記錄的 REST API 端點
 */
@RestController
@RequestMapping("/api/account")
public class AccountController {
    
    private final AccountService accountService;
    
    @Autowired
    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }
    
    /**
     * 查詢帳戶餘額
     * 端點: GET /api/account/{accountId}/balance
     * 
     * @param accountId 帳戶編號
     * @return 帳戶餘額資訊或錯誤訊息
     */
    @GetMapping("/{accountId}/balance")
    public ResponseEntity<?> getBalance(@PathVariable String accountId) {
        BigDecimal balance = accountService.getBalance(accountId);
        
        // 檢查帳戶是否存在
        if (balance.compareTo(BigDecimal.ZERO) == 0 && !accountService.accountExists(accountId)) {
            ErrorResponse error = new ErrorResponse("帳戶不存在", accountId);
            return ResponseEntity.status(404).body(error);
        }
        
        AccountBalance response = new AccountBalance(accountId, balance, "TWD");
        return ResponseEntity.ok(response);
    }
    
    /**
     * 查詢交易記錄
     * 端點: GET /api/account/{accountId}/transactions
     * 
     * @param accountId 帳戶編號
     * @return 交易記錄列表或錯誤訊息
     */
    @GetMapping("/{accountId}/transactions")
    public ResponseEntity<?> getTransactions(@PathVariable String accountId) {
        // 檢查帳戶是否存在
        if (!accountService.accountExists(accountId)) {
            ErrorResponse error = new ErrorResponse("帳戶不存在", accountId);
            return ResponseEntity.status(404).body(error);
        }
        
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);
        return ResponseEntity.ok(transactions);
    }
}
