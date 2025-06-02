<script setup>
import {ref, computed, onMounted} from 'vue';
import axios from 'axios';
import ResidenceSelect from "@/components/ResidenceSelect.vue";

const props = defineProps([`municipalName`, `affiliationId` , `registeredName`]);
const candidates = ref([]);

const fetchData = async () => {
  try {
    const response = await axios.get('http://localhost:8080/constituency/candidates', {
      params: {
        contestName: props.contestName, // contestName uit de route parameters
        affiliationId: props.affiliationId // affiliationId uit de route parameters
      }
    });
    candidates.value = response.data;
    console.log("candidates", response.data);
  } catch (error) {
    console.error("Failed to fetch data", error);
  }
};

console.log("Route params:", props);


onMounted(fetchData);
</script>

<template>
  <div class="page-container">
    <div class="sidebar">
      <aside class="sidebar">
        <ul>
          <li><router-link to="/province/votes" style="text-decoration: none; color: inherit;">Provincie</router-link></li>
          <li><router-link to="/constituency" style="text-decoration: none; color: inherit;">Kieskring</router-link></li>
          <li><router-link to="/municipality-search" style="text-decoration: none; color: inherit;">Gemeente</router-link></li>
          <li><ResidenceSelect @update="handleResidenceUpdate" /></li>
          <li>Stembureau</li>
        </ul>
      </aside>
    </div>
    <main class="main-content">
      <h2 v-if="candidates.length > 0 ">{{ props.registeredName }} - Kandidaat stemmen in Gemeente :  {{ props.municipalName}}</h2>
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
        <router-link to="/municipality-search">← Terug naar gem</router-link>
      </div>
    </main>

  </div>

</template>
