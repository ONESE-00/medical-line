<script setup lang="ts">
import { RouterView } from 'vue-router'
import AppShell from '@/components/AppShell.vue'
import ToastHost from '@/components/toast/ToastHost.vue'
</script>

<template>
  <AppShell title="APA Medical">
    <RouterView />
  </AppShell>
  <ToastHost />
</template>
