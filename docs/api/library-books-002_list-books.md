# library-books-002 查詢書籍清單 API Flow

- API ID：`library-books-002`
- Path：`GET /api/books`
- Operation：`getApiBooks`
- 參考合約：`docs/openapi.yaml#/paths/~1api~1books/get`

## 主流程

1. 接收查詢參數（`keyword`, `page`, `pageSize`）。
2. 依條件查詢書籍清單。
3. 回傳分頁結果與書籍狀態資訊。

## Given/When/Then

- Given 系統已有書籍資料
- When 呼叫 `GET /api/books`
- Then 回傳 `00000` 與分頁清單

- Given 後端查詢發生非預期錯誤
- When 呼叫 `GET /api/books`
- Then 回傳 `B0000`

## Mermaid

```mermaid
flowchart TD
  A[Receive query] --> B[Normalize page params]
  B --> C[Query books from SQLite]
  C --> D{Query success?}
  D -- no --> E[Return code B0000]
  D -- yes --> F[Return code 00000 with list data]
```
