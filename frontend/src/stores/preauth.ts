import { defineStore } from 'pinia'
import { ref } from 'vue'
import {
  changePreAuthStatus,
  createPreAuth,
  getPreAuth,
  listPreAuths,
} from '@/api/preauth'
import { toNormalizedError } from '@/api/http'
import { updatePreAuth } from '@/api/preauth'
import type { ChangeStatusPayload, PreAuth, PreAuthPayload } from '@/types/preauth'

/**
 * Owns the pre-authorizations list (query state + page data) and the currently
 * viewed record. The DataTable is controlled by this store's query state.
 */
export const usePreAuthStore = defineStore('preauth', () => {
  // ---- list query state (owned here; the table emits changes) ----
  const page = ref(0)
  const size = ref(10)
  const sort = ref('requestDate,desc')
  const search = ref('')
  const filters = ref<{ status?: string; scheme?: string }>({})

  // ---- list data ----
  const items = ref<PreAuth[]>([])
  const totalElements = ref(0)
  const totalPages = ref(0)
  const loading = ref(false)
  const error = ref<string | null>(null)

  async function fetchList() {
    loading.value = true
    error.value = null
    try {
      const data = await listPreAuths({
        page: page.value,
        size: size.value,
        sort: sort.value,
        search: search.value,
        status: filters.value.status,
        scheme: filters.value.scheme,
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
    filters.value = { status: v.status, scheme: v.scheme }
    page.value = 0
    fetchList()
  }

  // ---- single record ----
  const current = ref<PreAuth | null>(null)
  const loadingOne = ref(false)
  const errorOne = ref<string | null>(null)

  async function fetchOne(id: string) {
    loadingOne.value = true
    errorOne.value = null
    try {
      current.value = await getPreAuth(id)
    } catch (e) {
      errorOne.value = toNormalizedError(e).message
      current.value = null
    } finally {
      loadingOne.value = false
    }
  }

  // ---- mutations (return the record; views own toasts + navigation) ----
  async function create(payload: PreAuthPayload) {
    const created = await createPreAuth(payload)
    current.value = created
    return created
  }
  async function update(id: string, payload: PreAuthPayload) {
    const updated = await updatePreAuth(id, payload)
    current.value = updated
    return updated
  }
  async function changeStatus(id: string, payload: ChangeStatusPayload) {
    const updated = await changePreAuthStatus(id, payload)
    current.value = updated
    return updated
  }

  return {
    page, size, sort, search, filters,
    items, totalElements, totalPages, loading, error,
    fetchList, setSearch, setSort, setPage, setSize, setFilters,
    current, loadingOne, errorOne, fetchOne,
    create, update, changeStatus,
  }
})
