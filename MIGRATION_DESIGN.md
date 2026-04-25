# .NET Core 到 Java 遷移設計文件

## 專案概述

**專案名稱**: 凱基銀行帳戶查詢 API  
**當前技術棧**: .NET Core (ASP.NET Core Web API)  
**目標技術棧**: Java (Spring Boot)  
**遷移目標**: 將現有的 .NET Core API 完整轉換為 Java Spring Boot 應用程式

---

## 現有 .NET Core 架構分析

### 1. 專案結構

```
dotnet-api/
├── Program.cs              # 應用程式入口點
├── AccountController.cs    # REST API 控制器
├── AccountService.cs       # 業務邏輯服務
└── Account.API.csproj      # 專案配置檔
```

### 2. 核心功能

#### 2.1 API 端點

| 端點 | HTTP 方法 | 功能描述 | 回應格式 |
|------|-----------|----------|----------|
| `/api/account/{accountId}/balance` | GET | 查詢帳戶餘額 | JSON: `{ accountId, balance, currency }` |
| `/api/account/{accountId}/transactions` | GET | 查詢交易記錄 | JSON: 交易列表 |

#### 2.2 資料模型

**Account (帳戶)**
- `accountId`: string - 帳戶編號
- `balance`: decimal - 帳戶餘額

**Transaction (交易記錄)**
- `date`: DateTime - 交易日期
- `amount`: decimal - 交易金額 (正數為入帳，負數為支出)
- `description`: string - 交易描述
- `balance`: decimal - 交易後餘額

#### 2.3 測試資料

系統預設包含三個測試帳戶：
- `ACC001`: 張先生 - 餘額 50,000 TWD
- `ACC002`: 李小姐 - 餘額 120,000 TWD
- `ACC003`: 王先生 - 餘額 8,500.50 TWD

### 3. 技術特性

- **依賴注入**: 使用 ASP.NET Core 內建 DI 容器
- **CORS 設定**: 允許所有來源的跨域請求
- **錯誤處理**: 404 Not Found 當帳戶不存在
- **資料存儲**: 記憶體內 Dictionary (模擬資料庫)

---

## Java 轉換規劃

### 1. 技術棧對應

| .NET Core | Java Spring Boot |
|-----------|------------------|
| ASP.NET Core Web API | Spring Boot Web |
| Controller | @RestController |
| Service (Singleton) | @Service |
| Dependency Injection | @Autowired / Constructor Injection |
| IActionResult | ResponseEntity<T> |
| Dictionary<K,V> | HashMap<K,V> / ConcurrentHashMap<K,V> |
| decimal | BigDecimal |
| DateTime | LocalDateTime |

### 2. 專案結構設計

```
java-api/
├── src/main/java/com/kgi/account/
│   ├── AccountApiApplication.java      # Spring Boot 主程式
│   ├── controller/
│   │   └── AccountController.java      # REST 控制器
│   ├── service/
│   │   └── AccountService.java         # 業務邏輯服務
│   ├── model/
│   │   ├── Account.java                # 帳戶實體
│   │   ├── Transaction.java            # 交易實體
│   │   ├── BalanceResponse.java        # 餘額回應 DTO
│   │   └── ErrorResponse.java          # 錯誤回應 DTO
│   └── config/
│       └── CorsConfig.java             # CORS 配置
├── src/main/resources/
│   └── application.properties          # 應用程式配置
└── pom.xml                             # Maven 依賴管理
```

### 3. 核心類別設計

#### 3.1 AccountController.java

```java
@RestController
@RequestMapping("/api/account")
public class AccountController {
    
    private final AccountService accountService;
    
    @Autowired
    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }
    
    @GetMapping("/{accountId}/balance")
    public ResponseEntity<?> getBalance(@PathVariable String accountId) {
        // 實作邏輯
    }
    
    @GetMapping("/{accountId}/transactions")
    public ResponseEntity<?> getTransactions(@PathVariable String accountId) {
        // 實作邏輯
    }
}
```

#### 3.2 AccountService.java

```java
@Service
public class AccountService {
    
    private final Map<String, BigDecimal> accounts = new ConcurrentHashMap<>();
    
    @PostConstruct
    public void init() {
        // 初始化測試資料
    }
    
    public BigDecimal getBalance(String accountId) {
        // 實作邏輯
    }
    
    public boolean accountExists(String accountId) {
        // 實作邏輯
    }
    
    public List<Transaction> getRecentTransactions(String accountId) {
        // 實作邏輯
    }
}
```

