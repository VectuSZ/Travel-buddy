<script setup lang="ts">
import type { PublicProfile } from '../../../shared/profile'
const { t } = useI18n()
const route = useRoute()
const localePath=useLocalePath()
const { data, error, status } = await useFetch<PublicProfile>(() => '/api/v1/profiles/'+route.params.id)
if(error.value && import.meta.server) setResponseStatus(error.value.statusCode===404?404:502)
useHead({title:() => data.value?.displayName || t('profile.public'),meta:[{name:'robots',content:'noindex'}]})
</script>
<template><NuxtLink v-if="data&&!data.moderator" :to="localePath('/report')+'?user='+route.params.id">{{ t('moderation.report') }}</NuxtLink><p v-if="status==='pending'">{{ t('loading') }}</p><p v-else-if="error" role="alert">{{ t(error.statusCode===404?'profile.notFound':'error') }}</p><PublicTravelerProfile v-else-if="data" :person="data"/></template>
