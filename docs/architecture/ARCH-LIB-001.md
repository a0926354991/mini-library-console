# ARCH-LIB-001 小型圖書櫃管理 MVP 架構

## 文件目的與範圍

本文件說明 `REQ-LIB-001` 的系統層 MVP 架構，範圍限定在單體 Web/API 應用、本地運行模型、NFR 對應、風險與 SD 移交項目，不含 API DTO、資料表 DDL 細節與實作流程。

## 架構決策與取捨

- 採用單體前後端分離：Vue 3 Web 與 Spring Boot API 分開啟動，降低前端開發與 Playwright 驗證成本。
- 資料保存先採記憶體 Repository：可滿足 MVP 與教學目的，避免在本回合引入外部服務或額外資料庫依賴。
- 契約先行：以 `docs/openapi.yaml` 作為唯一 API 來源，降低 FE/BE 對接落差。
- 觀測性最低配：API 提供健康檢查與結構化錯誤回應；前端保留明確錯誤提示區塊供 QA 驗證。

## 系統脈絡（C4-L1）

```mermaid
flowchart LR
    Admin[管理員] --> Web[Library Mini Admin Web]
    Web --> Api[Library Mini Admin API]
    Api --> MemoryStore[In-Memory Repository]
```

- 主要使用者：管理員
- 系統邊界：本地端前端管理台與本地 Spring Boot API
- 外部依賴政策：MVP 不依賴外部 SaaS、通知、登入或第三方資料源

## 容器視圖（C4-L2）

```mermaid
flowchart TB
    subgraph UserDevice[使用者裝置]
        Browser[瀏覽器]
    end

    subgraph LocalApp[本地應用]
        WebApp[Vue 3 + Vite\nUI / API Client / E2E Hooks]
        ApiApp[Spring Boot\nREST API / Domain Service / Validation]
        MemoryRepo[In-Memory Repository\nBooks + Borrow Records]
    end

    Browser --> WebApp
    WebApp --> ApiApp
    ApiApp --> MemoryRepo
```

## 部署拓撲與本地運行模型

- Web：Vite dev server 於 `http://localhost:5173`
- API：Spring Boot 於 `http://localhost:8080`
- 本地啟動方式：根目錄 `npm run dev` 或分別執行 `npm run dev:api`、`npm run dev:web`
- 跨域策略：API 允許本地 Web origin 呼叫
- 本地資料：啟動期間保存在記憶體，重啟即清除

## NFR 對應（系統層）

| NFR | 系統層對策 |
| --- | --- |
| NFR-001 本地可執行 | 避免外部服務依賴，前後端皆使用本地開發伺服器 |
| NFR-002 可測試性 | FE 提供 `data-testid`，API 使用穩定 JSON 回應格式 |
| NFR-003 穩定回應 | API 統一回傳 `code`、`message`、`data` 結構 |
| NFR-004 簡化架構 | 單體 API + 記憶體資料層，保留未來替換持久化實作邊界 |
| NFR-005 錯誤顯示 | FE 透過錯誤碼映射訊息，避免依賴 HTTP status |

## 成本與複雜度控制

- 不引入認證、排程、訊息佇列與快取。
- 不在 MVP 階段拆分微服務。
- 不導入真實資料庫 migration 流程；僅在 SD 文件中保留持久化擴充位點。

## 風險與非目標

- 風險：記憶體儲存無法跨重啟保留資料。
- 風險：若未來需要多使用者併發，需重新評估資料一致性與鎖定策略。
- 非目標：登入權限、通知、搜尋、罰款與預約。

## 移交 SD 項目（Archi 不定稿）

- API 路徑、`operationId`、DTO 命名與業務錯誤碼映射
- 書籍與借閱紀錄的資料模型與欄位定義
- 借出 / 歸還交易流程的詳細驗證規則
- FE API client 與錯誤碼映射方式
- 若未來改為 SQLite 或其他儲存，Repository 介面與替換方式

## 擴展觸發條件（後續）

- 需要資料持久化時，將記憶體 Repository 換成 SQLite/JPA 實作。
- 需要角色控管時，增加登入與授權模組。
- 需要通知或逾期管理時，再加入背景排程與通知整合。
