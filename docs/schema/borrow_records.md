# borrow_records

## Table Purpose

保存每次借閱與歸還狀態，提供目前未歸還紀錄與借閱人資訊。

## DDL Draft

```sql
CREATE TABLE borrow_records (
  record_id VARCHAR(64) PRIMARY KEY,
  book_id VARCHAR(64) NOT NULL,
  borrower_name VARCHAR(255) NOT NULL,
  status VARCHAR(32) NOT NULL,
  borrowed_at TIMESTAMP NOT NULL,
  returned_at TIMESTAMP NULL
);
```

## Columns

| Column | Type | Nullable | 說明 |
| --- | --- | --- | --- |
| record_id | VARCHAR(64) | N | 借閱紀錄主鍵 |
| book_id | VARCHAR(64) | N | 對應書籍 ID |
| borrower_name | VARCHAR(255) | N | 借閱人姓名 |
| status | VARCHAR(32) | N | `BORROWED` 或 `RETURNED` |
| borrowed_at | TIMESTAMP | N | 借出時間 |
| returned_at | TIMESTAMP | Y | 歸還時間 |

## Indexes

- `PRIMARY KEY (record_id)`
- `INDEX idx_borrow_records_book_status (book_id, status)`

## Constraints

- `status IN ('BORROWED', 'RETURNED')`
- `returned_at` 僅在 `status='RETURNED'` 時可為非空

## Domain Rules (Given/When/Then)

- Given 書籍可借
  - When 管理員借出書籍
  - Then 系統必須建立一筆 `BORROWED` 狀態借閱紀錄

- Given 借閱紀錄尚未歸還
  - When 管理員執行歸還
  - Then 系統必須將紀錄更新為 `RETURNED` 並寫入 `returned_at`

- Given 借閱紀錄已為 `RETURNED`
  - When 再次請求歸還
  - Then 系統需拒絕操作並回傳 `A0004`

## Transaction Boundary Notes

- 建立借閱紀錄時需同步扣減 `books.available_copies`。
- 歸還借閱紀錄時需同步恢復 `books.available_copies`。
