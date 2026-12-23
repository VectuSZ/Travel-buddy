<script setup lang="ts">
definePageMeta({key:route=>route.fullPath})
useHead({meta:[{name:"robots",content:"noindex"}]})
const id=String(useRoute().params.id),path=useLocalePath()
const trip=ref<{title:string;targetPeople:number}|null>(null),occupied=ref(0),failed=ref(false),signedOut=ref(false)
async function load(){
 // Both answers first: showing the trip earlier flashed "0/4" before the real number.
 try{const [own,inventory]=await Promise.all([$fetch<{title:string;targetPeople:number}>('/api/v1/me/trips/'+id,{cache:'no-store'}),$fetch<{remainingPlaces:number}>('/api/v1/trips/'+id)])
 trip.value=own;occupied.value=own.targetPeople-inventory.remainingPlaces;failed.value=false}
 catch(e){signedOut.value=(e as {statusCode?:number}).statusCode===401;failed.value=true}
}
onMounted(load)
</script>
<template><NuxtLink :to="path('/my-trips')">{{ $t('owner.mine') }}</NuxtLink><p v-if="signedOut" role="alert">{{ $t('applications.errors.session') }} <NuxtLink :to="path('/login')">{{ $t('auth.login') }}</NuxtLink></p><p v-else-if="failed">{{ $t('owner.missing') }}</p>
<section v-else-if="trip"><h1>{{ trip.title }}</h1><p>{{ occupied }}/{{ trip.targetPeople }}</p><NuxtLink :to="path('/group/'+id)">{{ $t('applications.group') }}</NuxtLink>
<ApplicationsPanel organizer :trip-id="id" :remaining-places="trip.targetPeople-occupied" @availability-changed="load"/>
<ProposalPanel :trip-id="id" @changed="load" organizer/></section></template>