### 4. 依賴管理 (pom.xml)

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
</dependencies>
```

---

## 驗收標準 (Acceptance Criteria)

### ✅ 功能性驗收標準

#### AC-1: API 端點完整性
- [ ] **GET** `/api/account/{accountId}/balance` 端點正常運作
- [ ] **GET** `/api/account/{accountId}/transactions` 端點正常運作
- [ ] 所有端點的 URL 路徑與 .NET 版本完全一致

#### AC-2: 餘額查詢功能
- [ ] 輸入有效帳戶 ID (ACC001, ACC002, ACC003)，回傳正確餘額
- [ ] 回應格式包含 `accountId`, `balance`, `currency` 三個欄位
- [ ] `currency` 固定為 "TWD"
- [ ] 輸入不存在的帳戶 ID，回傳 404 Not Found
- [ ] 404 錯誤訊息包含 `error` 和 `accountId` 欄位

#### AC-3: 交易記錄查詢功能
- [ ] 輸入有效帳戶 ID，回傳交易記錄列表
- [ ] 交易記錄按時間倒序排列 (最新在前)
- [ ] 每筆交易包含 `date`, `amount`, `description`, `balance` 欄位
- [ ] 輸入不存在的帳戶 ID，回傳 404 Not Found

#### AC-4: 測試資料一致性
- [ ] ACC001 帳戶餘額為 50,000.00 TWD
- [ ] ACC002 帳戶餘額為 120,000.00 TWD
- [ ] ACC003 帳戶餘額為 8,500.50 TWD
- [ ] 每個帳戶的交易記錄與 .NET 版本一致

### ✅ 技術性驗收標準

#### AC-5: 專案結構
- [ ] 使用 Spring Boot 2.7+ 或 3.x
- [ ] 使用 Maven 作為建置工具
- [ ] 遵循標準的 Spring Boot 專案結構
- [ ] 包含 `pom.xml` 和 `application.properties`

#### AC-6: 程式碼品質
- [ ] 使用 Java 11 或更高版本
- [ ] 遵循 Java 命名慣例 (camelCase, PascalCase)
- [ ] 使用 Spring 的依賴注入 (@Autowired 或建構子注入)
- [ ] 適當的異常處理和錯誤回應
- [ ] 程式碼包含必要的註解說明

#### AC-7: CORS 配置
- [ ] 允許所有來源的跨域請求 (與 .NET 版本一致)
- [ ] 允許所有 HTTP 方法
- [ ] 允許所有 Headers

#### AC-8: 執行與部署
- [ ] 應用程式可透過 `mvn spring-boot:run` 啟動
- [ ] 預設監聽 port 8080
- [ ] 啟動時顯示清楚的日誌訊息
- [ ] 包含 README.md 說明如何建置和執行

### ✅ 測試驗收標準

#### AC-9: API 測試
- [ ] 使用 curl 或 Postman 測試所有端點
- [ ] 測試正常情境 (happy path)
- [ ] 測試錯誤情境 (帳戶不存在)
- [ ] 驗證回應格式與 .NET 版本一致

#### AC-10: 整合測試
- [ ] 所有測試案例通過
- [ ] 測試涵蓋率達 80% 以上 (可選)

---

## API 規格文件

### 1. 查詢帳戶餘額

**端點**: `GET /api/account/{accountId}/balance`

**路徑參數**:
- `accountId` (string, required): 帳戶編號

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

**測試範例**:
```bash
# 成功案例
curl http://localhost:8080/api/account/ACC001/balance

# 失敗案例
curl http://localhost:8080/api/account/ACC999/balance
```

### 2. 查詢交易記錄

**端點**: `GET /api/account/{accountId}/transactions`

**路徑參數**:
- `accountId` (string, required): 帳戶編號

**成功回應** (200 OK):
```json
[
  {
    "date": "2026-04-24T08:00:00",
    "amount": -500,
    "description": "ATM 提款",
    "balance": 50000
  },
  {
    "date": "2026-04-23T08:00:00",
    "amount": 3000,
    "description": "薪資入帳",
    "balance": 50500
  },
  {
    "date": "2026-04-20T08:00:00",
    "amount": -1200,
    "description": "信用卡繳費",
    "balance": 47500
  }
]
```

**錯誤回應** (404 Not Found):
```json
{
  "error": "帳戶不存在",
  "accountId": "ACC999"
}
```

**測試範例**:
```bash
# 成功案例
curl http://localhost:8080/api/account/ACC001/transactions

# 失敗案例
curl http://localhost:8080/api/account/ACC999/transactions
```

---

## 實作步驟建議

### Phase 1: 專案初始化
1. 使用 Spring Initializr 建立 Spring Boot 專案
2. 配置 Maven 依賴
3. 建立基本專案結構

### Phase 2: 資料模型實作
1. 建立 `Account` 實體類別
2. 建立 `Transaction` 實體類別
3. 建立回應 DTO 類別

### Phase 3: 服務層實作
1. 實作 `AccountService`
2. 初始化測試資料
3. 實作業務邏輯方法

### Phase 4: 控制器層實作
1. 實作 `AccountController`
2. 實作餘額查詢端點
3. 實作交易記錄查詢端點
4. 實作錯誤處理

### Phase 5: 配置與測試
1. 配置 CORS
2. 配置應用程式屬性
3. 執行整合測試
4. 撰寫 README 文件

---

## 風險與注意事項

### 1. 資料型別轉換
- ⚠️ .NET 的 `decimal` 需轉換為 Java 的 `BigDecimal`
- ⚠️ 注意精度和四捨五入規則

### 2. 日期時間處理
- ⚠️ .NET 的 `DateTime` 需轉換為 Java 的 `LocalDateTime`
- ⚠️ 注意時區處理

### 3. 執行緒安全
- ⚠️ 使用 `ConcurrentHashMap` 而非 `HashMap` 確保執行緒安全
- ⚠️ Service 層使用 `@Service` 註解，預設為 Singleton

### 4. 錯誤處理
- ⚠️ 確保錯誤訊息格式與 .NET 版本一致
- ⚠️ 使用 `@ControllerAdvice` 統一處理異常

---

## 參考資源

- [Spring Boot 官方文件](https://spring.io/projects/spring-boot)
- [Spring Web MVC 文件](https://docs.spring.io/spring-framework/docs/current/reference/html/web.html)
- [Maven 官方文件](https://maven.apache.org/guides/)
- [Java BigDecimal 最佳實踐](https://docs.oracle.com/javase/8/docs/api/java/math/BigDecimal.html)

---

## 版本歷史

| 版本 | 日期 | 作者 | 變更說明 |
|------|------|------|----------|
| 1.0 | 2026-04-25 | Bob Shell | 初始版本 - 完整遷移設計文件 |

---

**文件狀態**: ✅ 已完成  
**最後更新**: 2026-04-25  
**下一步行動**: 開始 Phase 1 專案初始化
