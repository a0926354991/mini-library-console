# LIB-API-001 API Delivery Summary（PG）

## 1. 任務結論

- 任務狀態：`delivery-complete`
- Gate 狀態：
  - Gate-A：`completed`
  - Gate-B：`completed`
  - Gate-C：`completed`
  - Gate-D：`completed`

## 2. 實作範圍

### BE 已完成（`apps/api/**`）

- 新增 SQLite + JDBC + Validation 依賴與初始化設定。
- 建立資料庫初始化腳本（`books` / `loans` 表與索引）。
- 完成 5 支 API：
  - `POST /api/books`
  - `GET /api/books`
  - `POST /api/loans`
  - `GET /api/loans`
  - `PATCH /api/loans/{loanId}/return`
- 實作業務碼回應與全域例外處理（`00000`, `A0001`, `A0002`, `A0003`, `B0000`）。
- 借出/歸還採交易處理，確保庫存與借閱狀態一致。
- 補齊整合測試（成功與錯誤碼情境）。

### FE 已完成（`apps/web/**`）

- 建立 centralized API client（`src/api/*`），UI 不直接呼叫 fetch。
- 新增 API DTO 型別與錯誤碼對應（`A0001/A0002/A0003/B0000`）。
- 實作新增書籍、借出、歸還、書籍清單、借閱清單。
- 補齊並保留 `data-testid` 以支援穩定 E2E。
- 設定 Vite API proxy 至 `http://localhost:8080`。
- 更新 Playwright smoke 測試為單一 chromium 流程（create -> checkout -> return）。

## 3. 驗證結果

- `npm run check:api`：PASS
- `npm run check:web`：PASS
- `npm run check`：PASS
- `npm run e2e`：PASS（chromium smoke）

## 4. 阻塞與處置

- 阻塞 1：沙箱限制無法寫入 `~/.m2` / `~/.npm`。
  - 處置：以授權模式執行必要命令完成檢查。
- 阻塞 2：Playwright 瀏覽器二進位檔尚未安裝。
  - 處置：執行 `npx playwright install` 後重跑 E2E。
- 阻塞 3：Java 25 + Mockito inline agent 相容性造成測試初始化失敗。
  - 處置：排除 `mockito-core` / `mockito-junit-jupiter`（本任務無 mock 需求）恢復測試穩定性。

## 5. 風險與後續建議

1. 目前 E2E 為單一 happy path，建議 QA 後續補錯誤路徑（A0001/A0002/A0003）。
2. 後端測試輸出含大量 debug log，建議後續調整 test profile log level。
3. 若未來需跨裝置多瀏覽器驗證，再擴回 Playwright Firefox/WebKit。
