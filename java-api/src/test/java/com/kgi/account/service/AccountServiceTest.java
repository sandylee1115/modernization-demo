package com.kgi.account.service;

import com.kgi.account.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AccountService 單元測試
 * 使用 JUnit 5 和 Mockito 進行測試
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AccountService 單元測試")
class AccountServiceTest {
    
    private AccountService accountService;
    
    @BeforeEach
    void setUp() {
        accountService = new AccountService();
        accountService.init();
    }
    
    @Test
    @DisplayName("測試取得存在帳戶的餘額 - ACC001")
    void testGetBalance_ExistingAccount_ACC001() {
        // Given
        String accountId = "ACC001";
        BigDecimal expectedBalance = new BigDecimal("50000.00");
        
        // When
        BigDecimal actualBalance = accountService.getBalance(accountId);
        
        // Then
        assertNotNull(actualBalance);
        assertEquals(0, expectedBalance.compareTo(actualBalance));
    }
    
    @Test
    @DisplayName("測試取得存在帳戶的餘額 - ACC002")
    void testGetBalance_ExistingAccount_ACC002() {
        // Given
        String accountId = "ACC002";
        BigDecimal expectedBalance = new BigDecimal("120000.00");
        
        // When
        BigDecimal actualBalance = accountService.getBalance(accountId);
        
        // Then
        assertNotNull(actualBalance);
        assertEquals(0, expectedBalance.compareTo(actualBalance));
    }
    
    @Test
    @DisplayName("測試取得存在帳戶的餘額 - ACC003")
    void testGetBalance_ExistingAccount_ACC003() {
        // Given
        String accountId = "ACC003";
        BigDecimal expectedBalance = new BigDecimal("8500.50");
        
        // When
        BigDecimal actualBalance = accountService.getBalance(accountId);
        
        // Then
        assertNotNull(actualBalance);
        assertEquals(0, expectedBalance.compareTo(actualBalance));
    }
    
    @Test
    @DisplayName("測試取得不存在帳戶的餘額 - 應回傳 0")
    void testGetBalance_NonExistingAccount_ReturnsZero() {
        // Given
        String accountId = "ACC999";
        
        // When
        BigDecimal actualBalance = accountService.getBalance(accountId);
        
        // Then
        assertNotNull(actualBalance);
        assertEquals(0, BigDecimal.ZERO.compareTo(actualBalance));
    }
    
    @Test
    @DisplayName("測試帳戶存在檢查 - ACC001 存在")
    void testAccountExists_ExistingAccount_ReturnsTrue() {
        // Given
        String accountId = "ACC001";
        
        // When
        boolean exists = accountService.accountExists(accountId);
        
        // Then
        assertTrue(exists);
    }
    
    @Test
    @DisplayName("測試帳戶存在檢查 - ACC002 存在")
    void testAccountExists_ACC002_ReturnsTrue() {
        // Given
        String accountId = "ACC002";
        
        // When
        boolean exists = accountService.accountExists(accountId);
        
        // Then
        assertTrue(exists);
    }
    
    @Test
    @DisplayName("測試帳戶存在檢查 - ACC003 存在")
    void testAccountExists_ACC003_ReturnsTrue() {
        // Given
        String accountId = "ACC003";
        
        // When
        boolean exists = accountService.accountExists(accountId);
        
        // Then
        assertTrue(exists);
    }
    
    @Test
    @DisplayName("測試帳戶存在檢查 - 不存在的帳戶回傳 false")
    void testAccountExists_NonExistingAccount_ReturnsFalse() {
        // Given
        String accountId = "ACC999";
        
        // When
        boolean exists = accountService.accountExists(accountId);
        
        // Then
        assertFalse(exists);
    }
    
    @Test
    @DisplayName("測試取得交易記錄 - 應回傳 3 筆記錄")
    void testGetRecentTransactions_ReturnsThreeTransactions() {
        // Given
        String accountId = "ACC001";
        
        // When
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);
        
