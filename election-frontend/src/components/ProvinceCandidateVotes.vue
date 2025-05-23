<!-- src/pages/ProvinceCandidates.vue -->
<script setup>
import {ref, onMounted} from 'vue';
import { getProvinceCandidates } from '@/services/electionService';

const props = defineProps([`provinceName`, `affiliationId` , `registeredName`]);
const candidates = ref([]);

const fetchData = async () => {
  try{
    const response = await getProvinceCandidates(props.provinceName, props.affiliationId);
    candidates.value = response.data;
    console.log("candidates", response.data);
  }catch(error){
    console.error("Failed to fetch data", error);
  }
};

onMounted(fetchData);
</script>

<template>
  <main class="main-content">
    <h2 v-if="candidates.length > 0 ">{{ props.registeredName }} - Kandidaat stemmen in Provincie :  {{ props.provinceName}}</h2>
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
      <router-link to="/province/votes">← Terug naar provincies</router-link>
    </div>
  </main>
</template>
