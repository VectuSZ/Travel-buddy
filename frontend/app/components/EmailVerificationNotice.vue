<script setup lang="ts">
// Stage 8A1: e-mail confirmation status and resend button on the account page.
interface MeStatus { emailVerified: boolean; emailVerificationRequired: boolean }
const { t } = useI18n()
const { write } = useTripApi()
const status = ref<MeStatus | null>(null)
const state = ref<'' | 'sent' | 'limit' | 'mailError' | 'error'>('')
const busy = ref(false)
async function load() {
  try { status.value = await $fetch<MeStatus>('/api/v1/me', { cache: 'no-store', retry: 0 }) } catch { status.value = null }
}
async function send() {
  busy.value = true; state.value = ''
  try { await write('/api/v1/me/email-verification', {}); state.value = 'sent' }
  catch (e) {
    const p = e as { statusCode?: number; data?: { code?: string } }
    if (p.data?.code === 'EMAIL_ALREADY_VERIFIED') await load()
    else state.value = p.statusCode === 429 ? 'limit' : p.statusCode === 503 ? 'mailError' : 'error'
  }
  finally { busy.value = false }
}
onMounted(load)
</script>
<template>
  <section v-if="status" id="email">
    <h2>{{ t('verify.title') }}</h2>
    <p v-if="status.emailVerified">✓ {{ t('verify.verified') }}</p>
    <template v-else>
      <p>{{ t(status.emailVerificationRequired ? 'verify.pending' : 'verify.optional') }}</p>
      <button type="button" data-testid="send-verification" :disabled="busy" @click="send">{{ t('verify.send') }}</button>
      <p v-if="state" :role="state === 'sent' ? 'status' : 'alert'">{{ t(state === 'error' ? 'error' : 'verify.' + state) }}</p>
    </template>
  </section>
</template>
