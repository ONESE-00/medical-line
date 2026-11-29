<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft } from 'lucide-vue-next'
import { usePreAuthStore } from '@/stores/preauth'
import { useMemberStore } from '@/stores/member'
import { useToast } from '@/stores/toast'
import { toNormalizedError } from '@/api/http'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select'
import { formatKES } from '@/lib/format'

const PROVIDER = "Nairobi Women's Hospital"

const route = useRoute()
const router = useRouter()
const store = usePreAuthStore()
const members = useMemberStore()
const toast = useToast()

const editId = computed(() => (route.params.id as string | undefined) ?? null)
const isEdit = computed(() => !!editId.value)

const form = reactive({
  memberId: '',
  procedureCode: '',
  procedureDescription: '',
  diagnosis: '',
  requestedAmount: '' as string | number,
  requestDate: new Date().toISOString().slice(0, 10),
})

const fieldErrors = ref<Record<string, string>>({})
const submitting = ref(false)
const loading = ref(true)
const today = new Date().toISOString().slice(0, 10)

const selectedMember = computed(() =>
  members.activeMembers.find((m) => m.id === form.memberId) ?? null,
)

/** Backend returns errors as "field: message" — map them under each field. */
function applyServerErrors(errors: string[]) {
  const map: Record<string, string> = {}
  for (const e of errors) {
    const idx = e.indexOf(':')
    if (idx > 0) map[e.slice(0, idx).trim()] = e.slice(idx + 1).trim()
  }
  fieldErrors.value = map
}

onMounted(async () => {
  await members.loadActiveMembers()
  if (isEdit.value) {
    await store.fetchOne(editId.value!)
    const p = store.current
    if (!p) {
      toast.error('That pre-authorization could not be found.')
      router.replace('/pre-authorizations')
      return
    }
    if (p.status !== 'PENDING') {
      toast.warning('Only pending pre-authorizations can be edited.')
      router.replace(`/pre-authorizations/${p.id}`)
      return
    }
    form.memberId = p.memberId
    form.procedureCode = p.procedureCode
    form.procedureDescription = p.procedureDescription
    form.diagnosis = p.diagnosis
    form.requestedAmount = p.requestedAmount
    form.requestDate = p.requestDate
  }
  loading.value = false
})

