<script setup>
import {ref, onMounted, computed} from 'vue';
import {getProvinceVotes, getTotalPartyVotesPerProvince} from '@/services/electionService';
import BarChart from "@/barcharts/BarChart.vue";

const provinceVotes = ref({});
const selectedProvince = ref('');
const totalPartyVotes = ref([]);

const fetchProvinceVotes = async () => {
  try {
    const response = await getProvinceVotes();
    console.log('Fetched province votes:', response.data);
    provinceVotes.value = response.data;
  } catch (error) {
    console.error("Error fetching province votes:", error);
  }
};

const fetchTotalPartyVotes = async () => {
  try {
    const response = await getTotalPartyVotesPerProvince();
    console.log('PartyTotals:', response.data);
    totalPartyVotes.value = Object.entries(response.data).map(([name, votes]) => ({
      registeredName: name,
      validPartyVotes: votes
    }));
  } catch (error) {
    console.log("Error getting total party votes:", error);
  }
};

onMounted(() => {
  fetchProvinceVotes();
  fetchTotalPartyVotes();
});

const parties = computed(() => selectedProvince.value ? (provinceVotes.value[selectedProvince.value] || []) : totalPartyVotes.value);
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
      <h1>Stemmen per Provincie</h1>
      <label for="province">Kies een Provincie:</label>
      <select v-model="selectedProvince">
        <option value="" disabled>Kies provincie</option>
        <option v-for="province in Object.keys(provinceVotes)" :key="province" :value="province">
          {{ province }}
        </option>
      </select>

      <button v-if="selectedProvince" @click="selectedProvince = ''" class="reset-button">
        ← Terug naar totaaloverzicht
      </button>

      <BarChart :parties="parties" :province="selectedProvince"/>
    </div>
  </div>
</template>
