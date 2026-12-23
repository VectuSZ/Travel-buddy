<script setup lang="ts">
// Stage B2: password change for accounts with a local password. This session stays, all others end.
const { t } = useI18n()
const localePath = useLocalePath()
const { account } = useAuth()
const { write } = useTripApi()
const form = reactive({ current: '', next: '', confirmation: '' })
const busy = ref(false), done = ref(false), error = ref('')
const codes = ['INVALID_CREDENTIALS', 'PASSWORD_LENGTH', 'PASSWORD_MISMATCH', 'RATE_LIMITED']
async function change() {
  if (busy.value) return
  done.value = false; error.value = ''
  if (form.next.length < 12 || form.next.length > 1024) { error.value = 'PASSWORD_LENGTH'; return }
  if (form.next !== form.confirmation) { error.value = 'PASSWORD_MISMATCH'; return }
  busy.value = true
  try {
    await write('/api/v1/me/password', { currentPassword: form.current, newPassword: form.next })
    Object.assign(form, { current: '', next: '', confirmation: '' })
    done.value = true
  } catch (e) {
    const p = e as { statusCode?: number; data?: { code?: string } }
    if (p.data?.code === 'UNAUTHENTICATED') { account.value = null; await navigateTo(localePath('/login')); return }
    error.value = codes.includes(p.data?.code || '') ? p.data!.code! : 'UNKNOWN'
  } finally { busy.value = false }
}
</script>
<template><section id="password"><h2>{{ t('password.title') }}</h2><p>{{ t('password.hint') }}</p>
<form novalidate @submit.prevent="change"><fieldset :disabled="busy">
  <label>{{ t('password.current') }}<input v-model="form.current" name="currentPassword" type="password" autocomplete="current-password" maxlength="1024"></label>
  <label>{{ t('password.next') }}<input v-model="form.next" name="newPassword" type="password" autocomplete="new-password" maxlength="1024" aria-describedby="password-length"><small id="password-length">{{ t('auth.passwordLength') }}</small></label>
  <label>{{ t('password.confirmation') }}<input v-model="form.confirmation" name="newPasswordConfirmation" type="password" autocomplete="new-password" maxlength="1024"></label>
  <p v-if="error" role="alert">{{ t('password.errors.' + error) }}</p>
  <p v-if="done" role="status">✓ {{ t('password.done') }}</p>
  <button type="submit">{{ t('password.submit') }}</button>
</fieldset></form></section></template>
<style scoped>[role=alert]{color:#9b2525;font-weight:600}[role=status]{color:#14532d;font-weight:600}</style>
