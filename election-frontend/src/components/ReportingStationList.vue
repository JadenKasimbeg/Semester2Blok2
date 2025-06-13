<template>
  <!-- Controls row -->
  <div class="form-row">
    <YearSelector @update:year="selectedYear = $event" class="form-row"/>

    <select
        v-if="selectedYear"
        v-model="selectedMunicipality"
        class="select-filter"
    >
      <option disabled value="">Gemeente</option>
      <option v-for="m in municipalities" :key="m" :value="m">
        {{ m }}
      </option>
    </select>

    <ReportingStationSearchBar
        v-if="selectedMunicipality"
        :allStations="reportingStations"
        :selectedMunicipality="selectedMunicipality"
        @update:search="handleSearch"
        class="search-input"
    />
  </div>

  <!-- Grid of station cards -->
  <ul v-if="selectedMunicipality" class="reporting-stations-list">
    <li
        v-for="st in filteredStations"
        :key="station.electionId + '-' + station.stationId + '-' + station.partyId"
        class="reporting-stations-card"
    >
      <h3>Partij: {{ station.partyName }}</h3>
      <p>Stemmen: {{ station.votes }}</p>
    </li>
  </ul>

  <!-- Fallback message -->
  <p v-else class="page-description">
    Kies een gemeente en jaar om stembureaus te tonen.
  </p>
</template>

<script setup>
import {ref, onMounted, computed, watch} from 'vue';
import axios from 'axios';
import ReportingStationSearchBar from "@/components/ReportingStationSearchBar.vue";
import BarChartStations from "@/barcharts/BarChartStations.vue";
import {getAllReportingStations} from "@/services/electionService.js";
import YearSelector from "@/components/YearSelector.vue";

const reportingStations = ref([]);
const selectedMunicipality = ref('');
const searchQuery = ref('');
const selectedYear = ref("");

const municipalities = computed(() => {
  const names = reportingStations.value.map(s => s.municipality);
  return [...new Set(names)].filter(Boolean);
});

const filteredStations = computed(() => {
  return reportingStations.value.filter(station => {
    const matchesYear = !selectedYear.value || station.electionId === selectedYear.value;
    const matchesMunicipality = !selectedMunicipality.value || station.municipality === selectedMunicipality.value;
    const matchesStation = !searchQuery.value || station.stationName.toLowerCase() === searchQuery.value.toLowerCase();
    return matchesYear && matchesMunicipality && matchesStation;
  });
});


const handleSearch = (query) => {
  searchQuery.value = query;
};

const fetchStations = async () => {
  try {
    const response = await getAllReportingStations();
    reportingStations.value = response.data;
  } catch (error) {
    console.error('Failed to fetch data', error);
  }
};

watch(selectedYear, () => {
  selectedMunicipality.value = '';
  searchQuery.value = '';
});

watch(selectedMunicipality, () => {
  searchQuery.value = '';
});


onMounted(fetchStations);
</script>
