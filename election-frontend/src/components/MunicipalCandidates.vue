<script setup>
import { ref, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import axios from 'axios';

const route = useRoute();

const municipalityName = route.params.municipalityName;   // from route
const affiliationId = route.params.affiliationId;         // party id
const registeredName = route.params.registeredName;       // party name (optional display)

const candidates = ref([]);

const fetchCandidates = async () => {
  try {
    const response = await axios.get('http://localhost:8080/municipality/candidates', {
      params: {
        municipalityName,
        affiliationId,
      },
    });
    candidates.value = response.data;
    console.log('Candidates:', response.data);
  } catch (error) {
    console.error('Failed to fetch candidates', error);
  }
};

onMounted(() => {
  fetchCandidates();
});
</script>

<template>
  <main class="main-content">
    <h2 v-if="candidates.length > 0">
      {{ registeredName }} - Kandidaten in gemeente: {{ municipalityName }}
    </h2>
    <h2 v-else>Partijgegevens worden geladen...</h2>

    <ul class="candidate-list">
      <li v-for="candidate in candidates" :key="candidate.CandidateIdentifier" class="candidate-card">
        <h3>{{ candidate.firstName }} {{ candidate.lastName }}</h3>
        <p>Stemmen: {{ candidate.validCandidateVotes }}</p>
      </li>
    </ul>

    <p v-if="candidates.length === 0">Geen kandidaten gevonden.</p>

    <div class="backBtn">
      <router-link to="/municipality">← Terug naar gemeenten</router-link>
    </div>
  </main>
</template>
