# LIB-API-001 API Delivery Plan（PG）

## 1. 文件資訊

- Task ID：`LIB-API-001`
- 任務名稱：API 任務規劃（BE/FE 明確分派）
- 需求輸入：`docs/requirements/REQ-LIB-001.md`
- 架構輸入：`docs/architecture/ARCH-LIB-001.md`
- 設計輸入：`docs/openapi.yaml`、`docs/schema/books.md`、`docs/schema/loans.md`、`docs/api/*.md`
- PG 範圍：規劃、排序、依賴管理、Gate 驗收與整體交付確認

## 2. 範圍與邊界

### In Scope

- 交付 5 支 API（`library-books-001/002`, `library-loans-001/002/003`）
- BE/FE 任務拆分、依賴順序、Gate 驗收條件
- 驗證命令與交付準則

### Out of Scope

- 修改 `docs/openapi.yaml`、`docs/schema/*.md`、`docs/api/*.md` 合約內容（除非 SD 明確變更）
- 非 REQ-LIB-001 需求（預約、逾期通知、權限系統）

## 3. 角色分工（明確分派）

- PG（Coordinator）
  - 維護任務狀態與 Gate 進度
  - 追蹤 BE/FE 依賴與整合風險
  - 執行最終整合驗收與交付摘要
- BE（`apps/api/**`）
  - 依 OpenAPI 與 Schema 實作 API、交易一致性、業務碼映射
  - 採 TDD 順序（測試先行）
  - 提供 API readiness 與測試結果
- FE（`apps/web/**`）
  - 實作 centralized API client、頁面整合、錯誤碼映射、`data-testid` 穩定性
  - 完成 lint/type-check/e2e 所需修正

## 4. API 任務拆分（BE/FE）

| API ID | API | BE 責任（apps/api/**） | FE 責任（apps/web/**） | 依賴 |
| --- | --- | --- | --- | --- |
| library-books-001 | POST /api/books | 請求驗證、建立書籍、回傳 `00000/A0002/B0000` | 新增書籍表單呼叫、成功後刷新列表、`A0002` 映射 | 無 |
| library-books-002 | GET /api/books | 分頁/查詢、回傳書籍狀態與數量 | 載入書籍清單、列表渲染、空態與錯誤態 | books-001 可並行 |
| library-loans-001 | POST /api/loans | 交易：建立借閱+扣庫存；`A0001/A0002` | 借出互動、輸入借閱人、錯誤碼顯示 | books-002 |
| library-loans-002 | GET /api/loans | 分頁/狀態查詢借閱紀錄 | 借閱紀錄區渲染、刷新策略 | loans-001 可並行 |
| library-loans-003 | PATCH /api/loans/{loanId}/return | 交易：歸還+回補庫存；`A0003` | 歸還按鈕流程、操作後同步刷新書籍/借閱列表 | loans-001/002 |

## 5. Gate 計畫與驗收條件

## Gate-A（BE Contract-Critical）

- 狀態：`completed`
- 目標：BE 完成 API 骨架、驗證、業務碼、錯誤處理框架
- BE 交付：
  - Controller + Service + Repository 分層骨架
  - 全 API 路由對齊 `docs/openapi.yaml`
  - 業務碼回傳結構統一（不得僅依 HTTP status）
- 驗收條件：
  - 路由可啟動
  - 基本契約測試可執行

## Gate-B（BE Integration Ready）

- 狀態：`completed`
- 目標：BE 完成 SQLite 持久化、交易一致性、整合測試
- BE 交付：
  - `books`/`loans` 持久化與約束落地
  - 借出/歸還交易一致性（庫存與借閱狀態同步）
  - API integration tests（含 `A0001/A0002/A0003`）
- 驗收條件：
  - `npm run check:api` 通過
  - 產出 API readiness note（可給 FE 串接）

## Gate-C（FE Integration）

- 狀態：`completed`
- 目標：FE 完成 API 串接、錯誤碼映射、UI 流程與 `data-testid`
- FE 交付：
  - centralized API client（禁止在 UI component 直接 fetch/axios）
  - 新增/借出/歸還流程串接與列表同步
  - 業務碼對應 UI 訊息（`A0001/A0002/A0003/B0000`）
  - `data-testid` 穩定保留
- 驗收條件：
  - `npm run check:web` 通過
  - `npm run e2e` happy path 可通過

## Gate-D（PG Final Integration）

- 狀態：`completed`
- 目標：完成端到端整合驗收與交付封版
- PG 交付：
  - 全 Gate 狀態更新
  - 交付摘要文件 `docs/tasks/LIB-API-001_api-delivery-summary.md`
  - 風險與後續行動清單
- 驗收條件：
  - `npm run check` 通過
  - `npm run e2e` 通過
  - REQ-LIB-001 核心 AC（新增/借出/歸還）可驗證

## 6. 任務清單（可直接指派）

| Task ID | Owner | 說明 | Gate | 輸出 |
| --- | --- | --- | --- | --- |
| BE-T01 | BE | 建立 API 分層骨架與統一回應模型 | A | `apps/api/**` |
| BE-T02 | BE | 實作 books 新增/查詢 + 驗證與錯誤碼 | A/B | `apps/api/**` + tests |
| BE-T03 | BE | 實作 loans 借出/查詢/歸還 + 交易一致性 | B | `apps/api/**` + tests |
| BE-T04 | BE | 補齊 integration tests（成功/失敗碼） | B | `apps/api/**/test/**` |
| FE-T01 | FE | 建立 API client 與 DTO 對齊層 | C | `apps/web/**` |
| FE-T02 | FE | 新增書籍 UI 串接與清單同步 | C | `apps/web/**` |
| FE-T03 | FE | 借出/歸還 UI 串接與錯誤碼映射 | C | `apps/web/**` |
| FE-T04 | FE | 穩定化 `data-testid` + e2e smoke 調整 | C | `apps/web/**` + `e2e/**` |
| PG-T01 | PG | Gate 驗收、整合檢查、總結文件 | D | `docs/tasks/*summary.md` |

## 7. 驗證命令（交付必跑）

- Backend：`npm run check:api`
- Frontend：`npm run check:web`
- Full：`npm run check`
- E2E：`npm run e2e`

## 8. 依賴與排程建議

1. 先做 Gate-A（BE 契約可用）讓 FE 可先建 client stub。
2. Gate-B 完成後，FE 以真實 API 串接進入 Gate-C。
3. Gate-C 完成後由 PG 進入 Gate-D 做全鏈路驗收。

## 9. 風險與緩解

- 風險：目前 API 專案 `pom.xml` 尚未見 SQLite driver；BE 需先補齊依賴與資料存取策略。
- 緩解：BE 在 BE-T01 先完成基礎依賴與 DB 連線 smoke test。

- 風險：若 FE 先行硬編錯誤訊息，可能違反業務碼映射規範。
- 緩解：FE-T01 先建立 code-to-message mapper，再接入各頁。

- 風險：`data-testid` 變更造成 E2E 不穩。
- 緩解：FE-T04 明確做 locator 回歸檢查，QA 僅使用 `getByTestId()`。

## 10. 完成定義（Definition of Done）

- 5 支 API 皆可依 OpenAPI 被呼叫並回傳正確業務碼。
- 新增/借出/歸還流程在前端完整可操作，且列表可同步更新。
- `npm run check` 與 `npm run e2e` 全數通過。
- 交付摘要文件完成並記錄 Gate A/B/C/D 結果。
