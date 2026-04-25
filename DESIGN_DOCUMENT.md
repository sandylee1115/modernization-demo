# .NET Core to Java/Spring Boot 現代化遷移設計文件

## 文件資訊

- **專案名稱**: 凱基銀行帳戶查詢 API 現代化遷移
- **文件版本**: 1.0
- **建立日期**: 2026-04-20
- **目標**: 將 .NET Core 6.0 應用程式遷移至 Java/Spring Boot
- **Repository**: https://github.com/sandylee1115/modernization-demo

---

## 1. 專案概述

### 1.1 背景
本專案為 IBM Bob Workshop 示範專案，目的是展示如何使用 AI 輔助工具將傳統 .NET Core 應用程式現代化遷移到 Java/Spring Boot 平台，並在軟體開發生命週期（SDLC）各階段應用 AI 技術。

### 1.2 業務目標
- 提供帳戶餘額查詢功能
- 提供交易記錄查詢功能
- 確保 API 相容性和業務邏輯一致性
- 展示跨語言遷移的最佳實踐

### 1.3 技術目標
- 從 .NET Core 6.0 遷移至 Java 17+ / Spring Boot 3.x
- 保持 RESTful API 端點不變
- 維持相同的資料模型和業務邏輯
- 確保效能和安全性標準

---

## 2. 現有系統分析

### 2.1 技術棧

#### .NET Core 版本
- **框架**: ASP.NET Core 6.0
- **語言**: C# 10
- **架構模式**: MVC (Controller-Service)
- **依賴注入**: 內建 DI Container
- **HTTP 伺服器**: Kestrel

### 2.2 專案結構

```
dotnet-api/
├── Program.cs              # 應用程式進入點與配置
├── AccountController.cs    # REST API 控制器
├── AccountService.cs       # 業務邏輯層
└── Account.API.csproj      # 專案配置檔
```

### 2.3 核心元件分析

#### 2.3.1 Program.cs
**職責**: 應用程式啟動與配置
- 配置 Web 應用程式建構器
- 註冊服務（Controllers, AccountService）
- 設定 CORS 政策（允許所有來源）
- 啟動 HTTP 伺服器（預設 port 5000）

**關鍵配置**:
```csharp
builder.Services.AddControllers();
builder.Services.AddSingleton<AccountService>();
app.UseCors(policy => policy.AllowAnyOrigin().AllowAnyMethod().AllowAnyHeader());
```

#### 2.3.2 AccountController.cs
**職責**: REST API 端點處理
- 路由前綴: `/api/account`
- 依賴注入 AccountService
- 處理 HTTP 請求/回應
- 錯誤處理（404 Not Found）

**端點**:
1. `GET /api/account/{accountId}/balance` - 查詢帳戶餘額
2. `GET /api/account/{accountId}/transactions` - 查詢交易記錄

#### 2.3.3 AccountService.cs
**職責**: 業務邏輯與資料存取
- 管理帳戶資料（使用靜態 Dictionary 模擬資料庫）
- 提供帳戶驗證邏輯
- 產生模擬交易記錄

**資料模型**:
- 帳戶資料: `Dictionary<string, decimal>`
- 交易記錄: `List<Transaction>`

---

## 3. API 規格

### 3.1 查詢帳戶餘額

#### 端點
```
GET /api/account/{accountId}/balance
```

#### 路徑參數
| 參數 | 類型 | 必填 | 說明 |
|------|------|------|------|
| accountId | string | 是 | 帳戶編號 |

#### 成功回應 (200 OK)
```json
{
  "accountId": "ACC001",
  "balance": 50000.00,
  "currency": "TWD"
}
```

#### 錯誤回應 (404 Not Found)
```json
{
  "error": "帳戶不存在",
  "accountId": "ACC999"
}
```

### 3.2 查詢交易記錄

#### 端點
```
GET /api/account/{accountId}/transactions
```

