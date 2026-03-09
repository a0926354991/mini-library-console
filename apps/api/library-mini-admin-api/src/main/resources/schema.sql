CREATE TABLE IF NOT EXISTS books (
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

CREATE TABLE IF NOT EXISTS loans (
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

CREATE INDEX IF NOT EXISTS idx_books_title ON books(title);
CREATE INDEX IF NOT EXISTS idx_books_status ON books(status);
CREATE INDEX IF NOT EXISTS idx_books_updated_at ON books(updated_at DESC);
CREATE INDEX IF NOT EXISTS idx_loans_book_id ON loans(book_id);
CREATE INDEX IF NOT EXISTS idx_loans_status ON loans(loan_status);
CREATE INDEX IF NOT EXISTS idx_loans_borrowed_at ON loans(borrowed_at DESC);
CREATE INDEX IF NOT EXISTS idx_loans_borrower_name ON loans(borrower_name);
