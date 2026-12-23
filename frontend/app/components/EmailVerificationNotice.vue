<script setup lang="ts">
// Stage 8A1: e-mail confirmation status, resend button and limit counter.
// On the account page it is a section; with `refusal` it is the content of the banner shown after EMAIL_NOT_VERIFIED.
interface VerificationStatus { verified: boolean; required: boolean; limit: number; remaining: number; retryAfterSeconds: number }
defineProps<{ refusal?: string }>()
const { t } = useI18n()
const path = useLocalePath()
const { write } = useTripApi()
const status = ref<VerificationStatus | null>(null)
const state = ref<'' | 'sent' | 'limit' | 'mailError' | 'error'>('')
const busy = ref(false)
const secondsLeft = ref(0)
let availableAt = 0
let timer: ReturnType<typeof setInterval> | undefined
const blocked = computed(() => !!status.value && status.value.remaining === 0 && secondsLeft.value > 0)
const waitTime = computed(() => Math.floor(secondsLeft.value / 60) + ':' + String(secondsLeft.value % 60).padStart(2, '0'))
function apply(next: VerificationStatus) {
  status.value = next
  clearInterval(timer)
  availableAt = Date.now() + next.retryAfterSeconds * 1000
  secondsLeft.value = next.retryAfterSeconds
  if (next.retryAfterSeconds > 0) timer = setInterval(tick, 1000)
}
function tick() {
  secondsLeft.value = Math.max(0, Math.ceil((availableAt - Date.now()) / 1000))
  if (secondsLeft.value === 0) { clearInterval(timer); state.value = ''; load() }
}
// A failed refresh keeps the last known state.
async function load() {
  try { apply(await $fetch<VerificationStatus>('/api/v1/me/email-verification', { cache: 'no-store', retry: 0 })) } catch { /* keep */ }
}
async function send() {
  busy.value = true; state.value = ''
  try { apply(await write<VerificationStatus>('/api/v1/me/email-verification', {})); state.value = 'sent' }
  catch (e) {
    const p = e as { statusCode?: number; data?: { code?: string } }
    await load()
    if (p.data?.code !== 'EMAIL_ALREADY_VERIFIED') state.value = p.statusCode === 429 ? 'limit' : p.statusCode === 503 ? 'mailError' : 'error'
  }
  finally { busy.value = false }
}
// The link usually opens in another tab, so refresh when the user comes back to this one.
function onVisible() { if (document.visibilityState === 'visible' && !status.value?.verified) load() }
onMounted(() => { load(); document.addEventListener('visibilitychange', onVisible) })
onBeforeUnmount(() => { clearInterval(timer); document.removeEventListener('visibilitychange', onVisible) })
</script>
<template>
  <component :is="refusal ? 'div' : 'section'" v-if="status || refusal" :id="refusal ? undefined : 'email'">
    <h2 v-if="!refusal">{{ t('verify.title') }}</h2>
    <p v-if="status?.verified" role="status">✓ {{ t(refusal ? 'verify.retry' : 'verify.verified') }}</p>
    <template v-else>
      <p v-if="refusal" role="alert"><strong>{{ refusal }}</strong></p>
      <p v-else>{{ t(status!.required ? 'verify.pending' : 'verify.optional') }}</p>
      <button type="button" data-testid="send-verification" :disabled="busy || blocked" @click="send">{{ t(status && status.remaining < status.limit ? 'verify.resend' : 'verify.send') }}</button>
      <p v-if="status" data-testid="verification-limit">{{ blocked ? t('verify.wait', { limit: status.limit, time: waitTime }) : t('verify.remaining', { remaining: status.remaining, limit: status.limit }) }}</p>
      <p v-if="state && !(state === 'limit' && blocked)" :role="state === 'sent' ? 'status' : 'alert'">{{ t(state === 'error' ? 'error' : 'verify.' + state) }}</p>
      <NuxtLink v-if="refusal" :to="path('/account') + '#email'">{{ t('verify.goToAccount') }}</NuxtLink>
    </template>
  </component>
</template>
