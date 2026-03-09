export interface ApiResponse<T> {
  code: string
  message: string
  data: T | null
}

export interface PostBooksRequestDTO {
  title: string
  author: string
  totalQuantity: number
}

export interface PostBooksDataDTO {
  bookId: number
  title: string
  author: string
  totalQuantity: number
  availableQuantity: number
  status: 'AVAILABLE' | 'BORROWED_OUT'
  createdAt: string
}

export interface GetBooksRequestDTO {
  keyword?: string
  page?: number
  pageSize?: number
}

export interface GetBooksItemDTO {
  bookId: number
  title: string
  author: string
  totalQuantity: number
  availableQuantity: number
  status: 'AVAILABLE' | 'BORROWED_OUT'
  createdAt: string
  updatedAt: string
}

export interface GetBooksListDataDTO {
  items: GetBooksItemDTO[]
  page: number
  pageSize: number
  totalItems: number
  totalPages: number
}

export interface PostLoansRequestDTO {
  bookId: number
  borrowerName: string
}

export interface PostLoansDataDTO {
  loanId: number
  bookId: number
  borrowerName: string
  loanStatus: 'BORROWED' | 'RETURNED'
  borrowedAt: string
}

export interface GetLoansRequestDTO {
  loanStatus?: 'BORROWED' | 'RETURNED'
  page?: number
  pageSize?: number
}

export interface GetLoansItemDTO {
  loanId: number
  bookId: number
  bookTitle: string
  borrowerName: string
  loanStatus: 'BORROWED' | 'RETURNED'
  borrowedAt: string
  returnedAt: string | null
}

export interface GetLoansListDataDTO {
  items: GetLoansItemDTO[]
  page: number
  pageSize: number
  totalItems: number
  totalPages: number
}

export interface PatchLoansDataDTO {
  loanId: number
  loanStatus: 'BORROWED' | 'RETURNED'
  returnedAt: string
}
