<script setup lang="ts">
import { ref } from 'vue'
import { RouterLink } from 'vue-router'
import { PanelLeftClose, PanelLeftOpen } from 'lucide-vue-next'
import { navItems } from '@/config/nav'

defineProps<{ title?: string }>()

// Persist the collapsed state so it survives reloads.
const collapsed = ref(localStorage.getItem('sidebar-collapsed') === '1')
function toggle() {
  collapsed.value = !collapsed.value
  localStorage.setItem('sidebar-collapsed', collapsed.value ? '1' : '0')
}

// A nav item is active by prefix, except Dashboard ('/') which must match exactly.
const isItemActive = (to: string, isActive: boolean, isExactActive: boolean) =>
  to === '/' ? isExactActive : isActive
</script>

<template>
  <div class="min-h-screen bg-muted/30">
    <!-- Desktop: collapsible sidebar -->
    <aside
      class="fixed inset-y-0 left-0 z-30 hidden flex-col border-r border-white/10 bg-primary text-primary-foreground transition-[width] duration-200 md:flex"
      :class="collapsed ? 'w-16' : 'w-60'"
    >
      <div class="flex h-14 items-center px-3">
        <!-- Expanded: logo + name on the left, collapse button on the far right -->
        <template v-if="!collapsed">
          <img src="/apple-touch-icon.png" alt="APA" class="size-8 shrink-0 rounded-md" />
          <span class="ml-2 truncate text-sm font-bold">{{ title ?? 'APA Insurance' }}</span>
          <button
            class="ml-auto rounded-md p-1.5 text-white/80 transition-colors hover:bg-white/10"
            title="Collapse sidebar"
            @click="toggle"
          >
            <PanelLeftClose class="size-5" />
          </button>
        </template>

        <!-- Collapsed: logo that fades into an expand button on hover -->
        <button
          v-else
          class="group relative mx-auto size-8"
          title="Expand sidebar"
          @click="toggle"
        >
          <img
            src="/apple-touch-icon.png"
            alt="APA"
            class="absolute inset-0 size-8 rounded-md transition-opacity duration-200 group-hover:opacity-0"
          />
          <span
            class="absolute inset-0 flex items-center justify-center rounded-md text-white opacity-0 transition-opacity duration-200 group-hover:bg-white/10 group-hover:opacity-100"
          >
            <PanelLeftOpen class="size-5" />
          </span>
        </button>
      </div>

      <nav class="flex-1 space-y-1 px-2 py-3">
        <RouterLink
          v-for="item in navItems"
          :key="item.to"
          :to="item.to"
          custom
          v-slot="{ href, navigate, isActive, isExactActive }"
        >
          <a
            :href="href"
            :title="collapsed ? item.label : undefined"
            class="flex items-center gap-3 rounded-md px-3 py-2 text-sm font-medium transition-colors hover:bg-white/10"
            :class="[
              isItemActive(item.to, isActive, isExactActive) ? 'bg-white/15 text-white' : 'text-white/80',
              collapsed ? 'justify-center' : '',
            ]"
            @click="navigate"
          >
            <component :is="item.icon" class="size-5 shrink-0" />
            <span v-if="!collapsed" class="truncate">{{ item.label }}</span>
          </a>
        </RouterLink>
      </nav>
    </aside>

    <!-- Top bar (offset by the sidebar on desktop) -->
    <header
      class="fixed inset-x-0 top-0 z-20 flex h-14 items-center gap-3 border-b bg-background px-4 transition-[left] duration-200"
      :class="collapsed ? 'md:left-16' : 'md:left-60'"
    >
      <img src="/favicon-32x32.png" alt="APA" class="size-7 rounded-sm md:hidden" />
      <span class="text-base font-bold text-primary md:hidden">{{ title ?? 'APA Insurance' }}</span>
      <div class="ml-auto flex items-center gap-3">
        <slot name="actions" />
      </div>
    </header>

    <!-- Main content -->
    <main
      class="min-h-screen pt-14 pb-20 transition-[padding] duration-200 md:pb-6"
      :class="collapsed ? 'md:pl-16' : 'md:pl-60'"
    >
      <div class="mx-auto max-w-7xl px-4 py-6 sm:px-6">
        <slot />
      </div>
    </main>

    <!-- Mobile: native-style bottom navigation -->
    <nav
      class="fixed inset-x-0 bottom-0 z-30 flex h-16 border-t bg-background md:hidden"
      aria-label="Primary"
    >
      <RouterLink
        v-for="item in navItems"
        :key="item.to"
        :to="item.to"
        custom
        v-slot="{ href, navigate, isActive, isExactActive }"
      >
        <a
          :href="href"
          class="flex flex-1 flex-col items-center justify-center gap-1 transition-colors"
          :class="
            isItemActive(item.to, isActive, isExactActive) ? 'text-primary' : 'text-muted-foreground'
          "
          @click="navigate"
        >
          <component :is="item.icon" class="size-5" />
          <span class="text-[0.7rem] font-medium">{{ item.label }}</span>
        </a>
      </RouterLink>
    </nav>
  </div>
</template>
