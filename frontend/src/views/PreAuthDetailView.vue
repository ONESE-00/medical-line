<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft, Pencil, TriangleAlert } from 'lucide-vue-next'
import { usePreAuthStore } from '@/stores/preauth'
import { useToast } from '@/stores/toast'
import { toNormalizedError } from '@/api/http'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog'
import StatusBadge from '@/components/StatusBadge.vue'
import { formatDate, formatKES } from '@/lib/format'
import { ALLOWED_TRANSITIONS, type ChangeStatusPayload } from '@/types/preauth'

const route = useRoute()
const router = useRouter()
const store = usePreAuthStore()
const toast = useToast()

const id = route.params.id as string
const p = computed(() => store.current)

const nextStates = computed(() => (p.value ? ALLOWED_TRANSITIONS[p.value.status] : []))
const canEdit = computed(() => p.value?.status === 'PENDING')
const usedPct = computed(() => {
  if (!p.value || !p.value.memberAnnualBenefitLimit) return 0
  const used = p.value.memberAnnualBenefitLimit - p.value.memberRemainingBenefit
  return Math.min(100, Math.round((used / p.value.memberAnnualBenefitLimit) * 100))
})

// --- dialog state ---
const approveOpen = ref(false)
const declineOpen = ref(false)
const cancelOpen = ref(false)
const utiliseOpen = ref(false)
const approveAmount = ref<string | number>('')
const declineReason = ref('')
const acting = ref(false)

function openApprove() {
  approveAmount.value = p.value?.requestedAmount ?? ''
  approveOpen.value = true
}

async function act(payload: ChangeStatusPayload, successMsg: string, close: () => void) {
  acting.value = true
  try {
    await store.changeStatus(id, payload)
    toast.success(successMsg)
    close()
  } catch (e) {
    toast.error(toNormalizedError(e).message)
  } finally {
    acting.value = false
  }
}

const approve = () =>
  act({ targetStatus: 'APPROVED', approvedAmount: Number(approveAmount.value) }, 'Pre-authorization approved.', () => (approveOpen.value = false))
const decline = () =>
  act({ targetStatus: 'DECLINED', declineReason: declineReason.value }, 'Pre-authorization declined.', () => (declineOpen.value = false))
const cancel = () =>
  act({ targetStatus: 'CANCELLED' }, 'Pre-authorization cancelled.', () => (cancelOpen.value = false))
const utilise = () =>
  act({ targetStatus: 'UTILISED' }, 'Pre-authorization marked as utilised.', () => (utiliseOpen.value = false))

onMounted(() => store.fetchOne(id))
</script>

