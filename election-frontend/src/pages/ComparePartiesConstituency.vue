<template>
  <div class="compare-page">
    <h1 class="title">Vergelijk Partijen in Kieskring</h1>

    <YearSelector :years="availableYears" @update:year="selectedYear = $event" />

    <div class="selectors">
      <!-- Kieskring select -->
      <select v-model="selectedContest" class="select-filter">
        <option disabled value="">Selecteer Kieskring</option>
        <option v-for="contest in uniqueContests" :key="contest" :value="contest">
          {{ contest }}
        </option>
      </select>

      <!-- Partij 1 select -->
      <select v-model="selectedParty1" :disabled="!selectedContest" class="select-filter">
        <option disabled value="">Selecteer Partij 1</option>
        <option v-for="party in partiesInContest" :key="party.affiliationIdentifier" :value="party.registeredName">
          {{ party.registeredName }}
        </option>
      </select>

      <!-- Partij 2 select -->
      <select v-model="selectedParty2" :disabled="!selectedContest" class="select-filter">
        <option disabled value="">Selecteer Partij 2</option>
        <option v-for="party in partiesInContest" :key="party.affiliationIdentifier" :value="party.registeredName">
          {{ party.registeredName }}
        </option>
      </select>
    </div>

    <div class="party-cards">
      <PartyCard :data="party1Data" title="Partij 1" />
      <PartyCard :data="party2Data" title="Partij 2" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import PartyCard from '@/components/PartyCard.vue'
import YearSelector from '@/components/YearSelector.vue'
import { getConstituencies, getConstituencyCandidates } from '@/services/electionService.js'
import {
  normalizeName,
  extractYearsFromList,
  extractUniqueContestsByYear
} from '@/Utils/electionUtils.ts'

const selectedYear = ref('')
const selectedContest = ref('')
const selectedParty1 = ref('')
const selectedParty2 = ref('')
const allVotes = ref([])
const party1Data = ref(null)
const party2Data = ref(null)

const availableYears = computed(() => extractYearsFromList(allVotes.value))
const uniqueContests = computed(() => extractUniqueContestsByYear(allVotes.value, selectedYear.value))

const partiesInContest = computed(() => {
  if (!selectedYear.value || !selectedContest.value) return []
  return allVotes.value.filter(v =>
      v.candidateIdentifier === 0 &&
      v.electionIdentifier === selectedYear.value &&
      normalizeName(v.contestName) === normalizeName(selectedContest.value)
  )
})

async function loadAllVotes() {
  const res = await getConstituencies()
  allVotes.value = res.data
}

async function loadPartyData(partyName, targetRef) {
  const party = partiesInContest.value.find(p => p.registeredName === partyName)
  if (!party) {
    targetRef.value = null
    return
  }

  const res = await getConstituencyCandidates(selectedContest.value, party.affiliationIdentifier)
  const candidates = res.data
  targetRef.value = {
    partyName,
    totalVotes: candidates.reduce((sum, c) => sum + (c.validCandidateVotes ?? 0), 0),
    candidates: candidates.map(c => ({
      name: `${c.firstName ?? ''} ${c.lastName ?? ''}`.trim(),
      votes: c.validCandidateVotes
    }))
  }
}

watch(selectedYear, () => {
  selectedContest.value = ''
  selectedParty1.value = ''
  selectedParty2.value = ''
  party1Data.value = null
  party2Data.value = null
})

watch(selectedContest, () => {
  selectedParty1.value = ''
  selectedParty2.value = ''
  party1Data.value = null
  party2Data.value = null
})

watch(selectedParty1, (party) => loadPartyData(party, party1Data))
watch(selectedParty2, (party) => loadPartyData(party, party2Data))

onMounted(loadAllVotes)
</script>