#### 路徑參數
| 參數 | 類型 | 必填 | 說明 |
|------|------|------|------|
| accountId | string | 是 | 帳戶編號 |

#### 成功回應 (200 OK)
```json
[
  {
    "date": "2024-03-16T10:30:00Z",
    "amount": -500,
    "description": "ATM 提款",
    "balance": 50000.00
  },
  {
    "date": "2024-03-15T14:20:00Z",
    "amount": 3000,
    "description": "薪資入帳",
    "balance": 50500.00
  }
]
```

#### 錯誤回應 (404 Not Found)
```json
{
  "error": "帳戶不存在",
  "accountId": "ACC999"
}
```

---

## 4. 資料模型

### 4.1 測試帳戶資料

| 帳號 | 戶名 | 餘額 (TWD) | 說明 |
|------|------|-----------|------|
| ACC001 | 張先生 | 50,000.00 | 一般帳戶 |
| ACC002 | 李小姐 | 120,000.00 | 高額帳戶 |
| ACC003 | 王先生 | 8,500.50 | 小額帳戶 |

### 4.2 Transaction 模型

| 欄位 | 類型 | 說明 |
|------|------|------|
| Date | DateTime | 交易日期時間 |
| Amount | decimal | 交易金額（正數為入帳，負數為支出）|
| Description | string | 交易描述 |
| Balance | decimal | 交易後餘額 |

---

## 5. Java/Spring Boot 遷移設計

### 5.1 目標技術棧

- **框架**: Spring Boot 3.2+
- **語言**: Java 17+
- **建構工具**: Maven 或 Gradle
- **Web 框架**: Spring Web MVC
- **依賴注入**: Spring IoC Container
- **HTTP 伺服器**: Embedded Tomcat

### 5.2 專案結構設計

```
java-api/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/kgi/account/
│   │   │       ├── AccountApplication.java      # Spring Boot 主程式
│   │   │       ├── controller/
│   │   │       │   └── AccountController.java   # REST 控制器
│   │   │       ├── service/
│   │   │       │   └── AccountService.java      # 業務邏輯
│   │   │       ├── model/
│   │   │       │   ├── AccountBalance.java      # 餘額回應模型
│   │   │       │   ├── Transaction.java         # 交易模型
│   │   │       │   └── ErrorResponse.java       # 錯誤回應模型
│   │   │       └── config/
│   │   │           └── CorsConfig.java          # CORS 配置
│   │   └── resources/
│   │       └── application.yml                  # 應用程式配置
│   └── test/
│       └── java/
│           └── com/kgi/account/
│               ├── controller/
│               │   └── AccountControllerTest.java
│               └── service/
│                   └── AccountServiceTest.java
├── pom.xml                                      # Maven 配置
└── README.md
```

### 5.3 元件對照表

| .NET Core 元件 | Java/Spring Boot 對應 | 說明 |
|----------------|----------------------|------|
| Program.cs | AccountApplication.java | 應用程式進入點 |
| [ApiController] | @RestController | REST 控制器註解 |
| [Route] | @RequestMapping | 路由映射 |
| [HttpGet] | @GetMapping | GET 方法映射 |
| IActionResult | ResponseEntity<T> | HTTP 回應封裝 |
| Singleton Service | @Service + @Component | 服務層註解 |
| Dictionary<K,V> | HashMap<K,V> | 鍵值對集合 |
| List<T> | List<T> | 列表集合 |
| decimal | BigDecimal | 精確數值類型 |
| DateTime | LocalDateTime | 日期時間類型 |

### 5.4 關鍵實作考量

#### 5.4.1 數值精度
- .NET `decimal` → Java `BigDecimal`
- 確保金融計算的精確度
- 避免使用 `double` 或 `float`

#### 5.4.2 日期時間處理
- .NET `DateTime` → Java `LocalDateTime`
- 使用 Java 8+ Time API
- 考慮時區處理（UTC vs Local）

