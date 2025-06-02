<script setup>
import { ref, onMounted, computed } from 'vue';
import axios from "axios";
import BarChart from "@/barcharts/BarChart.vue";
import ResidenceSelect from "@/components/ResidenceSelect.vue";

const provinceVotes = ref({});
const selectedProvince = ref('');
const totalPartyVotes = ref({});

const fetchProvinceVotes = async () => {
  try {
    const response = await axios.get('http://localhost:8080/province/votes');
    console.log('Fetched province votes:', response.data);
    provinceVotes.value = response.data;
  } catch (error) {
    console.error("Error fetching province votes:", error);
  }
};

const fetchTotalPartyVotes = async () => {
  try {
    const response = await axios.get('http://localhost:8080/constituency/party-totals');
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

const parties = computed(() => provinceVotes.value[selectedProvince.value] || []);
</script>

<template>
  <div class="page-container">
    <aside class="sidebar">
      <ul>
        <li>
          <router-link to="/province/votes" style="text-decoration: none; color: inherit;">Provincie</router-link>
        </li>
        <li>
          <router-link to="/constituency" style="text-decoration: none; color: inherit;">Kieskring</router-link>
        </li>
        <li><router-link to="/municipality-search" style="text-decoration: none; color: inherit;">Gemeente</router-link></li>
        <li><ResidenceSelect @update="handleResidenceUpdate" /></li>
        <li>Stembureau</li>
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

      <BarChart :parties="selectedProvince ? parties : totalPartyVotes" :province="selectedProvince"/>

    </div>
  </div>
</template>
