<script setup lang="ts">
import ConfirmDialog from './ConfirmDialog.vue'
interface Reporter {kind:'USER'|'GUEST'|'NONE';userId:string|null;name:string|null;email:string|null}
interface Report {id:string;targetTripId:string|null;targetUserId:string|null;targetLabel:string;targetContent:string;targetStatus:string;targetUrl:string;category:string;description:string;status:string;resolutionReason:string|null;reporter:Reporter;removedTripOrganizer:{userId:string;name:string|null}|null}
type Tab='trips'|'users'
const {t}=useI18n(),{write}=useTripApi(),route=useRoute(),router=useRouter(),localePath=useLocalePath()
const confirmation=ref<InstanceType<typeof ConfirmDialog>>()
const STATUSES=['OPEN','RESOLVED','DISMISSED','ALL']
const TARGETS:Record<Tab,string[]>={trips:['ALL','VISIBLE','HIDDEN'],users:['ALL','ACTIVE','BLOCKED']}
const KNOWN_ERRORS=['ADMIN_REQUIRED','INVALID_REPORT','REPORT_STATE','SELF_MODERATION','ACCOUNT_STATE','TARGET_STATE','TARGET_NOT_FOUND','REASON_REQUIRED']
// Tab and filters live in the URL, so a refresh keeps them (remark 6).
const pick=(value:unknown,allowed:string[],fallback:string)=>typeof value==='string'&&allowed.includes(value)?value:fallback
const tab=computed<Tab>(()=>route.query.tab==='users'?'users':'trips')
const status=computed(()=>pick(route.query.status,STATUSES,'OPEN'))
const target=computed(()=>pick(route.query.target,TARGETS[tab.value],'ALL'))
function setQuery(change:Record<string,string>){router.replace({query:{...route.query,...change}})}
function setTab(next:Tab){setQuery({tab:next,target:'ALL'})}

const rows=ref<Report[]>([]),loading=ref(false),allowed=ref(false),busy=ref(false),denied=ref('')
// One visible notice for results and errors, styled differently (remarks 2 and 5).
const notice=ref<{kind:'success'|'error';text:string}|null>(null)
function code(e:unknown){const p=e as {statusCode?:number;data?:{code?:string}};return p.statusCode===403&&!p.data?.code||p.statusCode===401?'ADMIN_REQUIRED':p.data?.code||'ERROR'}
function errorText(c:string){return t('moderation.errors.'+(KNOWN_ERRORS.includes(c)?c:'ERROR'))}
async function load(){
 loading.value=true
 try{
  rows.value=await $fetch<Report[]>('/api/v1/admin/reports',{query:{type:tab.value==='trips'?'TRIP':'USER',status:status.value,target:target.value},retry:0,cache:'no-store'})
  allowed.value=true;denied.value=''
 }catch(e){const c=code(e);if(c==='ADMIN_REQUIRED'){allowed.value=false;denied.value=c}else notice.value={kind:'error',text:errorText(c)}}
 finally{loading.value=false}
}
watch(()=>[tab.value,status.value,target.value],load)
onMounted(load)

const isTripAction=(action:string)=>['hide','unhide'].includes(action)
// The button is enabled only for a real state change (remark 4); the backend enforces the same rule (409 TARGET_STATE).
function enabled(row:Report,action:string){
 return {hide:row.targetStatus==='VISIBLE',unhide:row.targetStatus==='HIDDEN',block:row.targetStatus==='ACTIVE',unblock:row.targetStatus==='BLOCKED'}[action]??false
}
const targetActions=(row:Report)=>row.targetTripId?['hide','unhide']:row.targetUserId?['block','unblock']:[]
function targetName(row:Report){return row.targetLabel||t('moderation.targetRemoved')}
// Stage 7A re-acceptance (gap 3): the server stores '[removed]' after account deletion; show a translated note.
function shown(text:string|null){return text==='[removed]'?t('moderation.removedText'):text}
async function act(row:Report,action:string){
 if(busy.value||!confirmation.value)return
 const decision=['RESOLVED','DISMISSED'].includes(action)
 const kind=decision?'report':row.targetTripId?'trip':'user'
 const reason=await confirmation.value.askWithReason({
  title:t('moderation.confirm.'+action),
  action:t(decision?'moderation.action'+action:'moderation.'+action),
  target:t('moderation.confirmTarget.'+kind,{name:targetName(row)}),
  effect:t('moderation.effect.'+action),
  reasonLabel:t('moderation.reason'),
  reasonError:t('moderation.errors.REASON_REQUIRED'),
 })
 if(reason===null)return
 busy.value=true;notice.value=null
 try{
  const url=decision?'/api/v1/admin/reports/'+row.id+'/resolve':'/api/v1/admin/'+(isTripAction(action)?'trips/':'users/')+(row.targetTripId||row.targetUserId)+'/'+action
  await write(url,decision?{status:action,reason}:{reason})
  notice.value={kind:'success',text:t('moderation.done.'+action,{name:targetName(row)})}
  await load()
 }catch(e){notice.value={kind:'error',text:t('moderation.failed',{reason:errorText(code(e))})}}
 finally{busy.value=false}
}
</script>
<template>
<ConfirmDialog ref="confirmation"/>
<p v-if="denied" role="alert" class="notice notice-error">{{ errorText(denied) }}</p>
<div v-if="notice" :role="notice.kind==='error'?'alert':'status'" :class="['notice','notice-'+notice.kind]">
 <span>{{ notice.kind==='error'?'✕':'✓' }} {{ notice.text }}</span>
 <button type="button" :aria-label="t('moderation.closeNotice')" @click="notice=null">×</button>
