<script setup lang="ts">
const confirmation=ref<InstanceType<typeof ConfirmDialog>>()
import ConfirmDialog from "./ConfirmDialog.vue"
import type {OwnedTrip} from '../../shared/owned-trip'
const {t}=useI18n(), path=useLocalePath()
const trips=ref<OwnedTrip[]>([]), loading=ref(true), error=ref(''),busy=ref('')
const {write}=useTripApi()
// Result of deleting a trip: the row is gone, so it is shown in the floating notice.
const deletion=ref<{ok:boolean;text:string}>(),attempt=ref(0)
async function load(showLoading=true){
 loading.value=showLoading;error.value=''
 try{trips.value=await $fetch<OwnedTrip[]>('/api/v1/me/trips',{cache:'no-store',retry:0})}
 catch(e){error.value=(e as {statusCode?:number}).statusCode===401?'session':'error'}
 finally{loading.value=false}
}
async function transition(trip:OwnedTrip, action:'close'|'unpublish'){
 if(busy.value || !await confirmation.value?.ask(t(action==='close'?'owner.confirmClose':'owner.confirmUnpublish'),t('owner.'+action)))return
 busy.value=trip.id;error.value=''
 try{await write<OwnedTrip>('/api/v1/trips/'+trip.id+'/'+action,{version:trip.version});await load()}
 catch(e){error.value=(e as {data?:{code?:string}}).data?.code==='TRIP_HAS_APPLICATIONS'?'hasApplications':(e as {statusCode?:number}).statusCode===401?'session':(e as {statusCode?:number}).statusCode===409?'conflict':'error'}
 finally{busy.value=''}
}
async function remove(trip:OwnedTrip){
 const title=trip.title||t('owner.untitled')
 if(busy.value || !await confirmation.value?.ask(t('owner.confirmDelete'),t('owner.delete'),{target:title,effect:t(trip.status==='DRAFT'?'owner.deleteDraftEffect':'owner.deleteEffect')}))return
 busy.value=trip.id;error.value='';deletion.value=undefined;attempt.value++
 try{await write('/api/v1/trips/'+trip.id,undefined,'DELETE');trips.value=trips.value.filter(row=>row.id!==trip.id);deletion.value={ok:true,text:t('owner.deleted',{title})};await load(false)}
 catch(e){
  const problem=e as {statusCode?:number;data?:{code?:string}}
  await load(false)
  if(problem.statusCode===401)error.value='session'
  else deletion.value={ok:false,text:t(problem.data?.code==='TRIP_HAS_PARTICIPANTS'?'owner.hasParticipants':problem.statusCode===404?'owner.missing':'owner.deleteFailed')}
 }finally{busy.value=''}
}
async function leave(trip:OwnedTrip){
 if(busy.value || !await confirmation.value?.ask(t('applications.leave'),t('applications.withdraw')))return
 busy.value=trip.id
 try{await write('/api/v1/applications/'+trip.applicationId+'/withdraw',{});await load()}
 catch{error.value='error'}finally{busy.value=''}
}
const route=useRoute()
onMounted(async()=>{
 await load()
 await nextTick()
 document.getElementById(route.hash.slice(1))?.scrollIntoView()
})
</script>
<template><ConfirmDialog ref="confirmation"/>
 <FormNotice v-if="deletion" :key="attempt"><span :role="deletion.ok?'status':'alert'">{{ deletion.ok?'✓':'✕' }} {{ deletion.text }}</span></FormNotice>
 <p v-if="loading" role="status">{{ t('loading') }}</p>
 <p v-if="error" role="alert">{{ t('owner.'+error) }} <NuxtLink v-if="error==='session'" :to="path('/login')">{{ t('auth.login') }}</NuxtLink><button v-else @click="load()">{{ t('retry') }}</button></p>
 <template v-if="!loading && error!=='session'">
 <NuxtLink :to="path('/my-trips/edit')">{{ t('owner.create') }}</NuxtLink>
 <p v-if="!trips.length">{{ t('owner.empty') }}</p>
 <article v-for="trip in trips" :key="trip.id" :id="'trip-'+trip.id"><h2>{{ trip.title || t('owner.untitled') }}</h2>
 <p><strong>{{ t(trip.role==='PARTICIPANT'?'updates.participant':'updates.organizer') }}</strong> · {{ t('owner.'+trip.status) }}</p>
 <template v-if="trip.role==='PARTICIPANT'">
 <NuxtLink :to="path('/trips/'+trip.id)">{{ t('owner.public') }}</NuxtLink>
 <button @click="leave(trip)" :disabled="!!busy">{{ t('applications.withdraw') }}</button>
 </template><template v-else>
 <NuxtLink :to="path('/my-trips/edit')+'?id='+trip.id">{{ t(trip.status==='CLOSED'?'owner.view':'owner.edit') }}</NuxtLink>
 <template v-if="trip.status!=='DRAFT'"><NuxtLink :to="path('/my-trips/applications/'+trip.id)">{{ t('applications.incoming') }}</NuxtLink> · <NuxtLink :to="path('/trips/'+trip.id)">{{ t('owner.public') }}</NuxtLink></template>
 <button v-if="trip.status==='OPEN'" :disabled="!!busy||trip.receivedApplication" @click="transition(trip,'unpublish')">{{ t('owner.unpublish') }}</button>
 <button v-if="trip.status==='OPEN'" :disabled="!!busy" @click="transition(trip,'close')">{{ t('owner.close') }}</button>
 <button :disabled="!!busy||trip.hasParticipants" :aria-describedby="trip.hasParticipants?'keep-'+trip.id:undefined" @click="remove(trip)">{{ t('owner.delete') }}</button>
 <p v-if="trip.status==='OPEN'&&trip.receivedApplication">{{ t('owner.hasApplications') }}</p>
 <p v-if="trip.hasParticipants" :id="'keep-'+trip.id">{{ t('owner.hasParticipants') }}</p>
 </template>
 <template v-if="trip.status!=='DRAFT'"><NuxtLink :to="path('/group/'+trip.id)">{{ t('applications.group') }}</NuxtLink>
 <ProposalPanel v-if="trip.status==='OPEN'" :trip-id="trip.id" :organizer="trip.role==='ORGANIZER'" @changed="load(false)"/></template>
 </article>
 </template>
</template>
