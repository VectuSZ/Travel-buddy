<script setup lang="ts">
import type {PublicProfile} from '../../shared/profile'
const props=defineProps<{tripId:string;capacity:number;remainingPlaces:number}>(),{t}=useI18n()
const {data,refresh}=await useFetch<PublicProfile[]>(()=>'/api/v1/trips/'+props.tripId+'/participants')
const expanded=ref(false),path=useLocalePath()
watch(()=>props.remainingPlaces,()=>refresh())
</script>
<template><section><h2>{{ t('applications.participants') }}</h2><p>{{ data?.length ?? capacity - remainingPlaces }}/{{ capacity }} {{ t('owner.peopleCount') }} <span v-if="remainingPlaces===0">{{ t('applications.full') }}</span></p><button type="button" :aria-expanded="expanded" @click="expanded=!expanded">{{ t(expanded?'owner.hidePeople':'owner.showPeople') }}</button><ul v-if="expanded"><li v-for="(person,index) in data" :key="person.userId"><TravelerAvatar :person="person"/> <NuxtLink :to="path('/profiles/'+person.userId)">{{ person.displayName }}</NuxtLink> · {{ person.age }} <strong v-if="index===0">{{ t('owner.organizer') }}</strong><p>{{ person.bio }}</p></li></ul></section></template>
