import type {
  ApiResponse,
  GetBooksResponseData,
  PatchBorrowRecordsResponseData,
  PostBooksRequestDTO,
  PostBooksResponseData,
  PostBorrowRecordsRequestDTO,
  PostBorrowRecordsResponseData,
} from '@/models/library'
import { requestJson } from '@/services/apiClient'

const API_BASE_PATH = '/api'

export function getBooks(): Promise<ApiResponse<GetBooksResponseData>> {
  return requestJson<GetBooksResponseData>(`${API_BASE_PATH}/books`)
}

export function createBook(
  requestDTO: PostBooksRequestDTO,
): Promise<ApiResponse<PostBooksResponseData>> {
  return requestJson<PostBooksResponseData>(`${API_BASE_PATH}/books`, {
    method: 'POST',
    body: JSON.stringify(requestDTO),
  })
}

export function borrowBook(
  bookId: string,
  requestDTO: PostBorrowRecordsRequestDTO,
): Promise<ApiResponse<PostBorrowRecordsResponseData>> {
  return requestJson<PostBorrowRecordsResponseData>(
    `${API_BASE_PATH}/books/${bookId}/borrow-records`,
    {
      method: 'POST',
      body: JSON.stringify(requestDTO),
    },
  )
}

export function returnBook(
  recordId: string,
): Promise<ApiResponse<PatchBorrowRecordsResponseData>> {
  return requestJson<PatchBorrowRecordsResponseData>(
    `${API_BASE_PATH}/borrow-records/${recordId}/return`,
    {
      method: 'PATCH',
    },
  )
}
