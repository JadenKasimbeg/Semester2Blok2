<template>
  <div class="compare-page">
    <h1 class="title">Vergelijk Partijen in Kieskring</h1>

    <div class="selectors">
      <!-- Kieskring select -->
      <select v-model="selectedContest">
        <option disabled value="">Selecteer Kieskring</option>
        <option v-for="contest in uniqueContests" :key="contest" :value="contest">
          {{ contest }}
        </option>
      </select>

      <!-- Partij 1 select -->
      <select v-model="selectedParty1" :disabled="!selectedContest">
        <option disabled value="">Selecteer Partij 1</option>
        <option v-for="party in partiesInContest" :key="party.affiliationIdentifier" :value="party.registeredName">
          {{ party.registeredName }}
        </option>
      </select>

      <!-- Partij 2 select -->
      <select v-model="selectedParty2" :disabled="!selectedContest">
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
import { ref, watch, onMounted } from 'vue'
import PartyCard from '@/components/PartyCard.vue'
import { getUniqueContests, getConstituencies, getConstituencyCandidates } from '@/services/electionService.js'

const selectedContest = ref('')
const selectedParty1 = ref('')
const selectedParty2 = ref('')
const uniqueContests = ref([])
const allVotes = ref([])
const partiesInContest = ref([])
const party1Data = ref(null)
const party2Data = ref(null)

async function loadUniqueContests() {
  const res = await getUniqueContests()
  console.log('Unique contests:', res.data)
  uniqueContests.value = res.data
}

async function loadAllVotes() {
  const res = await getConstituencies()
  console.log('All votes:', res.data)
  allVotes.value = res.data
}

watch(selectedContest, (newContest) => {
  selectedParty1.value = ''
  selectedParty2.value = ''
  party1Data.value = null
  party2Data.value = null

  if (!newContest) {
    partiesInContest.value = []
    return
  }

  // Filter partijen met candidateIdentifier == 0 (partijstemmen) binnen gekozen kieskring
  partiesInContest.value = allVotes.value.filter(vote =>
      vote.contestName === newContest && vote.candidateIdentifier === 0
  )
  console.log('Partijen in contest', newContest, partiesInContest.value)
})

async function loadPartyData(partyName, targetRef) {
  if (!selectedContest.value || !partyName) {
    targetRef.value = null
    return
  }

  const party = partiesInContest.value.find(p => p.registeredName === partyName)
  if (!party) {
    console.warn('Partij niet gevonden in kieskring:', partyName)
    targetRef.value = null
    return
  }

  const res = await getConstituencyCandidates(selectedContest.value, party.affiliationIdentifier)
  const candidatesRaw = res.data
  console.log(`Kandidaten voor partij ${partyName} in ${selectedContest.value}:`, candidatesRaw)

  targetRef.value = {
    partyName,
    totalVotes: candidatesRaw.reduce((sum, c) => sum + (c.validCandidateVotes ?? 0), 0),
    candidates: candidatesRaw.map(c => ({
      name: `${c.firstName ?? ''} ${c.lastName ?? ''}`.trim(),
      votes: c.validCandidateVotes
    }))
  }
}

watch(selectedParty1, (newParty) => loadPartyData(newParty, party1Data))
watch(selectedParty2, (newParty) => loadPartyData(newParty, party2Data))

onMounted(async () => {
  await loadUniqueContests()
  await loadAllVotes()
})
</script>
