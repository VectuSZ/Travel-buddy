<script setup lang="ts">
definePageMeta({key:route=>route.path})
useHead({meta:[{name:"robots",content:"noindex"}]})
import type {PublicProfile,Contacts} from '../../../shared/profile'
const id=String(useRoute().params.id),url='/api/v1/trips/'+id
interface Group {consent:boolean;members:{profile:PublicProfile;contacts:Contacts|null}[]}
const group=ref<Group|null>(null)
const error=ref(false),{write}=useTripApi(),path=useLocalePath()
async function load(consent=false){
 try{group.value=consent?await write<Group>(url+'/group-consent',{}):await $fetch<Group>(url+'/group',{cache:'no-store'});error.value=false}
 catch{group.value=null;error.value=true}
}
onMounted(()=>load())
</script>
<template><section><NuxtLink :to="path('/trips/'+id)">{{ $t('owner.public') }}</NuxtLink><h1>{{ $t('applications.group') }}</h1>
<p v-if="error" role="alert">{{ $t('applications.errors.CONTACT_FORBIDDEN') }}</p>
<template v-if="group"><div v-if="!group.consent"><p>{{ $t('applications.notice') }}</p><button @click="load(true)">{{ $t('applications.share') }}</button></div>
<section v-for="(member,i) in group.members" :key="member.profile.userId"><PublicTravelerProfile :person="member.profile" embedded><template v-if="i===0" #role>{{ $t('owner.organizer') }}</template></PublicTravelerProfile><template v-if="member.contacts"><p v-for="channel in Object.values(member.contacts).filter(Boolean)" :key="String(channel)">{{ channel }}</p></template></section></template></section></template>
