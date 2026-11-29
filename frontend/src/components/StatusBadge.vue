<script setup lang="ts">
import { computed } from 'vue'

/**
 * Semantic status pill for both pre-auth and member statuses. Colours encode
 * meaning (not decoration): navy = in effect, green = granted, red = refused,
 * amber = awaiting action, slate = closed/terminal.
 */
const props = defineProps<{ status: string }>()

const STYLES: Record<string, string> = {
  // pre-auth
  PENDING: 'bg-amber-50 text-amber-700 ring-amber-600/20',
  APPROVED: 'bg-emerald-50 text-emerald-700 ring-emerald-600/20',
  UTILISED: 'bg-primary-50 text-primary-700 ring-primary-700/20',
  DECLINED: 'bg-accent-50 text-accent-700 ring-accent-600/20',
  CANCELLED: 'bg-slate-100 text-slate-600 ring-slate-500/20',
  // member
  ACTIVE: 'bg-emerald-50 text-emerald-700 ring-emerald-600/20',
  SUSPENDED: 'bg-amber-50 text-amber-700 ring-amber-600/20',
  LAPSED: 'bg-slate-100 text-slate-600 ring-slate-500/20',
}

const cls = computed(() => STYLES[props.status] ?? 'bg-slate-100 text-slate-600 ring-slate-500/20')
const label = computed(
  () => props.status.charAt(0) + props.status.slice(1).toLowerCase(),
)
</script>

<template>
  <span
    class="inline-flex items-center rounded-full px-2 py-0.5 text-xs font-semibold ring-1 ring-inset"
    :class="cls"
  >
    {{ label }}
  </span>
</template>
