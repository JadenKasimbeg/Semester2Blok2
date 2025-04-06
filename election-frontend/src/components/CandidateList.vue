<template>
  <div>
    <h1>Partij: {{ partyName.toUpperCase() }}</h1>
    <h2>Kandidaten</h2>
    <ul class="candidate-list">
      <candidate-search-bar/>
      <li v-for="candidate in candidates" :key="candidate.name" class="candidate-card">
        {{ candidate.name }} — {{ candidate.votes.toLocaleString() }} stemmen
      </li>
    </ul>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import axios from 'axios';
import CandidateSearchBar from "@/components/CandidateSearchBar.vue";

const route = useRoute();
const partyId = route.params.id;

const candidates = ref([]);
const partyName = ref('Naam Onbekend');

onMounted(async () => {
  try {
    const res = await axios.get(`http://localhost:8080/national/parties/${partyId}`);
    console.log('Full response:', res.data);
    candidates.value = res.data.candidates;
    partyName.value = res.data.partyName;
  } catch (e) {
    console.error('Error loading candidates', e);
  }
});
</script>

