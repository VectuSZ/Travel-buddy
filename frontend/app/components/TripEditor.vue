<script setup lang="ts">
const confirmation=ref<InstanceType<typeof ConfirmDialog>>()
import ConfirmDialog from "./ConfirmDialog.vue"
import {languageCodes,selectableStyles} from '~/utils/profileCodes'
import type {OwnedTrip,TripFields} from '../../shared/owned-trip'
const {t}=useI18n(),path=useLocalePath(),route=useRoute()
const {write}=useTripApi()
const id=ref(typeof route.query.id==='string'?route.query.id:''),version=ref(0),state=ref('DRAFT')
const loading=ref(true),loaded=ref(false),busy=ref(false),error=ref(''),saved=ref(false)
const noticeAttempt=ref(0)
const occupied=ref(1),editingProposal=ref(false)
function editProposal(fields:Record<string,unknown>,baseVersion:number){
 if(version.value!==baseVersion){error.value='conflict';return}
 fill({...payload(),...fields,id:id.value,status:'OPEN',version:baseVersion} as OwnedTrip)
 editingProposal.value=true
}
async function publish(){
 if(await confirmation.value?.ask(t('owner.confirmPublish'),t('owner.publishTrip')))await save(true)
}
const errors=ref<Record<string,string>>({})
const form=reactive({title:'',itinerary:'',lookingFor:'',contentLanguage:'',dateMode:'',dateFrom:'',dateTo:'',durationDays:'' as string|number,targetPeople:'' as string|number,budgetMin:'' as string|number,budgetMax:'' as string|number,styles:[] as string[],locations:[] as {countryCode:string;city:string}[]})
const readingPhotos=ref(false)
const photos=ref<string[]>([])
const textFields=['title','itinerary','lookingFor'] as const
const numberFields=['durationDays','targetPeople','budgetMin','budgetMax'] as const
const legacyZero=reactive({budgetMin:false,budgetMax:false})
function preserveLegacyAmount(key:'budgetMin'|'budgetMax',value:number|null){
 return state.value==='OPEN' && legacyZero[key] && value===0
}
function fill(data:OwnedTrip){
 editingProposal.value=false
 for(const key of ['budgetMin','budgetMax'] as const)legacyZero[key]=data[key]===0
 photos.value=[...data.photos];id.value=data.id;version.value=data.version;state.value=data.status
 for(const key of textFields)form[key]=data[key]||''
 for(const key of ['contentLanguage','dateMode','dateFrom','dateTo'] as const)form[key]=data[key]||''
 for(const key of numberFields)form[key]=data[key]??''
 form.styles=[...data.styles];form.locations=data.locations.map(l=>({countryCode:l.countryCode,city:l.city||''}))
}
function handle(e:unknown){
 const problem=e as {statusCode?:number;data?:{code?:string}}
 const code=problem.data?.code||''
 if(problem.statusCode===401){error.value='session';useAuth().account.value=null}
 else if(code==='TRIP_VERSION_CONFLICT')error.value='conflict'
 else if(code==='INVALID_PROFILE_CONTACT_REQUIRED')error.value='profileContact'
 else if(code==='EMAIL_NOT_VERIFIED')error.value='emailNotVerified'
 else if(code==='INVALID_PHOTOS')error.value='photoError'
 else if(code==='INVALID_EMPTY_DRAFT')error.value='emptyDraft'
 else if(code==='INVALID_PROFILE_REQUIRED')error.value='profile'
 else if(code==='INVALID_CONTACT_REQUIRED')error.value='contact'
 else if(problem.statusCode===429)error.value='limit'
 else if(problem.statusCode===404)error.value='missing'
 else if(code==='TRIP_TERMS_LOCKED')error.value='termsLocked'
 else if(problem.statusCode===409)error.value='stateConflict'
 else{
  error.value='error'
  const field=code.replace('INVALID_','')
  const aliases:Record<string,string[]>={DATES:['dateFrom','dateTo','durationDays'],BUDGET:['budgetMin','budgetMax'],COUNTRY:['locations'],CITY:['locations'],LOCATIONS:['locations'],STYLES:['styles'],TARGET_PEOPLE:['targetPeople'],CONTENT_LANGUAGE:['contentLanguage'],DATE_MODE:['dateMode']}
  if(code.startsWith('INVALID_'))for(const key of aliases[field]||[field])errors.value[key]='invalid'
 }
}
async function load(){
 loading.value=true;error.value=''
 try{
  if(id.value)fill(await $fetch<OwnedTrip>('/api/v1/me/trips/'+id.value,{cache:'no-store',retry:0}))
  else await $fetch('/api/v1/auth/session',{cache:'no-store',retry:0})
  if(state.value==='OPEN'){
   const inventory=await $fetch<{targetPeople:number;remainingPlaces:number}>('/api/v1/trips/'+id.value)
   occupied.value=inventory.targetPeople-inventory.remainingPlaces
  }
  loaded.value=true;errors.value={};saved.value=false
 }catch(e){handle(e)}finally{loading.value=false}
}
function payload():TripFields{
 const num=(v:string|number)=>v===''?null:Number(String(v).replace(',','.'))
 return {photos:photos.value,title:form.title.trim()||null,itinerary:form.itinerary.trim()||null,lookingFor:form.lookingFor.trim()||null,contentLanguage:form.contentLanguage||null,dateMode:form.dateMode||null,dateFrom:form.dateFrom||null,dateTo:form.dateTo||null,durationDays:form.dateMode==='FLEXIBLE'?num(form.durationDays):null,targetPeople:num(form.targetPeople),budgetMin:num(form.budgetMin),budgetMax:num(form.budgetMax),styles:[...form.styles],locations:form.locations.map(l=>({countryCode:l.countryCode,city:l.city.trim()||null}))}
}
function validate(complete:boolean){
 const p=payload();errors.value={}
 if(complete){
  for(const key of ['title','itinerary','lookingFor','contentLanguage','dateMode','dateFrom','dateTo','targetPeople','budgetMin','budgetMax'] as const)if(p[key]===null)errors.value[key]='required'
  if(p.dateMode==='FLEXIBLE'&&p.durationDays===null)errors.value.durationDays='required'
  if(!p.styles.length)errors.value.styles='required'
  if(!p.locations.length)errors.value.locations='required'
 }
 for(const key of textFields)if(/[<>]/.test(form[key]))errors.value[key]='invalid'
 if(p.locations.some(l=>!l.countryCode || /[<>]/.test(l.city||'')))errors.value.locations='invalid'
 if(p.targetPeople!==null && (!Number.isInteger(p.targetPeople)||p.targetPeople<2||p.targetPeople>32767))errors.value.targetPeople='peopleError'
 if(p.targetPeople!==null && p.targetPeople<occupied.value)errors.value.targetPeople='capacityError'
 if(p.dateFrom&&p.dateTo&&p.dateFrom>p.dateTo)errors.value.dateTo='datesError'
 if(p.durationDays!==null && (!Number.isInteger(p.durationDays)||p.durationDays<1||p.durationDays>32767||(p.dateFrom&&p.dateTo&&p.durationDays>(Date.parse(p.dateTo)-Date.parse(p.dateFrom))/86400000+1)))errors.value.durationDays='durationError'
 for(const key of ['budgetMin','budgetMax'] as const)if(p[key]!==null && (!Number.isFinite(p[key])||p[key]!<0||p[key]!>99999999.99||Math.abs(p[key]!*100-Math.round(p[key]!*100))>0.00001))errors.value[key]='budgetError'
 for(const key of ['budgetMin','budgetMax'] as const)if(p[key]!==null && p[key]!<=0 && !preserveLegacyAmount(key,p[key]))errors.value[key]='positive'
 if(p.budgetMin!==null&&p.budgetMax!==null&&p.budgetMax>0&&p.budgetMin>p.budgetMax)errors.value.budgetMax='budgetError'
 return !Object.keys(errors.value).length
}
async function focusFirstError(){
 await nextTick()
 const group=document.querySelector('.field-error')?.closest('label,fieldset')
 group?.querySelector<HTMLElement>('input,textarea,select,button')?.focus()
}
async function save(publish=false){
 if(readingPhotos.value || busy.value || error.value==='conflict')return
 noticeAttempt.value++;error.value='';saved.value=false
 if(!validate(publish||state.value==='OPEN')){error.value='fields';await focusFirstError();return}
 busy.value=true
 try{
  const fields=payload()
  const body:Partial<TripFields>={...fields}
  for(const key of ['budgetMin','budgetMax'] as const)if(preserveLegacyAmount(key,fields[key]))delete body[key]
  const data=await write<OwnedTrip>(id.value?'/api/v1/trips/'+id.value:'/api/v1/trips',id.value?{...body,version:version.value}:body,id.value?'PATCH':'POST')
  fill(data)
  await navigateTo({path:path('/my-trips/edit'),query:{id:data.id}},{replace:true})
  if(publish)fill(await write<OwnedTrip>('/api/v1/trips/'+id.value+'/publish',{version:version.value}))
  saved.value=true
 }catch(e){
  handle(e)
  if(Object.keys(errors.value).length){error.value='fields';await focusFirstError()}
 }finally{busy.value=false}
}
async function close(){
 if(busy.value || !await confirmation.value?.ask(t('owner.confirmClose'),t('owner.close')))return
 busy.value=true;error.value=''
 try{fill(await write<OwnedTrip>('/api/v1/trips/'+id.value+'/close',{version:version.value}));saved.value=true}
 catch(e){handle(e)}finally{busy.value=false}
}
function move(index:number,delta:number){
 const next=index+delta
 if(next<0||next>=form.locations.length)return
 const [item]=form.locations.splice(index,1);if(item)form.locations.splice(next,0,item)
}
onMounted(load)
</script>
<template><ConfirmDialog ref="confirmation"/>
 <NuxtLink :to="path('/my-trips')">{{ t('owner.mine') }}</NuxtLink>
 <p v-if="loading" role="status">{{ t('loading') }}</p>
 <EmailVerificationBanner v-if="error==='emailNotVerified'" :key="'verify'+noticeAttempt" :message="t('owner.emailNotVerified')"/>
 <FormNotice :key="error+noticeAttempt" v-else-if="error" role="alert">{{ t('owner.'+error) }}
  <NuxtLink v-if="error==='session'" :to="path('/login')">{{ t('auth.login') }}</NuxtLink>
  <NuxtLink v-if="['profile','profileContact','contact'].includes(error)" :to="path('/account')+(error==='contact'?'#contacts':'#profile')">{{ t('owner.fixAccount') }}</NuxtLink>
  <NuxtLink v-if="error==='profileContact'" :to="path('/account')+'#contacts'">{{ t('profile.contacts') }}</NuxtLink>
  <button v-if="error==='conflict'||error==='stateConflict'" type="button" :disabled="busy" @click="load">{{ t('owner.reload') }}</button>
  <button v-if="!loaded&&error==='error'" type="button" @click="load">{{ t('retry') }}</button>
 </FormNotice>
 <template v-if="loaded">
 <p>{{ t('owner.'+state) }}</p><FormNotice :key="noticeAttempt" v-if="saved" role="status">{{ t(state==='DRAFT'?'owner.draftSaved':'owner.saved') }}</FormNotice>
 <NuxtLink v-if="id&&state!=='DRAFT'" :to="path('/trips/'+id)">{{ t('owner.public') }}</NuxtLink>
 <ProposalPanel v-if="occupied>1" :key="version" :trip-id="id" organizer editable @edit="editProposal"/><p v-if="occupied>1">{{ t('applications.voteHint') }}</p>
 <form novalidate @submit.prevent="save(false)"><fieldset :disabled="busy||state==='CLOSED'||loading">
 <PhotoPicker @reading="readingPhotos=$event" v-model="photos" :limit="5" :base="'/api/v1/trips/'+id+(editingProposal?'/proposal/photos/':'/photos/')"/>
 <label v-for="key in textFields" :key="key">{{ t('owner.'+key) }}
  <input v-if="key==='title'" v-model="form[key]" :name="key" maxlength="120">
  <textarea v-else v-model="form[key]" :name="key" :maxlength="key==='itinerary'?10000:2000" rows="4"/>
  <span v-if="errors[key]" class="field-error">{{ t('owner.'+errors[key]) }}</span>
 </label>
 <fieldset><legend>{{ t('owner.locations') }}</legend>
 <div v-for="(location,index) in form.locations" :key="index" class="location">
 <CountryPicker v-model="location.countryCode" name="countryCode" :label="t('owner.country')" />
 <label>{{ t('owner.city') }}<input v-model="location.city" name="city" maxlength="120"></label>
 <button type="button" :disabled="index===0" @click="move(index,-1)">{{ t('owner.up') }}</button>
 <button type="button" :disabled="index===form.locations.length-1" @click="move(index,1)">{{ t('owner.down') }}</button>
 <button type="button" @click="form.locations.splice(index,1)">{{ t('owner.remove') }}</button>
 </div>
 <button type="button" :disabled="form.locations.length>=50" @click="form.locations.push({countryCode:'',city:''})">{{ t('owner.addLocation') }}</button>
 <p v-if="errors.locations" class="field-error">{{ t('owner.'+errors.locations) }}</p>
 </fieldset>
 <label>{{ t('owner.contentLanguage') }}<select v-model="form.contentLanguage" name="contentLanguage"><option value="">{{ t('owner.choose') }}</option><option v-for="code in languageCodes" :key="code" :value="code">{{ t('profile.languageLabels.'+code) }}</option></select><span v-if="errors.contentLanguage" class="field-error">{{ t('owner.'+errors.contentLanguage) }}</span></label>
 <fieldset><legend>{{ t('profile.styles') }}</legend><label v-for="code in selectableStyles(form.styles)" :key="code" class="choice"><input v-model="form.styles" type="checkbox" name="styles" :value="code">{{ t('profile.styleLabels.'+code) }}</label><p v-if="errors.styles" class="field-error">{{ t('owner.'+errors.styles) }}</p></fieldset>
 <label>{{ t('owner.dateMode') }}<select v-model="form.dateMode" name="dateMode"><option value="">{{ t('owner.choose') }}</option><option value="EXACT">{{ t('owner.EXACT') }}</option><option value="FLEXIBLE">{{ t('owner.FLEXIBLE') }}</option></select><span v-if="errors.dateMode" class="field-error">{{ t('owner.'+errors.dateMode) }}</span></label>
 <label v-for="key in (['dateFrom','dateTo'] as const)" :key="key">{{ t('owner.'+key) }}<input v-model="form[key]" :name="key" type="date"><span v-if="errors[key]" class="field-error">{{ t('owner.'+errors[key]) }}</span></label>
 <template v-for="key in numberFields" :key="key"><label v-if="key!=='durationDays'||form.dateMode==='FLEXIBLE'">{{ t('owner.'+key) }}<NumericInput v-model="form[key]" :name="key" :min="key.startsWith('budget')?0.01:key==='targetPeople'?Math.max(2,occupied):1" :max="key.startsWith('budget')?99999999.99:32767" :step="key.startsWith('budget')?0.01:1"/><small v-if="key==='targetPeople'">{{ t('owner.peopleHint') }}</small><span v-if="errors[key]" class="field-error">{{ t('owner.'+errors[key]) }}</span></label></template>
 <button type="submit" :disabled="readingPhotos||error==='conflict'">{{ t(state==='DRAFT'?'owner.saveDraft':occupied>1?'applications.submitChanges':'owner.save') }}</button>
 <button v-if="state==='DRAFT'" type="button" :disabled="readingPhotos||error==='conflict'" @click="publish()">{{ t('owner.publish') }}</button>
 </fieldset></form>
 <button v-if="state==='OPEN'" type="button" :disabled="busy" @click="close">{{ t('owner.close') }}</button>
 </template>

</template>
<style scoped>textarea,select{box-sizing:border-box;width:100%;font:inherit;padding:10px}.choice{display:inline-flex;gap:6px;margin:8px}.field-error{display:block;color:#9b2525}.location{padding:12px;border:1px solid #ccc;margin:12px 0}button{margin:6px}small{display:block}</style>
