/** Mirrors the backend MemberResponse. */
export type Scheme = 'INDIVIDUAL' | 'CORPORATE' | 'SME'
export type MemberStatus = 'ACTIVE' | 'SUSPENDED' | 'LAPSED'

export interface Member {
  id: string
  memberNumber: string
  fullName: string
  scheme: Scheme
  annualBenefitLimit: number
  benefitUsed: number
  remainingBenefit: number
  status: MemberStatus
  createdAt: string
  updatedAt: string
}

export const SCHEMES: Scheme[] = ['INDIVIDUAL', 'CORPORATE', 'SME']
export const MEMBER_STATUSES: MemberStatus[] = ['ACTIVE', 'SUSPENDED', 'LAPSED']
