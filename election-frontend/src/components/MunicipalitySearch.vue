<script setup>
import { ref, computed, onMounted } from 'vue';
import axios from 'axios';

// Reactive refs
const municipalityInput = ref('');
const municipalities = ref([]);
const selectedMunicipality = ref('');
const partiesData = ref([]);

// Fetch all municipalities for autocomplete suggestions
const fetchMunicipalities = async () => {
  try {
    const res = await axios.get('http://localhost:8080/municipal/all');
    municipalities.value = res.data;
  } catch (error) {
    console.error('Error fetching municipalities:', error);
  }
};

// Fetch parties and votes when a municipality is selected
const fetchParties = async (municipality) => {
  try {
    const res = await axios.get('http://localhost:8080/municipal/search', {
      params: { municipality }
    });
    partiesData.value = res.data;
  } catch (error) {
    console.error('Error fetching parties:', error);
  }
};

// Filter municipalities based on input for autocomplete
const filteredMunicipalities = computed(() => {
  if (!municipalityInput.value) return [];
  return municipalities.value.filter(muni =>
      muni.toLowerCase().includes(municipalityInput.value.toLowerCase())
  );
});

// When user selects a municipality from suggestions
const selectMunicipality = (muni) => {
  selectedMunicipality.value = muni;
  municipalityInput.value = muni;
  fetchParties(muni);
};

onMounted(() => {
  fetchMunicipalities();
});

// Computed property to expose parties to template
const parties = computed(() => partiesData.value);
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
          placeholder="Typ om te zoeken..."
      />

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


      <div v-if="selectedMunicipality">
        <h2>Stemmen in {{ selectedMunicipality }}</h2>

        <div class="party-list-wrapper">
          <ul class="party-list">
            <li v-for="party in parties" :key="party.partyName">
              <div class="party-item-link">
                <h3>{{ party.partyName }}</h3>
                <p>Stemmen: {{ party.votes }}</p>
              </div>
            </li>
          </ul>
        </div>
      </div>
    </div>
  </div>
</template>
