<script setup lang="ts">
// Stage 8A2: optional phone confirmation. The full number is never returned by the API.
const { t } = useI18n()
const { write } = useTripApi()
const last2 = ref<string | null>(null)
const loaded = ref(false)
const phone = ref('')
const code = ref('')
const sent = ref(false)
const busy = ref(false)
const message = ref('')
async function load() {
  try { last2.value = (await $fetch<{ phoneLast2: string | null }>('/api/v1/me', { cache: 'no-store', retry: 0 })).phoneLast2; loaded.value = true } catch { loaded.value = false }
}
function problem(e: unknown) {
  const p = e as { statusCode?: number; data?: { code?: string } }
  const known = ['INVALID_PHONE', 'PHONE_UNAVAILABLE', 'SMS_UNAVAILABLE', 'CODE_INVALID', 'CODE_EXPIRED', 'CODE_ATTEMPTS']
  message.value = known.includes(p.data?.code || '') ? 'phone.errors.' + p.data!.code : p.statusCode === 429 ? 'phone.errors.RATE_LIMITED' : 'error'
}
async function send() {
  busy.value = true; message.value = ''
  try { await write('/api/v1/me/phone-verification', { phone: phone.value }); sent.value = true; message.value = 'phone.sent' } catch (e) { problem(e) } finally { busy.value = false }
}
async function confirm() {
  busy.value = true; message.value = ''
  try { await write('/api/v1/me/phone-verification/confirm', { code: code.value }); sent.value = false; phone.value = ''; code.value = ''; message.value = 'phone.verified'; await load() } catch (e) { problem(e) } finally { busy.value = false }
}
async function remove() {
  busy.value = true; message.value = ''
  try {
    const csrf = await $fetch<{ token: string }>('/api/v1/auth/csrf', { cache: 'no-store', retry: 0 })
    await $fetch('/api/v1/me/phone-verification', { method: 'DELETE', headers: { 'X-CSRF-TOKEN': csrf.token }, retry: 0 }); await load()
  } catch (e) { problem(e) } finally { busy.value = false }
}
onMounted(load)
</script>
<template>
  <section v-if="loaded" id="phone">
    <h2>{{ t('phone.title') }}</h2>
    <p>{{ t('phone.intro') }}</p>
    <template v-if="last2">
      <p>✓ {{ t('phone.confirmed', { last2 }) }}</p>
      <button type="button" :disabled="busy" @click="remove">{{ t('phone.remove') }}</button>
    </template>
    <form v-else @submit.prevent="sent ? confirm() : send()">
      <label>{{ t('phone.number') }}<input v-model="phone" name="phone" type="tel" autocomplete="tel" maxlength="20" placeholder="+48 600 000 000" :disabled="sent" required></label>
      <label v-if="sent">{{ t('phone.code') }}<input v-model="code" name="code" inputmode="numeric" autocomplete="one-time-code" pattern="[0-9]{6}" maxlength="6" required></label>
      <button type="submit" :disabled="busy">{{ t(sent ? 'phone.confirm' : 'phone.send') }}</button>
      <button v-if="sent" type="button" :disabled="busy" @click="sent = false; code = ''">{{ t('phone.change') }}</button>
    </form>
    <p v-if="message" :role="message.startsWith('phone.errors') || message === 'error' ? 'alert' : 'status'">{{ t(message) }}</p>
  </section>
</template>