#### 5.4.3 依賴注入
- .NET DI Container → Spring IoC Container
- 使用 `@Service`, `@Component`, `@Autowired` 註解
- 建議使用建構子注入（Constructor Injection）

#### 5.4.4 錯誤處理
- .NET `NotFound()` → Spring `ResponseEntity.notFound()`
- 實作 `@ControllerAdvice` 進行全域錯誤處理
- 統一錯誤回應格式

#### 5.4.5 CORS 配置
- 從 Program.cs 移至獨立的 CorsConfig 類別
- 使用 `@Configuration` 和 `WebMvcConfigurer`
- 生產環境應限制允許的來源

---

## 6. 驗收標準

### 6.1 功能性需求

#### AC-F1: 帳戶餘額查詢
**Given** 系統中存在帳戶 ACC001  
**When** 呼叫 `GET /api/account/ACC001/balance`  
**Then** 
- 回應狀態碼為 200
- 回應 JSON 包含 `accountId`, `balance`, `currency` 欄位
- `accountId` 值為 "ACC001"
- `balance` 值為 50000.00
- `currency` 值為 "TWD"

#### AC-F2: 不存在帳戶查詢
**Given** 系統中不存在帳戶 ACC999  
**When** 呼叫 `GET /api/account/ACC999/balance`  
**Then** 
- 回應狀態碼為 404
- 回應 JSON 包含 `error` 和 `accountId` 欄位
- `error` 值為 "帳戶不存在"
- `accountId` 值為 "ACC999"

#### AC-F3: 交易記錄查詢
**Given** 系統中存在帳戶 ACC001  
**When** 呼叫 `GET /api/account/ACC001/transactions`  
**Then** 
- 回應狀態碼為 200
- 回應為 JSON 陣列
- 陣列包含至少 3 筆交易記錄
- 每筆記錄包含 `date`, `amount`, `description`, `balance` 欄位
- 交易記錄按日期降序排列（最新在前）

#### AC-F4: 不存在帳戶交易查詢
**Given** 系統中不存在帳戶 ACC999  
**When** 呼叫 `GET /api/account/ACC999/transactions`  
**Then** 
- 回應狀態碼為 404
- 回應 JSON 包含 `error` 和 `accountId` 欄位

#### AC-F5: 所有測試帳戶可用
**Given** 系統已啟動  
**When** 依序查詢 ACC001, ACC002, ACC003 的餘額  
**Then** 
- 所有查詢均回應 200
- ACC001 餘額為 50000.00
- ACC002 餘額為 120000.00
- ACC003 餘額為 8500.50

### 6.2 非功能性需求

#### AC-NF1: API 相容性
**Given** .NET Core 版本的 API 規格  
**When** 使用相同的 HTTP 請求測試 Java 版本  
**Then** 
- 所有端點路徑保持不變
- 回應 JSON 結構完全相同
- 欄位名稱和資料類型一致
- 錯誤回應格式一致

#### AC-NF2: 回應時間
**Given** 系統在正常負載下運行  
**When** 執行任何 API 呼叫  
**Then** 
- 95% 的請求回應時間 < 100ms
- 99% 的請求回應時間 < 200ms

#### AC-NF3: CORS 支援
**Given** 前端應用程式從不同來源發送請求  
**When** 執行 API 呼叫  
**Then** 
- 回應包含適當的 CORS 標頭
- 允許所有來源（開發環境）
- 允許所有 HTTP 方法
- 允許所有標頭

#### AC-NF4: 數值精度
**Given** 帳戶餘額包含小數點  
**When** 查詢帳戶 ACC003 的餘額  
**Then** 
- 餘額精確顯示為 8500.50
- 不會出現浮點數精度問題（如 8500.499999）

#### AC-NF5: 日期時間格式
**Given** 交易記錄包含日期時間  
**When** 查詢交易記錄  
**Then** 
- 日期時間使用 ISO 8601 格式
- 包含時區資訊或使用 UTC
- 格式範例: "2024-03-16T10:30:00Z"

