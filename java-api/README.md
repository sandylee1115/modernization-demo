# 凱基銀行帳戶查詢 API - Java/Spring Boot 版本

## 專案簡介

這是從 .NET Core 遷移到 Java/Spring Boot 的帳戶查詢 API 專案。提供帳戶餘額查詢和交易記錄查詢功能。

## 技術棧

- **Java**: 17+
- **Spring Boot**: 3.2.4
- **建構工具**: Maven
- **Web 框架**: Spring Web MVC
- **JSON 處理**: Jackson

## 專案結構

```
java-api/
├── src/
│   ├── main/
│   │   ├── java/com/kgi/account/
│   │   │   ├── AccountApplication.java      # Spring Boot 主程式
│   │   │   ├── controller/
│   │   │   │   └── AccountController.java   # REST 控制器
│   │   │   ├── service/
│   │   │   │   └── AccountService.java      # 業務邏輯
│   │   │   ├── model/
│   │   │   │   ├── AccountBalance.java      # 餘額回應模型
│   │   │   │   ├── Transaction.java         # 交易模型
│   │   │   │   └── ErrorResponse.java       # 錯誤回應模型
│   │   │   └── config/
│   │   │       └── CorsConfig.java          # CORS 配置
│   │   └── resources/
│   │       └── application.yml              # 應用程式配置
│   └── test/
├── pom.xml                                  # Maven 配置
└── README.md
```

## 環境需求

- Java 17 或更高版本
- Maven 3.6+ 或更高版本

## 建置專案

```bash
# 使用 Maven 建置
mvn clean package

# 跳過測試建置
mvn clean package -DskipTests
```

## 執行應用程式

### 方式 1: 使用 Maven

```bash
mvn spring-boot:run
```

### 方式 2: 執行 JAR 檔案

```bash
java -jar target/account-api-1.0.0.jar
```

應用程式將在 `http://localhost:8080` 啟動。

## API 端點

### 1. 查詢帳戶餘額

**端點**: `GET /api/account/{accountId}/balance`

**範例請求**:
```bash
curl http://localhost:8080/api/account/ACC001/balance
```

**成功回應** (200 OK):
```json
{
  "accountId": "ACC001",
  "balance": 50000.00,
  "currency": "TWD"
}
```

**錯誤回應** (404 Not Found):
```json
{
  "error": "帳戶不存在",
  "accountId": "ACC999"
}
```

### 2. 查詢交易記錄

**端點**: `GET /api/account/{accountId}/transactions`

**範例請求**:
```bash
curl http://localhost:8080/api/account/ACC001/transactions
```

**成功回應** (200 OK):
```json
[
  {
    "date": "2026-04-24T08:00:00",
    "amount": -500,
    "description": "ATM 提款",
    "balance": 50000.00
  },
  {
    "date": "2026-04-23T08:00:00",
    "amount": 3000,
    "description": "薪資入帳",
    "balance": 50500.00
  },
  {
    "date": "2026-04-20T08:00:00",
    "amount": -1200,
    "description": "信用卡繳費",
    "balance": 47500.00
  }
]
```

## 測試帳戶

系統預設包含以下測試帳戶：

| 帳號 | 戶名 | 餘額 (TWD) |
|------|------|-----------|
| ACC001 | 張先生 | 50,000.00 |
| ACC002 | 李小姐 | 120,000.00 |
| ACC003 | 王先生 | 8,500.50 |

## 測試範例

### 測試所有帳戶餘額

```bash
# 測試 ACC001
curl http://localhost:8080/api/account/ACC001/balance

# 測試 ACC002
curl http://localhost:8080/api/account/ACC002/balance

# 測試 ACC003
curl http://localhost:8080/api/account/ACC003/balance

# 測試不存在的帳戶
curl http://localhost:8080/api/account/ACC999/balance
```

### 測試交易記錄

```bash
# 查詢 ACC001 的交易記錄
curl http://localhost:8080/api/account/ACC001/transactions

# 查詢不存在帳戶的交易記錄
curl http://localhost:8080/api/account/ACC999/transactions
```

## 健康檢查

應用程式提供健康檢查端點：

```bash
curl http://localhost:8080/actuator/health
```

## 配置說明

應用程式配置位於 `src/main/resources/application.yml`：

- **伺服器 Port**: 8080
- **日誌層級**: INFO (root), DEBUG (com.kgi.account)
- **CORS**: 允許所有來源、方法和標頭

## 開發說明

### 修改 Port

編輯 `application.yml` 檔案：

```yaml
server:
  port: 9090  # 修改為您想要的 port
```

### 新增測試帳戶

編輯 `AccountService.java` 的 `init()` 方法：

```java
@PostConstruct
public void init() {
    accounts.put("ACC001", new BigDecimal("50000.00"));
    accounts.put("ACC004", new BigDecimal("75000.00"));  // 新增帳戶
}
```

## 與 .NET Core 版本的差異

| 項目 | .NET Core | Java/Spring Boot |
|------|-----------|------------------|
| Port | 5000 | 8080 |
| 框架 | ASP.NET Core | Spring Boot |
| 數值類型 | decimal | BigDecimal |
| 日期類型 | DateTime | LocalDateTime |
| 依賴注入 | 內建 DI | Spring IoC |

## 故障排除

### 問題: Port 已被佔用

**解決方案**: 修改 `application.yml` 中的 port 設定，或終止佔用該 port 的程序。

### 問題: Java 版本不符

**解決方案**: 確保安裝 Java 17 或更高版本。檢查版本：

```bash
java -version
```

### 問題: Maven 建置失敗

**解決方案**: 清除 Maven 快取並重新建置：

```bash
mvn clean install -U
```

## 授權

本專案為 IBM Bob Workshop 示範專案。

## 相關文件

- [設計文件](../DESIGN_DOCUMENT.md)
- [遷移設計文件](../MIGRATION_DESIGN.md)
- [.NET Core 原始碼](../dotnet-api/)

---

**Made with Bob Shell** 🤖