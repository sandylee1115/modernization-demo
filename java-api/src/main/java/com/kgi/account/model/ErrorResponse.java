package com.kgi.account.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Objects;

/**
 * 錯誤回應模型
 * 對應 .NET Core 的錯誤回應格式
 */
public class ErrorResponse {
    
    @JsonProperty("error")
    private String error;
    
    @JsonProperty("accountId")
    private String accountId;
    
    public ErrorResponse() {
    }
    
    public ErrorResponse(String error, String accountId) {
        this.error = error;
        this.accountId = accountId;
    }
    
    public String getError() {
        return error;
    }
    
    public void setError(String error) {
        this.error = error;
    }
    
    public String getAccountId() {
        return accountId;
    }
    
    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ErrorResponse that = (ErrorResponse) o;
        return Objects.equals(error, that.error) &&
               Objects.equals(accountId, that.accountId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(error, accountId);
    }
    
    @Override
    public String toString() {
        return "ErrorResponse{" +
                "error='" + error + '\'' +
                ", accountId='" + accountId + '\'' +
                '}';
    }
}
