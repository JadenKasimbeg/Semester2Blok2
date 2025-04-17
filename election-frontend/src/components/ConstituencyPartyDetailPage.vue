<script setup>
import {ref, computed, onMounted} from 'vue';
import {useRoute} from 'vue-router';
import axios from 'axios';

// Haal route parameters op
const props = defineProps(['contestName', 'affiliationId', 'registeredName']);
const candidates = ref([]);
// const { contestName, affiliationId } = route.params;
// const constituencies = ref([]);

// Fetch data van backend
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

// Vind de partij zelf op basis van contest en affiliation ID
const party = computed(() =>
    candidates.value.find(c =>
        c.ContestName === props.contestName &&
        c.registeredName === props.registeredName &&
        c.affiliationId === Number(props.affiliationId) &&
        c.CandidateIdentifier === 0
    )
);

// Vind alle kandidaten van deze partij binnen de contest
// const filteredCandidates = computed(() =>
//     candidates.value.filter(c =>
//         c.ContestName === props.contestName &&
//         c.registeredName === props.registeredName &&
//         c.affiliationId === Number(props.affiliationId) &&
//         c.CandidateIdentifier > 0
//     )
// );
</script>

<template>
  <main class="main-content">
    <h2 v-if="candidates.length > 0 ">{{ props.registeredName }} - Kandidaten</h2>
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

    <router-link to="/constituency">← Terug naar kieskringen</router-link>
  </main>
</template>
