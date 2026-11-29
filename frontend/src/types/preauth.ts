import type { Scheme } from './member'

/** Mirrors the backend PreAuthResponse (member fields flattened for the table). */
export type PreAuthStatus = 'PENDING' | 'APPROVED' | 'DECLINED' | 'CANCELLED' | 'UTILISED'

export interface PreAuth {
  id: string
  preAuthRef: string
  memberId: string
  memberNumber: string
  memberFullName: string
  memberScheme: Scheme
  memberAnnualBenefitLimit: number
  memberRemainingBenefit: number
  providerName: string
  procedureCode: string
  procedureDescription: string
  diagnosis: string
  requestedAmount: number
  requestDate: string
  status: PreAuthStatus
  approvedAmount: number | null
  declineReason: string | null
  createdAt: string
  updatedAt: string
}

export interface PreAuthPayload {
  memberId: string
  procedureCode: string
  procedureDescription: string
  diagnosis: string
  requestedAmount: number
  requestDate: string
}

export interface ChangeStatusPayload {
  targetStatus: PreAuthStatus
  approvedAmount?: number
  declineReason?: string
}

export const PRE_AUTH_STATUSES: PreAuthStatus[] = [
  'PENDING',
  'APPROVED',
  'DECLINED',
  'CANCELLED',
  'UTILISED',
]

/**
 * Legal lifecycle transitions — mirrors the server state machine so the detail
 * view only offers actions the backend will accept.
 */
export const ALLOWED_TRANSITIONS: Record<PreAuthStatus, PreAuthStatus[]> = {
  PENDING: ['APPROVED', 'DECLINED', 'CANCELLED'],
  APPROVED: ['UTILISED', 'CANCELLED'],
  DECLINED: [],
  CANCELLED: [],
  UTILISED: [],
}
