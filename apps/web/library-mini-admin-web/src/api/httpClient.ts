import type { ApiResponse } from './types'

export async function requestApi<T>(path: string, init?: RequestInit): Promise<ApiResponse<T>> {
  try {
    const response = await fetch(path, {
      ...init,
      headers: {
        'Content-Type': 'application/json',
        ...init?.headers,
      },
    })

    const body = (await response.json()) as ApiResponse<T>
    if (!body?.code) {
      return {
        code: 'B0000',
        message: 'Invalid API response payload',
        data: null,
      }
    }

    return body
  } catch {
    return {
      code: 'B0000',
      message: 'Network or server connection error',
      data: null,
    }
  }
}
