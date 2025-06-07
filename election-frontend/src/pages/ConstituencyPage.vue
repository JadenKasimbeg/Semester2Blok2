<!-- src/pages/ConstituencyPage.vue -->
<script setup>
import { ref, onMounted, computed } from 'vue';
import {getConstituencies, getTotalPartyVotesPerConstituency, getUniqueContests} from '@/services/electionService';
import BarChart from "@/barcharts/BarChart.vue";

const constituencies = ref([]);
const selectedContest = ref('');
const totalPartyVotes = ref([]);
const uniqueContests = ref([]);


const fetchConstituency = async () => {
  try {
    const response = await getConstituencies();
    constituencies.value = response.data;
    console.log("bana:", response.data);
  } catch (error) {
    console.log("Error getting constituencies data:", error);
  }
};

const fetchTotalPartyVotes = async () => {
  try {
    const response = await getTotalPartyVotesPerConstituency();
    totalPartyVotes.value = Object.entries(response.data).map(([name, votes]) => ({
      registeredName: name,
      validPartyVotes: votes
    }));
  } catch (error) {
    console.log("Error getting total party votes:", error);
  }
};

const fetchUniqueContests = async () => {
  try {
    const response = await getUniqueContests(); // die functie maak je aan in electionService
    uniqueContests.value = response.data;
    console.log("tollie:", response.data);
  } catch (error) {
    console.log("Error getting unique contests:", error);
  }
};


onMounted(() => {
  fetchConstituency();
  fetchTotalPartyVotes();
  fetchUniqueContests();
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
        <li><router-link to="/province/votes" style="text-decoration: none; color: inherit;">Provincie</router-link></li>
        <li><router-link to="/constituency" style=" text-decoration: none; color: inherit;">Kieskring</router-link></li>
        <li><router-link to="/municipality-search" style="text-decoration: none; color: inherit;">Gemeente</router-link></li>
        <li>Woonplaats</li>
        <li><router-link to="/stations" style="text-decoration: none; color: inherit;">Stembureau</router-link></li>
      </ul>
    </aside>

    <div class="main-content">
      <h1>Stemmen Per Kieskring</h1>
      <label for="contest">Kies een Kieskring:</label>
      <select v-model="selectedContest">
        <option value="" disabled>Kieskring</option>
        <option v-for="contest in uniqueContests" :key="contest" :value="contest">
          {{ contest }}
        </option>
      </select>

      <button v-if="selectedContest" @click="selectedContest = ''" class="reset-button">
        ← Terug naar totaaloverzicht
      </button>

      <BarChart v-if="!selectedContest" :parties="totalPartyVotes" :contest="selectedContest"/>

      <div v-if="selectedContest">
        <BarChart :parties="parties" :contest="selectedContest"/>
      </div>
    </div>
  </div>
</template>
