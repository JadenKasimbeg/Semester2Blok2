<script setup>
import { ref, computed, onMounted } from 'vue';
import axios from 'axios';
import BarChartMuni from "@/barcharts/barChartMuni.vue";
import ResidenceSelect from "@/components/ResidenceSelect.vue";

const municipalityInput = ref('');
const municipalities = ref([]);
const selectedMunicipality = ref('');
const partiesData = ref([]);
const sortOrder = ref('highlow');  // default sorting: votes high to low
const totalPartyVotes = ref([]);

// Fetch all municipalities for autocomplete
const fetchMunicipalities = async () => {
  try {
    const res = await axios.get('http://localhost:8080/municipal/all');
    municipalities.value = res.data;
  } catch (error) {
    console.error('Error fetching municipalities:', error);
  }
};

const fetchParties = async (municipality) => {
  if (!municipality) return;
  try {
    const res = await axios.get('http://localhost:8080/municipal/search', {
      params: {
        municipality,
        sort: sortOrder.value,
      }
    });
    partiesData.value = res.data.map(party => ({
      registeredName: party.partyName,
      validPartyVotes: Number(party.votes) || 0,
      affiliationIdentifier: party.affiliationIdentifier // keep for routing
    }));

  } catch (error) {
    console.error('Error fetching parties:', error);
  }
};

// Filter municipalities for autocomplete suggestions
const filteredMunicipalities = computed(() => {
  if (!municipalityInput.value) return [];
  return municipalities.value
      .filter(muni =>
          muni.toLowerCase().includes(municipalityInput.value.toLowerCase())
      )
      .sort((a, b) => a.localeCompare(b));
});

// When a municipality is selected from suggestions
const selectMunicipality = (muni) => {
  selectedMunicipality.value = muni;
  municipalityInput.value = muni;
  fetchParties(muni);
};

const fetchTotalPartyVotes = async () => {
  try {
    const response = await axios.get('http://localhost:8080/municipal/party-totals');
    totalPartyVotes.value = Object.entries(response.data).map(([name, votes]) => ({
      registeredName: name,
      validPartyVotes: votes,
      affiliationIdentifier: name // or some ID if available
    }));
  } catch (error) {
    console.error("Error getting total party votes:", error);
  }
};

onMounted(() => {
  fetchMunicipalities();
  fetchTotalPartyVotes();
});
</script>

<template>
  <div class="page-container">
    <aside class="sidebar">
      <ul>
        <li><router-link to="/province/votes" style="text-decoration: none; color: inherit;">Provincie</router-link></li>
        <li><router-link to="/constituency" style="text-decoration: none; color: inherit;">Kieskring</router-link></li>
        <li><router-link to="/municipality-search" style="text-decoration: none; color: inherit;">Gemeente</router-link></li>
        <li><ResidenceSelect @update="handleResidenceUpdate" /></li>
        <li>Stembureau</li>
      </ul>
    </aside>

    <div class="main-content">
      <h1>Stemmen Per Gemeente</h1>

      <label for="municipality-search">Zoek een Gemeente:</label>
      <input
          id="municipality-search"
          type="text"
          v-model="municipalityInput"
          autocomplete="off"
          placeholder="Zoek een gemeente"
      />

      <label for="sortOrder">Sorteren op:</label>
      <select v-model="sortOrder" @change="fetchParties(selectedMunicipality)">
        <option value="highlow">Stemmen hoog naar laag</option>
        <option value="lowhigh">Stemmen laag naar hoog</option>
        <option value="az">Alfabetisch A-Z</option>
        <option value="za">Alfabetisch Z-A</option>
      </select>

      <!-- Autocomplete suggestions -->
      <ul v-if="municipalityInput.length > 0 && filteredMunicipalities.length && !selectedMunicipality"
          style="border: 1px solid #ccc; max-height: 150px; overflow-y: auto; padding-left: 0; list-style:none;">
        <li
            v-for="muni in filteredMunicipalities"
            :key="muni"
            @click="selectMunicipality(muni)"
            style="cursor: pointer; padding: 4px 8px;"
        >
          {{ muni }}
        </li>
      </ul>

      <BarChartMuni
          :parties="selectedMunicipality ? partiesData : totalPartyVotes"
          :municipality="selectedMunicipality"
      />
    </div>
  </div>
</template>
