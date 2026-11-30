<script setup lang="ts">
import type { PublicProfile } from '../../shared/profile'

const props = defineProps<{ tripId: string; capacity: number; remainingPlaces: number }>()
const { t } = useI18n()
const expanded = ref(false)
const interactive = ref(false)
onMounted(() => { interactive.value = true })
const { data, refresh } = await useFetch<PublicProfile[]>(() => '/api/v1/trips/' + props.tripId + '/participants')
watch(() => props.remainingPlaces, () => refresh())
</script>

<template>
  <section>
    <h2>{{ t('applications.participants') }}</h2>
    <p>
      {{ data?.length ?? capacity - remainingPlaces }}/{{ capacity }} {{ t('owner.peopleCount') }}
      <span v-if="remainingPlaces === 0">{{ t('applications.full') }}</span>
    </p>
    <button type="button" :disabled="!interactive" :aria-expanded="expanded" @click="expanded = !expanded">
      {{ t(expanded ? 'owner.hidePeople' : 'owner.showPeople') }}
    </button>
    <ul v-if="expanded" class="profiles">
      <li v-for="(person, index) in data" :key="person.userId">
        <PublicTravelerProfile :person="person" embedded>
          <template v-if="index === 0" #role><strong>{{ t('owner.organizer') }}</strong></template>
        </PublicTravelerProfile>
      </li>
    </ul>
  </section>
</template>

<style scoped>
.profiles { list-style: none; padding: 0; }
</style>
