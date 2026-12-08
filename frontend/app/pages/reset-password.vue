<script setup lang="ts">
const { t } = useI18n()
const appName = useAppName()
useHead({ title: () => t('auth.reset') + ' — ' + appName, meta: [{ name: 'robots', content: 'noindex' }] })
</script>
<template><AuthForm mode="reset" /></template>
