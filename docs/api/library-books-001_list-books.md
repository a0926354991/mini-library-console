# library-books-001 List Books

## API Identity

- API ID：`library-books-001`
- Operation：`GET /api/books`
- OpenAPI operationId：`getApiBooks`

## Main Flow

```mermaid
flowchart TD
    A[Client requests book list] --> B[API loads all books]
    B --> C[API resolves active borrow record for each book]
    C --> D[API returns code 00000 with book list]
```

## Given / When / Then

- Given 系統已有 0 筆或多筆館藏
  - When 前端載入首頁
  - Then API 回傳 `00000` 與完整館藏清單

- Given 某書有未歸還借閱紀錄
  - When API 組合回傳資料
  - Then 該書需帶出借閱人與有效 `activeBorrowRecordId`
