<script setup lang="ts">
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Plus, Eye, TriangleAlert } from 'lucide-vue-next'
import { usePreAuthStore } from '@/stores/preauth'
import { Button } from '@/components/ui/button'
import DataTable from '@/components/data-table/DataTable.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import type { DataTableColumn, DataTableFilter } from '@/components/data-table/types'
import { PRE_AUTH_STATUSES } from '@/types/preauth'
import { SCHEMES } from '@/types/member'
import type { PreAuth } from '@/types/preauth'

const store = usePreAuthStore()
const router = useRouter()

const columns: DataTableColumn<PreAuth>[] = [
  { key: 'preAuthRef', header: 'Reference', width: '11rem' },
  { key: 'memberFullName', header: 'Member' },
  { key: 'procedureCode', header: 'Procedure', width: '8rem' },
  { key: 'requestedAmount', header: 'Requested', type: 'currency', align: 'right', sortable: true },
  { key: 'requestDate', header: 'Request date', type: 'date', sortable: true },
  { key: 'status', header: 'Status' },
]

const titlecase = (s: string) => s.charAt(0) + s.slice(1).toLowerCase()
const filterConfig: DataTableFilter[] = [
  { key: 'status', label: 'Status', options: PRE_AUTH_STATUSES.map((s) => ({ label: titlecase(s), value: s })) },
  { key: 'scheme', label: 'Scheme', options: SCHEMES.map((s) => ({ label: titlecase(s), value: s })) },
]

function openDetail(row: PreAuth) {
  router.push(`/pre-authorizations/${row.id}`)
}

onMounted(() => store.fetchList())
</script>

<template>
  <div class="space-y-6">
    <header class="flex flex-wrap items-end justify-between gap-3">
      <div>
        <h1 class="text-2xl font-bold tracking-tight text-primary-700">Pre-authorizations</h1>
        <p class="mt-1 text-sm text-slate-500">
          Review and action provider requests against each member's annual benefit.
        </p>
      </div>
      <Button @click="router.push('/pre-authorizations/new')">
        <Plus class="size-4" /> New pre-authorization
      </Button>
    </header>

    <div
      v-if="store.error"
      class="flex items-center justify-between gap-3 rounded-lg border border-accent-200 bg-accent-50 px-4 py-3 text-sm text-accent-700"
    >
      <span class="flex items-center gap-2">
        <TriangleAlert class="size-4" /> {{ store.error }}
      </span>
      <Button variant="outline" size="sm" @click="store.fetchList()">Try again</Button>
    </div>

    <DataTable
      :columns="columns"
      :rows="store.items"
      :loading="store.loading"
      :page="store.page"
      :size="store.size"
      :total-elements="store.totalElements"
      :total-pages="store.totalPages"
      :search="store.search"
      :sort="store.sort"
      :filter-config="filterConfig"
      show-row-actions
      refreshable
      empty-text="No pre-authorizations match your filters."
      @update:search="store.setSearch"
      @update:sort="store.setSort"
      @update:page="store.setPage"
      @update:size="store.setSize"
      @update:filters="store.setFilters"
      @refresh="store.fetchList()"
    >
      <template #cell-preAuthRef="{ row }">
        <button
          class="font-semibold text-primary-700 hover:underline"
          @click="openDetail(row as PreAuth)"
        >
          {{ (row as PreAuth).preAuthRef }}
        </button>
      </template>

      <template #cell-memberFullName="{ row }">
        <div class="leading-tight">
          <div class="font-medium text-slate-800">{{ (row as PreAuth).memberFullName }}</div>
          <div class="text-xs text-slate-400">
            {{ (row as PreAuth).memberNumber }} · {{ titlecase((row as PreAuth).memberScheme) }}
          </div>
        </div>
      </template>

      <template #cell-status="{ row }">
        <StatusBadge :status="(row as PreAuth).status" />
      </template>

      <template #actions="{ row }">
        <Button variant="ghost" size="icon-sm" title="View" @click="openDetail(row as PreAuth)">
          <Eye class="size-4" />
        </Button>
      </template>
    </DataTable>
  </div>
</template>
