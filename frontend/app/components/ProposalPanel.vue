<script setup lang="ts">
const props=defineProps<{tripId:string;organizer?:boolean;editable?:boolean}>()
const emit=defineEmits<{edit:[fields:Record<string,unknown>,baseVersion:number];changed:[]}>()
const {write}=useTripApi(),url='/api/v1/trips/'+props.tripId+'/proposal'
interface Proposal {voted:boolean;voters:{name:string;approved:boolean}[];revision:string;baseVersion:number;current:Record<string,unknown>;proposed:Record<string,unknown>}
const proposal=ref<Proposal|null>(null),feedback=ref('')
const {t}=useI18n()
const busy=ref(false)
async function load(){proposal.value=await $fetch<Proposal|null>(url,{cache:'no-store'})}
async function decide(action:string){
 if(!proposal.value || busy.value)return
 busy.value=true
 try{await write(url+'/'+proposal.value.revision+'/'+action,{});feedback.value=t('applications.recorded');emit('changed')}
 catch{feedback.value=t('owner.conflict')}
 try{await load()}catch{feedback.value=t('error')}finally{busy.value=false}
}
function format(key:string,value:unknown):string{
 if(key==='locations' && Array.isArray(value))return value.map(l=>[l.countryCode,l.city].filter(Boolean).join(' · ')).join(' → ')
 if(key==='styles' && Array.isArray(value))return value.map(s=>t('profile.styleLabels.'+s)).join(', ')
 return value==null?'—':String(value)
}
onMounted(()=>load().catch(()=>{feedback.value=t('error')}))
</script>
<template><section v-if="proposal" class="proposal"><h3>{{ $t('applications.proposal') }}</h3>
<p>{{ $t(proposal.voted?'updates.waiting':'updates.provisional') }}</p>
<template v-if="!proposal.voted"><dl><template v-for="(value,key) in proposal.proposed" :key="key"><template v-if="JSON.stringify(value)!==JSON.stringify(proposal.current[key])"><dt>{{ $t(key==='styles'?'profile.styles':'owner.'+key) }}</dt><dd v-if="key==='photos'"><span v-for="photo in (proposal.current[key] as string[])" :key="photo"><img :src="'/api/v1/trips/'+tripId+'/photos/'+photo" alt=""></span> → <span v-for="photo in (value as string[])" :key="photo"><img :src="url+'/photos/'+photo" alt=""></span></dd><dd v-else>{{ format(key,proposal.current[key]) }} → {{ format(key,value) }}</dd></template></template></dl>
<button v-if="editable" @click="emit('edit',proposal.proposed,proposal.baseVersion)">{{ $t('owner.edit') }}</button>
<button v-if="organizer" :disabled="busy" @click="decide('cancel')">{{ $t('owner.cancel') }}</button><template v-else><button :disabled="busy" @click="decide('approve')">{{ $t('applications.accept') }}</button> <button :disabled="busy" @click="decide('decline')">{{ $t('applications.reject') }}</button></template></template>
<ul v-if="organizer"><li v-for="(voter,index) in proposal.voters" :key="index">{{ voter.name }} · {{ $t(voter.approved?'applications.ACCEPTED':'applications.PENDING') }}</li></ul></section><p v-if="feedback" role="status">{{ feedback }}</p></template>
<style scoped>.proposal{background:#fff7e6;border:2px solid #9a6b22;border-radius:10px;padding:1rem;margin-block:1rem}.proposal h3{margin-top:0}.proposal button{margin:.25rem}dd{margin-inline:0;overflow-wrap:anywhere}img{max-width:7rem}</style>
