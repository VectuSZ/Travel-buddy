<script setup lang="ts">
// Stage 7A re-acceptance (gap 1): confirmation after a successful account deletion request.
const { t } = useI18n()
const localePath = useLocalePath()
useHead({ title: () => t('deletion.done.title'), meta: [{ name: 'robots', content: 'noindex' }] })
</script>
<template>
  <article>
    <h1>{{ t('deletion.done.title') }}</h1>
    <p role="status">{{ t('deletion.done.text') }}</p>
    <NuxtLink :to="localePath('/')">{{ t('deletion.done.home') }}</NuxtLink>
  </article>
</template>
