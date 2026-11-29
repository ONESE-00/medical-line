export type ColumnType =
  | 'text'
  | 'number'
  | 'date'
  | 'datetime'
  | 'currency'
  | 'badge'
  | 'boolean'
  | 'actions'

export type BadgeVariant = 'default' | 'secondary' | 'destructive' | 'outline'

export interface DataTableColumn<T = Record<string, unknown>> {
  /** Property key on the row (dot paths not supported — keep rows flat). */
  key: string
  header: string
  type?: ColumnType
  sortable?: boolean
  align?: 'left' | 'center' | 'right'
  /** CSS width, e.g. '8rem'. */
  width?: string
  /** Custom cell text; overrides type-based formatting. */
  formatter?: (value: unknown, row: T) => string
  /** Badge colour per value (used when type === 'badge'). */
  badgeVariant?: (value: unknown, row: T) => BadgeVariant
}

export interface DataTableFilter {
  key: string
  label: string
  options: { label: string; value: string }[]
}
