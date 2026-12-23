<script setup lang="ts">
// Stage 8B: optional "How I travel" preferences. Every filled field is public (PLAN-BETA B0, decision D-1).
// The per-field "public / comparison only" switch is hidden behind a flag until candidate comparison (P7).
import { preferenceFields, type Preferences } from '~/utils/preferenceCodes'
const preferences = defineModel<Preferences>('preferences', { required: true })
const publicFields = defineModel<string[]>('publicFields', { required: true })
// Fields saved earlier as "comparison only"; published only after the user confirms each of them.
const props = defineProps<{ heldBack: string[] }>()
const { t } = useI18n()
const compareOnly = useRuntimeConfig().public.features.compareOnlyPreferences
const needsConfirmation = (key: string) => !compareOnly && props.heldBack.includes(key) && preferences.value[key] !== undefined
function single(key: string, value: string) {
  const next = { ...preferences.value }
  if (value === '') delete next[key]; else next[key] = key === 'togetherScale' ? Number(value) : value
  preferences.value = next
}
function toggle(key: string, code: string, checked: boolean, max: number) {
  const current = (preferences.value[key] as string[] | undefined) ?? []
  const list = checked ? [...current, code].slice(0, max) : current.filter(c => c !== code)
  const next = { ...preferences.value }
  if (list.length) next[key] = list; else delete next[key]
  preferences.value = next
}
function setPublic(key: string, checked: boolean) {
  publicFields.value = checked ? [...new Set([...publicFields.value, key])] : publicFields.value.filter(k => k !== key)
}
</script>
<template>
  <section id="preferences">
    <details :open="!compareOnly && heldBack.length > 0">
      <summary><h2>{{ t('prefs.title') }}</h2></summary>
      <p>{{ t(compareOnly ? 'prefs.intro' : 'prefs.publicIntro') }}</p>
      <div v-for="field in preferenceFields" :key="field.key" class="pref">
        <fieldset v-if="field.kind === 'many'">
          <legend>{{ t('prefs.fields.' + field.key) }} <small>{{ t('prefs.max', { max: field.max }) }}</small></legend>
          <label v-for="code in field.codes" :key="code" class="choice"><input type="checkbox" :name="field.key" :value="code"
            :checked="((preferences[field.key] as string[] | undefined) ?? []).includes(code)"
            :disabled="!((preferences[field.key] as string[] | undefined) ?? []).includes(code) && ((preferences[field.key] as string[] | undefined) ?? []).length >= field.max!"
            @change="toggle(field.key, code, ($event.target as HTMLInputElement).checked, field.max!)">{{ t('prefs.values.' + field.key + '.' + code) }}</label>
        </fieldset>
        <label v-else>{{ t('prefs.fields.' + field.key) }}
          <select :name="field.key" :value="preferences[field.key] === undefined ? '' : String(preferences[field.key])" @change="single(field.key, ($event.target as HTMLSelectElement).value)">
            <option value="">{{ t('prefs.notSet') }}</option>
            <option v-for="code in field.codes" :key="code" :value="code">{{ t('prefs.values.' + field.key + '.' + code) }}</option>
          </select>
        </label>
        <label v-if="compareOnly" class="choice visibility"><input type="checkbox" :name="'public-' + field.key" :checked="publicFields.includes(field.key)" @change="setPublic(field.key, ($event.target as HTMLInputElement).checked)">{{ t('prefs.public') }}</label>
        <div v-else-if="needsConfirmation(field.key)" class="held-back">
          <p>{{ t('prefs.heldBack') }}</p>
          <label class="choice"><input type="checkbox" :name="'publish-' + field.key" :checked="publicFields.includes(field.key)" @change="setPublic(field.key, ($event.target as HTMLInputElement).checked)">{{ t('prefs.publish') }}</label>
        </div>
      </div>
    </details>
  </section>
</template>
<style scoped>
summary h2 { display: inline; }
.pref { border-top: 1px solid #d9e3de; padding-top: .5rem; }
.visibility { font-size: .9em; color: #4d6a60; }
.held-back { border-left: 4px solid #bd7815; background: #fdf6ea; padding: .25rem .75rem; margin-bottom: .75rem; }
.held-back p { margin: .25rem 0; }
</style>
