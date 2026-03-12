# books

## Table Purpose

保存書籍主檔與庫存資訊，提供館藏列表與借閱可用量計算來源。

## DDL Draft

```sql
CREATE TABLE books (
  book_id VARCHAR(64) PRIMARY KEY,
  title VARCHAR(255) NOT NULL,
  author VARCHAR(255) NOT NULL,
  total_copies INTEGER NOT NULL,
  available_copies INTEGER NOT NULL,
  created_at TIMESTAMP NOT NULL,
  updated_at TIMESTAMP NOT NULL
);
```

## Columns

| Column | Type | Nullable | 說明 |
| --- | --- | --- | --- |
| book_id | VARCHAR(64) | N | 書籍主鍵 |
| title | VARCHAR(255) | N | 書名 |
| author | VARCHAR(255) | N | 作者 |
| total_copies | INTEGER | N | 總庫存 |
| available_copies | INTEGER | N | 目前可借庫存 |
| created_at | TIMESTAMP | N | 建立時間 |
| updated_at | TIMESTAMP | N | 更新時間 |

## Indexes

- `PRIMARY KEY (book_id)`
- `INDEX idx_books_title (title)`

## Constraints

- `total_copies >= 1`
- `available_copies >= 0`
- `available_copies <= total_copies`

## Domain Rules (Given/When/Then)

- Given 管理員建立新書
  - When `books` 寫入新資料
  - Then `total_copies` 與 `available_copies` 必須相同

- Given 書籍被借出
  - When 建立借閱紀錄成功
  - Then `available_copies` 減 1 且不可小於 0

- Given 書籍被歸還
  - When 歸還借閱紀錄成功
  - Then `available_copies` 加 1 且不可大於 `total_copies`

## Transaction Boundary Notes

- 借出與歸還需與 `borrow_records` 的狀態變更在同一交易邊界內完成。
- MVP 記憶體版仍需由 service 層維持原子更新。
