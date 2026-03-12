# LIB-API-001 API Delivery Summary

## Gate Status

| Gate | Status | 說明 |
| --- | --- | --- |
| Gate-A | Done | 完成書籍建立、借出、歸還 API 與業務錯誤碼 |
| Gate-B | Done | `npm run check:api` 通過 |
| Gate-C | Done | Vue UI、store、API client、`data-testid`、E2E spec 已完成 |
| Gate-D | Done | `npm run check` 通過 |

## Implemented Scope

- Backend
  - Spring Boot 記憶體版館藏與借閱紀錄 service
  - `GET /api/books`
  - `POST /api/books`
  - `POST /api/books/{bookId}/borrow-records`
  - `PATCH /api/borrow-records/{recordId}/return`
  - 統一業務碼與例外處理
  - 本地 Maven repository 與 JDK 25 測試相容修正

- Frontend
  - Figma 對齊首頁版型：Top bar、交易卡、新增書籍卡、館藏表格
  - 集中式 API client、service、store
  - 穩定 `data-testid`
  - Playwright smoke E2E

## Validation Results

- `npm run check:api`：Pass
- `npm run check:web`：Pass
- `npm run check`：Pass
- `PLAYWRIGHT_USE_EXISTING_SERVERS=true PLAYWRIGHT_BASE_URL=http://127.0.0.1:5173 npm run e2e`：Fail

## Outstanding Blocker

- QA 在第 2 次重試後仍失敗。
- 最新失敗點為 E2E selector 使用過寬的 `return-button-*` 正則，因多筆館藏存在導致 strict mode violation。
- 依 `project-orchestrator` 規則，已達最大重試次數，需人工決定是否允許再做第 3 次 QA 修正。
