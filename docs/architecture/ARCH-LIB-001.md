# ARCH-LIB-001 MVP 系統架構（Archi）

## 1. 文件目的與範圍

- 需求來源：`docs/requirements/REQ-LIB-001.md`（來源情境：`SCN-LIB-001`）
- 架構目標：以最小可行架構滿足「新增書籍、借出、歸還、列表同步」需求，並符合本地可運行、無外部服務依賴、無快取之限制。
- 文件範圍：系統層（C4-L1/L2、部署拓撲、NFR 系統策略、成本/風險）
- 不含範圍：API 合約細節、DTO 定義、資料表 Schema/DDL/Index、交易實作步驟（移交 SD 定稿）

## 2. 架構決策與取捨

### 2.1 關鍵決策

1. 採單體式 MVP：`Vue Web` + `Java Spring Boot API` + `SQLite`，降低啟動與維運成本。
2. 資料儲存採本地檔案型 SQLite，確保單機離線可運行，不依賴外部 DB 服務。
3. 不引入 Redis 或應用層快取，所有讀取直接走 SQLite，避免快取一致性管理。
4. 以單一後端進程承載業務邏輯與資料存取，透過交易邊界確保借出/歸還一致性。
5. 觀測性採 MVP 基線：結構化日誌、Request ID、健康檢查端點、基本錯誤統計，不引入外部 APM。

### 2.2 主要取捨

- 優先本地可跑與低複雜度，犧牲高併發擴展性。
- 不做分散式元件（訊息佇列、快取、搜尋服務），以更短交付路徑換取可快速驗證。
- SQLite 在單機場景足夠，但多實例橫向擴展能力有限；此為刻意接受的 MVP 限制。

## 3. 系統脈絡（C4-L1）

### 3.1 描述

- 主要使用者為團隊成員，透過瀏覽器使用管理介面。
- 系統邊界內包含前端管理台與後端 API。
- 系統僅依賴本地 SQLite 資料檔，不連接任何外部 SaaS/雲端服務。

### 3.2 Mermaid

```mermaid
flowchart LR
  user[團隊成員] --> browser[本地瀏覽器]
  browser --> web[Library Mini Admin Web]
  web --> api[Library Mini Admin API]
  api --> sqlite[(SQLite 本地資料檔)]
```

## 4. 容器視圖（C4-L2）

### 4.1 描述

- `Web Container`：Vue 單頁應用，負責 UI 呈現、表單互動、錯誤碼對應顯示、`data-testid` 穩定輸出。
- `API Container`：Spring Boot，負責驗證、業務流程（新增/借出/歸還）、業務錯誤碼封裝、日誌與健康檢查。
- `Data Container`：SQLite 單檔資料庫，存放書籍與借閱資料。
- 容器間僅採同步 HTTP 溝通，不引入非同步事件流。

### 4.2 Mermaid

```mermaid
flowchart TB
  subgraph Client[Client Host]
    browser[Browser]
    web[Vue SPA]
    browser --> web
  end

  subgraph AppHost[Application Host]
    api[Spring Boot API]
    sqlite[(SQLite DB File)]
    api --> sqlite
  end

  web -->|HTTP/JSON| api
```

## 5. 部署拓撲與本地運行模型

- 拓撲：單開發機部署（1 台主機、2 個程序、1 個 SQLite 檔）。
- 執行單元：
  - 前端：Vite dev server（開發）或靜態檔（本地發佈）
  - 後端：Spring Boot 單進程
  - 資料庫：SQLite 檔案（例如 `./data/library.db`）
- 外部依賴策略：
  - 禁用外部 DB、快取、訊息佇列、第三方 API。
  - 僅使用本機檔案系統與本機網路迴圈介面。
- 本地運行假設：
  - 作業系統具備 Java 與 Node 執行環境。
  - 應用對資料檔目錄有讀寫權限。
  - 單機單實例為預設運行模型。

## 6. NFR 對應（系統層）

| NFR | 系統層對策 |
| --- | --- |
| 回應時間（清單 <=500ms，寫入 <=700ms） | 維持單體低延遲路徑；限制查詢頁面大小；避免跨服務網路往返；不引入額外中介層。 |
| 可靠性與資料正確性 | 借出/歸還操作以資料庫交易封裝；在 API 層做狀態前置檢查；失敗必須回滾。 |
| 可測試性 | 前後端分層清晰；保留 `data-testid`；提供可重置本地資料檔的測試模式；關鍵流程可做 E2E。 |
| 可維運性 | 結構化日誌含 requestId、業務碼、耗時；提供 `/health`；啟動時輸出版本與配置摘要。 |

## 7. 成本與複雜度控制

- 技術最小集：Vue + Spring Boot + SQLite。
- 不引入快取層、訊息系統、服務拆分，降低開發與維護面。
- 基礎監控限於本地日誌與健康檢查，避免提早導入觀測平台成本。
- 優先完成核心流程，延後非必要能力（權限、通知、報表）。

## 8. 風險與非目標

- 風險：SQLite 在高併發寫入下可能受限；若借出/歸還流量上升會先遇到寫鎖瓶頸。
- 風險：單機部署無高可用，主機故障時服務中斷。
- 風險：若未落實 requestId 與錯誤日誌欄位，除錯成本上升。
- 非目標：
  - 不處理多租戶與複雜權限模型。
  - 不提供跨機房備援與自動擴縮。
  - 不提供快取策略與快取失效機制。

## 9. 移交 SD 項目（Archi 不定稿）

1. OpenAPI 詳細定義（含 operationId、Request/Response DTO 命名、業務錯誤碼回應格式）。
2. SQLite 資料模型與資料完整性設計（表、欄位、約束、索引、遷移策略）。
3. 借出/歸還交易邊界與併發控制細節（鎖定策略、衝突處理）。
4. 日誌欄位規範與錯誤碼映射實作位置（Controller/Service/Global Handler）。
5. 本地啟動設定與環境變數清單（port、db path、log level、seed data 策略）。
6. 測試設計：API 測試與 E2E 測試資料重置機制、驗收案例覆蓋範圍。

## 10. 擴展觸發條件（後續）

- 同時在線使用者明顯成長，導致 SQLite 鎖競爭使 P95 持續超標。
- 需要跨團隊共享服務，出現多系統整合需求（再評估外部 DB 與服務拆分）。
- 需導入身分驗證/授權與稽核追蹤時，擴充 IAM 與審計設計。
- 需要高可用或持續運行保證時，再規劃容器化與多實例部署。
