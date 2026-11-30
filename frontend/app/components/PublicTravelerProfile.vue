<script setup lang="ts">
import type { PublicProfile } from '../../shared/profile'

defineProps<{ person: PublicProfile; embedded?: boolean }>()
const { t } = useI18n()
const path = useLocalePath()
</script>

<template>
  <article class="traveler-profile">
    <TravelerAvatar :person="person" />
    <component :is="embedded ? 'h3' : 'h1'" class="profile-name">{{ person.displayName }}</component>
    <slot name="role" />
    <p>{{ t('profile.age') }}: {{ person.age }}</p>
    <p class="bio">{{ person.bio }}</p>
    <p>{{ t('profile.languages') }}: {{ person.languages.map(c => t('profile.languageLabels.' + c)).join(', ') }}</p>
    <p>{{ t('profile.styles') }}: {{ person.travelStyles.map(c => t('profile.styleLabels.' + c)).join(', ') }}</p>
    <NuxtLink v-if="embedded" :to="path('/profiles/' + person.userId)">{{ t('profile.view') }}</NuxtLink>
  </article>
</template>

<style scoped>
.profile-name { font-size: 2em; line-height: 1.2; margin: .67em 0; overflow-wrap: anywhere; }
.bio { white-space: pre-wrap; }
</style>
