<template>
  <div class="candidate-list">
    <div
        class="candidate-card"
        v-for="candidate in candidates"
        :key="candidate.id"
    >
      <h3>{{ candidate.name }}</h3>
<!--      <p><strong>Partij:</strong> {{ candidate.partyName }}</p>-->
      <p><strong>Stemmen:</strong> {{ candidate.votes }}</p>
    </div>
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

const props = defineProps({
  candidates: {
    type: Array,
    required: true
  }
})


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
