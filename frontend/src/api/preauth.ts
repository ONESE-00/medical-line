import { http } from './http'
import type { PageResponse } from '@/types/api'
import type { ChangeStatusPayload, PreAuth, PreAuthPayload } from '@/types/preauth'

export interface PreAuthQuery {
  page?: number
  size?: number
  sort?: string
  search?: string
  status?: string
  scheme?: string
}

function params(q: Record<string, unknown>) {
  return Object.fromEntries(
    Object.entries(q).filter(([, v]) => v !== undefined && v !== null && v !== ''),
  )
}

export async function listPreAuths(q: PreAuthQuery = {}): Promise<PageResponse<PreAuth>> {
  const res = await http.get('/pre-authorizations', { params: params(q) })
  return res.data as unknown as PageResponse<PreAuth>
}

export async function getPreAuth(id: string): Promise<PreAuth> {
  const res = await http.get(`/pre-authorizations/${id}`)
  return res.data as unknown as PreAuth
}

export async function createPreAuth(payload: PreAuthPayload): Promise<PreAuth> {
  const res = await http.post('/pre-authorizations', payload)
  return res.data as unknown as PreAuth
}

export async function updatePreAuth(id: string, payload: PreAuthPayload): Promise<PreAuth> {
  const res = await http.put(`/pre-authorizations/${id}`, payload)
  return res.data as unknown as PreAuth
}

export async function changePreAuthStatus(
  id: string,
  payload: ChangeStatusPayload,
): Promise<PreAuth> {
  const res = await http.patch(`/pre-authorizations/${id}/status`, payload)
  return res.data as unknown as PreAuth
}
