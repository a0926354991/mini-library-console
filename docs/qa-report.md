# QA Report

## Scope

- Requirement ID：`REQ-LIB-001`
- Scenario ID：`SCN-LIB-001`
- Report Date：2026-03-12
- Result：FAIL

## Preflight

- API `:8080`：Pass
- Web `:5173`：Pass
- Checked with:
  - `lsof -iTCP:8080 -sTCP:LISTEN -n -P`
  - `lsof -iTCP:5173 -sTCP:LISTEN -n -P`
  - `curl -I http://127.0.0.1:5173/`
  - `curl -I http://localhost:8080/health`

## Commands And Outcomes

- `npm run check`：Pass
- `PLAYWRIGHT_USE_EXISTING_SERVERS=true PLAYWRIGHT_BASE_URL=http://127.0.0.1:5173 npm run e2e`：Fail

## Coverage Matrix

| Item | Status | Evidence |
| --- | --- | --- |
| FR-001 書籍建立 | Partial | API 與前端手動 proxy 驗證可成功；E2E 建立步驟已成功通過 |
| FR-002 館藏查詢 | Partial | `GET /api/books` 正常；E2E 看到館藏表格資料 |
| FR-003 借書 | Partial | E2E 可選取新書並進入借出步驟 |
| FR-004 還書 | Fail | E2E 在歸還按鈕 selector 發生 strict mode violation，未完成驗證 |
| FR-005 業務錯誤碼 | Pass | API 測試涵蓋 `A0002` 業務碼 |
| FR-006 UI 對齊 | Pass | 首頁主要四區塊與 `data-testid` 存在 |
| FR-007 快捷操作 | Partial | 館藏列表已提供歸還按鈕，但 E2E selector 尚未精準對應目標列 |
| NFR-001 本地可執行 | Pass | API/Web 皆可在本機運行 |
| NFR-002 可測試性 | Partial | `data-testid` 已提供，但 E2E 仍需更精準 selector |
| NFR-003 穩定回應 | Pass | API 統一回應結構通過後端測試 |
| NFR-004 簡化架構 | Pass | 採單體 + 記憶體存放 |
| NFR-005 錯誤顯示 | Pass | 前端可顯示映射錯誤訊息 |

## Blocking Issues

1. `apps/web/library-mini-admin-web/e2e/libraryMiniAdmin.spec.ts` 歸還按鈕 selector 過寬，當館藏中存在多筆書籍時會同時命中多個元素。
2. 依 orchestrator 規則，QA → PG 修正重跑已達 2 次上限，需人工決策是否繼續。

## Next Actions

- 若允許繼續，將 E2E 歸還步驟改成先定位包含目標書名的列，再點擊該列中的歸還按鈕。
