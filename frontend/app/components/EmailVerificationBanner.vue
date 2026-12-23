<script setup lang="ts">
// Shown when publishing or applying is refused with EMAIL_NOT_VERIFIED (PLAN-8 §6.1).
defineProps<{ message: string }>()
</script>
<template><FormNotice class="verification-banner"><EmailVerificationNotice :refusal="message" /></FormNotice></template>
<style scoped>.verification-banner{max-height:70vh}.verification-banner :deep(p){margin:.5rem 0}</style>
