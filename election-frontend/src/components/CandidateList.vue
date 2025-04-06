<template>
  <div>
    <h1>Partij: {{ partyName.toUpperCase() }}</h1>
    <h2>Kandidaten</h2>
    <CandidateSearchBar @update:search="handleSearch" />
    <ul class="candidate-list">
      <li v-for="candidate in candidates"
          :key="candidate.name"
          class="candidate-card"
      >
        {{ candidate.name }} — {{ candidate.votes.toLocaleString() }} stemmen
      </li>
    </ul>
  </div>
</template>


<script setup>
import { ref, onMounted, watch } from 'vue';
import { useRoute } from 'vue-router';
import axios from 'axios';
import CandidateSearchBar from "@/components/CandidateSearchBar.vue";

const route = useRoute();
const partyId = route.params.id;

const candidates = ref([]);
const partyName = ref('Naam Onbekend');
const search = ref('');

const fetchCandidates = async () => {
  try {
    const res = await axios.get(`http://localhost:8080/national/parties/${partyId}`, {
      params: { search: search.value }
    });
    candidates.value = res.data.candidates;
    partyName.value = res.data.partyName;
  } catch (e) {
    console.error('Error loading candidates', e);
  }
};


onMounted(() => {
  fetchCandidates();
});

function handleSearch(query) {
  search.value = query;
  fetchCandidates();
}
</script>
