<script setup lang="ts">
import type {PublicProfile} from '../../../shared/profile'
const id=String(useRoute().params.id),path=useLocalePath()
useHead({meta:[{name:'robots',content:'noindex'}]})
const {data,error}=await useFetch<PublicProfile[]>('/api/v1/trips/'+id+'/participants')
if(error.value)throw createError({statusCode:error.value.statusCode||502})
</script>
<template><section><NuxtLink :to="path('/trips/'+id)">{{ $t('owner.public') }}</NuxtLink><h1>{{ $t('applications.participants') }}</h1>
<PublicTravelerProfile v-for="(person,i) in data" :key="person.userId" :person="person" embedded><template v-if="i===0" #role><strong>{{ $t('owner.organizer') }}</strong></template></PublicTravelerProfile>
</section></template>
