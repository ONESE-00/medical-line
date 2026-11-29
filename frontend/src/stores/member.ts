import { defineStore } from 'pinia'
import { ref } from 'vue'
import { listMembers } from '@/api/member'
import { toNormalizedError } from '@/api/http'
import type { Member } from '@/types/member'

/**
 * Members are read-only here. This store backs both the members list page and
 * the ACTIVE-member picker used by the pre-auth create/edit form.
 */
export const useMemberStore = defineStore('member', () => {
  // ---- list query state ----
  const page = ref(0)
  const size = ref(10)
  const sort = ref('memberNumber,asc')
  const search = ref('')
  const filters = ref<{ scheme?: string; status?: string }>({})

  // ---- list data ----
  const items = ref<Member[]>([])
  const totalElements = ref(0)
  const totalPages = ref(0)
  const loading = ref(false)
  const error = ref<string | null>(null)

  async function fetchList() {
    loading.value = true
    error.value = null
    try {
      const data = await listMembers({
        page: page.value,
        size: size.value,
        sort: sort.value,
        search: search.value,
        scheme: filters.value.scheme,
        status: filters.value.status,
      })
      items.value = data.content
      totalElements.value = data.totalElements
      totalPages.value = data.totalPages
    } catch (e) {
      error.value = toNormalizedError(e).message
      items.value = []
    } finally {
      loading.value = false
    }
  }

  function setSearch(v: string) {
    search.value = v
    page.value = 0
    fetchList()
  }
  function setSort(v: string) {
    sort.value = v
    fetchList()
  }
  function setPage(v: number) {
    page.value = v
    fetchList()
  }
  function setSize(v: number) {
    size.value = v
    page.value = 0
    fetchList()
  }
  function setFilters(v: Record<string, string>) {
    filters.value = { scheme: v.scheme, status: v.status }
    page.value = 0
    fetchList()
  }

  // ---- ACTIVE members for the create/edit picker ----
  const activeMembers = ref<Member[]>([])
  const loadingActive = ref(false)

  async function loadActiveMembers() {
    loadingActive.value = true
    try {
      const data = await listMembers({ status: 'ACTIVE', size: 200, sort: 'fullName,asc' })
      activeMembers.value = data.content
    } catch {
      activeMembers.value = []
    } finally {
      loadingActive.value = false
    }
  }

  return {
    page, size, sort, search, filters,
    items, totalElements, totalPages, loading, error,
    fetchList, setSearch, setSort, setPage, setSize, setFilters,
    activeMembers, loadingActive, loadActiveMembers,
  }
})
