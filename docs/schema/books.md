# books 資料表設計（SD）

## 1. Table Purpose

- 儲存圖書櫃書籍主檔。
- 支援新增書籍、顯示可借狀態、借出/歸還庫存調整。

## 2. DDL Draft (SQLite)

```sql
CREATE TABLE books (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  title TEXT NOT NULL,
  author TEXT NOT NULL,
  total_quantity INTEGER NOT NULL,
  available_quantity INTEGER NOT NULL,
  status TEXT NOT NULL,
  created_at TEXT NOT NULL,
  updated_at TEXT NOT NULL,
  CHECK (length(trim(title)) BETWEEN 1 AND 200),
  CHECK (length(trim(author)) BETWEEN 1 AND 120),
  CHECK (total_quantity >= 1),
  CHECK (available_quantity >= 0),
  CHECK (available_quantity <= total_quantity),
  CHECK (status IN ('AVAILABLE', 'BORROWED_OUT'))
);
```

## 3. Columns and Constraints

| Column | Type | Null | Constraint | Notes |
| --- | --- | --- | --- | --- |
| id | INTEGER | NO | PK, AUTOINCREMENT | 書籍識別碼 |
| title | TEXT | NO | length 1~200 | 書名 |
| author | TEXT | NO | length 1~120 | 作者 |
| total_quantity | INTEGER | NO | >= 1 | 總庫存 |
| available_quantity | INTEGER | NO | 0 ~ total_quantity | 可借庫存 |
| status | TEXT | NO | AVAILABLE/BORROWED_OUT | 顯示狀態 |
| created_at | TEXT | NO | ISO-8601 datetime | 建立時間 |
| updated_at | TEXT | NO | ISO-8601 datetime | 更新時間 |

## 4. Index Strategy

```sql
CREATE INDEX idx_books_title ON books(title);
CREATE INDEX idx_books_status ON books(status);
CREATE INDEX idx_books_updated_at ON books(updated_at DESC);
```

- `idx_books_title`：支援書名關鍵字查詢。
- `idx_books_status`：支援前端依狀態篩選（若後續需要）。
- `idx_books_updated_at`：支援最近更新排序。

## 5. Domain Rules (Given/When/Then)

- Given 新增書籍請求通過欄位驗證
- When 寫入 `books`
- Then 必須同時設定 `total_quantity = available_quantity` 並初始化 `status = AVAILABLE`

- Given 借出流程成功
- When 更新 `available_quantity`
- Then 若 `available_quantity = 0` 則 `status = BORROWED_OUT`，否則維持 `AVAILABLE`

- Given 歸還流程成功
- When 更新 `available_quantity`
- Then `available_quantity` 必須 +1 且 `status = AVAILABLE`

## 6. Transaction Boundary Notes

- 借出/歸還不得只更新單一欄位，必須在同一交易中完成：
  - 書籍庫存與狀態更新
  - 借閱資料表（`loans`）狀態更新或新增
- 若任一步驟失敗，整筆交易回滾，避免庫存與借閱紀錄不一致。
