<script setup lang="ts">
import type {PublicProfile} from '../../shared/profile'
defineProps<{person:PublicProfile}>()
</script>
<template><img v-if="person.photo" :src="'/api/v1/profiles/'+person.userId+'/photos/'+person.photo" alt=""><span v-else aria-hidden="true">{{ person.displayName.split(/\s+/).map(n=>n[0]).slice(0,2).join('').toUpperCase() }}</span></template>
<style scoped>span,img{display:inline-grid;place-items:center;vertical-align:middle;border-radius:50%;width:3rem;height:3rem;object-fit:cover;background:#deece4;color:#244a35}</style>
