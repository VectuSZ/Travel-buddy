<script setup lang="ts">
interface Item {id:number;tripId:string;title:string;kind:string;createdAt:string;unread:boolean}
const {t,locale}=useI18n(),path=useLocalePath(),{write}=useTripApi()
const items=ref<Item[]>([]),open=ref(false),failed=ref(false)
const unread=computed(()=>items.value.filter(item=>item.unread).length)
const url='/api/v1/me/notifications'
// The notice in the query remounts the target page, so its list is fresh even when it is already open.
function target(item:Item){
 const query={notice:item.id}
 if(['application_received','participant_withdrew'].includes(item.kind))return {path:path('/my-trips/applications/'+item.tripId),query}
 if(item.kind.startsWith('application_'))return {path:path('/my-applications'),query}
 return {path:path('/my-trips'),query,hash:'#trip-'+item.tripId}
}
async function load(){
 try{items.value=await $fetch<Item[]>(url,{cache:'no-store',retry:0});failed.value=false}
 catch{failed.value=true}
}
async function mark(id?:number){
 try{await write(url+(id?'/'+id+'/read':'/read-all'),{});await load()}
 catch{failed.value=true}
}
let timer:ReturnType<typeof setInterval>
onMounted(()=>{load();timer=setInterval(load,30000)})
onUnmounted(()=>clearInterval(timer))
</script>
<template><button :aria-expanded="open" @click="open=!open;load()">🔔 {{ t('updates.notifications') }} ({{ unread }})</button>
<section v-if="open" class="inbox"><p v-if="failed" role="alert">{{ t('error') }}</p>
<button v-if="unread" @click="mark()">{{ t('updates.readAll') }}</button>
<p v-if="!items.length && !failed">{{ t('updates.empty') }}</p>
<ul><li v-for="item in items" :key="item.id">
<NuxtLink :to="target(item)" @click="open=false">{{ item.title }} · {{ t('updates.'+item.kind) }}</NuxtLink>
<time :datetime="item.createdAt">{{ new Date(item.createdAt).toLocaleString(locale) }}</time>
<button v-if="item.unread" @click="mark(item.id)">{{ t('updates.read') }}</button>
</li></ul></section></template>
<style scoped>.inbox{background:white;border:1px solid #82998f;padding:1rem}.inbox time{display:block}.inbox li{margin-block:.75rem}</style>
