<script setup lang="ts">
// Shared confirmation dialog. ask() is a yes/no question (closing a trip, leaving a group), optionally with the target and the consequences.
// askWithReason() adds the target, the consequences and a required justification (moderation, stage 6 remarks 2 and 11).
interface ReasonOptions { title:string; action:string; target?:string; effect?:string; reasonLabel:string; reasonError:string }
const dialog=ref<HTMLDialogElement>()
const question=ref(''),label=ref(''),target=ref(''),effect=ref(''),reasonLabel=ref(''),reasonError=ref('')
const withReason=ref(false),reason=ref(''),invalid=ref(false)
const reasonField=ref<HTMLTextAreaElement>()
let resolve:((answer:boolean)=>void)|undefined
function open(){
 dialog.value!.returnValue=''
 dialog.value!.showModal()
 return new Promise<boolean>(done=>{resolve=done})
}
function ask(message:string,action:string,details:{target?:string;effect?:string}={}){
 if(resolve)return Promise.resolve(false)
 question.value=message;label.value=action;withReason.value=false;target.value=details.target||'';effect.value=details.effect||''
 return open()
}
async function askWithReason(options:ReasonOptions):Promise<string|null>{
 if(resolve)return null
 question.value=options.title;label.value=options.action;target.value=options.target||'';effect.value=options.effect||''
 reasonLabel.value=options.reasonLabel;reasonError.value=options.reasonError
 withReason.value=true;reason.value='';invalid.value=false
 return await open()?reason.value.trim():null
}
function submit(event:SubmitEvent){
 const confirming=(event.submitter as HTMLButtonElement|null)?.value==='yes'
 if(confirming&&withReason.value&&!reason.value.trim()){
  event.preventDefault();invalid.value=true;nextTick(()=>reasonField.value?.focus())
 }
}
function finish(){resolve?.(dialog.value?.returnValue==='yes');resolve=undefined}
onBeforeUnmount(()=>resolve?.(false))
defineExpose({ask,askWithReason})
</script>
<template><dialog ref="dialog" :aria-label="question" @close="finish"><form method="dialog" @submit="submit">
<p class="question">{{ question }}</p>
<p v-if="target" class="target">{{ target }}</p>
<p v-if="effect" class="effect">{{ effect }}</p>
<label v-if="withReason">{{ reasonLabel }}
 <textarea ref="reasonField" v-model="reason" name="reason" maxlength="4000" rows="4" :aria-invalid="invalid" :aria-describedby="invalid?'confirm-reason-error':undefined" @input="invalid=false" />
</label>
<p v-if="invalid" id="confirm-reason-error" class="field-error" role="alert">{{ reasonError }}</p>
<div class="buttons"><button value="no" type="submit" formnovalidate autofocus>{{ $t('owner.cancel') }}</button> <button value="yes" type="submit">{{ label }}</button></div>
</form></dialog></template>
<style scoped>
dialog{max-width:32rem;width:calc(100% - 2rem);border:1px solid #82998f;border-radius:12px;padding:20px}
dialog::backdrop{background:#0006}
.question{font-weight:600;margin-top:0}
.target{background:#f5f7f4;border-radius:6px;padding:8px 12px}
.effect{border-left:4px solid #bd7815;padding-left:10px}
textarea{display:block;box-sizing:border-box;width:100%;padding:10px;border:1px solid #82998f;border-radius:6px;font:inherit;margin-top:6px}
textarea[aria-invalid=true]{border:2px solid #b42318;background:#fff5f4}
.field-error{color:#b42318;font-weight:600;margin:4px 0 0}
.buttons{display:flex;justify-content:flex-end;gap:8px;margin-top:16px}
</style>
