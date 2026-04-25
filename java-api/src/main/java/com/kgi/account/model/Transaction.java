package com.kgi.account.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 交易記錄模型
 * 對應 .NET Core 的 Transaction 類別
 */
public class Transaction {
    
    @JsonProperty("date")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime date;
    
    @JsonProperty("amount")
    private BigDecimal amount;
    
    @JsonProperty("description")
    private String description;
    
    @JsonProperty("balance")
    private BigDecimal balance;
    
    public Transaction() {
    }
    
    public Transaction(LocalDateTime date, BigDecimal amount, String description, BigDecimal balance) {
        this.date = date;
        this.amount = amount;
        this.description = description;
        this.balance = balance;
    }
    
    public LocalDateTime getDate() {
        return date;
    }
    
    public void setDate(LocalDateTime date) {
        this.date = date;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public BigDecimal getBalance() {
        return balance;
    }
    
    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Transaction that = (Transaction) o;
        return Objects.equals(date, that.date) &&
               Objects.equals(amount, that.amount) &&
               Objects.equals(description, that.description) &&
               Objects.equals(balance, that.balance);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(date, amount, description, balance);
    }
    
    @Override
    public String toString() {
        return "Transaction{" +
                "date=" + date +
                ", amount=" + amount +
                ", description='" + description + '\'' +
                ", balance=" + balance +
                '}';
    }
}
