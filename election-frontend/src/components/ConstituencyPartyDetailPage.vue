<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import axios from 'axios';

// Haal route parameters op
const route = useRoute();
const { contestName, affiliationId } = route.params;

const constituencies = ref([]);

// Fetch data van backend
const fetchData = async () => {
  try {
    const response = await axios.get('http://localhost:8080/constituency');
    constituencies.value = response.data;
  } catch (error) {
    console.error("Failed to fetch data", error);
  }
};

onMounted(fetchData);

// Vind de partij zelf op basis van contest en affiliation ID
const party = computed(() =>
    constituencies.value.find(c =>
        c.contestName === contestName &&
        c.affiliationIdentifier == affiliationId &&
        c.candidateIdentifier === 0
    )
);

// Vind alle kandidaten van deze partij binnen de contest
const candidates = computed(() =>
    constituencies.value.filter(c =>
        c.contestName === contestName &&
        c.affiliationIdentifier == affiliationId &&
        c.candidateIdentifier > 0
    )
);
</script>

<template>
  <div class="party-detail-page">
    <h1>Kandidaten van {{ party?.registeredName }} in {{ contestName }}</h1>

    <ul v-if="candidates.length > 0">
      <li v-for="c in candidates" :key="c.candidateIdentifier">
        <strong>Kandidaat ID:</strong> {{ c.candidateIdentifier }} –
        <strong>Stemmen:</strong> {{ c.validCandidateVotes }}
      </li>
    </ul>

    <p v-else>Geen kandidaten gevonden.</p>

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
</style>
