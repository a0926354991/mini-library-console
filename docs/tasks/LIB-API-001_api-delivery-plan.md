# LIB-API-001 API Delivery Plan

## Scope

- Scenario: `SCN-LIB-001`
- Requirement: `REQ-LIB-001`
- Architecture: `ARCH-LIB-001`

## Gate Plan

| Gate | Owner | Scope | Status |
| --- | --- | --- | --- |
| Gate-A | BE | 建立書籍、借出、歸還 API 與業務錯誤碼映射 | Done |
| Gate-B | BE | Maven 測試與本地啟動準備 | In Progress |
| Gate-C | FE | Figma 對齊首頁、集中式 API client、store、`data-testid` | In Progress |
| Gate-D | PG | 整體 `npm run check` 與整合驗證 | Pending |

## BE Work Items

- 以記憶體 service 實作館藏與借閱紀錄
- API 回傳統一 `code/message/data`
- 補齊整合測試
- 修正 Maven local repository 指向 workspace

## FE Work Items

- 建立首頁三區塊版型與館藏表格
- 建立 store / service / API client
- 維持 `data-testid` 穩定
- 補齊 Playwright smoke E2E
