<script setup lang="ts" generic="T extends Record<string, any>">
import { computed, ref, watch } from 'vue'
import {
  ChevronUp,
  ChevronDown,
  ChevronsUpDown,
  ChevronLeft,
  ChevronRight,
  Search,
  RefreshCw,
  Download,
} from 'lucide-vue-next'
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table'
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select'
import { Input } from '@/components/ui/input'
import { Button } from '@/components/ui/button'
import { Badge } from '@/components/ui/badge'
import { Skeleton } from '@/components/ui/skeleton'
import type { BadgeVariant, DataTableColumn, DataTableFilter } from './types'

const ALL = '__all__'

const props = withDefaults(
  defineProps<{
    columns: DataTableColumn<T>[]
    rows: T[]
    loading?: boolean
    page?: number
    size?: number
    totalElements?: number
    totalPages?: number
    search?: string
    sort?: string
    filterConfig?: DataTableFilter[]
    /** Optional controlled state — when provided, overrides internal state on change. */
    filters?: Record<string, string>
    selectedKeys?: (string | number)[]
    rowKey?: keyof T | ((row: T) => string | number)
    // Optional, boolean-toggled features:
    selectable?: boolean
    showRowActions?: boolean
    showIndex?: boolean
    striped?: boolean
    stickyHeader?: boolean
    exportable?: boolean
    refreshable?: boolean
    dense?: boolean
    emptyText?: string
    pageSizeOptions?: number[]
  }>(),
  {
    loading: false,
    page: 0,
    size: 10,
    totalElements: 0,
    totalPages: 0,
    search: '',
    sort: '',
    filterConfig: () => [],
    striped: true,
    emptyText: 'No records found.',
    pageSizeOptions: () => [5, 10, 20, 50],
  },
)

const emit = defineEmits<{
  'update:search': [value: string]
  'update:page': [value: number]
  'update:size': [value: number]
  'update:sort': [value: string]
  'update:filters': [value: Record<string, string>]
  'update:selected': [rows: T[]]
  refresh: []
  export: []
}>()

/* ---- search (debounced) ---- */
const searchLocal = ref(props.search)
watch(
  () => props.search,
  (v) => (searchLocal.value = v),
)
let searchTimer: number | undefined
watch(searchLocal, (v) => {
  window.clearTimeout(searchTimer)
  searchTimer = window.setTimeout(() => emit('update:search', v), 300)
})

/* ---- sorting ---- */
const sortField = computed(() => props.sort.split(',')[0] ?? '')
const sortDir = computed(() => props.sort.split(',')[1] ?? '')
function toggleSort(col: DataTableColumn<T>) {
  if (!col.sortable) return
  const nextDir = sortField.value === col.key && sortDir.value === 'asc' ? 'desc' : 'asc'
  emit('update:sort', `${col.key},${nextDir}`)
}

/* ---- filters ---- */
const filterState = ref<Record<string, string>>({ ...(props.filters ?? {}) })
// Stay in sync when a parent controls/resets filters externally.
watch(
  () => props.filters,
  (v) => {
    if (v) filterState.value = { ...v }
  },
)
function onFilterChange(key: string, value: string) {
  const next = { ...filterState.value }
  if (value === ALL) delete next[key]
  else next[key] = value
  filterState.value = next
  emit('update:filters', next)
}

/* ---- selection ---- */
const selected = ref<Set<string | number>>(new Set(props.selectedKeys ?? []))
// Stay in sync when a parent controls/resets selection externally.
watch(
  () => props.selectedKeys,
  (v) => {
    if (v) selected.value = new Set(v)
  },
)
function keyOf(row: T, index: number): string | number {
  if (typeof props.rowKey === 'function') return props.rowKey(row)
  if (props.rowKey) return row[props.rowKey] as string | number
  return (row.id as string | number) ?? index
}
function toggleRow(row: T, index: number) {
  const k = keyOf(row, index)
  const next = new Set(selected.value)
  next.has(k) ? next.delete(k) : next.add(k)
  selected.value = next
  emitSelected()
}
const allChecked = computed(
  () => props.rows.length > 0 && props.rows.every((r, i) => selected.value.has(keyOf(r, i))),
)
function toggleAll() {
  const next = new Set(selected.value)
  if (allChecked.value) props.rows.forEach((r, i) => next.delete(keyOf(r, i)))
  else props.rows.forEach((r, i) => next.add(keyOf(r, i)))
  selected.value = next
  emitSelected()
}
function emitSelected() {
  emit(
    'update:selected',
    props.rows.filter((r, i) => selected.value.has(keyOf(r, i))),
  )
}

