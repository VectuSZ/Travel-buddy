<script setup lang="ts">
const shown=ref(true)
const {locale}=useI18n()
</script>
<template><aside v-if="shown"><slot/> <button type="button" :aria-label="locale==='en'?'Dismiss':'Zamknij'" @click="shown=false">×</button></aside></template>
<style scoped>aside{position:fixed;top:1rem;inset-inline:1rem;margin:auto;max-width:36rem;padding:.75rem;z-index:10;background:white;color:#192f29;border:2px solid #476d5e;border-radius:.5rem;box-shadow:0 3px 14px #0003;max-height:30vh;overflow:auto}</style>
