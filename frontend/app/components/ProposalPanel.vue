<script setup lang="ts">
const props=defineProps<{tripId:string;organizer?:boolean;editable?:boolean}>()
const emit=defineEmits<{edit:[fields:Record<string,unknown>,baseVersion:number]}>()
const {write}=useTripApi(),url='/api/v1/trips/'+props.tripId+'/proposal'
interface Proposal {revision:string;baseVersion:number;current:Record<string,unknown>;proposed:Record<string,unknown>}
const proposal=ref<Proposal|null>(null),feedback=ref('')
const {t}=useI18n()
async function load(){proposal.value=await $fetch<Proposal|null>(url,{cache:'no-store'})}
async function decide(action:string){
 if(!proposal.value)return
 try{await write(url+'/'+proposal.value.revision+'/'+action,{});feedback.value=t('applications.recorded')}
 catch{feedback.value=t('owner.conflict')}
 await load()
}
function format(key:string,value:unknown):string{
 if(key==='locations' && Array.isArray(value))return value.map(l=>[l.countryCode,l.city].filter(Boolean).join(' · ')).join(' → ')
 if(key==='styles' && Array.isArray(value))return value.map(s=>t('profile.styleLabels.'+s)).join(', ')
 return value==null?'—':String(value)
}
onMounted(load)
</script>
<template><section v-if="proposal"><h3>{{ $t('applications.proposal') }}</h3>
<dl><template v-for="(value,key) in proposal.proposed" :key="key"><template v-if="JSON.stringify(value)!==JSON.stringify(proposal.current[key])"><dt>{{ $t(key==='styles'?'profile.styles':'owner.'+key) }}</dt><dd v-if="key==='photos'"><span v-for="photo in (proposal.current[key] as string[])" :key="photo"><img :src="'/api/v1/trips/'+tripId+'/photos/'+photo" alt=""></span> → <span v-for="photo in (value as string[])" :key="photo"><img :src="url+'/photos/'+photo" alt=""></span></dd><dd v-else>{{ format(key,proposal.current[key]) }} → {{ format(key,value) }}</dd></template></template></dl>
<button v-if="editable" @click="emit('edit',proposal.proposed,proposal.baseVersion)">{{ $t('owner.edit') }}</button>
<button v-if="organizer" @click="decide('cancel')">{{ $t('owner.cancel') }}</button><template v-else><button @click="decide('approve')">{{ $t('applications.accept') }}</button> <button @click="decide('decline')">{{ $t('applications.reject') }}</button></template></section><p v-if="feedback" role="status">{{ feedback }}</p></template>
<style scoped>dd{margin-inline:0;overflow-wrap:anywhere}img{max-width:7rem}</style>
