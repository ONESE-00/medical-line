/** Mirrors the backend com.apa.backend.common.response.ApiResponse<T>. */
export interface ApiResponse<T> {
  success: boolean
  message: string
  data?: T
  errors?: string[]
  timestamp: string
}

/** Mirrors the backend PageResponse<T> (carried inside ApiResponse.data). */
export interface PageResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
  first: boolean
  last: boolean
  sort: string
}

/** Standard query params every list endpoint accepts. */
export interface PageQuery {
  page?: number
  size?: number
  sort?: string
  search?: string
  [filterKey: string]: string | number | undefined
}
