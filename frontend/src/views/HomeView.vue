<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Button } from '@/components/ui/button'
import DataTable from '@/components/data-table/DataTable.vue'
import type { DataTableColumn, DataTableFilter } from '@/components/data-table/types'
import { http, toNormalizedError } from '@/api/http'
import { useToast } from '@/stores/toast'

const toast = useToast()

/* ---- backend connectivity check (/api/v1/ping) ---- */
const backendOk = ref<boolean | null>(null)
const backendMsg = ref('Checking…')
onMounted(async () => {
  try {
    const { data } = await http.get<{ status: string }>('/ping')
    backendOk.value = true
    backendMsg.value = `Connected · status=${data.status}`
  } catch (e) {
    backendOk.value = false
    backendMsg.value = toNormalizedError(e).message
  }
})

/* ---- sample data (domain-agnostic demo for the reusable DataTable) ---- */
type Status = 'ACTIVE' | 'PENDING' | 'LAPSED'
interface Policy {
  id: number
  ref: string
  holder: string
  type: string
  premium: number
  status: Status
  createdAt: string
}
const TYPES = ['Motor', 'Medical', 'Life', 'Travel', 'Property']
const STATUSES: Status[] = ['ACTIVE', 'PENDING', 'LAPSED']
const ALL_ROWS: Policy[] = Array.from({ length: 23 }, (_, i) => ({
  id: i + 1,
  ref: `POL-${String(1001 + i)}`,
  holder: ['Jane Wanjiru', 'Peter Otieno', 'Asha Mohamed', 'Brian Kiptoo', 'Grace Njeri'][i % 5]!,
  type: TYPES[i % TYPES.length]!,
  premium: 5000 + (i % 7) * 3250,
  status: STATUSES[i % 3]!,
  createdAt: new Date(2026, 0, 1 + i * 11).toISOString(),
}))

const columns: DataTableColumn<Policy>[] = [
  { key: 'ref', header: 'Policy Ref', sortable: true, width: '8rem' },
  { key: 'holder', header: 'Policy Holder', sortable: true },
  { key: 'type', header: 'Type' },
  { key: 'premium', header: 'Premium', type: 'currency', sortable: true, align: 'right' },
  {
    key: 'status',
    header: 'Status',
    type: 'badge',
    sortable: true,
    badgeVariant: (v) =>
      v === 'ACTIVE' ? 'default' : v === 'PENDING' ? 'secondary' : 'destructive',
  },
  { key: 'createdAt', header: 'Created', type: 'date', sortable: true },
]
const filterConfig: DataTableFilter[] = [
  {
    key: 'status',
    label: 'Status',
    options: STATUSES.map((s) => ({ label: s[0] + s.slice(1).toLowerCase(), value: s })),
  },
]

/* ---- controlled query state (mimics server-side paging over local data) ---- */
const page = ref(0)
const size = ref(10)
const sort = ref('')
const search = ref('')
const filters = ref<Record<string, string>>({})
const loading = ref(false)

const processed = computed(() => {
  let rows = [...ALL_ROWS]
  if (search.value.trim()) {
    const q = search.value.toLowerCase()
    rows = rows.filter(
      (r) => r.holder.toLowerCase().includes(q) || r.ref.toLowerCase().includes(q),
    )
  }
  if (filters.value.status) rows = rows.filter((r) => r.status === filters.value.status)
  const [field, dir] = sort.value.split(',')
  if (field) {
    rows.sort((a, b) => {
      const av = a[field as keyof Policy]
      const bv = b[field as keyof Policy]
      const cmp =
        typeof av === 'number' && typeof bv === 'number'
          ? av - bv
          : String(av).localeCompare(String(bv))
      return dir === 'desc' ? -cmp : cmp
    })
  }
  return rows
})
const totalElements = computed(() => processed.value.length)
const totalPages = computed(() => Math.ceil(totalElements.value / size.value))
const pagedRows = computed(() =>
  processed.value.slice(page.value * size.value, page.value * size.value + size.value),
)

function onSearch(v: string) {
  search.value = v
  page.value = 0
}
function onFilters(v: Record<string, string>) {
  filters.value = v
  page.value = 0
}
function onSize(v: number) {
  size.value = v
  page.value = 0
}

/* ---- toast demo: three in quick succession to show FIFO leave order ---- */
function demoStack() {
  toast.info('First notification in')
  setTimeout(() => toast.success('Second queued'), 250)
  setTimeout(() => toast.warning('Third queued — watch them leave in order'), 500)
}
</script>

<template>
  <div class="space-y-6">
    <div>
      <h1 class="text-2xl font-bold text-primary-700">Starter Dashboard</h1>
      <p class="text-sm text-muted-foreground">
        Pre-wired template: Spring Boot API · Vue PWA · shadcn-vue · reusable DataTable · APA toasts.
      </p>
    </div>

    <!-- Backend status + toast demos -->
    <div class="grid gap-4 sm:grid-cols-2">
      <Card>
        <CardHeader>
          <CardTitle class="text-base">Backend connectivity</CardTitle>
          <CardDescription>GET /api/v1/ping</CardDescription>
        </CardHeader>
        <CardContent>
          <div class="flex items-center gap-2 text-sm">
            <span
              class="inline-block size-2.5 rounded-full"
              :class="
                backendOk === null ? 'bg-amber-400' : backendOk ? 'bg-green-500' : 'bg-accent-600'
              "
            />
            <span>{{ backendMsg }}</span>
          </div>
        </CardContent>
      </Card>

      <Card>
        <CardHeader>
          <CardTitle class="text-base">Toast system</CardTitle>
          <CardDescription>Top-right · newest on top · slide down in / right out · FIFO</CardDescription>
        </CardHeader>
        <CardContent class="flex flex-wrap gap-2">
          <Button size="sm" @click="toast.success('Saved successfully')">Success</Button>
          <Button size="sm" variant="destructive" @click="toast.error('Something failed')">
            Error
          </Button>
          <Button size="sm" variant="outline" @click="toast.warning('Careful with this')">
            Warning
          </Button>
          <Button size="sm" variant="secondary" @click="toast.info('Just so you know')">Info</Button>
          <Button size="sm" variant="ghost" @click="demoStack()">Stack 3</Button>
        </CardContent>
      </Card>
    </div>

    <!-- Reusable DataTable -->
    <Card>
      <CardHeader>
        <CardTitle class="text-base">Reusable DataTable</CardTitle>
        <CardDescription>
          Search, sortable headers, a status filter, and server-style pagination — all controlled.
        </CardDescription>
      </CardHeader>
      <CardContent>
        <DataTable
          :columns="columns"
          :rows="pagedRows"
          :loading="loading"
          :page="page"
          :size="size"
          :total-elements="totalElements"
          :total-pages="totalPages"
          :sort="sort"
          :search="search"
          :filter-config="filterConfig"
          show-index
          show-row-actions
          refreshable
          @update:search="onSearch"
          @update:filters="onFilters"
          @update:size="onSize"
          @update:page="(p) => (page = p)"
          @update:sort="(s) => (sort = s)"
          @refresh="toast.info('Refresh requested')"
        >
          <template #actions="{ row }">
            <Button
              size="xs"
              variant="ghost"
              @click="toast.info(`Viewing ${(row as Policy).ref}`)"
            >
              View
            </Button>
          </template>
        </DataTable>
      </CardContent>
    </Card>
  </div>
</template>
