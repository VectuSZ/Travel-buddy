<script setup lang="ts">
const { t, locale } = useI18n()
const localePath = useLocalePath()
const { account, ready, load, logout, post } = useAuth()
const phoneVerification = useRuntimeConfig().public.features.phoneVerification
const error = ref(false)
const confirmed = ref(false)
const password = ref('')
async function reauthenticateGoogle() {
  try {
    const result = await post('google/start', { reauthenticate: true, locale: locale.value }) as { url: string }
    window.location.assign(result.url)
  } catch { error.value = true }
}
const methods = ref<{password: boolean, google: boolean, enabled: boolean}>()
async function linkGoogle() {
  try {
    const result = await post('google/start', { link: true, locale: locale.value }) as { url: string }
    window.location.assign(result.url)
  } catch { error.value = true }
}
const deleting = ref(false)
// Stage 7A re-acceptance (gap 1): the deletion error is shown next to the button with a specific reason,
// and a successful deletion ends on a confirmation page instead of a silent redirect.
const deleteError = ref('')
const deleteErrorBox = ref<HTMLElement | null>(null)
const deleteCodes = ['INVALID_CREDENTIALS', 'RATE_LIMITED', 'REAUTHENTICATION_REQUIRED', 'GOOGLE_IDENTITY_MISMATCH', 'LAST_ADMIN']
async function deleteAccount() {
  if (!confirmed.value || deleting.value) return
  deleting.value = true
  deleteError.value = ''
  try { if (password.value) await post('reauthenticate', { password: password.value });
    password.value = '';
    const csrf = await $fetch<{ token: string }>('/api/v1/auth/csrf', { cache: 'no-store', retry: 0 });
    await $fetch('/api/v1/me', { method: 'DELETE', headers: { 'X-CSRF-TOKEN': csrf.token }, retry: 0 }); account.value = null; await navigateTo(localePath('/account-deleted')) }
  catch (e) {
    const x = e as { statusCode?: number; data?: { code?: string } }
    const code = x.data?.code || (x.statusCode === 429 ? 'RATE_LIMITED' : '')
    deleteError.value = deleteCodes.includes(code) ? code : 'UNKNOWN'
    await nextTick(); deleteErrorBox.value?.focus()
  }
  finally { deleting.value = false }
}
onMounted(async () => {
  try { await load(); if (!account.value) await navigateTo(localePath('/login'))
    else methods.value = await $fetch<{password: boolean, google: boolean, enabled: boolean}>('/api/v1/auth/google/methods', { cache: 'no-store' }) }
  catch { error.value = true }
})
async function signOut() {
  try { await logout(); await navigateTo(localePath('/login')) }
  catch { error.value = true }
}
useHead({ title: () => t('auth.account'), meta: [{ name: 'robots', content: 'noindex' }] })
</script>
<template><h1>{{ t('auth.account') }}</h1><ClientOnly><p v-if="error" role="alert">{{ t('error') }}</p><template v-if="account"><p>{{ account.email }}</p><button data-testid="logout" @click="signOut">{{ t('auth.logout') }}</button><section v-if="methods">
  <h2>{{ t('google.methods') }}</h2>
  <p>{{ t(methods.password ? 'google.passwordOn' : 'google.passwordOff') }}</p>
  <p>{{ t(methods.google ? 'google.connected' : 'google.disconnected') }}</p>
  <button v-if="methods.enabled && methods.password && !methods.google" @click="linkGoogle">{{ t('google.link') }}</button>
</section><PasswordChange v-if="methods?.password" /><EmailVerificationNotice /><PhoneVerificationSection v-if="phoneVerification" /><ProfileEditor /><section><h2>{{ t("deletion.title") }}</h2><p>{{ t("deletion.warning") }}</p><label v-if="methods?.password">{{ t("deletion.password") }}<input v-model="password" type="password" autocomplete="current-password"></label><button v-if="methods?.google && methods.enabled" @click="reauthenticateGoogle">{{ t("deletion.google") }}</button><label><input v-model="confirmed" type="checkbox"> {{ t("deletion.confirm") }}</label><div v-if="deleteError" ref="deleteErrorBox" role="alert" tabindex="-1" class="delete-error">✕ {{ t('deletion.errors.' + deleteError) }}</div><button :disabled="!confirmed || deleting" @click="deleteAccount">{{ t("deletion.title") }}</button></section></template><p v-else-if="!ready">{{ t('loading') }}</p></ClientOnly></template>
<style scoped>
.delete-error{margin:12px 0;padding:12px 16px;border-radius:8px;font-weight:600;background:#fdecea;border:2px solid #b42318;color:#7a1a12}
.delete-error:focus{outline:3px solid #b42318;outline-offset:2px}
</style>
