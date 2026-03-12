# library-borrow-records-001 Borrow Book

## API Identity

- API ID：`library-borrow-records-001`
- Operation：`POST /api/books/{bookId}/borrow-records`
- OpenAPI operationId：`postApiBooksBookIdBorrowRecords`

## Main Flow

```mermaid
flowchart TD
    A[Client submits borrowerName] --> B[Load book by bookId]
    B --> C{Book exists and availableCopies > 0?}
    C -->|No| D[Return A0002 or A0003]
    C -->|Yes| E[Create BORROWED record]
    E --> F[Decrease availableCopies]
    F --> G[Return code 00000 with updated book and record]
```

## Given / When / Then

- Given 指定書籍存在且可借庫存大於 0
  - When 管理員送出借閱人姓名
  - Then API 回傳 `00000`，建立未歸還借閱紀錄並扣減可借庫存

- Given 指定書籍不存在
  - When API 查找書籍
  - Then 回傳 `A0003`

- Given 指定書籍可借庫存為 0
  - When API 驗證借出條件
  - Then 回傳 `A0002`
