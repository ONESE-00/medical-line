<script setup lang="ts">
import { useRoute } from 'vue-router'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'

const route = useRoute()
</script>

<template>
  <Card>
    <CardHeader>
      <CardTitle class="text-base">{{ route.name }}</CardTitle>
      <CardDescription>Placeholder screen — demonstrates routing + active nav states.</CardDescription>
    </CardHeader>
    <CardContent class="text-sm text-muted-foreground">
      Replace this view with the real feature during the assessment.
    </CardContent>
  </Card>
</template>
