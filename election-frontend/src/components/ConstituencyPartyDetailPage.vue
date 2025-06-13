<!-- src/pages/ConstituencyCandidates.vue -->
<script setup>
import {ref, onMounted} from 'vue';
import { getConstituencyCandidates } from '@/services/electionService';

const props = defineProps(['contestName', 'affiliationId', 'registeredName']);
const candidates = ref([]);

const fetchData = async () => {
  try {
    const response = await getConstituencyCandidates(props.contestName, props.affiliationId);
    candidates.value = response.data;
    console.log("candidates", response.data);
  } catch (error) {
    console.error("Failed to fetch data", error);
  }
};

onMounted(fetchData);
</script>

<template>
  <main class="main-content">
    <h2 v-if="candidates.length > 0 ">{{ props.registeredName }} - Kandidaat stemmen in kieskring :
      {{ props.contestName }}</h2>
    <h2 v-else>Partijgegevens worden geladen...</h2>

    <ul class="candidate-list">
      <li
          v-for="candidate in candidates"
          :key="candidate.CandidateIdentifier"
          class="candidate-card">
        <h3>{{ candidate.firstName }} {{ candidate.lastName }}</h3>
        <p>Stemmen : {{ candidate.validCandidateVotes }}</p>
      </li>
    </ul>

    <p v-if="candidates.length === 0">Geen kandidaten gevonden.</p>

    <div class="backBtn">
      <router-link to="/constituency">← Terug naar kieskringen</router-link>
    </div>
  </main>
</template>
