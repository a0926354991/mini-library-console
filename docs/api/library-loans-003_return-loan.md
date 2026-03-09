# library-loans-003 歸還書籍 API Flow

- API ID：`library-loans-003`
- Path：`PATCH /api/loans/{loanId}/return`
- Operation：`patchApiLoansByLoanIdReturn`
- 參考合約：`docs/openapi.yaml#/paths/~1api~1loans~1{loanId}~1return/patch`

## 主流程

1. 接收 `loanId`。
2. 在交易中查詢借閱紀錄狀態。
3. 若為借閱中，更新借閱狀態為已歸還並回補書籍庫存。
4. 回傳歸還結果。

## Given/When/Then

- Given `loanId` 對應借閱紀錄且狀態為 `BORROWED`
- When 呼叫 `PATCH /api/loans/{loanId}/return`
- Then 回傳 `00000`，借閱狀態改為 `RETURNED` 並回補庫存

- Given 借閱紀錄不存在或狀態不是 `BORROWED`
- When 呼叫 `PATCH /api/loans/{loanId}/return`
- Then 回傳 `A0003`，資料不得變更

## Mermaid

```mermaid
flowchart TD
  A[Receive return request] --> B[Begin transaction]
  B --> C{Loan exists and status BORROWED?}
  C -- no --> D[Rollback and return A0003]
  C -- yes --> E[Update loan RETURNED and increment stock]
  E --> F[Commit transaction]
  F --> G[Return code 00000]
```
