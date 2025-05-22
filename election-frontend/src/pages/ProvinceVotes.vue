<script setup>
import { ref, onMounted, computed } from 'vue';
import axios from "axios";
import BarChart from "@/barcharts/BarChart.vue";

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

// ✅ Fetch totaal stemmen per partij (piechart)
const fetchTotalPartyVotes = async () => {
  try {
    const response = await axios.get('http://localhost:8080/constituency/party-totals');
    console.log('PartyTotals:', response.data); // Debugging
    // response.data is object { partijNaam: stemmen }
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

// Filter partijen van de geselecteerde provincie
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
        <li>Gemeente</li>
        <li>Woonplaats</li>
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

      <button v-if= "selectedProvince"  @click="selectedProvince = ''" class="reset-button">
        ← Terug naar totaaloverzicht
      </button>

      <!--      <PieChart :parties="totalPartyVotes" />-->
      <BarChart v-if="!selectedProvince" :parties="totalPartyVotes" />


      <div v-if="selectedProvince">
        <h2>Stemmen in {{ selectedProvince }}</h2>
        <div class="party-list-wrapper">
          <ul class="party-list1">
            <li
                v-for="party in parties"
                :key="party.affiliationIdentifier"
            >
              <router-link
                  class="party-item-link1"
                  :to="{
                name: `ProvinceCandidateVotes`,
                params: {
                  provinceName: selectedProvince,
                  affiliationId: party.affiliationIdentifier,
                  registeredName: party.registeredName
                }
                }"
              >
                <h3>{{ party.registeredName }}</h3>
                <p>Stemmen: {{ party.validPartyVotes }}</p>
              </router-link>
            </li>
          </ul>
        </div>
      </div>
    </div>
  </div>
</template>

