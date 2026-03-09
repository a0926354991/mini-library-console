# loans 資料表設計（SD）

## 1. Table Purpose

- 儲存借閱交易紀錄。
- 支援借出建立紀錄、歸還更新狀態、借閱清單查詢。

## 2. DDL Draft (SQLite)

```sql
CREATE TABLE loans (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  book_id INTEGER NOT NULL,
  borrower_name TEXT NOT NULL,
  loan_status TEXT NOT NULL,
  borrowed_at TEXT NOT NULL,
  returned_at TEXT,
  created_at TEXT NOT NULL,
  updated_at TEXT NOT NULL,
  CHECK (length(trim(borrower_name)) BETWEEN 1 AND 60),
  CHECK (loan_status IN ('BORROWED', 'RETURNED')),
  FOREIGN KEY (book_id) REFERENCES books(id)
);
```

## 3. Columns and Constraints

| Column | Type | Null | Constraint | Notes |
| --- | --- | --- | --- | --- |
| id | INTEGER | NO | PK, AUTOINCREMENT | 借閱識別碼 |
| book_id | INTEGER | NO | FK -> books.id | 對應書籍 |
| borrower_name | TEXT | NO | length 1~60 | 借閱人 |
| loan_status | TEXT | NO | BORROWED/RETURNED | 借閱狀態 |
| borrowed_at | TEXT | NO | ISO-8601 datetime | 借出時間 |
| returned_at | TEXT | YES | ISO-8601 datetime | 歸還時間 |
| created_at | TEXT | NO | ISO-8601 datetime | 建立時間 |
| updated_at | TEXT | NO | ISO-8601 datetime | 更新時間 |

## 4. Index Strategy

```sql
CREATE INDEX idx_loans_book_id ON loans(book_id);
CREATE INDEX idx_loans_status ON loans(loan_status);
CREATE INDEX idx_loans_borrowed_at ON loans(borrowed_at DESC);
CREATE INDEX idx_loans_borrower_name ON loans(borrower_name);
```

- `idx_loans_book_id`：支援依書籍查詢借閱歷史。
- `idx_loans_status`：支援借閱中/已歸還篩選。
- `idx_loans_borrowed_at`：支援近期借閱排序。
- `idx_loans_borrower_name`：支援借閱人查詢（若後續需要）。

## 5. Domain Rules (Given/When/Then)

- Given 書籍可借庫存大於 0
- When 建立借閱紀錄
- Then 新增 `loan_status = BORROWED`，且 `returned_at` 必須為 `NULL`

- Given 歸還請求帶入有效 `loanId`
- When 更新借閱紀錄
- Then `loan_status` 必須由 `BORROWED` 轉為 `RETURNED` 並填入 `returned_at`

- Given 借閱紀錄不存在或已歸還
- When 執行歸還
- Then 回傳業務錯誤 `A0003`，資料不得變更

## 6. Transaction Boundary Notes

- `POST /api/loans` 與 `PATCH /api/loans/{loanId}/return` 皆需交易封裝：
  - `loans` 寫入/更新
  - `books.available_quantity` 與 `books.status` 同步更新
- 交易失敗時，`loans` 與 `books` 不得部分成功。
