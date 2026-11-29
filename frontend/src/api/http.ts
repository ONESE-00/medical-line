import axios, { AxiosError } from 'axios'
import type { ApiResponse } from '@/types/api'

/**
 * Single axios instance. baseURL points at the backend's /api/v1 root.
 * Override with VITE_API_BASE_URL in a .env file if the backend moves.
 */
export const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080/api/v1',
  headers: { 'Content-Type': 'application/json' },
})

/** A normalized error the UI can always rely on. */
export interface NormalizedError {
  message: string
  errors: string[]
  status?: number
}

export function toNormalizedError(err: unknown): NormalizedError {
  if (axios.isAxiosError(err)) {
    const axiosErr = err as AxiosError<ApiResponse<unknown>>
    const body = axiosErr.response?.data
    return {
      message: body?.message ?? axiosErr.message ?? 'Request failed',
      errors: body?.errors ?? [],
      status: axiosErr.response?.status,
    }
  }
  return { message: 'Unexpected error', errors: [] }
}

/**
 * Response interceptor: unwrap the ApiResponse envelope so callers get `data`
 * directly, while leaving the enveloped error body intact for toNormalizedError.
 */
http.interceptors.response.use(
  (response) => {
    const body = response.data as ApiResponse<unknown>
    if (body && typeof body === 'object' && 'success' in body) {
      response.data = body.data
    }
    return response
  },
  (error) => Promise.reject(error),
)
