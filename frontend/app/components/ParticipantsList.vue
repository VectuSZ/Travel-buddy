<script setup lang="ts">
const props=defineProps<{tripId:string;capacity:number;remainingPlaces:number}>()
const path=useLocalePath()
const {data:count}=await useAsyncData(
 ()=> 'public-participant-count-'+props.tripId,
 async()=> (await $fetch<unknown[]>('/api/v1/trips/'+props.tripId+'/participants')).length,
 {watch:[()=>props.remainingPlaces]}
)
</script>
<template><section><h2>{{ $t('applications.participants') }}</h2>
<p>{{ count ?? props.capacity-props.remainingPlaces }}/{{ props.capacity }} {{ $t('owner.peopleCount') }}</p>
<NuxtLink :to="path('/participants/'+tripId)">{{ $t('owner.showPeople') }}</NuxtLink></section></template>
