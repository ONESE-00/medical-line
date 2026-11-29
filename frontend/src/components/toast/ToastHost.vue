<script setup lang="ts">
import { computed } from 'vue'
import { storeToRefs } from 'pinia'
import { CheckCircle2, XCircle, AlertTriangle, Info, X } from 'lucide-vue-next'
import { useToastStore, type ToastType } from '@/stores/toast'

const store = useToastStore()
const { toasts } = storeToRefs(store)

// Store keeps toasts oldest-first (for FIFO dismissal); render newest-first so
// new toasts enter at the top and the oldest leaves from the bottom.
const ordered = computed(() => [...toasts.value].reverse())

/*
 * The leave animation makes the card `position: absolute` so the others can
 * slide up. Without an explicit top it would snap to the top row, so pin it to
 * its current offset first — each toast then exits in the row it occupies.
 */
function onBeforeLeave(el: Element) {
  const node = el as HTMLElement
  node.style.top = `${node.offsetTop}px`
}

const ICONS = {
  success: CheckCircle2,
  error: XCircle,
  warning: AlertTriangle,
  info: Info,
} as const

// Full brand/type colour; the card uses a 10% tint of it as background.
const ACCENT: Record<ToastType, string> = {
  success: '#16a34a',
  error: '#bd1e0f', // APA accent red
  warning: '#d97706',
  info: '#19345f', // APA primary navy
}
</script>

<template>
  <Teleport to="body">
    <TransitionGroup
      tag="div"
      name="apa-toast"
      class="apa-toast-host"
      @before-leave="onBeforeLeave"
    >
      <div
        v-for="t in ordered"
        :key="t.id"
        class="apa-toast"
        :style="{
          '--toast-accent': ACCENT[t.type],
          backgroundColor: `color-mix(in srgb, ${ACCENT[t.type]} 10%, #fff)`,
        }"
        role="alert"
      >
        <component :is="ICONS[t.type]" class="apa-toast__icon" :size="20" />
        <div class="apa-toast__body">
          <p v-if="t.title" class="apa-toast__title">{{ t.title }}</p>
          <p class="apa-toast__message">{{ t.message }}</p>
        </div>
        <button class="apa-toast__close" aria-label="Dismiss" @click="store.remove(t.id)">
          <X :size="15" />
        </button>
      </div>
    </TransitionGroup>
  </Teleport>
</template>

<style scoped>
.apa-toast-host {
  position: fixed;
  top: 1rem;
  right: 1rem;
  z-index: 60;
  display: flex;
  flex-direction: column;
  gap: 0.625rem;
  width: min(22rem, calc(100vw - 2rem));
  pointer-events: none;
}

.apa-toast {
  pointer-events: auto;
  display: flex;
  align-items: flex-start;
  gap: 0.625rem;
  padding: 0.75rem 0.875rem;
  border: 1px solid var(--toast-accent);
  border-radius: 0.5rem;
  box-shadow: 0 0.5rem 1.375rem rgba(0, 0, 0, 0.1);
  color: #1f2937;
}

.apa-toast__icon {
  flex: 0 0 auto;
  color: var(--toast-accent);
  margin-top: 1px;
}
.apa-toast__body {
  flex: 1;
  min-width: 0;
}
.apa-toast__title {
  font-weight: 700;
  font-size: 0.8125rem;
  color: var(--toast-accent);
  margin-bottom: 0.125rem;
}
.apa-toast__message {
  font-size: 0.8125rem;
  font-weight: 500;
  line-height: 1.4;
  word-break: break-word;
}
.apa-toast__close {
  flex: 0 0 auto;
  color: #6b7280;
  border-radius: 0.25rem;
  padding: 2px;
  transition: color 0.15s;
}
.apa-toast__close:hover {
  color: var(--toast-accent);
}

/*
 * Motion mirrors ReconMaster's app-toast: keyframe animations (not transition
 * start/end classes), gentle fly-in downwards and a snappier fly-out to the
 * right with `forwards` fill so the end state holds until TransitionGroup
 * removes the node.
 */
.apa-toast-enter-active {
  animation: apa-toast-fly-in 700ms cubic-bezier(0.16, 1, 0.3, 1) both;
}
.apa-toast-leave-active {
  animation: apa-toast-fly-out 400ms cubic-bezier(0.4, 0, 1, 1) forwards;
  /* Taken out of flow so the remaining toasts slide up via .apa-toast-move. */
  position: absolute;
  width: 100%;
}

/* Smoothly reposition remaining toasts when one leaves. */
.apa-toast-move {
  transition: transform 0.4s cubic-bezier(0.16, 1, 0.3, 1);
}

@keyframes apa-toast-fly-in {
  from {
    opacity: 0;
    transform: translateY(-1.5rem);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes apa-toast-fly-out {
  from {
    opacity: 1;
    transform: translateX(0);
  }
  to {
    opacity: 1;
    transform: translateX(115%);
  }
}
</style>
