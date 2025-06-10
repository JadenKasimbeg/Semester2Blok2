<!-- src/pages/ComparePage.vue -->
<script setup>
import PartyCard from '@/components/PartyCard.vue'
import { ref, watch, onMounted } from 'vue'
import { getParties, compareParties } from '@/services/electionService.js'

const partyOptions  = ref([])
const selectedParty1 = ref('')
const selectedParty2 = ref('')
const party1Data    = ref(null)
const party2Data    = ref(null)

onMounted(async () => {
  const res = await getParties('national')
  partyOptions.value = res.data
})

watch([selectedParty1, selectedParty2], async () => {
  if (selectedParty1.value && selectedParty2.value) {
    const data = await compareParties('national', selectedParty1.value, selectedParty2.value)
    party1Data.value = data.find(p => p.partyName === selectedParty1.value)
    party2Data.value = data.find(p => p.partyName === selectedParty2.value)
  }
})
</script>

<template>
  <div class="page-container">
    <Sidebar />

    <main class="main-content">
      <div class="container">
        <div class="section-title">Vergelijk Partijen</div>

        <router-link to="/compare-constituency" class="cta-button">
          <button>Kieskring vergelijken</button>
        </router-link>

        <p class="page-description">
          Kies twee partijen om hun stemverdeling nationaal te vergelijken.
        </p>

        <div class="form-row">
          <select v-model="selectedParty1" class="select-filter">
            <option disabled value="">Selecteer Partij 1</option>
            <option v-for="p in partyOptions" :key="p.id" :value="p.partyName">
              {{ p.partyName }}
            </option>
          </select>

          <select v-model="selectedParty2" class="select-filter">
            <option disabled value="">Selecteer Partij 2</option>
            <option v-for="p in partyOptions" :key="p.id" :value="p.partyName">
              {{ p.partyName }}
            </option>
          </select>
        </div>

        <div class="party-cards">
          <PartyCard v-if="party1Data" :data="party1Data" title="Partij 1" />
          <PartyCard v-if="party2Data" :data="party2Data" title="Partij 2" />
        </div>
      </div>
    </main>
  </div>
</template>
