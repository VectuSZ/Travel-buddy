<script setup lang="ts">
// Stage 8A1: the token travels in the URL fragment, so it never reaches server logs or Referer headers.
const { t } = useI18n()
const localePath = useLocalePath()
const { write } = useTripApi()
const appName = useAppName()
useHead({ title: () => t('verify.pageTitle') + ' — ' + appName, meta: [{ name: 'robots', content: 'noindex' }] })
const state = ref<'working' | 'success' | 'invalid' | 'error'>('working')
onMounted(async () => {
  const token = new URLSearchParams(window.location.hash.slice(1)).get('token') || ''
  history.replaceState(null, '', window.location.pathname)
  if (!/^[A-Za-z0-9_-]{43}$/.test(token)) { state.value = 'invalid'; return }
  try { await write('/api/v1/auth/email-verification/confirm', { token }); state.value = 'success' }
  catch (e) { state.value = (e as { statusCode?: number }).statusCode === 400 ? 'invalid' : 'error' }
})
</script>
<template>
  <article>
    <h1>{{ t('verify.pageTitle') }}</h1>
    <p :role="state === 'working' || state === 'success' ? 'status' : 'alert'">{{ t(state === 'error' ? 'error' : 'verify.' + state) }}</p>
    <NuxtLink v-if="state !== 'working'" :to="localePath('/account') + '#email'">{{ t('verify.goToAccount') }}</NuxtLink>
  </article>
</template>