/* ---- pagination ---- */
const sizeStr = computed({
  get: () => String(props.size),
  set: (v) => emit('update:size', Number(v)),
})
const rangeStart = computed(() =>
  props.totalElements === 0 ? 0 : props.page * props.size + 1,
)
const rangeEnd = computed(() => Math.min((props.page + 1) * props.size, props.totalElements))
function goPrev() {
  if (props.page > 0) emit('update:page', props.page - 1)
}
function goNext() {
  if (props.page + 1 < props.totalPages) emit('update:page', props.page + 1)
}

/* ---- cell formatting ---- */
const currency = new Intl.NumberFormat('en-KE', { style: 'currency', currency: 'KES' })
function cellText(col: DataTableColumn<T>, row: T): string {
  const value = row[col.key]
  if (col.formatter) return col.formatter(value, row)
  if (value === null || value === undefined) return '—'
  switch (col.type) {
    case 'date':
      return new Date(value as string).toLocaleDateString()
    case 'datetime':
      return new Date(value as string).toLocaleString()
    case 'currency':
      return currency.format(Number(value))
    case 'boolean':
      return value ? 'Yes' : 'No'
    default:
      return String(value)
  }
}
function badgeVariant(col: DataTableColumn<T>, row: T): BadgeVariant {
  return col.badgeVariant ? col.badgeVariant(row[col.key], row) : 'secondary'
}

const colSpan = computed(
  () =>
    props.columns.length +
    (props.showIndex ? 1 : 0) +
    (props.selectable ? 1 : 0) +
    (props.showRowActions ? 1 : 0),
)
const alignClass = (a?: string) =>
  a === 'right' ? 'text-right' : a === 'center' ? 'text-center' : 'text-left'
const cellPad = computed(() => (props.dense ? 'py-1.5' : 'py-2.5'))
</script>

