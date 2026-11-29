<script setup lang="ts">
import { onMounted } from 'vue'
import { TriangleAlert } from 'lucide-vue-next'
import { useMemberStore } from '@/stores/member'
import { Button } from '@/components/ui/button'
import DataTable from '@/components/data-table/DataTable.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import type { DataTableColumn, DataTableFilter } from '@/components/data-table/types'
import { MEMBER_STATUSES, SCHEMES } from '@/types/member'
import type { Member } from '@/types/member'

const store = useMemberStore()

const columns: DataTableColumn<Member>[] = [
  { key: 'memberNumber', header: 'Member no.', width: '9rem' },
  { key: 'fullName', header: 'Name' },
  { key: 'scheme', header: 'Scheme' },
  { key: 'annualBenefitLimit', header: 'Annual limit', type: 'currency', align: 'right' },
  { key: 'benefitUsed', header: 'Used', type: 'currency', align: 'right' },
  { key: 'remainingBenefit', header: 'Remaining', type: 'currency', align: 'right' },
  { key: 'status', header: 'Status' },
]

const titlecase = (s: string) => s.charAt(0) + s.slice(1).toLowerCase()
const filterConfig: DataTableFilter[] = [
  { key: 'scheme', label: 'Scheme', options: SCHEMES.map((s) => ({ label: titlecase(s), value: s })) },
  { key: 'status', label: 'Status', options: MEMBER_STATUSES.map((s) => ({ label: titlecase(s), value: s })) },
]

onMounted(() => store.fetchList())
</script>

<template>
  <div class="space-y-6">
    <header>
      <h1 class="text-2xl font-bold tracking-tight text-primary-700">Members</h1>
      <p class="mt-1 text-sm text-slate-500">
        Scheme membership and benefit utilisation. Members are maintained upstream and are read-only here.
      </p>
    </header>

    <div
      v-if="store.error"
      class="flex items-center justify-between gap-3 rounded-lg border border-accent-200 bg-accent-50 px-4 py-3 text-sm text-accent-700"
    >
      <span class="flex items-center gap-2"><TriangleAlert class="size-4" /> {{ store.error }}</span>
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
      refreshable
      empty-text="No members match your filters."
      @update:search="store.setSearch"
      @update:sort="store.setSort"
      @update:page="store.setPage"
      @update:size="store.setSize"
      @update:filters="store.setFilters"
      @refresh="store.fetchList()"
    >
      <template #cell-scheme="{ row }">
        {{ titlecase((row as Member).scheme) }}
      </template>
      <template #cell-status="{ row }">
        <StatusBadge :status="(row as Member).status" />
      </template>
    </DataTable>
  </div>
</template>
