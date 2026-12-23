<script setup lang="ts">
import ConfirmDialog from './ConfirmDialog.vue'
const confirmation=ref<InstanceType<typeof ConfirmDialog>>()
interface Application {id:string;tripId:string;tripTitle:string;organizerId:string;applicantId:string;displayName:string;message:string;status:string;tripStatus:string;retryAllowed:boolean}
const props=defineProps<{tripId?:string;organizer?:boolean;tripStatus?:string;remainingPlaces?:number}>()
const emit=defineEmits<{availabilityChanged:[]}>()
const {t}=useI18n(),path=useLocalePath(),{write}=useTripApi()
const rows=ref<Application[]>([]),message=ref(''),busy=ref(false),error=ref(''),ready=ref(false),ack=ref(false),notice=ref(0)
async function load(){
 try{rows.value=await $fetch<Application[]>(props.organizer?'/api/v1/trips/'+props.tripId+'/applications':'/api/v1/me/applications',{cache:'no-store',retry:0});ready.value=true}
 catch(e){handle(e)}
}
function handle(e:unknown){const p=e as {statusCode?:number;data?:{code?:string}};error.value=p.statusCode===401?'session':p.data?.code||'error'}
async function action(action:string,row?:Application){
 if(busy.value)return
 if(action==='accept'&&!await confirmation.value?.ask(t('applications.notice'),t('applications.accept')))return
 if(action==='withdraw'&&!await confirmation.value?.ask(t('applications.withdrawQuestion')+(row?.status==='ACCEPTED'?' '+t('applications.leave'):''),t('applications.withdraw')))return
 busy.value=true;error.value=''
 try{
  if(action==='apply')await write('/api/v1/trips/'+props.tripId+'/applications',{message:message.value,groupConsent:ack.value})
  else await write('/api/v1/applications/'+row!.id+'/'+action,{})
  message.value='';ack.value=false;notice.value++;await load()
  emit('availabilityChanged')
 }catch(e){handle(e);notice.value++;await load();emit('availabilityChanged')}finally{busy.value=false}
}
const visible=computed(()=>props.tripId?rows.value.filter(a=>a.tripId===props.tripId):rows.value)
const sections=computed(()=>props.organizer?[
 {label:'applications.PENDING',rows:visible.value.filter(row=>row.status==='PENDING')},
 {label:'applications.history',rows:visible.value.filter(row=>row.status!=='PENDING')}
]:[{label:'applications.mine',rows:visible.value}])
onMounted(load)

</script>
<template><section><ConfirmDialog ref="confirmation"/>
<h2 v-if="organizer">{{ t(organizer?'applications.incoming':'applications.mine') }}</h2>
<EmailVerificationBanner v-if="error==='EMAIL_NOT_VERIFIED'" :key="'verify'+notice" :message="t('applications.errors.EMAIL_NOT_VERIFIED')"/>
<FormNotice v-else-if="error" :key="notice"><p role="alert">{{ t(error==='TRIP_FULL'&&organizer?'applications.fullDecision':'applications.errors.'+(['session','PROFILE_CONTACT_REQUIRED','TRIP_FULL','ALREADY_APPLIED','TRIP_CLOSED','OWN_TRIP','CONTACT_FORBIDDEN','APPLICATION_STATE','INVALID_MESSAGE','APPLICATION_LIMIT','PROPOSAL_PENDING'].includes(error)?error:'error')) }} <NuxtLink v-if="error==='session'" :to="path('/login')">{{ t('auth.login') }}</NuxtLink><NuxtLink v-if="error==='PROFILE_CONTACT_REQUIRED'" :to="path('/account')">{{ t('auth.account') }}</NuxtLink></p></FormNotice>
<template v-if="ready">
<form v-if="tripId&&tripStatus==='OPEN'&&(remainingPlaces||0)>0&&!organizer&&visible.every(row=>row.retryAllowed)" @submit.prevent="action('apply')">
<p>{{ t('applications.notice') }}</p>
<label>{{ t('applications.message') }}<textarea v-model="message" name="applicationMessage" required maxlength="2000" rows="5" /></label>
<label><input v-model="ack" type="checkbox" name="applicationConsent" required>{{ t('applications.ack') }}</label>
<button type="submit" :disabled="busy||!ack">{{ t('applications.apply') }}</button>
</form>
<div v-if="tripId&&!organizer&&visible.length"><p role="status">{{ t('applications.sent') }} · {{ t('applications.'+visible[0]!.status) }}</p><NuxtLink :to="path('/my-applications')">{{ t('applications.mine') }}</NuxtLink></div>
<template v-if="organizer||!tripId"><section v-for="group in sections" :key="group.label">
<h3 v-if="organizer">{{ t(group.label) }}</h3>
<article v-for="row in group.rows" :key="row.id">
<h3>{{ organizer&&row.status==='PENDING'?t('applications.request',{nick:row.displayName,title:row.tripTitle}):organizer?row.displayName:row.tripTitle }}</h3><p>{{ t('owner.'+row.tripStatus) }}</p><p>{{ t('applications.'+row.status) }}</p><p v-if="organizer&&row.status==='PENDING'">{{ row.message }}</p><NuxtLink v-if="organizer" :to="path('/profiles/'+row.applicantId)">{{ t('profile.view') }}</NuxtLink>
<NuxtLink :to="path('/trips/'+row.tripId)">{{ t('owner.public') }}</NuxtLink>
<template v-if="organizer&&row.status==='PENDING'"><p>{{ t('applications.notice') }}</p><button :disabled="busy||remainingPlaces===0" @click="action('accept',row)">{{ t('applications.accept') }}</button><button :disabled="busy" @click="action('reject',row)">{{ t('applications.reject') }}</button></template>
<button v-if="!organizer&&['PENDING','ACCEPTED'].includes(row.status)" :disabled="busy" @click="action('withdraw',row)">{{ t('applications.withdraw') }}</button>
<template v-if="row.status==='ACCEPTED'&&!organizer"><NuxtLink :to="path('/group/'+row.tripId)">{{ t('applications.group') }}</NuxtLink></template>
</article></section></template></template></section></template>
<style scoped>textarea{display:block;box-sizing:border-box;width:100%;padding:10px;border:1px solid #82998f;border-radius:6px;font:inherit}</style>
