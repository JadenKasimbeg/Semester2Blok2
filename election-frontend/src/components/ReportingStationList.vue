<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import { getAllReportingStations } from '@/services/electionService.js'
import YearSelector from '@/components/YearSelector.vue'
import ReportingStationSearchBar from '@/components/ReportingStationSearchBar.vue'

const reportingStations    = ref([])
const selectedYear         = ref('TK2023')
const selectedMunicipality = ref('')
const searchQuery          = ref('')

// load stations
onMounted(async () => {
  const { data } = await getAllReportingStations()
  reportingStations.value = data
})

// reset filters on year change
watch(selectedYear, () => {
  selectedMunicipality.value = ''
  searchQuery.value = ''
})

// list of unique municipalities
const municipalities = computed(() => [
  ...new Set(reportingStations.value.map(s => s.municipality))
].filter(Boolean))

// apply all filters
const filteredStations = computed(() =>
    reportingStations.value.filter(st => {
      const okYear = !selectedYear.value || st.electionId === selectedYear.value
      const okMun  = !selectedMunicipality.value || st.municipality === selectedMunicipality.value
      const okSta  = !searchQuery.value || st.stationName.toLowerCase() === searchQuery.value.toLowerCase()
      return okYear && okMun && okSta
    })
)

const handleSearch = q => searchQuery.value = q
</script>

<template>
  <!-- Controls row -->
  <div class="form-row">
    <YearSelector
        v-model:selectedYear="selectedYear"
        class="select-filter"
    />

    <select
        v-model="selectedMunicipality"
        class="select-filter"
    >
      <option disabled value="">Gemeente</option>
      <option v-for="m in municipalities" :key="m" :value="m">
        {{ m }}
      </option>
    </select>

    <ReportingStationSearchBar
        v-if="selectedMunicipality"
        :allStations="reportingStations"
        :selectedMunicipality="selectedMunicipality"
        @update:search="handleSearch"
        class="search-input"
    />
  </div>

  <!-- Grid of station cards -->
  <ul v-if="selectedMunicipality" class="reporting-stations-list">
    <li
        v-for="st in filteredStations"
        :key="`${st.electionId}-${st.stationId}-${st.partyId}`"
        class="reporting-stations-card"
    >
      <h3>Partij: {{ st.partyName }}</h3>
      <p>Stemmen: {{ st.votes.toLocaleString() }}</p>
    </li>
  </ul>

  <!-- Fallback message -->
  <p v-else class="page-description">
    Kies een gemeente en jaar om stembureaus te tonen.
  </p>
</template>
