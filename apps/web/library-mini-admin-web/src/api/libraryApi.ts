import { requestApi } from './httpClient'
import type {
  ApiResponse,
  GetBooksListDataDTO,
  GetBooksRequestDTO,
  GetLoansListDataDTO,
  GetLoansRequestDTO,
  PatchLoansDataDTO,
  PostBooksDataDTO,
  PostBooksRequestDTO,
  PostLoansDataDTO,
  PostLoansRequestDTO,
} from './types'

function toQueryString(queryObject: object): string {
  const searchParams = new URLSearchParams()
  Object.entries(queryObject as Record<string, unknown>).forEach(([key, value]) => {
    if (value !== undefined && value !== '') {
      searchParams.set(key, String(value))
    }
  })
  const queryString = searchParams.toString()
  return queryString ? `?${queryString}` : ''
}

export function postBooks(requestBody: PostBooksRequestDTO): Promise<ApiResponse<PostBooksDataDTO>> {
  return requestApi<PostBooksDataDTO>('/api/books', {
    method: 'POST',
    body: JSON.stringify(requestBody),
  })
}

export function getBooks(queryObject: GetBooksRequestDTO): Promise<ApiResponse<GetBooksListDataDTO>> {
  return requestApi<GetBooksListDataDTO>(`/api/books${toQueryString(queryObject)}`)
}

export function postLoans(requestBody: PostLoansRequestDTO): Promise<ApiResponse<PostLoansDataDTO>> {
  return requestApi<PostLoansDataDTO>('/api/loans', {
    method: 'POST',
    body: JSON.stringify(requestBody),
  })
}

export function getLoans(queryObject: GetLoansRequestDTO): Promise<ApiResponse<GetLoansListDataDTO>> {
  return requestApi<GetLoansListDataDTO>(`/api/loans${toQueryString(queryObject)}`)
}

export function patchLoansReturn(loanId: number): Promise<ApiResponse<PatchLoansDataDTO>> {
  return requestApi<PatchLoansDataDTO>(`/api/loans/${loanId}/return`, {
    method: 'PATCH',
    body: JSON.stringify({}),
  })
}
