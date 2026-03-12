# library-borrow-records-002 Return Book

## API Identity

- API ID：`library-borrow-records-002`
- Operation：`PATCH /api/borrow-records/{recordId}/return`
- OpenAPI operationId：`patchApiBorrowRecordsRecordIdReturn`

## Main Flow

```mermaid
flowchart TD
    A[Client requests return by recordId] --> B[Load borrow record]
    B --> C{Record exists and status BORROWED?}
    C -->|No| D[Return A0004]
    C -->|Yes| E[Mark record as RETURNED]
    E --> F[Increase availableCopies]
    F --> G[Return code 00000 with updated book and record]
```

## Given / When / Then

- Given 指定借閱紀錄存在且尚未歸還
  - When 管理員執行歸還
  - Then API 回傳 `00000`，將借閱紀錄更新為已歸還並恢復可借庫存

- Given 指定借閱紀錄不存在或已歸還
  - When API 驗證歸還條件
  - Then 回傳 `A0004`
