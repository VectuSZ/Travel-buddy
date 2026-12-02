<script setup lang="ts">
const dialog=ref<HTMLDialogElement>()
const question=ref(''),label=ref('')
let resolve:((answer:boolean)=>void)|undefined
function ask(message:string,action:string){
 if(resolve)return Promise.resolve(false)
 question.value=message;label.value=action
 dialog.value!.returnValue=''
 dialog.value!.showModal()
 return new Promise<boolean>(done=>{resolve=done})
}
function finish(){resolve?.(dialog.value?.returnValue==='yes');resolve=undefined}
onBeforeUnmount(()=>resolve?.(false))
defineExpose({ask})
</script>
<template><dialog ref="dialog" :aria-label="question" @close="finish"><form method="dialog">
<p>{{ question }}</p><button value="no" autofocus>{{ $t('owner.cancel') }}</button> <button value="yes">{{ label }}</button>
</form></dialog></template>