### 6.3 程式碼品質需求

#### AC-Q1: 單元測試覆蓋率
**Given** Java 版本程式碼已完成  
**When** 執行測試覆蓋率分析  
**Then** 
- Controller 層測試覆蓋率 ≥ 80%
- Service 層測試覆蓋率 ≥ 90%
- 整體測試覆蓋率 ≥ 85%

#### AC-Q2: 程式碼風格
**Given** Java 版本程式碼  
**When** 執行靜態程式碼分析  
**Then** 
- 符合 Java 命名慣例（駝峰式命名）
- 無 Checkstyle 警告
- 無 PMD 嚴重問題
- 無 SpotBugs 高風險問題

#### AC-Q3: 依賴管理
**Given** Java 專案配置  
**When** 檢查依賴項  
**Then** 
- 使用最新穩定版本的 Spring Boot
- 無已知安全漏洞的依賴
- 無不必要的依賴項

#### AC-Q4: 文件完整性
**Given** Java 版本專案  
**When** 檢查專案文件  
**Then** 
- README.md 包含啟動說明
- API 端點有完整註解
- 關鍵業務邏輯有說明註解

### 6.4 部署需求

#### AC-D1: 建構成功
**Given** Java 專案原始碼  
**When** 執行 Maven/Gradle 建構  
**Then** 
- 建構過程無錯誤
- 所有測試通過
- 產生可執行的 JAR 檔案

#### AC-D2: 應用程式啟動
**Given** 建構完成的 JAR 檔案  
**When** 執行 `java -jar account-api.jar`  
**Then** 
- 應用程式成功啟動
- 監聽 port 8080（或配置的 port）
- 啟動時間 < 10 秒
- 無錯誤日誌

#### AC-D3: 健康檢查
**Given** 應用程式已啟動  
**When** 呼叫健康檢查端點（如有實作）  
**Then** 
- 回應狀態為 UP
- 包含應用程式版本資訊

---

## 7. 遷移步驟

### 7.1 階段一：專案初始化
1. 建立 Spring Boot 專案（使用 Spring Initializr）
2. 配置 Maven/Gradle 依賴
3. 設定專案結構和套件
4. 配置 application.yml

### 7.2 階段二：模型層實作
1. 建立 Transaction 類別
2. 建立 AccountBalance 回應模型
3. 建立 ErrorResponse 模型
4. 實作 equals/hashCode/toString 方法

### 7.3 階段三：服務層實作
1. 建立 AccountService 類別
2. 實作帳戶資料初始化
3. 實作 getBalance 方法
4. 實作 accountExists 方法
5. 實作 getRecentTransactions 方法
6. 撰寫單元測試

### 7.4 階段四：控制器層實作
1. 建立 AccountController 類別
2. 實作 getBalance 端點
3. 實作 getTransactions 端點
4. 實作錯誤處理邏輯
5. 撰寫整合測試

### 7.5 階段五：配置與優化
1. 實作 CORS 配置
2. 配置日誌系統
3. 實作全域錯誤處理
4. 效能優化
5. 安全性檢查

### 7.6 階段六：測試與驗證
1. 執行所有單元測試
2. 執行整合測試
3. 執行 API 相容性測試
4. 效能測試
5. 安全性掃描

---

## 8. 風險與挑戰

### 8.1 技術風險

| 風險 | 影響 | 機率 | 緩解措施 |
|------|------|------|---------|
| 數值精度差異 | 高 | 中 | 使用 BigDecimal，撰寫精度測試 |
| 日期時間處理差異 | 中 | 中 | 統一使用 ISO 8601 格式，明確時區 |
| 依賴套件相容性 | 中 | 低 | 使用穩定版本，定期更新 |
| 效能差異 | 低 | 低 | 進行效能基準測試 |

### 8.2 業務風險

