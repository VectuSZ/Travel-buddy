<script setup lang="ts">
import {countryName} from '~/utils/countries'
import {tripUrl} from '~/utils/tripUrl'
import type {Trip} from '../../../../shared/trip'
defineI18nRoute({paths:{pl:'/pl/wyprawy/[id]/[[slug]]',en:'/trips/[id]/[[slug]]'}})
const {account,ready}=useAuth()
const viewer=ref<string|null>(null)
watch(account,async (session,_,cleanup)=>{let current=true;cleanup(()=>{current=false});viewer.value=null;if(session){const me=await $fetch<{userId:string}>('/api/v1/me',{cache:'no-store'}).catch(()=>null);if(current)viewer.value=me?.userId??null}},{immediate:true})
const path=useLocalePath()
const route=useRoute(),{t,locale}=useI18n()
const {data,error,refresh}=await useFetch<Trip & {remainingPlaces:number}>(()=>'/api/v1/trips/'+route.params.id)
if(error.value)throw createError({statusCode:error.value.statusCode===404?404:502,statusMessage:t('missing')})
if(data.value&&route.path!==tripUrl(data.value,locale.value))await navigateTo(tripUrl(data.value,locale.value),{redirectCode:301,replace:true})
const siteUrl=useRuntimeConfig().public.siteUrl
const canonical=computed(()=>siteUrl+ (data.value?tripUrl(data.value,data.value.contentLanguage==='en'?'en':'pl'):''))
const appName=useAppName()
useHead(()=>({title:(data.value?.title||t('trips'))+' — '+appName,link:[{rel:'canonical',href:canonical.value}],meta:[{name:'description',content:data.value?.description.slice(0,160)||''},{property:'og:title',content:data.value?.title||''},{property:'og:description',content:data.value?.description.slice(0,160)||''},{property:'og:url',content:canonical.value},{property:'og:type',content:'article'}]}))
</script>
<template><NuxtLink :to="locale==='en'?'/en/trips':'/pl/wyprawy'">{{ t('back') }}</NuxtLink>
<NuxtLink v-if="data" :to="(locale==='en'?'/en/report':'/report')+'?trip='+data.id">{{ t('moderation.report') }}</NuxtLink><article v-if="data"><h1 :lang="data.contentLanguage">{{ data.title }}</h1><strong class="trip-status" :class="{available:data.status==='OPEN' && data.remainingPlaces>0}">{{ t(data.status==='OPEN' && data.remainingPlaces===0 ? 'applications.full' : 'owner.'+data.status) }}</strong>
<div v-if="data.photos.length" class="gallery"><img v-for="(photo,i) in data.photos" :key="photo" :src="'/api/v1/trips/'+data.id+'/photos/'+photo" :alt="data.title+' ('+(i+1)+')'"></div>
<p v-if="data.organizer"><TravelerAvatar :person="data.organizer"/> {{ t('owner.organizer') }} · <NuxtLink :to="path('/profiles/'+data.organizer.userId)">{{ data.organizer.displayName }}</NuxtLink></p>
<p>{{ data.locations.map(l=>countryName(l.countryCode,locale)+(l.city?' ('+l.city+')':'')).join(' → ') }}</p>
<p>{{ t('owner.range',{from:tripDate(data.startDate,locale),to:tripDate(data.endDate,locale)}) }}</p><p v-if="data.dateMode==='FLEXIBLE'">{{ t('search.flexible') }}</p><p>{{ data.budgetMin }}–{{ data.budgetMax }} PLN · {{ t('search.perPerson') }}</p>
<p :lang="data.contentLanguage">{{ data.description }}</p></article><ParticipantsList v-if="data" :trip-id="data.id" :capacity="data.targetPeople" :remaining-places="data.remainingPlaces" /><ClientOnly><ApplicationsPanel v-if="data && ready && (!account || (viewer && viewer!==data.organizer?.userId))" :key="data.id+viewer" :trip-id="data.id" :trip-status="data.status" :remaining-places="data.remainingPlaces" @availability-changed="refresh()" /></ClientOnly></template>

<style scoped>
.gallery img{max-width:100%;max-height:25rem;object-fit:contain}h1{margin-bottom:.5rem}.trip-status{display:inline-block;padding:.25rem .8rem;border-radius:1rem;background:#e4e6e6;color:#353d3b}.available{background:#d8efdf;color:#17562b}
</style>
