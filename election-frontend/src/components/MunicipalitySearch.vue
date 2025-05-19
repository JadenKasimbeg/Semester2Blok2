<script setup>
import {ref, onMounted, watch} from 'vue';
import axios from 'axios';

const municipalities = ref([]);
const selectedMunicipality = ref('');
const parties = ref([]);

// Fetch all municipalities for dropdown/autocomplete
const fetchMunicipalities = async () => {
  try {
    const res = await axios.get('http://localhost:8080/municipal/all');
    municipalities.value = res.data;
  } catch (err) {
    console.error('Error fetching municipalities:', err);
  }
};

// Fetch parties and votes for selected municipality
const fetchVotesByMunicipality = async (municipality) => {
  try {
    const res = await axios.get('http://localhost:8080/municipal/search', {
      params: { municipality }
    });
    parties.value = res.data;
  } catch (err) {
    console.error('Error fetching votes:', err);
  }
};

onMounted(fetchMunicipalities);

// Watch for municipality selection changes
watch(selectedMunicipality, (newVal) => {
  if (newVal) {
    fetchVotesByMunicipality(newVal);
  } else {
    parties.value = [];
  }
});
</script>

<template>
  <div class="page-container">
    <aside class="sidebar">
      <ul>
        <li><router-link to="/province/votes" style="text-decoration: none; color: inherit;">Provincie</router-link></li>
        <li><router-link to="/constituency" style="text-decoration: none; color: inherit;">Kieskring</router-link></li>
        <li><router-link to="/municipality-search" style="text-decoration: none; color: inherit;">Gemeente</router-link></li>
        <li>Woonplaats</li>
        <li>Stembureau</li>
      </ul>
    </aside>

    <div class="main-content">
      <h1>Stemmen Per Gemeente</h1>

      <label for="municipality">Kies een Gemeente:</label>
      <select v-model="selectedMunicipality" id="municipality">
        <option value="" disabled>Gemeente selecteren</option>
        <option v-for="municipality in municipalities" :key="municipality" :value="municipality">
          {{ municipality }}
        </option>
      </select>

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