        // Then
        assertNotNull(transactions);
        assertEquals(3, transactions.size());
    }
    
    @Test
    @DisplayName("測試交易記錄內容 - 第一筆交易（ATM 提款）")
    void testGetRecentTransactions_FirstTransaction_ATMWithdrawal() {
        // Given
        String accountId = "ACC001";
        
        // When
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);
        Transaction firstTransaction = transactions.get(0);
        
        // Then
        assertNotNull(firstTransaction);
        assertEquals("ATM 提款", firstTransaction.getDescription());
        assertEquals(0, new BigDecimal("-500").compareTo(firstTransaction.getAmount()));
        assertNotNull(firstTransaction.getDate());
    }
    
    @Test
    @DisplayName("測試交易記錄內容 - 第二筆交易（薪資入帳）")
    void testGetRecentTransactions_SecondTransaction_SalaryDeposit() {
        // Given
        String accountId = "ACC001";
        
        // When
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);
        Transaction secondTransaction = transactions.get(1);
        
        // Then
        assertNotNull(secondTransaction);
        assertEquals("薪資入帳", secondTransaction.getDescription());
        assertEquals(0, new BigDecimal("3000").compareTo(secondTransaction.getAmount()));
        assertNotNull(secondTransaction.getDate());
    }
    
    @Test
    @DisplayName("測試交易記錄內容 - 第三筆交易（信用卡繳費）")
    void testGetRecentTransactions_ThirdTransaction_CreditCardPayment() {
        // Given
        String accountId = "ACC001";
        
        // When
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);
        Transaction thirdTransaction = transactions.get(2);
        
        // Then
        assertNotNull(thirdTransaction);
        assertEquals("信用卡繳費", thirdTransaction.getDescription());
        assertEquals(0, new BigDecimal("-1200").compareTo(thirdTransaction.getAmount()));
        assertNotNull(thirdTransaction.getDate());
    }
    
    @Test
    @DisplayName("測試交易記錄的餘額欄位 - 應包含交易後餘額")
    void testGetRecentTransactions_BalanceField_NotNull() {
        // Given
        String accountId = "ACC001";
        
        // When
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);
        
        // Then
        for (Transaction transaction : transactions) {
            assertNotNull(transaction.getBalance(), "交易記錄的餘額欄位不應為 null");
        }
    }
    
    @Test
    @DisplayName("測試交易記錄日期順序 - 應按時間倒序排列")
    void testGetRecentTransactions_DateOrder_DescendingOrder() {
        // Given
        String accountId = "ACC001";
        
        // When
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);
        
        // Then
        assertTrue(transactions.get(0).getDate().isAfter(transactions.get(1).getDate()),
                "第一筆交易應該比第二筆交易新");
        assertTrue(transactions.get(1).getDate().isAfter(transactions.get(2).getDate()),
                "第二筆交易應該比第三筆交易新");
    }
    
    @Test
    @DisplayName("測試 null 帳戶 ID - 應回傳 0 餘額")
    void testGetBalance_NullAccountId_ReturnsZero() {
        // Given
        String accountId = null;
        
        // When
        BigDecimal balance = accountService.getBalance(accountId);
        
        // Then
        assertNotNull(balance);
        assertEquals(0, BigDecimal.ZERO.compareTo(balance));
    }
    
    @Test
    @DisplayName("測試空字串帳戶 ID - 應回傳 0 餘額")
    void testGetBalance_EmptyAccountId_ReturnsZero() {
        // Given
        String accountId = "";
        
        // When
        BigDecimal balance = accountService.getBalance(accountId);
        
        // Then
        assertNotNull(balance);
        assertEquals(0, BigDecimal.ZERO.compareTo(balance));
    }
    
    @Test
    @DisplayName("測試初始化後所有測試帳戶都存在")
    void testInit_AllTestAccountsExist() {
        // When & Then
        assertTrue(accountService.accountExists("ACC001"), "ACC001 應該存在");
        assertTrue(accountService.accountExists("ACC002"), "ACC002 應該存在");
        assertTrue(accountService.accountExists("ACC003"), "ACC003 應該存在");
    }
}
