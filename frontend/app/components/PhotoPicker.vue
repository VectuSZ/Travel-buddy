<script setup lang="ts">
const props=defineProps<{limit:number;base:string}>()
const photos=defineModel<string[]>({required:true})
const {t}=useI18n()
const emit=defineEmits<{reading:[boolean]}>()
const error=ref(false),reading=ref(false)
async function select(event:Event){
 const input=event.target as HTMLInputElement
 const files=Array.from(input.files||[])
 input.value=''
 error.value=false
 if(files.length+photos.value.length>props.limit || files.some(f=>!['image/jpeg','image/png','image/webp'].includes(f.type)||f.size>5242880)){error.value=true;return}
 reading.value=true;emit('reading',true)
 try{
  const added=await Promise.all(files.map(file=>new Promise<string>((resolve,reject)=>{
   const reader=new FileReader();reader.onload=()=>resolve(String(reader.result));reader.onerror=reject;reader.readAsDataURL(file)
  })))
  photos.value=[...photos.value,...added]
 }catch{error.value=true}finally{reading.value=false;emit('reading',false)}
}
function move(i:number,j:number){
 const copy=[...photos.value];copy.splice(j,0,...copy.splice(i,1));photos.value=copy
}
</script>
<template><fieldset :disabled="reading"><legend>{{ t('owner.photos') }} ({{ photos.length }}/{{ limit }})</legend>
<label>{{ t('owner.photoHint') }}<input type="file" accept="image/jpeg,image/png,image/webp" :multiple="limit>1" :disabled="photos.length>=limit" @change="select"></label>
<p v-if="error" role="alert">{{ t('owner.photoError') }}</p>
<div v-for="(item,i) in photos" :key="i"><img :src="item.startsWith('data:')?item:base+item" :alt="t('owner.photos')+' '+(i+1)" width="128">
<button v-if="i>0" type="button" @click="move(i,i-1)">↑</button><button v-if="i+1<photos.length" type="button" @click="move(i,i+1)">↓</button><button type="button" @click="photos=photos.filter((_,index)=>index!==i)">{{ t('owner.removePhoto') }}</button></div>
</fieldset></template>
