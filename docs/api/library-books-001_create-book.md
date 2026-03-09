# library-books-001 新增書籍 API Flow

- API ID：`library-books-001`
- Path：`POST /api/books`
- Operation：`postApiBooks`
- 參考合約：`docs/openapi.yaml#/paths/~1api~1books/post`

## 主流程

1. 接收書名、作者、總庫存。
2. 驗證欄位長度與庫存下限。
3. 建立書籍資料，初始化可借庫存與狀態。
4. 回傳業務碼與建立結果。

## Given/When/Then

- Given 使用者輸入合法 `title`、`author`、`totalQuantity`
- When 呼叫 `POST /api/books`
- Then 回傳 `00000` 並包含新書資料

- Given 請求欄位缺漏或長度/格式不符
- When 呼叫 `POST /api/books`
- Then 回傳 `A0002`，且不建立資料

## Mermaid

```mermaid
flowchart TD
  A[Receive request] --> B{Validate fields}
  B -- invalid --> C[Return code A0002]
  B -- valid --> D[Insert book record]
  D --> E[Return code 00000 with book data]
```

## 備註

- 錯誤回應以業務碼為主，不得僅依賴 HTTP status。
