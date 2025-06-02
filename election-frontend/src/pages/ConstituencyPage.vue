<script setup>
import { ref, onMounted, computed } from 'vue';
import axios from "axios";
import BarChart from "@/barcharts/BarChart.vue";
import ResidenceSelect from "@/components/ResidenceSelect.vue";

const constituencies = ref([]);
const selectedContest = ref('');
const totalPartyVotes = ref([]);

const fetchConstituency = async () => {
  try {
    const response = await axios.get('http://localhost:8080/constituency');
    console.log('Fetched data:', response.data);
    constituencies.value = response.data;
  } catch (error) {
    console.log("Error getting constituencies data:", error);
  }
};

const fetchTotalPartyVotes = async () => {
  try {
    const response = await axios.get('http://localhost:8080/constituency/party-totals');
    totalPartyVotes.value = Object.entries(response.data).map(([name, votes]) => ({
      registeredName: name,
      validPartyVotes: votes
    }));
  } catch (error) {
    console.log("Error getting total party votes:", error);
  }
};

onMounted(() => {
  fetchConstituency();
  fetchTotalPartyVotes();
});

const parties = computed(() =>
    constituencies.value.filter(
        c => c.contestName === selectedContest.value && c.candidateIdentifier === 0
    )
);
</script>

<template>
  <div class="page-container">
    <aside class="sidebar">
      <ul>
        <li>
          <router-link to="/province/votes" style=" text-decoration: none; color: inherit;">Provincie</router-link>
        </li>
        <li>
          <router-link to="/constituency" style=" text-decoration: none; color: inherit;">Kieskring</router-link>
        </li>
        <li><router-link to="/municipality-search" style="text-decoration: none; color: inherit;">Gemeente</router-link></li>
        <li><ResidenceSelect @update="handleResidenceUpdate" /></li>
        <li>Stembureau</li>
      </ul>
    </aside>

    <div class="main-content">
      <h1>Stemmen Per Kieskring</h1>
      <label for="contest">Kies een Kieskring:</label>
      <select v-model="selectedContest">
        <option value="" disabled>Kieskring</option>
        <option v-for="contest in [...new Set(constituencies.map(c => c.contestName))]" :key="contest" :value="contest">
          {{ contest }}
        </option>
      </select>

      <button v-if="selectedContest" @click="selectedContest = ''" class="reset-button">
        ← Terug naar totaaloverzicht
      </button>

      <BarChart v-if="!selectedContest" :parties="totalPartyVotes" :contest="selectedContest"/>

      <div v-if="selectedContest">
        <h2>Stemmen in {{ selectedContest }}</h2>
        <BarChart :parties="parties" :contest="selectedContest"/>
      </div>
    </div>
  </div>
</template>
