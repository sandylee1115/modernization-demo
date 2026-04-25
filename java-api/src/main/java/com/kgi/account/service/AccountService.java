package com.kgi.account.service;

import com.kgi.account.model.Transaction;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 帳戶服務
 * 對應 .NET Core 的 AccountService 類別
 * 提供帳戶餘額查詢和交易記錄查詢功能
 */
@Service
public class AccountService {
    
    // 模擬銀行的帳戶資料 - 使用 ConcurrentHashMap 確保執行緒安全
    private final Map<String, BigDecimal> accounts = new ConcurrentHashMap<>();
    
    /**
     * 初始化測試帳戶資料
     * 對應 .NET Core 的靜態初始化
     */
    @PostConstruct
    public void init() {
        accounts.put("ACC001", new BigDecimal("50000.00"));   // 張先生的帳戶
        accounts.put("ACC002", new BigDecimal("120000.00"));  // 李小姐的帳戶
        accounts.put("ACC003", new BigDecimal("8500.50"));    // 王先生的帳戶
    }
    
    /**
     * 取得帳戶餘額
     * 
     * @param accountId 帳戶編號
     * @return 帳戶餘額，若帳戶不存在則回傳 0
     */
    public BigDecimal getBalance(String accountId) {
        return accounts.getOrDefault(accountId, BigDecimal.ZERO);
    }
    
    /**
     * 檢查帳戶是否存在
     * 
     * @param accountId 帳戶編號
     * @return 若帳戶存在回傳 true，否則回傳 false
     */
    public boolean accountExists(String accountId) {
        return accounts.containsKey(accountId);
    }
    
    /**
     * 取得最近的交易記錄
     * 回傳模擬的交易記錄（從最新到最舊）
     * 
     * @param accountId 帳戶編號
     * @return 交易記錄列表
     */
    public List<Transaction> getRecentTransactions(String accountId) {
        BigDecimal currentBalance = getBalance(accountId);
        List<Transaction> transactions = new ArrayList<>();
        
        // 交易記錄 1: ATM 提款
        transactions.add(new Transaction(
            LocalDateTime.now().minusDays(1),
            new BigDecimal("-500"),
            "ATM 提款",
            currentBalance  // 交易後餘額：50000
        ));
        
        // 交易記錄 2: 薪資入帳
        transactions.add(new Transaction(
            LocalDateTime.now().minusDays(2),
            new BigDecimal("3000"),
            "薪資入帳",
            currentBalance.add(new BigDecimal("500"))  // 交易後餘額：50500
        ));
        
        // 交易記錄 3: 信用卡繳費
        transactions.add(new Transaction(
            LocalDateTime.now().minusDays(5),
            new BigDecimal("-1200"),
            "信用卡繳費",
            currentBalance.add(new BigDecimal("500")).subtract(new BigDecimal("3000"))  // 交易後餘額：47500
        ));
        
        return transactions;
    }
}
