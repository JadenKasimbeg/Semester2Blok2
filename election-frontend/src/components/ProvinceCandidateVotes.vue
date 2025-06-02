<script setup>
import {ref, computed, onMounted} from 'vue';
import {useRoute} from 'vue-router';
import axios from 'axios';

const props = defineProps([`provinceName`, `affiliationId` , `registeredName`]);
const candidates = ref([]);

const fetchData = async () => {
  try{
    const response = await axios.get('http://localhost:8080/province/candidates', {
      params: {
        province: props.provinceName,
        affiliationId: props.affiliationId
      }
    });
    candidates.value = response.data;
    console.log("candidates", response.data);
  }catch(error) {
    console.error("Failed to fetch data", error);
  }
};
console.log("Route params:", props);

onMounted(fetchData);
</script>/

<template>
  <main class="main-content">
    <h2 v-if="candidates.length > 0 ">{{ props.registeredName }} - Kandidaat stemmen in Provincie :
      {{ props.provinceName }}</h2>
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
