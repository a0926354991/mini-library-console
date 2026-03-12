# library-books-002 Create Book

## API Identity

- API ID：`library-books-002`
- Operation：`POST /api/books`
- OpenAPI operationId：`postApiBooks`

## Main Flow

```mermaid
flowchart TD
    A[Client submits title author totalCopies] --> B[Validate required fields and totalCopies]
    B --> C[Create book aggregate]
    C --> D[Initialize availableCopies = totalCopies]
    D --> E[Return code 00000 with created book]
```

## Given / When / Then

- Given 請求包含有效書名、作者與庫存數量
  - When API 建立書籍
  - Then 回傳 `00000` 並回傳新館藏資料

- Given 請求缺少必要欄位或庫存小於 1
  - When API 驗證請求
  - Then 回傳 `A0001`
