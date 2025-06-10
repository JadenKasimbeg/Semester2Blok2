<template>
  <div class="page-container">
    <Sidebar />

    <main class="main-content">
      <div class="container">
        <!-- Title & Description -->
        <div class="section-title">Stemmen per Kieskring</div>
        <p class="page-description">
          Kies een kieskring om de stemverdeling per partij te zien.
          Laat dit leeg voor een totaaloverzicht over alle kieskringen.
        </p>

        <!-- Select + Reset -->
        <div class="form-row">
          <label for="contest" class="form-label">Kieskring:</label>
          <select
              id="contest"
              v-model="selectedContest"
              class="select-filter"
          >
            <option value="" disabled>Kies kieskring…</option>
            <option
                v-for="contest in uniqueContests"
                :key="contest"
                :value="contest"
            >
              {{ contest }}
            </option>
          </select>

          <button
              v-if="selectedContest"
              @click="selectedContest = ''"
              class="reset-button"
          >
            Totaaloverzicht
          </button>
        </div>

        <!-- Chart -->
        <div class="chart-container">
          <BarChart
              :parties="!selectedContest ? totalPartyVotes : parties"
              :contest="selectedContest"
          />
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import {
  getConstituencies,
  getTotalPartyVotesPerConstituency,
  getUniqueContests
} from '@/services/electionService'
import Sidebar  from '@/components/Sidebar.vue'
import BarChart from '@/barcharts/BarChart.vue'

const constituencies      = ref([])
const totalPartyVotes    = ref([])
const uniqueContests     = ref([])
const selectedContest    = ref('')

onMounted(async () => {
  const [consRes, totalRes, uniqRes] = await Promise.all([
    getConstituencies(),
    getTotalPartyVotesPerConstituency(),
    getUniqueContests()
  ])
  constituencies.value   = consRes.data
  totalPartyVotes.value  = Object.entries(totalRes.data).map(([name, votes]) => ({
    registeredName: name,
    validPartyVotes: votes
  }))
  uniqueContests.value   = uniqRes.data
})

const parties = computed(() =>
    constituencies.value
        .filter(c => c.contestName === selectedContest.value && c.candidateIdentifier === 0)
)
</script>
