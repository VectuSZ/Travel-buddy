<script setup lang="ts">
// Stage 8B: optional "How I travel" preferences; each field is public or comparison-only (decision 7 B).
import { preferenceFields, type Preferences } from '~/utils/preferenceCodes'
const preferences = defineModel<Preferences>('preferences', { required: true })
const publicFields = defineModel<string[]>('publicFields', { required: true })
const { t } = useI18n()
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
    <details>
      <summary><h2>{{ t('prefs.title') }}</h2></summary>
      <p>{{ t('prefs.intro') }}</p>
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
        <label class="choice visibility"><input type="checkbox" :name="'public-' + field.key" :checked="publicFields.includes(field.key)" @change="setPublic(field.key, ($event.target as HTMLInputElement).checked)">{{ t('prefs.public') }}</label>
      </div>
    </details>
  </section>
</template>
<style scoped>
summary h2 { display: inline; }
.pref { border-top: 1px solid #d9e3de; padding-top: .5rem; }
.visibility { font-size: .9em; color: #4d6a60; }
</style>