</div>
<template v-if="allowed">
<div role="tablist" class="tabs">
 <button v-for="name in (['trips','users'] as Tab[])" :key="name" role="tab" type="button" :aria-selected="tab===name" @click="setTab(name)">{{ t('moderation.tabs.'+name) }}</button>
</div>
<div class="filters">
 <label>{{ t('moderation.status') }}<select :value="status" @change="setQuery({status:($event.target as HTMLSelectElement).value})"><option v-for="s in STATUSES" :key="s" :value="s">{{ t('moderation.filter.'+s) }}</option></select></label>
 <label>{{ t('moderation.targetState.'+tab) }}<select :value="target" @change="setQuery({target:($event.target as HTMLSelectElement).value})"><option v-for="s in TARGETS[tab]" :key="s" :value="s">{{ t('moderation.filter.'+s) }}</option></select></label>
</div>
<p class="hint">{{ t('moderation.filterHint') }}</p>
<p v-if="loading" role="status">{{ t('loading') }}</p>
<p v-else-if="!rows.length">{{ t('moderation.empty') }}</p>
<article v-for="row in rows" :key="row.id">
 <h2>{{ targetName(row) }}</h2>
 <p>{{ t('moderation.'+row.category) }} · {{ t('moderation.'+row.status) }}<template v-if="row.targetStatus"> · {{ t('moderation.'+row.targetStatus) }}</template></p>
 <p>{{ shown(row.description) }}</p>
 <p class="reporter"><strong>{{ t('moderation.reporter.title') }}:</strong>
  <template v-if="row.reporter.kind==='USER'"> <NuxtLink v-if="row.reporter.userId" :to="localePath('/profiles/'+row.reporter.userId)">{{ row.reporter.name||t('moderation.reporter.noProfile') }}</NuxtLink> ({{ t('moderation.reporter.account') }})</template>
  <template v-else-if="row.reporter.kind==='GUEST'"> {{ row.reporter.name }} · {{ row.reporter.email }} ({{ t('moderation.reporter.guest') }})</template>
  <template v-else> {{ t('moderation.reporter.none') }}</template>
 </p>
 <details><summary>{{ t('moderation.target') }}</summary><p>{{ row.targetContent }}</p></details>
 <NuxtLink v-if="row.targetTripId||row.targetUserId" :to="row.targetUrl">{{ t('moderation.target') }}</NuxtLink>
 <p v-else-if="row.removedTripOrganizer">{{ t('moderation.tripRemoved') }} {{ t('moderation.organizer') }}: <NuxtLink :to="localePath('/profiles/'+row.removedTripOrganizer.userId)">{{ row.removedTripOrganizer.name||t('moderation.reporter.noProfile') }}</NuxtLink></p>
 <p v-else>{{ t('moderation.targetRemoved') }}</p>
 <p v-if="row.resolutionReason"><strong>{{ t('moderation.reason') }}:</strong> {{ shown(row.resolutionReason) }}</p>
 <div class="actions">
  <button v-for="action in targetActions(row)" :key="action" type="button" :disabled="busy||!enabled(row,action)" :aria-describedby="enabled(row,action)?undefined:'why-'+row.id+'-'+action" :title="enabled(row,action)?undefined:t('moderation.unavailable.'+action)" @click="act(row,action)">{{ t('moderation.'+action) }}</button>
  <template v-if="row.status==='OPEN'"><button v-for="action in ['RESOLVED','DISMISSED']" :key="action" type="button" :disabled="busy" @click="act(row,action)">{{ t('moderation.action'+action) }}</button></template>
 </div>
 <template v-for="action in targetActions(row)" :key="'why'+action"><p v-if="!enabled(row,action)" :id="'why-'+row.id+'-'+action" class="why">{{ t('moderation.unavailable.'+action) }}</p></template>
</article>
</template>
</template>
<style scoped>
.notice{position:sticky;top:0;z-index:5;display:flex;justify-content:space-between;align-items:flex-start;gap:12px;padding:12px 16px;border-radius:8px;margin:12px 0;font-weight:600;box-shadow:0 2px 10px #0002}
.notice-success{background:#e6f4ea;border:2px solid #1f7a3a;color:#14532d}
.notice-error{background:#fdecea;border:2px solid #b42318;color:#7a1a12}
.notice button{padding:0 8px;border:none;background:transparent;font-size:1.3rem;color:inherit}
.tabs{display:flex;gap:4px;border-bottom:2px solid #d9e3de;margin-top:16px}
.tabs button{border:none;border-bottom:3px solid transparent;border-radius:0;background:none}
.tabs button[aria-selected=true]{border-bottom-color:#146554;font-weight:700}
.filters{display:flex;flex-wrap:wrap;gap:16px}
.filters select{display:block;padding:8px;font:inherit;margin-top:4px}
.hint{font-size:.9rem;color:#4b6159}
.actions{display:flex;flex-wrap:wrap;gap:8px;margin-top:12px}
.actions button:disabled{opacity:1;background:#eceeed;color:#7b8580;border-color:#c2c8c5;cursor:not-allowed}
.why{font-size:.85rem;color:#5d6b65;margin:4px 0 0}
.reporter{background:#f5f7f4;border-radius:6px;padding:8px 12px}
</style>
