import type { Component } from 'vue'
import { ClipboardList, Users } from 'lucide-vue-next'

export interface NavItem {
  label: string
  to: string
  icon: Component
}

/** Primary navigation — destinations only (the "New" action lives on the list). */
export const navItems: NavItem[] = [
  { label: 'Pre-authorizations', to: '/pre-authorizations', icon: ClipboardList },
  { label: 'Members', to: '/members', icon: Users },
]
