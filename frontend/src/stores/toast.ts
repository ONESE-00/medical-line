import { defineStore } from 'pinia'
import { ref } from 'vue'

export type ToastType = 'success' | 'error' | 'warning' | 'info'

export interface Toast {
  id: number
  type: ToastType
  title?: string
  message: string
}

const DEFAULT_DURATION: Record<ToastType, number> = {
  success: 2000,
  info: 4000,
  warning: 5000,
  error: 3000,
}

/**
 * Global toast store. Toasts stack as a vertical list (oldest first) and are
 * auto-dismissed FIFO: a toast only leaves once every older toast has left,
 * so they always exit in the order they arrived (see ToastHost.vue for motion).
 */
export const useToastStore = defineStore('toast', () => {
  const toasts = ref<Toast[]>([])
  const ready = new Set<number>() // ids whose timer has elapsed
  let seq = 0

  /** Remove leading toasts that are ready, preserving arrival order. */
  function flush() {
    while (toasts.value.length && ready.has(toasts.value[0]!.id)) {
      const [removed] = toasts.value.splice(0, 1)
      if (removed) ready.delete(removed.id)
    }
  }

  /** FIFO auto-dismiss: mark elapsed, then drain in arrival order from the front. */
  function dismiss(id: number) {
    ready.add(id)
    flush()
  }

  /** Immediate removal (manual close) — takes the toast out regardless of position. */
  function remove(id: number) {
    const i = toasts.value.findIndex((t) => t.id === id)
    if (i !== -1) toasts.value.splice(i, 1)
    ready.delete(id)
  }

  function push(type: ToastType, message: string, opts?: { title?: string; duration?: number }) {
    const id = ++seq
    toasts.value.push({ id, type, title: opts?.title, message })
    const duration = opts?.duration ?? DEFAULT_DURATION[type]
    window.setTimeout(() => dismiss(id), duration)
    return id
  }

  const success = (m: string, o?: { title?: string; duration?: number }) => push('success', m, o)
  const error = (m: string, o?: { title?: string; duration?: number }) => push('error', m, o)
  const warning = (m: string, o?: { title?: string; duration?: number }) => push('warning', m, o)
  const info = (m: string, o?: { title?: string; duration?: number }) => push('info', m, o)

  return { toasts, push, dismiss, remove, success, error, warning, info }
})

/** Convenience composable: const toast = useToast(); toast.success('Saved'). */
export function useToast() {
  const store = useToastStore()
  return {
    success: store.success,
    error: store.error,
    warning: store.warning,
    info: store.info,
    dismiss: store.dismiss,
  }
}
