<script setup>
import { ref, computed, onMounted } from 'vue';
import axios from 'axios';
import BarChartMuni from "@/barcharts/barChartMuni.vue";

const municipalityInput = ref('');
const municipalities = ref([]);
const selectedMunicipality = ref('');
const partiesData = ref([]);      // For chart: simplified data
const partiesList = ref([]);      // For list: full original data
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

// Fetch parties and votes for selected municipality with sorting
const fetchParties = async (municipality) => {
  if (!municipality) return;
  try {
    const res = await axios.get('http://localhost:8080/municipal/search', {
      params: {
        municipality,
        sort: sortOrder.value,
      }
    });

    partiesList.value = res.data; // keep original data for list

    // Transform API data for chart consumption
    partiesData.value = res.data.map(party => ({
      registeredName: party.partyName,
      validPartyVotes: Number(party.votes) || 0
    }));

    console.log("Original party data for list:", partiesList.value);
    console.log("Transformed party data for chart:", partiesData.value);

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
    console.log('PartyTotals:', response.data); // Debugging
    // response.data is object { partijNaam: stemmen }
    totalPartyVotes.value = Object.entries(response.data).map(([name, votes]) => ({
      registeredName: name,
      validPartyVotes: votes
    }));
  } catch (error) {
    console.log("Error getting total party votes:", error);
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
        <li>
          <router-link to="/province/votes" style="text-decoration: none; color: inherit;">Provincie</router-link>
        </li>
        <li>
          <router-link to="/constituency" style="text-decoration: none; color: inherit;">Kieskring</router-link>
        </li>
        <li>
          <router-link to="/municipality-search" style="text-decoration: none; color: inherit;">Gemeente</router-link>
        </li>
        <li>Woonplaats</li>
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
      <ul
          v-if="municipalityInput.length > 0 && filteredMunicipalities.length && !selectedMunicipality"
          style="border: 1px solid #ccc; max-height: 150px; overflow-y: auto; padding-left: 0; list-style:none;"
      >
        <li
            v-for="muni in filteredMunicipalities"
            :key="muni"
            @click="selectMunicipality(muni)"
            style="cursor: pointer; padding: 4px 8px;"
        >
          {{ muni }}
        </li>
      </ul>

      <!-- Show total party votes bar chart when no municipality selected -->
      <BarChartMuni v-if="!selectedMunicipality" :parties="totalPartyVotes"/>

      <div v-if="selectedMunicipality">
        <h2>Stemmen in {{ selectedMunicipality }}</h2>

        <!-- Show bar chart for selected municipality -->
        <BarChartMuni :parties="partiesData" :municipality="selectedMunicipality" />


        <!-- Party list with full data -->
        <ul class="party-list">
          <li v-for="party in partiesList" :key="party.affiliationIdentifier">
            <router-link
                class="party-item-link"
                :to="{
                name: 'MunicipalCandidates',
                params: {
                  municipalName: selectedMunicipality,
                  affiliationId: party.affiliationIdentifier,
                  registeredName: party.partyName
                }
              }"
            >
              <h3>{{ party.partyName }}</h3>
              <p>Stemmen: {{ party.votes }}</p>
            </router-link>
          </li>
        </ul>
      </div>
    </div>
  </div>
</template>
