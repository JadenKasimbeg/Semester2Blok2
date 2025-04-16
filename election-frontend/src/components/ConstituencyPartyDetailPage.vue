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
    const response = await axios.get('http://localhost:8080/constituency/candidates');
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
const filteredCandidates = computed(() =>
    candidates.value.filter(c =>
        c.ContestName === props.contestName &&
        c.registeredName === props.registeredName &&
        c.affiliationId === Number(props.affiliationId) &&
        c.CandidateIdentifier > 0
    )
);
</script>

<template>
  <div class="container">
    <h2 v-if="party">{{ party.registeredName }} - Kandidaten</h2>
    <h2 v-else>Partijgegevens worden geladen...</h2>

    <div v-for="candidate in filteredCandidates" :key="candidate.CandidateIdentifier" class="candidate-box">
      <h3>{{ candidate.firstName }} {{ candidate.lastName }}</h3>
      <p>Votes: {{ candidate.validCandidateVotes }}</p>
    </div>
    <p v-if="filteredCandidates.length === 0">Geen kandidaten gevonden.</p>

  <router-link to="/constituency">← Terug naar kieskringen</router-link>
  </div>
</template>

<style scoped>
.party-detail-page {
  padding: 20px;
}

ul {
  margin-top: 15px;
  list-style: none;
  padding: 0;
}

li {
  padding: 6px 0;
  border-bottom: 1px solid #eee;
}

.candidate-box {
  margin-top: 10px;
  padding: 5px;
  border-top: 1px solid #ddd;
  color: black;
}
</style>
