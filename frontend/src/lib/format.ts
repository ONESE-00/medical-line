const kes = new Intl.NumberFormat('en-KE', {
  style: 'currency',
  currency: 'KES',
  maximumFractionDigits: 0,
})

/** Format a KES amount, e.g. 300000 -> "KES 300,000". */
export function formatKES(value: number | null | undefined): string {
  if (value === null || value === undefined) return '—'
  return kes.format(Number(value))
}

/** Format an ISO date (yyyy-MM-dd) as a localized date. */
export function formatDate(value: string | null | undefined): string {
  if (!value) return '—'
  return new Date(value).toLocaleDateString('en-GB', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
  })
}