<template>
  <div class="w-full space-y-3">
    <!-- Toolbar: search + filters + actions -->
    <div class="flex flex-wrap items-center gap-2">
      <div class="relative w-full sm:w-64">
        <Search class="absolute left-2.5 top-2.5 size-4 text-muted-foreground" />
        <Input v-model="searchLocal" placeholder="Search…" class="pl-8" />
      </div>

      <div
        v-for="f in filterConfig"
        :key="f.key"
        class="w-full sm:w-44"
      >
        <Select :model-value="filterState[f.key] ?? ALL" @update:model-value="(v) => onFilterChange(f.key, String(v))">
          <SelectTrigger class="w-full">
            <SelectValue :placeholder="f.label" />
          </SelectTrigger>
          <SelectContent>
            <SelectItem :value="ALL">All {{ f.label }}</SelectItem>
            <SelectItem v-for="o in f.options" :key="o.value" :value="o.value">
              {{ o.label }}
            </SelectItem>
          </SelectContent>
        </Select>
      </div>

      <div class="ml-auto flex items-center gap-2">
        <Button v-if="refreshable" variant="outline" size="sm" @click="emit('refresh')">
          <RefreshCw class="size-4" /> Refresh
        </Button>
        <Button v-if="exportable" variant="outline" size="sm" @click="emit('export')">
          <Download class="size-4" /> Export
        </Button>
      </div>
    </div>

    <!-- Table -->
    <div class="rounded-lg border overflow-x-auto">
      <Table>
        <TableHeader :class="stickyHeader ? 'sticky top-0 z-10 bg-background' : ''">
          <TableRow>
            <TableHead v-if="selectable" class="w-10">
              <input type="checkbox" :checked="allChecked" @change="toggleAll" />
            </TableHead>
            <TableHead v-if="showIndex" class="w-12 text-muted-foreground">#</TableHead>
            <TableHead
              v-for="col in columns"
              :key="col.key"
              :style="col.width ? { width: col.width } : undefined"
              :class="[alignClass(col.align), col.sortable ? 'cursor-pointer select-none' : '']"
              @click="toggleSort(col)"
            >
              <span class="inline-flex items-center gap-1">
                {{ col.header }}
                <template v-if="col.sortable">
                  <ChevronUp v-if="sortField === col.key && sortDir === 'asc'" class="size-3.5" />
                  <ChevronDown v-else-if="sortField === col.key && sortDir === 'desc'" class="size-3.5" />
                  <ChevronsUpDown v-else class="size-3.5 text-muted-foreground" />
                </template>
              </span>
            </TableHead>
            <TableHead v-if="showRowActions" class="w-24 text-right">Actions</TableHead>
          </TableRow>
        </TableHeader>

        <TableBody>
          <!-- Loading skeletons -->
          <template v-if="loading">
            <TableRow v-for="n in Math.min(size, 8)" :key="'sk' + n">
              <TableCell v-for="c in colSpan" :key="c" :class="cellPad">
                <Skeleton class="h-4 w-full" />
              </TableCell>
            </TableRow>
          </template>

          <!-- Empty -->
          <TableRow v-else-if="rows.length === 0">
            <TableCell :colspan="colSpan" class="h-24 text-center text-muted-foreground">
              {{ emptyText }}
            </TableCell>
          </TableRow>

          <!-- Rows -->
          <template v-else>
            <TableRow
              v-for="(row, i) in rows"
              :key="keyOf(row, i)"
              :class="striped && i % 2 ? 'bg-muted/30' : ''"
            >
              <TableCell v-if="selectable" :class="cellPad">
                <input
                  type="checkbox"
                  :checked="selected.has(keyOf(row, i))"
                  @change="toggleRow(row, i)"
                />
              </TableCell>
              <TableCell v-if="showIndex" :class="[cellPad, 'text-muted-foreground']">
                {{ page * size + i + 1 }}
              </TableCell>
              <TableCell
                v-for="col in columns"
                :key="col.key"
                :class="[alignClass(col.align), cellPad]"
              >
                <slot :name="'cell-' + col.key" :row="row" :value="row[col.key]">
                  <Badge v-if="col.type === 'badge'" :variant="badgeVariant(col, row)">
                    {{ cellText(col, row) }}
                  </Badge>
                  <span v-else>{{ cellText(col, row) }}</span>
                </slot>
              </TableCell>
              <TableCell v-if="showRowActions" :class="[cellPad, 'text-right']">
                <slot name="actions" :row="row" />
              </TableCell>
            </TableRow>
          </template>
        </TableBody>
      </Table>
    </div>

    <!-- Footer: range + page size + pager -->
    <div class="flex flex-wrap items-center justify-between gap-3 text-sm text-muted-foreground">
      <div>{{ rangeStart }}–{{ rangeEnd }} of {{ totalElements }}</div>

      <div class="flex items-center gap-4">
        <div class="flex items-center gap-2">
          <span>Rows per page</span>
          <Select v-model="sizeStr">
            <SelectTrigger class="h-8 w-[4.5rem]">
              <SelectValue />
            </SelectTrigger>
            <SelectContent>
              <SelectItem v-for="opt in pageSizeOptions" :key="opt" :value="String(opt)">
                {{ opt }}
              </SelectItem>
            </SelectContent>
          </Select>
        </div>

        <div class="flex items-center gap-2">
          <span>Page {{ totalPages === 0 ? 0 : page + 1 }} of {{ totalPages }}</span>
          <Button variant="outline" size="icon-sm" :disabled="page <= 0" @click="goPrev">
            <ChevronLeft class="size-4" />
          </Button>
          <Button
            variant="outline"
            size="icon-sm"
            :disabled="page + 1 >= totalPages"
            @click="goNext"
          >
            <ChevronRight class="size-4" />
          </Button>
        </div>
      </div>
    </div>
  </div>
</template>
