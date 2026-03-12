export type BusinessCode =
  | '00000'
  | 'A0001'
  | 'A0002'
  | 'A0003'
  | 'A0004'
  | 'B0000'

export interface ApiResponse<TData> {
  code: BusinessCode
  message: string
  data: TData | null
}

export interface BookItem {
  bookId: string
  title: string
  author: string
  totalCopies: number
  availableCopies: number
  status: 'AVAILABLE' | 'BORROWED'
  borrowerName: string | null
  activeBorrowRecordId: string | null
}

export interface BorrowRecordItem {
  recordId: string
  bookId: string
  borrowerName: string
  status: 'BORROWED' | 'RETURNED'
}

export interface GetBooksResponseData {
  books: BookItem[]
}

export interface PostBooksRequestDTO {
  title: string
  author: string
  totalCopies: number
}

export interface PostBooksResponseData {
  book: BookItem
}

export interface PostBorrowRecordsRequestDTO {
  borrowerName: string
}

export interface PostBorrowRecordsResponseData {
  book: BookItem
  borrowRecord: BorrowRecordItem
}

export interface PatchBorrowRecordsResponseData {
  book: BookItem
  borrowRecord: BorrowRecordItem
}
