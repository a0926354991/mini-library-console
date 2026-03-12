import type { ApiResponse } from '@/models/library'

export class ApiError extends Error {
  readonly code: string

  constructor(code: string, message: string) {
    super(message)
    this.code = code
  }
}

export async function requestJson<TData>(
  input: RequestInfo,
  init?: RequestInit,
): Promise<ApiResponse<TData>> {
  const response = await fetch(input, {
    ...init,
    headers: {
      'Content-Type': 'application/json',
      ...init?.headers,
    },
  })

  const payload = (await response.json()) as ApiResponse<TData>

  if (payload.code !== '00000') {
    throw new ApiError(payload.code, payload.message)
  }

  return payload
}
