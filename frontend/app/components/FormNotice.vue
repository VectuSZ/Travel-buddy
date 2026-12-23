<script setup lang="ts">
const shown=ref(true)
const {locale}=useI18n()
</script>
<template><aside v-if="shown"><div class="content"><slot/></div><button type="button" :aria-label="locale==='en'?'Dismiss':'Zamknij'" @click="shown=false">×</button></aside></template>
<style scoped>aside{display:flex;align-items:flex-start;gap:.75rem;position:fixed;top:1rem;inset-inline:1rem;margin:auto;max-width:36rem;padding:.75rem;z-index:10;background:white;color:#192f29;border:2px solid #476d5e;border-radius:.5rem;box-shadow:0 3px 14px #0003;max-height:30vh;overflow:auto}.content{flex:1;min-width:0}aside>button{position:sticky;top:0;flex:none;padding:.25rem .75rem}</style>
