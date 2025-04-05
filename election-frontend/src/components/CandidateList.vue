<template>
  <div>
    <h2>Kandidaten</h2>
    <ul>
      <li v-for="candidate in candidates" :key="candidate.name">
        {{ candidate.name }} — {{ candidate.votes.toLocaleString() }} stemmen
      </li>
    </ul>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import axios from 'axios';

const route = useRoute();
const partyId = route.params.id;

const candidates = ref([]);

onMounted(async () => {
  try {
    const res = await axios.get(`http://localhost:8080/national/parties/${partyId}`);
    candidates.value = res.data.candidates;
  } catch (e) {
    console.error('Error loading candidates', e);
  }
});
</script>