async function submit() {
  fieldErrors.value = {}
  submitting.value = true
  const payload = {
    memberId: form.memberId,
    procedureCode: form.procedureCode,
    procedureDescription: form.procedureDescription,
    diagnosis: form.diagnosis,
    requestedAmount: Number(form.requestedAmount),
    requestDate: form.requestDate,
  }
  try {
    const saved = isEdit.value
      ? await store.update(editId.value!, payload)
      : await store.create(payload)
    toast.success(isEdit.value ? 'Changes saved.' : `Pre-authorization ${saved.preAuthRef} created.`)
    router.push(`/pre-authorizations/${saved.id}`)
  } catch (e) {
    const err = toNormalizedError(e)
    if (err.errors.length) applyServerErrors(err.errors)
    toast.error(err.message)
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="space-y-6">
    <div>
      <button
        class="mb-2 inline-flex items-center gap-1 text-sm text-slate-500 hover:text-primary-700"
        @click="router.back()"
      >
        <ArrowLeft class="size-4" /> Back
      </button>
      <h1 class="text-2xl font-bold tracking-tight text-primary-700">
        {{ isEdit ? 'Edit pre-authorization' : 'New pre-authorization' }}
      </h1>
      <p class="mt-1 text-sm text-slate-500">
        Submitted by {{ PROVIDER }} for review against the member's remaining benefit.
      </p>
    </div>

    <div v-if="loading" class="text-sm text-slate-500">Loading…</div>

    <form v-else class="grid gap-6 lg:grid-cols-3" @submit.prevent="submit">
      <!-- Form fields -->
      <div class="space-y-5 lg:col-span-2">
        <div class="space-y-1.5">
          <Label for="member">Member</Label>
          <Select v-model="form.memberId">
            <SelectTrigger id="member" class="w-full">
              <SelectValue placeholder="Select an active member" />
            </SelectTrigger>
            <SelectContent>
              <SelectItem v-for="m in members.activeMembers" :key="m.id" :value="m.id">
                {{ m.fullName }} — {{ m.memberNumber }}
              </SelectItem>
            </SelectContent>
          </Select>
          <p v-if="fieldErrors.memberId" class="text-xs text-accent-600">{{ fieldErrors.memberId }}</p>
        </div>

        <div class="space-y-1.5">
          <Label>Provider</Label>
          <Input :model-value="PROVIDER" disabled />
          <p class="text-xs text-slate-400">Fixed to the submitting provider for this phase.</p>
        </div>

        <div class="grid gap-5 sm:grid-cols-2">
          <div class="space-y-1.5">
            <Label for="code">Procedure code</Label>
            <Input id="code" v-model="form.procedureCode" placeholder="e.g. ORTH-010" />
            <p v-if="fieldErrors.procedureCode" class="text-xs text-accent-600">{{ fieldErrors.procedureCode }}</p>
          </div>
          <div class="space-y-1.5">
            <Label for="amount">Requested amount (KES)</Label>
            <Input id="amount" v-model="form.requestedAmount" type="number" min="1" placeholder="0" />
            <p v-if="fieldErrors.requestedAmount" class="text-xs text-accent-600">{{ fieldErrors.requestedAmount }}</p>
          </div>
        </div>

        <div class="space-y-1.5">
          <Label for="desc">Procedure description</Label>
          <!-- No shadcn-vue textarea in the scaffold; styled to match Input. -->
          <textarea
            id="desc"
            v-model="form.procedureDescription"
            rows="3"
            placeholder="Describe the planned procedure (at least 10 characters)"
            class="w-full rounded-lg border border-input bg-transparent px-2.5 py-2 text-sm outline-none transition-colors focus-visible:border-ring focus-visible:ring-3 focus-visible:ring-ring/50"
          />
          <p v-if="fieldErrors.procedureDescription" class="text-xs text-accent-600">{{ fieldErrors.procedureDescription }}</p>
        </div>

        <div class="grid gap-5 sm:grid-cols-2">
          <div class="space-y-1.5">
            <Label for="diagnosis">Diagnosis</Label>
            <Input id="diagnosis" v-model="form.diagnosis" placeholder="e.g. Meniscus tear, right knee" />
            <p v-if="fieldErrors.diagnosis" class="text-xs text-accent-600">{{ fieldErrors.diagnosis }}</p>
          </div>
          <div class="space-y-1.5">
            <Label for="date">Request date</Label>
            <Input id="date" v-model="form.requestDate" type="date" :max="today" />
            <p v-if="fieldErrors.requestDate" class="text-xs text-accent-600">{{ fieldErrors.requestDate }}</p>
          </div>
        </div>

        <div class="flex items-center gap-3 pt-2">
          <Button type="submit" :disabled="submitting">
            {{ submitting ? 'Saving…' : isEdit ? 'Save changes' : 'Create pre-authorization' }}
          </Button>
          <Button type="button" variant="ghost" @click="router.back()">Cancel</Button>
        </div>
      </div>

      <!-- Member benefit context -->
      <aside class="lg:col-span-1">
        <div class="sticky top-20 rounded-xl border border-slate-200 bg-white p-5">
          <h2 class="text-sm font-semibold text-slate-700">Member benefit</h2>
          <template v-if="selectedMember">
            <p class="mt-1 text-sm text-slate-500">{{ selectedMember.fullName }} · {{ selectedMember.memberNumber }}</p>
            <dl class="mt-4 space-y-3 text-sm">
              <div class="flex justify-between">
                <dt class="text-slate-500">Annual limit</dt>
                <dd class="font-medium text-slate-800">{{ formatKES(selectedMember.annualBenefitLimit) }}</dd>
              </div>
              <div class="flex justify-between">
                <dt class="text-slate-500">Used</dt>
                <dd class="font-medium text-slate-800">{{ formatKES(selectedMember.benefitUsed) }}</dd>
              </div>
              <div class="flex justify-between border-t border-slate-100 pt-3">
                <dt class="font-semibold text-slate-700">Remaining</dt>
                <dd class="text-base font-bold text-primary-700">{{ formatKES(selectedMember.remainingBenefit) }}</dd>
              </div>
            </dl>
            <p class="mt-4 text-xs text-slate-400">
              An approval can't exceed this remaining benefit.
            </p>
          </template>
          <p v-else class="mt-2 text-sm text-slate-400">
            Select a member to see their available benefit.
          </p>
        </div>
      </aside>
    </form>
  </div>
</template>
