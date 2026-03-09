# library-loans-001 借出書籍 API Flow

- API ID：`library-loans-001`
- Path：`POST /api/loans`
- Operation：`postApiLoans`
- 參考合約：`docs/openapi.yaml#/paths/~1api~1loans/post`

## 主流程

1. 接收 `bookId` 與 `borrowerName`。
2. 驗證請求資料。
3. 在交易中檢查書籍可借庫存。
4. 建立借閱紀錄並扣減書籍可借庫存。
5. 回傳借閱結果。

## Given/When/Then

- Given `bookId` 存在且可借庫存 > 0，`borrowerName` 合法
- When 呼叫 `POST /api/loans`
- Then 回傳 `00000`，建立借閱紀錄並扣減庫存

- Given 可借庫存為 0
- When 呼叫 `POST /api/loans`
- Then 回傳 `A0001`，不得建立借閱紀錄

- Given 欄位驗證失敗
- When 呼叫 `POST /api/loans`
- Then 回傳 `A0002`

## Mermaid

```mermaid
flowchart TD
  A[Receive request] --> B{Validate request}
  B -- invalid --> C[Return code A0002]
  B -- valid --> D[Begin transaction]
  D --> E{availableQuantity > 0 ?}
  E -- no --> F[Rollback and return A0001]
  E -- yes --> G[Insert loan and decrement stock]
  G --> H[Commit transaction]
  H --> I[Return code 00000]
```
