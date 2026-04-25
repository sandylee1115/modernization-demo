package com.kgi.account.controller;

import com.kgi.account.model.Transaction;
import com.kgi.account.service.AccountService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * AccountController 單元測試
 * 使用 MockMvc 測試 REST API 端點
 * 使用 Mockito 模擬 AccountService
 */
@WebMvcTest(AccountController.class)
@DisplayName("AccountController 單元測試")
class AccountControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private AccountService accountService;
    
    @Test
    @DisplayName("測試查詢存在帳戶的餘額 - ACC001 - 應回傳 200 OK")
    void testGetBalance_ExistingAccount_Returns200() throws Exception {
        // Given
        String accountId = "ACC001";
        BigDecimal balance = new BigDecimal("50000.00");
        when(accountService.getBalance(accountId)).thenReturn(balance);
        when(accountService.accountExists(accountId)).thenReturn(true);
        
        // When & Then
        mockMvc.perform(get("/api/account/{accountId}/balance", accountId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.accountId").value(accountId))
                .andExpect(jsonPath("$.balance").value(50000.00))
                .andExpect(jsonPath("$.currency").value("TWD"));
    }
    
    @Test
    @DisplayName("測試查詢存在帳戶的餘額 - ACC002 - 應回傳正確餘額")
    void testGetBalance_ACC002_ReturnsCorrectBalance() throws Exception {
        // Given
        String accountId = "ACC002";
        BigDecimal balance = new BigDecimal("120000.00");
        when(accountService.getBalance(accountId)).thenReturn(balance);
        when(accountService.accountExists(accountId)).thenReturn(true);
        
        // When & Then
        mockMvc.perform(get("/api/account/{accountId}/balance", accountId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").value(accountId))
                .andExpect(jsonPath("$.balance").value(120000.00))
                .andExpect(jsonPath("$.currency").value("TWD"));
    }
    
    @Test
    @DisplayName("測試查詢存在帳戶的餘額 - ACC003 - 應回傳小數點餘額")
    void testGetBalance_ACC003_ReturnsDecimalBalance() throws Exception {
        // Given
        String accountId = "ACC003";
        BigDecimal balance = new BigDecimal("8500.50");
        when(accountService.getBalance(accountId)).thenReturn(balance);
        when(accountService.accountExists(accountId)).thenReturn(true);
        
        // When & Then
        mockMvc.perform(get("/api/account/{accountId}/balance", accountId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").value(accountId))
                .andExpect(jsonPath("$.balance").value(8500.50))
                .andExpect(jsonPath("$.currency").value("TWD"));
    }
    
    @Test
    @DisplayName("測試查詢不存在的帳戶 - 應回傳 404 Not Found")
    void testGetBalance_NonExistingAccount_Returns404() throws Exception {
        // Given
        String accountId = "ACC999";
        when(accountService.getBalance(accountId)).thenReturn(BigDecimal.ZERO);
        when(accountService.accountExists(accountId)).thenReturn(false);
        
        // When & Then
        mockMvc.perform(get("/api/account/{accountId}/balance", accountId))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("帳戶不存在"))
                .andExpect(jsonPath("$.accountId").value(accountId));
    }
    
    @Test
    @DisplayName("測試查詢餘額為 0 但帳戶存在 - 應回傳 200 OK")
    void testGetBalance_ZeroBalanceButAccountExists_Returns200() throws Exception {
        // Given
        String accountId = "ACC004";
        when(accountService.getBalance(accountId)).thenReturn(BigDecimal.ZERO);
        when(accountService.accountExists(accountId)).thenReturn(true);
        
        // When & Then
        mockMvc.perform(get("/api/account/{accountId}/balance", accountId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").value(accountId))
                .andExpect(jsonPath("$.balance").value(0))
                .andExpect(jsonPath("$.currency").value("TWD"));
    }
    
    @Test
    @DisplayName("測試查詢交易記錄 - 存在的帳戶 - 應回傳 200 OK")
    void testGetTransactions_ExistingAccount_Returns200() throws Exception {
        // Given
        String accountId = "ACC001";
        List<Transaction> transactions = Arrays.asList(
                new Transaction(
                        LocalDateTime.now().minusDays(1),
                        new BigDecimal("-500"),
                        "ATM 提款",
                        new BigDecimal("50000")
                ),
                new Transaction(
                        LocalDateTime.now().minusDays(2),
                        new BigDecimal("3000"),
                        "薪資入帳",
                        new BigDecimal("50500")
                ),
                new Transaction(
                        LocalDateTime.now().minusDays(5),
                        new BigDecimal("-1200"),
                        "信用卡繳費",
                        new BigDecimal("47500")
                )
        );
        
        when(accountService.accountExists(accountId)).thenReturn(true);
        when(accountService.getRecentTransactions(accountId)).thenReturn(transactions);
        
        // When & Then
        mockMvc.perform(get("/api/account/{accountId}/transactions", accountId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].description").value("ATM 提款"))
                .andExpect(jsonPath("$[0].amount").value(-500))
                .andExpect(jsonPath("$[0].balance").value(50000))
                .andExpect(jsonPath("$[1].description").value("薪資入帳"))
                .andExpect(jsonPath("$[1].amount").value(3000))
                .andExpect(jsonPath("$[1].balance").value(50500))
                .andExpect(jsonPath("$[2].description").value("信用卡繳費"))
                .andExpect(jsonPath("$[2].amount").value(-1200))
                .andExpect(jsonPath("$[2].balance").value(47500));
    }
    
    @Test
    @DisplayName("測試查詢交易記錄 - 不存在的帳戶 - 應回傳 404 Not Found")
    void testGetTransactions_NonExistingAccount_Returns404() throws Exception {
        // Given
        String accountId = "ACC999";
        when(accountService.accountExists(accountId)).thenReturn(false);
        
        // When & Then
        mockMvc.perform(get("/api/account/{accountId}/transactions", accountId))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("帳戶不存在"))
                .andExpect(jsonPath("$.accountId").value(accountId));
    }
    
    @Test
    @DisplayName("測試交易記錄回應包含所有必要欄位")
    void testGetTransactions_ResponseContainsAllFields() throws Exception {
        // Given
        String accountId = "ACC001";
        List<Transaction> transactions = Arrays.asList(
                new Transaction(
                        LocalDateTime.now().minusDays(1),
                        new BigDecimal("-500"),
                        "ATM 提款",
                        new BigDecimal("50000")
                )
        );
        
        when(accountService.accountExists(accountId)).thenReturn(true);
        when(accountService.getRecentTransactions(accountId)).thenReturn(transactions);
        
        // When & Then
        mockMvc.perform(get("/api/account/{accountId}/transactions", accountId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].date").exists())
                .andExpect(jsonPath("$[0].amount").exists())
                .andExpect(jsonPath("$[0].description").exists())
                .andExpect(jsonPath("$[0].balance").exists());
    }
    
    @Test
    @DisplayName("測試 API 端點路徑正確性 - 餘額查詢")
    void testBalanceEndpointPath() throws Exception {
        // Given
        String accountId = "ACC001";
        when(accountService.getBalance(accountId)).thenReturn(new BigDecimal("50000.00"));
        when(accountService.accountExists(accountId)).thenReturn(true);
        
        // When & Then
        mockMvc.perform(get("/api/account/ACC001/balance"))
                .andExpect(status().isOk());
    }
    
    @Test
    @DisplayName("測試 API 端點路徑正確性 - 交易記錄查詢")
    void testTransactionsEndpointPath() throws Exception {
        // Given
        String accountId = "ACC001";
        when(accountService.accountExists(accountId)).thenReturn(true);
        when(accountService.getRecentTransactions(accountId)).thenReturn(Arrays.asList());
        
        // When & Then
        mockMvc.perform(get("/api/account/ACC001/transactions"))
                .andExpect(status().isOk());
    }
    
    @Test
    @DisplayName("測試回應的 Content-Type 為 application/json")
    void testResponseContentType() throws Exception {
        // Given
        String accountId = "ACC001";
        when(accountService.getBalance(accountId)).thenReturn(new BigDecimal("50000.00"));
        when(accountService.accountExists(accountId)).thenReturn(true);
        
        // When & Then
        mockMvc.perform(get("/api/account/{accountId}/balance", accountId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }
    
    @Test
    @DisplayName("測試錯誤回應格式 - 包含 error 和 accountId 欄位")
    void testErrorResponseFormat() throws Exception {
        // Given
        String accountId = "INVALID";
        when(accountService.getBalance(accountId)).thenReturn(BigDecimal.ZERO);
        when(accountService.accountExists(accountId)).thenReturn(false);
        
        // When & Then
        mockMvc.perform(get("/api/account/{accountId}/balance", accountId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists())
                .andExpect(jsonPath("$.accountId").exists())
                .andExpect(jsonPath("$.error").isString())
                .andExpect(jsonPath("$.accountId").isString());
    }
    
    @Test
    @DisplayName("測試交易記錄為空陣列時的回應")
    void testGetTransactions_EmptyList_ReturnsEmptyArray() throws Exception {
        // Given
        String accountId = "ACC001";
        when(accountService.accountExists(accountId)).thenReturn(true);
        when(accountService.getRecentTransactions(accountId)).thenReturn(Arrays.asList());
        
        // When & Then
        mockMvc.perform(get("/api/account/{accountId}/transactions", accountId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)))
                .andExpect(jsonPath("$", is(empty())));
    }
}
