<script setup lang="ts">
const props=withDefaults(defineProps<{min:number;max?:number;step?:number}>(),{step:1})
const model=defineModel<string|number>()
const numeric=computed(()=>model.value==null||model.value===''?undefined:Number(String(model.value).replace(',','.')))
function adjust(direction:number){
 const value=numeric.value
 const next=value===undefined||!Number.isFinite(value)?props.min:value+direction*props.step
 model.value=String(Math.max(props.min,Math.min(props.max??Infinity,Math.round(next*100)/100)))
}
</script>
<template><input v-model="model" type="text" role="spinbutton" :inputmode="step===1?'numeric':'decimal'" :aria-valuemin="min" :aria-valuemax="max" :aria-valuenow="Number.isFinite(numeric)?numeric:undefined" @keydown.up.prevent="adjust(1)" @keydown.down.prevent="adjust(-1)"></template>
