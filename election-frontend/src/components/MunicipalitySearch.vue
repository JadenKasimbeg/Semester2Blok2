<!-- src/components/MunicipalitySearch.vue -->
<script setup>
import { ref, computed, onMounted } from 'vue'
import axios from 'axios'
import BarChartMuni from '@/barcharts/BarChartMuni.vue'

const municipalityInput      = ref('')
const municipalities         = ref([])
const selectedMunicipality   = ref('')
const partiesData            = ref([])
const sortOrder              = ref('highlow')
const totalPartyVotes        = ref([])

const fetchMunicipalities = async () => {
  try {
    const res = await axios.get('http://localhost:8080/municipal/all')
    municipalities.value = res.data
  } catch (e) { console.error(e) }
}

const fetchParties = async (muni) => {
  if (!muni) return
  try {
    const res = await axios.get('http://localhost:8080/municipal/search', {
      params: { municipality: muni, sort: sortOrder.value }
    })
    partiesData.value = res.data.map(p => ({
      registeredName: p.partyName,
      validPartyVotes: Number(p.votes) || 0,
      affiliationIdentifier: p.affiliationIdentifier
    }))
  } catch (e) { console.error(e) }
}

const fetchTotalPartyVotes = async () => {
  try {
    const res = await axios.get('http://localhost:8080/municipal/party-totals')
    totalPartyVotes.value = Object.entries(res.data).map(([name, votes]) => ({
      registeredName: name,
      validPartyVotes: votes,
      affiliationIdentifier: name
    }))
  } catch (e) { console.error(e) }
}

const filteredMunicipalities = computed(() => {
  if (!municipalityInput.value) return []
  return municipalities.value
      .filter(m => m.toLowerCase().includes(municipalityInput.value.toLowerCase()))
      .sort((a,b) => a.localeCompare(b))
})

const selectMunicipality = (muni) => {
  selectedMunicipality.value = muni
  municipalityInput.value   = muni
  fetchParties(muni)
}

const onSortChange = () => {
  if (selectedMunicipality.value) fetchParties(selectedMunicipality.value)
}

onMounted(() => {
  fetchMunicipalities()
  fetchTotalPartyVotes()
})
</script>

<template>
  <div>
    <div class="form-row">
      <label for="municipality-search" class="form-label">Gemeente:</label>
      <input
          id="municipality-search"
          v-model="municipalityInput"
          @input="selectedMunicipality = ''"
          class="search-input"
          type="text"
          placeholder="Zoek een gemeente…"
          autocomplete="off"
      />

      <select v-model="sortOrder" @change="onSortChange" class="select-filter">
        <option value="highlow">Stemmen hoog → laag</option>
        <option value="lowhigh">Stemmen laag → hoog</option>
        <option value="az">Alfabetisch A → Z</option>
        <option value="za">Alfabetisch Z → A</option>
      </select>
    </div>

    <ul v-if="municipalityInput && filteredMunicipalities.length" class="autocomplete-list">
      <li
          v-for="muni in filteredMunicipalities"
          :key="muni"
          @click="selectMunicipality(muni)"
          class="autocomplete-item"
      >
        {{ muni }}
      </li>
    </ul>

    <div class="chart-container">
      <BarChartMuni
          :parties="selectedMunicipality ? partiesData : totalPartyVotes"
          :municipality="selectedMunicipality"
      />
    </div>
  </div>
</template>
