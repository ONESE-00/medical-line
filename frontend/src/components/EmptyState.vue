<script setup lang="ts">
import type { Component } from 'vue'

defineProps<{
  icon?: Component
  title: string
  message?: string
}>()
</script>

<template>
  <div class="flex flex-col items-center justify-center rounded-lg border border-dashed border-slate-200 bg-white px-6 py-14 text-center">
    <component :is="icon" v-if="icon" class="mb-3 size-8 text-slate-300" />
    <p class="text-sm font-semibold text-slate-700">{{ title }}</p>
    <p v-if="message" class="mt-1 max-w-sm text-sm text-slate-500">{{ message }}</p>
    <div class="mt-4">
      <slot name="action" />
    </div>
  </div>
</template>
