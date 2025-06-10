<template>
  <div class="page-container">
    <Sidebar />

    <main class="main-content">
      <div class="container">
        <div class="section-title">Stemmen per Provincie</div>
        <p class="page-description">
          Kies hieronder een provincie om de stemverdeling per partij te zien.
          Laat leeg voor een totaaloverzicht over alle provincies.
        </p>

        <div class="form-row">
          <label for="province" class="form-label">Provincie :</label>
          <select
              id="province"
              v-model="selectedProvince"
              class="select-filter"
          >
            <option value="" disabled>Kies provincie…</option>
            <option
                v-for="prov in Object.keys(provinceVotes)"
                :key="prov"
                :value="prov"
            >
              {{ prov }}
            </option>
          </select>

          <button
              v-if="selectedProvince"
              @click="selectedProvince = ''"
              class="reset-button"
          >
            Totaaloverzicht
          </button>
        </div>

        <div class="chart-container">
          <BarChart
              :parties="parties"
              :province="selectedProvince"
          />
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { getProvinceVotes, getTotalPartyVotesPerProvince } from '@/services/electionService'
import Sidebar   from '@/components/Sidebar.vue'
import BarChart  from '@/barcharts/BarChart.vue'

const provinceVotes     = ref({})
const totalPartyVotes   = ref([])
const selectedProvince  = ref('')

const fetchProvinceVotes = async () => {
  const res = await getProvinceVotes()
  provinceVotes.value = res.data
}

const fetchTotalPartyVotes = async () => {
  const res = await getTotalPartyVotesPerProvince()
  totalPartyVotes.value = Object.entries(res.data).map(([name, votes]) => ({
    registeredName: name,
    validPartyVotes: votes
  }))
}

onMounted(() => {
  fetchProvinceVotes()
  fetchTotalPartyVotes()
})

const parties = computed(() =>
    selectedProvince.value
        ? (provinceVotes.value[selectedProvince.value] || [])
        : totalPartyVotes.value
)
</script>
