<template>

  <YearSelector @update:year="selectedYear = $event" class="form-row"/>
  <div class="form-row">
    <select v-if="selectedYear" v-model="selectedMunicipality" class="select-filter" >
      <option value="" disabled>Gemeente</option>
      <option v-for="m in municipalities" :key="m" :value="m">{{ m }}</option>
    </select>
  </div>
  <h2 v-if="filteredStations.length > 0">Stembureaus</h2>
  <h2 v-else>Partijgegevens worden geladen...</h2>

  <ReportingStationSearchBar
      v-if="selectedMunicipality"
      :allStations="reportingStations"
      :selectedMunicipality="selectedMunicipality"
      @update:search="handleSearch"
  />

  <ul v-if="selectedMunicipality">
    <li
        v-for="station in filteredStations"
        :key="station.electionId + '-' + station.stationId + '-' + station.partyId"
        class="reporting-stations-card"
    >
      <h3>
        Partij: {{ station.partyName }}
      </h3>
      <p>Stemmen: {{ station.votes }}</p>
    </li>
  </ul>

  <!--  <BarChartStations :data="filteredStations" :municipality="selectedMunicipality" />-->

  <p v-if="filteredStations.length === 0">Geen reporting stations gevonden.</p>
</template>

<script setup>
import { ref, onMounted, computed, watch } from 'vue';
import axios from 'axios';
import ReportingStationSearchBar from "@/components/ReportingStationSearchBar.vue";
import BarChartStations from "@/barcharts/BarChartStations.vue";
import { getAllReportingStations } from "@/services/electionService.js";
import YearSelector from "@/components/YearSelector.vue";

const reportingStations = ref([]);
const selectedMunicipality = ref('');
const searchQuery = ref('');
const selectedYear = ref("");

// Logging added for computed output
const municipalities = computed(() => {
  try {
  const names = reportingStations.value.map(s => s.municipality);
  const unique = [...new Set(names)].filter(Boolean);
  console.log("Computed municipalities:", unique);
  return unique;
  } catch (err) {
    console.error("Error computing municipalities:", err);
    return [];
  }
});

const filteredStations = computed(() => {
  try {
  const result = reportingStations.value.filter(station => {
    const matchesYear = !selectedYear.value || station.electionId === selectedYear.value;
    const matchesMunicipality = !selectedMunicipality.value || station.municipality === selectedMunicipality.value;
    const matchesStation = !searchQuery.value || station.stationName.toLowerCase() === searchQuery.value.toLowerCase();
    return matchesYear && matchesMunicipality && matchesStation;
  });
  console.log("Filtered stations count:", result.length);
  return result;
  } catch (err) {
    console.error("Error filtering stations:", err);
    return [];
  }
});

const handleSearch = (query) => {
  console.log("Search input changed to:", query);
  searchQuery.value = query;
};

const fetchStations = async () => {
  try {
    console.log("Fetching all reporting stations...");
    const response = await getAllReportingStations();
    reportingStations.value = response.data;
    console.log("Successfully fetched", response.data.length, "stations");
  } catch (error) {
    console.error('Failed to fetch reporting stations:', error);
  }
};

watch(selectedYear, (val) => {
  console.log("Year changed to:", val);
  selectedMunicipality.value = '';
  searchQuery.value = '';
});

watch(selectedMunicipality, (val) => {
  console.log("Municipality changed to:", val);
  searchQuery.value = '';
});

onMounted(() => {
  console.log("Component mounted. Fetching data...");
  fetchStations();
});
</script>
