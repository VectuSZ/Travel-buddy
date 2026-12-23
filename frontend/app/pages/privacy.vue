<script setup lang="ts">
const { t } = useI18n()
const phoneVerification = useRuntimeConfig().public.features.phoneVerification
usePublicHead('legal.privacy', 'legal.public', '/privacy', '/en/privacy')
</script>
<template><article><h1>{{ t('legal.privacy') }}</h1>
<p>{{ t('legal.intro') }}</p>
<p>{{ t('legal.operator') }}</p>
<p>{{ t('legal.public') }}</p>
<p>{{ t('legal.private') }}</p>
<p>{{ t('legal.verification') }}</p>
<p v-if="phoneVerification">{{ t('legal.phone') }}</p>
<p>{{ t('legal.preferences') }}</p>
<p>{{ t('legal.photos') }}</p>
<p>{{ t('legal.notifications') }}</p>
<p>{{ t('legal.applicationMail') }}</p>
<p>{{ t('legal.proposals') }}</p>
<p>{{ t('legal.reporter') }}</p>
<p>{{ t('legal.security') }}</p>
<p>{{ t('legal.rights') }}</p>
<p>{{ t('legal.tripDeletion') }}</p>
<p>{{ t('legal.deletion') }}</p>
<p>{{ t('legal.retention') }}</p>
<p>{{ t('legal.reports') }}</p>
</article></template>