| 風險 | 影響 | 機率 | 緩解措施 |
|------|------|------|---------|
| API 不相容 | 高 | 低 | 嚴格遵循 API 規格，自動化測試 |
| 業務邏輯錯誤 | 高 | 低 | 完整的單元測試和整合測試 |
| 資料遺失 | 高 | 極低 | 目前使用記憶體資料，無持久化 |

---

## 9. 測試策略

### 9.1 單元測試
- **目標**: 測試個別方法和類別
- **工具**: JUnit 5, Mockito
- **覆蓋率**: ≥ 85%
- **重點**: Service 層業務邏輯

### 9.2 整合測試
- **目標**: 測試 API 端點
- **工具**: Spring Boot Test, MockMvc
- **範圍**: 所有 REST 端點
- **重點**: 請求/回應格式，錯誤處理

### 9.3 相容性測試
- **目標**: 確保與 .NET 版本 API 相容
- **方法**: 使用相同的測試案例
- **工具**: Postman, REST Assured
- **驗證**: JSON 結構、欄位名稱、資料類型

### 9.4 效能測試
- **目標**: 確保效能符合需求
- **工具**: JMeter, Gatling
- **指標**: 回應時間、吞吐量、資源使用率

---

## 10. 部署指南

### 10.1 本地開發環境
```bash
# 建構專案
mvn clean package

# 執行應用程式
java -jar target/account-api-1.0.0.jar

# 或使用 Maven
mvn spring-boot:run
```

### 10.2 環境變數
```properties
# 應用程式 Port
SERVER_PORT=8080

# 日誌層級
LOGGING_LEVEL_ROOT=INFO
LOGGING_LEVEL_COM_KGI=DEBUG
```

### 10.3 Docker 部署
```dockerfile
FROM eclipse-temurin:17-jre-alpine
COPY target/account-api-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

---

## 11. 監控與維護

### 11.1 日誌策略
- 使用 SLF4J + Logback
- 記錄所有 API 請求/回應
- 記錄錯誤和異常
- 使用結構化日誌格式（JSON）

### 11.2 監控指標
- HTTP 請求數量和回應時間
- 錯誤率（4xx, 5xx）
- JVM 記憶體使用率
- 執行緒池狀態

### 11.3 健康檢查
- 實作 Spring Boot Actuator
- 提供 `/actuator/health` 端點
- 監控應用程式狀態

---

## 12. 參考資料

### 12.1 技術文件
- [Spring Boot 官方文件](https://spring.io/projects/spring-boot)
- [Spring Web MVC 文件](https://docs.spring.io/spring-framework/reference/web/webmvc.html)
- [Java 17 API 文件](https://docs.oracle.com/en/java/javase/17/docs/api/)

### 12.2 最佳實踐
- [RESTful API 設計指南](https://restfulapi.net/)
- [Spring Boot 最佳實踐](https://spring.io/guides)
- [Java 程式碼規範](https://google.github.io/styleguide/javaguide.html)

### 12.3 相關專案
- [.NET Core 原始碼](./dotnet-api/)
- [專案 README](./README.md)

---

## 13. 附錄

### 13.1 API 測試範例

#### 測試帳戶餘額查詢
```bash
# 成功案例
curl -X GET http://localhost:8080/api/account/ACC001/balance

# 預期回應
{
  "accountId": "ACC001",
  "balance": 50000.00,
  "currency": "TWD"
}

# 失敗案例
curl -X GET http://localhost:8080/api/account/ACC999/balance

# 預期回應
{
  "error": "帳戶不存在",
  "accountId": "ACC999"
}
```

#### 測試交易記錄查詢
```bash
curl -X GET http://localhost:8080/api/account/ACC001/transactions
```

### 13.2 版本歷史

| 版本 | 日期 | 作者 | 變更說明 |
|------|------|------|---------|
| 1.0 | 2026-04-20 | Bob AI | 初始版本 |

---

**文件結束**

此設計文件由 Bob AI 根據 modernization-demo 專案的 .NET Core 程式碼和 README 自動產生。
