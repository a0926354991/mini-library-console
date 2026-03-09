# library-loans-002 查詢借閱紀錄 API Flow

- API ID：`library-loans-002`
- Path：`GET /api/loans`
- Operation：`getApiLoans`
- 參考合約：`docs/openapi.yaml#/paths/~1api~1loans/get`

## 主流程

1. 接收查詢參數（`loanStatus`, `page`, `pageSize`）。
2. 依條件查詢借閱紀錄。
3. 回傳分頁結果。

## Given/When/Then

- Given 系統已有借閱紀錄
- When 呼叫 `GET /api/loans`
- Then 回傳 `00000` 與借閱清單

- Given 後端查詢發生非預期錯誤
- When 呼叫 `GET /api/loans`
- Then 回傳 `B0000`

## Mermaid

```mermaid
flowchart TD
  A[Receive query] --> B[Normalize page params]
  B --> C[Query loans from SQLite]
  C --> D{Query success?}
  D -- no --> E[Return code B0000]
  D -- yes --> F[Return code 00000 with list data]
```
