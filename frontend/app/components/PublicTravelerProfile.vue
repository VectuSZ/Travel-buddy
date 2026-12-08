<script setup lang="ts">
import type { PublicProfile } from '../../shared/profile'
import { preferenceFields } from '~/utils/preferenceCodes'

const props = defineProps<{ person: PublicProfile; embedded?: boolean }>()
const { t, locale } = useI18n()
// memberSince is "YYYY-MM"; show month and year only (8A1, decision 5 A).
const memberSince = computed(() => {
  const value = props.person.memberSince
  if (!value) return ''
  const [year, month] = value.split('-').map(Number)
  return new Intl.DateTimeFormat(locale.value === 'en' ? 'en-GB' : 'pl-PL', { month: 'long', year: 'numeric', timeZone: 'UTC' }).format(new Date(Date.UTC(year!, month! - 1, 1)))
})

</script>

<template>
  <article class="traveler-profile">
    <TravelerAvatar :person="person" />
    <component :is="embedded ? 'h3' : 'h1'" class="profile-name">{{ person.displayName }}</component>
    <slot name="role" />
    <p v-if="person.moderator" class="moderator-badge" :title="t('moderation.moderatorExplain')">🛡 {{ t('moderation.moderatorBadge') }}</p>
    <p>{{ t('profile.age') }}: {{ person.age }}</p>
    <p v-if="memberSince">{{ t('trust.memberSince', { date: memberSince }) }}</p>
    <ul v-if="person.verifications?.length" class="badges">
      <li v-for="kind in person.verifications" :key="kind" :title="t('trust.explain.' + kind)">✓ {{ t('trust.badge.' + kind) }} <small>{{ t('trust.explain.' + kind) }}</small></li>
    </ul>
    <p class="bio">{{ person.bio }}</p>
    <p>{{ t('profile.languages') }}: {{ person.languages.map(c => t('profile.languageLabels.' + c)).join(', ') }}</p>
    <p>{{ t('profile.styles') }}: {{ person.travelStyles.map(c => t('profile.styleLabels.' + c)).join(', ') }}</p>
    <template v-if="person.preferences && Object.keys(person.preferences).length">
      <h2 class="prefs-heading">{{ t('prefs.heading') }}</h2>
      <dl class="prefs">
        <template v-for="field in preferenceFields.filter(f => person.preferences?.[f.key] !== undefined)" :key="field.key">
          <dt>{{ t('prefs.fields.' + field.key) }}</dt>
          <dd>{{ ([] as (string | number)[]).concat(person.preferences![field.key]!).map(v => t('prefs.values.' + field.key + '.' + v)).join(', ') }}</dd>
        </template>
      </dl>
    </template>

  </article>
</template>

<style scoped>
.moderator-badge{display:inline-block;background:#e8f0ee;border:1px solid #146554;border-radius:999px;padding:2px 12px;font-weight:600}
.profile-name { font-size: 2em; line-height: 1.2; margin: .67em 0; overflow-wrap: anywhere; }
.bio { white-space: pre-wrap; }
.badges { list-style: none; padding: 0; }
.badges small { display: block; color: #4d6a60; }
.prefs-heading { font-size: 1.1em; }
.prefs dt { font-weight: 600; }
.prefs dd { margin: 0 0 .5rem; }
</style>