<template>
  <div class="space-y-6">
    <button
      class="inline-flex items-center gap-1 text-sm text-slate-500 hover:text-primary-700"
      @click="router.push('/pre-authorizations')"
    >
      <ArrowLeft class="size-4" /> All pre-authorizations
    </button>

    <div v-if="store.loadingOne" class="text-sm text-slate-500">Loading…</div>

    <div
      v-else-if="store.errorOne"
      class="flex items-center justify-between gap-3 rounded-lg border border-accent-200 bg-accent-50 px-4 py-3 text-sm text-accent-700"
    >
      <span class="flex items-center gap-2"><TriangleAlert class="size-4" /> {{ store.errorOne }}</span>
      <Button variant="outline" size="sm" @click="store.fetchOne(id)">Try again</Button>
    </div>

    <template v-else-if="p">
      <!-- Header -->
      <header class="flex flex-wrap items-start justify-between gap-4">
        <div>
          <div class="flex items-center gap-3">
            <h1 class="text-2xl font-bold tracking-tight text-primary-700">{{ p.preAuthRef }}</h1>
            <StatusBadge :status="p.status" />
          </div>
          <p class="mt-1 text-sm text-slate-500">
            {{ p.procedureCode }} · {{ p.providerName }} · submitted {{ formatDate(p.requestDate) }}
          </p>
        </div>
        <Button v-if="canEdit" variant="outline" @click="router.push(`/pre-authorizations/${p.id}/edit`)">
          <Pencil class="size-4" /> Edit
        </Button>
      </header>

      <div class="grid gap-6 lg:grid-cols-3">
        <!-- Request details -->
        <section class="space-y-6 lg:col-span-2">
          <div class="rounded-xl border border-slate-200 bg-white p-6">
            <h2 class="text-sm font-semibold text-slate-700">Request</h2>
            <dl class="mt-4 grid gap-x-8 gap-y-4 sm:grid-cols-2">
              <div>
                <dt class="text-xs text-slate-400">Requested amount</dt>
                <dd class="text-lg font-bold text-slate-800">{{ formatKES(p.requestedAmount) }}</dd>
              </div>
              <div>
                <dt class="text-xs text-slate-400">Approved amount</dt>
                <dd class="text-lg font-bold" :class="p.approvedAmount ? 'text-emerald-700' : 'text-slate-300'">
                  {{ p.approvedAmount ? formatKES(p.approvedAmount) : '—' }}
                </dd>
              </div>
              <div class="sm:col-span-2">
                <dt class="text-xs text-slate-400">Procedure</dt>
                <dd class="text-sm text-slate-700">{{ p.procedureDescription }}</dd>
              </div>
              <div>
                <dt class="text-xs text-slate-400">Diagnosis</dt>
                <dd class="text-sm text-slate-700">{{ p.diagnosis }}</dd>
              </div>
              <div>
                <dt class="text-xs text-slate-400">Request date</dt>
                <dd class="text-sm text-slate-700">{{ formatDate(p.requestDate) }}</dd>
              </div>
              <div v-if="p.declineReason" class="sm:col-span-2">
                <dt class="text-xs text-slate-400">Decline reason</dt>
                <dd class="text-sm text-accent-700">{{ p.declineReason }}</dd>
              </div>
            </dl>
          </div>

          <!-- Actions -->
          <div v-if="nextStates.length" class="rounded-xl border border-slate-200 bg-white p-6">
            <h2 class="text-sm font-semibold text-slate-700">Actions</h2>
            <p class="mt-1 text-sm text-slate-500">Only actions legal from the current status are shown.</p>
            <div class="mt-4 flex flex-wrap gap-3">
              <Button v-if="nextStates.includes('APPROVED')" @click="openApprove">Approve</Button>
              <Button v-if="nextStates.includes('DECLINED')" variant="destructive" @click="declineOpen = true">Decline</Button>
              <Button v-if="nextStates.includes('UTILISED')" @click="utiliseOpen = true">Mark utilised</Button>
              <Button v-if="nextStates.includes('CANCELLED')" variant="outline" @click="cancelOpen = true">Cancel</Button>
            </div>
          </div>
          <div v-else class="rounded-xl border border-dashed border-slate-200 bg-white p-6 text-sm text-slate-500">
            This pre-authorization is {{ p.status.toLowerCase() }} — no further actions are available.
          </div>
        </section>

        <!-- Member benefit context -->
        <aside class="lg:col-span-1">
          <div class="sticky top-20 rounded-xl border border-slate-200 bg-white p-6">
            <h2 class="text-sm font-semibold text-slate-700">Member benefit</h2>
            <p class="mt-1 text-sm text-slate-500">{{ p.memberFullName }} · {{ p.memberNumber }}</p>

            <!-- Benefit consumption -->
            <div class="mt-5">
              <div class="h-2.5 w-full overflow-hidden rounded-full bg-slate-100">
                <div class="h-full rounded-full bg-primary-700" :style="{ width: usedPct + '%' }" />
              </div>
              <div class="mt-1.5 flex justify-between text-xs text-slate-400">
                <span>{{ usedPct }}% used</span>
                <span>Limit {{ formatKES(p.memberAnnualBenefitLimit) }}</span>
              </div>
            </div>

            <dl class="mt-5 space-y-3 text-sm">
              <div class="flex justify-between">
                <dt class="text-slate-500">Used</dt>
                <dd class="font-medium text-slate-800">{{ formatKES(p.memberAnnualBenefitLimit - p.memberRemainingBenefit) }}</dd>
              </div>
              <div class="flex justify-between border-t border-slate-100 pt-3">
                <dt class="font-semibold text-slate-700">Remaining</dt>
                <dd class="text-base font-bold text-primary-700">{{ formatKES(p.memberRemainingBenefit) }}</dd>
              </div>
            </dl>
          </div>
        </aside>
      </div>
    </template>

    <!-- Approve dialog -->
    <Dialog v-model:open="approveOpen">
      <DialogContent>
        <DialogHeader>
          <DialogTitle>Approve pre-authorization</DialogTitle>
          <DialogDescription>
            Approving consumes the member's benefit. The amount can't exceed the request or the remaining benefit.
          </DialogDescription>
        </DialogHeader>
        <div class="space-y-3">
          <div class="flex justify-between text-sm">
            <span class="text-slate-500">Requested</span>
            <span class="font-medium">{{ formatKES(p?.requestedAmount) }}</span>
          </div>
          <div class="flex justify-between text-sm">
            <span class="text-slate-500">Remaining benefit</span>
            <span class="font-medium text-primary-700">{{ formatKES(p?.memberRemainingBenefit) }}</span>
          </div>
          <div class="space-y-1.5">
            <Label for="approveAmount">Approved amount (KES)</Label>
            <Input id="approveAmount" v-model="approveAmount" type="number" min="1" />
          </div>
        </div>
        <DialogFooter>
          <Button variant="ghost" @click="approveOpen = false">Cancel</Button>
          <Button :disabled="acting" @click="approve">{{ acting ? 'Approving…' : 'Approve' }}</Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>

    <!-- Decline dialog -->
    <Dialog v-model:open="declineOpen">
      <DialogContent>
        <DialogHeader>
          <DialogTitle>Decline pre-authorization</DialogTitle>
          <DialogDescription>Give a clear reason (at least 10 characters). No benefit is consumed.</DialogDescription>
        </DialogHeader>
        <div class="space-y-1.5">
          <Label for="declineReason">Reason</Label>
          <textarea
            id="declineReason"
            v-model="declineReason"
            rows="3"
            placeholder="e.g. Imaging not clinically justified at this stage"
            class="w-full rounded-lg border border-input bg-transparent px-2.5 py-2 text-sm outline-none transition-colors focus-visible:border-ring focus-visible:ring-3 focus-visible:ring-ring/50"
          />
        </div>
        <DialogFooter>
          <Button variant="ghost" @click="declineOpen = false">Cancel</Button>
          <Button variant="destructive" :disabled="acting" @click="decline">{{ acting ? 'Declining…' : 'Decline' }}</Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>

    <!-- Cancel dialog -->
    <Dialog v-model:open="cancelOpen">
      <DialogContent>
        <DialogHeader>
          <DialogTitle>Cancel pre-authorization</DialogTitle>
          <DialogDescription>
            This closes the request. If it was approved, the consumed benefit is returned to the member.
          </DialogDescription>
        </DialogHeader>
        <DialogFooter>
          <Button variant="ghost" @click="cancelOpen = false">Keep it</Button>
          <Button variant="destructive" :disabled="acting" @click="cancel">{{ acting ? 'Cancelling…' : 'Cancel pre-auth' }}</Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>

    <!-- Utilise dialog -->
    <Dialog v-model:open="utiliseOpen">
      <DialogContent>
        <DialogHeader>
          <DialogTitle>Mark as utilised</DialogTitle>
          <DialogDescription>Confirm the procedure went ahead. The consumed benefit stays spent.</DialogDescription>
        </DialogHeader>
        <DialogFooter>
          <Button variant="ghost" @click="utiliseOpen = false">Cancel</Button>
          <Button :disabled="acting" @click="utilise">{{ acting ? 'Updating…' : 'Mark utilised' }}</Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  </div>
</template>
