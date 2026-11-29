import { http } from './http'
import type { PageResponse } from '@/types/api'
import type { Member } from '@/types/member'

export interface MemberQuery {
  page?: number
  size?: number
  sort?: string
  search?: string
  scheme?: string
  status?: string
}

/** Drop empty/undefined params so we never send `?search=` etc. */
function params(q: Record<string, unknown>) {
  return Object.fromEntries(
    Object.entries(q).filter(([, v]) => v !== undefined && v !== null && v !== ''),
  )
}

export async function listMembers(q: MemberQuery = {}): Promise<PageResponse<Member>> {
  const res = await http.get('/members', { params: params(q) })
  return res.data as unknown as PageResponse<Member>
}

export async function getMember(id: string): Promise<Member> {
  const res = await http.get(`/members/${id}`)
  return res.data as unknown as Member
}
