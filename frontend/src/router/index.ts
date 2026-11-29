import { createRouter, createWebHistory } from 'vue-router'
import PreAuthListView from '@/views/PreAuthListView.vue'
import PreAuthFormView from '@/views/PreAuthFormView.vue'
import PreAuthDetailView from '@/views/PreAuthDetailView.vue'
import MemberListView from '@/views/MemberListView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', redirect: '/pre-authorizations' },
    { path: '/pre-authorizations', name: 'PreAuths', component: PreAuthListView },
    { path: '/pre-authorizations/new', name: 'PreAuthNew', component: PreAuthFormView },
    { path: '/pre-authorizations/:id', name: 'PreAuthDetail', component: PreAuthDetailView },
    { path: '/pre-authorizations/:id/edit', name: 'PreAuthEdit', component: PreAuthFormView },
    { path: '/members', name: 'Members', component: MemberListView },
  ],
})

export default router
