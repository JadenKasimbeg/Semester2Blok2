<template>
  <div class="compare-page">
    <h1 class="title">Vergelijk Partijen</h1>

    <router-link to="/compare-constituency">
      <button>Kieskring vergelijken</button>
    </router-link>

    <div class="selectors">
      <select v-model="selectedParty1">
        <option disabled value="">Selecteer Partij 1</option>
        <option v-for="party in partyOptions" :key="party.id" :value="party.partyName">
          {{ party.partyName }}
        </option>
      </select>

      <select v-model="selectedParty2">
        <option disabled value="">Selecteer Partij 2</option>
        <option v-for="party in partyOptions" :key="party.id" :value="party.partyName">
          {{ party.partyName }}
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
import { getParties,compareParties } from '@/services/electionService.js'

const selectedParty1 = ref('')
const selectedParty2 = ref('')
const partyOptions = ref([])
const party1Data = ref(null)
const party2Data = ref(null)

async function fetchParties() {
  const res = await getParties()
  console.log('Fetched:', res.data)
  partyOptions.value = res.data
}

async function fetchComparison() {
  if (selectedParty1.value && selectedParty2.value) {
    const data = await compareParties('national', selectedParty1.value, selectedParty2.value)
    party1Data.value = data.find(p => p.partyName === selectedParty1.value)
    party2Data.value = data.find(p => p.partyName === selectedParty2.value)
  }
}

watch([selectedParty1, selectedParty2], fetchComparison)
onMounted(fetchParties)
</script>