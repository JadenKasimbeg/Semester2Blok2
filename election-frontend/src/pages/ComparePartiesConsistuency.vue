<!-- src/pages/CompareConstituencyPage.vue -->
<script setup>
import Sidebar          from '@/components/Sidebar.vue'
import PartyCard        from '@/components/PartyCard.vue'
import { ref, watch, onMounted } from 'vue'
import {
  getUniqueContests,
  getConstituencies,
  getConstituencyCandidates
} from '@/services/electionService.js'

const uniqueContests    = ref([])
const allVotes          = ref([])
const selectedContest   = ref('')
const selectedParty1    = ref('')
const selectedParty2    = ref('')
const partiesInContest  = ref([])
const party1Data        = ref(null)
const party2Data        = ref(null)

onMounted(async () => {
  uniqueContests.value = (await getUniqueContests()).data
  allVotes.value       = (await getConstituencies()).data
})

watch(selectedContest, () => {
  selectedParty1.value = ''
  selectedParty2.value = ''
  party1Data.value = null
  party2Data.value = null
  partiesInContest.value = selectedContest.value
      ? allVotes.value.filter(v => v.contestName === selectedContest.value && v.candidateIdentifier === 0)
      : []
})

async function loadPartyData(partyName, outRef) {
  if (!selectedContest.value || !partyName) return outRef.value = null
  const p = partiesInContest.value.find(x => x.registeredName === partyName)
  if (!p) return outRef.value = null
  const candidates = (await getConstituencyCandidates(selectedContest.value, p.affiliationIdentifier)).data
  outRef.value = {
    partyName,
    totalVotes: candidates.reduce((sum, c) => sum + (c.validCandidateVotes||0), 0),
    candidates: candidates.map(c => ({
      name: `${c.firstName} ${c.lastName}`.trim(),
      votes: c.validCandidateVotes
    }))
  }
}

watch(selectedParty1, v => loadPartyData(v, party1Data))
watch(selectedParty2, v => loadPartyData(v, party2Data))
</script>

<template>
  <div class="page-container compare-page">
    <!-- Sidebar.vue already renders the <aside class="sidebar"> -->
    <Sidebar />

    <main class="main-content">
      <div class="container">
        <!-- Section header & description -->
        <div class="section-title">Vergelijk Partijen in Kieskring</div>
        <p class="page-description">
          Selecteer eerst een kieskring, daarna twee partijen om ze te vergelijken.
        </p>

        <!-- Filters row -->
        <div class="form-row">
          <select
              v-model="selectedContest"
              class="select-filter"
          >
            <option disabled value="">Selecteer Kieskring</option>
            <option
                v-for="c in uniqueContests"
                :key="c"
                :value="c"
            >
              {{ c }}
            </option>
          </select>

          <select
              v-model="selectedParty1"
              :disabled="!selectedContest"
              class="select-filter"
          >
            <option disabled value="">Selecteer Partij 1</option>
            <option
                v-for="p in partiesInContest"
                :key="p.affiliationIdentifier"
                :value="p.registeredName"
            >
              {{ p.registeredName }}
            </option>
          </select>

          <select
              v-model="selectedParty2"
              :disabled="!selectedContest"
              class="select-filter"
          >
            <option disabled value="">Selecteer Partij 2</option>
            <option
                v-for="p in partiesInContest"
                :key="p.affiliationIdentifier"
                :value="p.registeredName"
            >
              {{ p.registeredName }}
            </option>
          </select>
        </div>

        <!-- Party cards -->
        <div class="party-cards">
          <PartyCard
              v-if="party1Data"
              :data="party1Data"
              title="Partij 1"
          />
          <PartyCard
              v-if="party2Data"
              :data="party2Data"
              title="Partij 2"
          />
        </div>
      </div>
    </main>
  </div>
</template>
