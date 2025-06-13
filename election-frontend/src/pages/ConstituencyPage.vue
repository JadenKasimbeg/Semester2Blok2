<script setup>
import { ref, computed, watch, onMounted } from 'vue';
import { getConstituencies } from '@/services/electionService';
import YearSelector from "@/components/YearSelector.vue";
import BarChart from "@/barcharts/BarChart.vue";
import {
  extractUniqueContestsByYear,
  extractYearsFromList,
  groupPartyVotes,
  normalizeName
} from "@/Utils/electionUtils.ts";
import Sidebar from "@/components/Sidebar.vue";

const constituencies = ref([]);
const selectedYear = ref('');
const selectedContest = ref('');

const fetchConstituencies = async () => {
  try {
    const response = await getConstituencies();
    constituencies.value = response.data;
    console.log("All contests in TK2023:");
    constituencies.value
        .filter(c => c.electionIdentifier === "TK2023")
        .map(c => c.contestName)
        .filter(Boolean)
        .forEach(name => console.log("🧪 Contest name:", `"${name}"`));
  } catch (error) {
    console.error('Error fetching constituencies:', error);
  }
};

onMounted(fetchConstituencies);

const availableYears = computed(() =>
    extractYearsFromList(constituencies.value)
);

const uniqueContests = computed(() =>
    extractUniqueContestsByYear(constituencies.value, selectedYear.value)
);

// Filtered data for chart (only party-level)
const parties = computed(() => {
  const normalizedSelected = normalizeName(selectedContest.value).toLowerCase();

  const filtered = constituencies.value.filter(c =>
      c.electionIdentifier?.trim().toLowerCase() === selectedYear.value?.trim().toLowerCase() &&
      normalizeName(c.contestName).toLowerCase() === normalizedSelected &&
      c.candidateIdentifier === 0
  );

  return groupPartyVotes(filtered);
});

const totalPartiesForYear = computed(() => {
  const grouped = {};

  constituencies.value.forEach(c => {
    if (
        c.electionIdentifier === selectedYear.value &&
        c.candidateIdentifier === 0
    ) {
      const name = c.registeredName;

      if (!grouped[name]) {
        grouped[name] = {
          registeredName: name,
          validPartyVotes: 0,
        };
      }

      grouped[name].validPartyVotes += c.validPartyVotes;
    }
  });

  return Object.values(grouped);
});

// Reset contest when year changes
watch(selectedYear, () => {
  selectedContest.value = '';
});
</script>

<template>
  <div class="page-container">
    <Sidebar />

    <main class="main-content">
      <div class="container">
        <!-- Title & Description -->
        <div class="section-title">Stemmen per Kieskring</div>
        <p class="page-description">
          Kies een kieskring om de stemverdeling per partij te zien.
          Laat dit leeg voor een totaaloverzicht over alle kieskringen.
        </p>

        <YearSelector :years="availableYears" @update:year="selectedYear = $event" class="form-row"/>

        <!-- Select + Reset -->
        <div v-if="selectedYear" class="form-row">
          <select v-if="selectedYear" v-model="selectedContest" class="select-filter">
            <option disabled value="">Kieskring</option>
            <option v-for="contest in uniqueContests" :key="contest" :value="contest">
              {{ contest }}
            </option>
          </select>

          <button
              v-if="selectedContest"
              @click="selectedContest = ''"
              class="reset-button"
          >
            Totaaloverzicht
          </button>
        </div>

        <!-- Chart -->
        <div class="chart-container">
          <BarChart
              v-if="selectedYear && !selectedContest && totalPartiesForYear.length > 0"
              :parties="totalPartiesForYear"
              :contest="'Totaaloverzicht'"
          />
          <p v-else-if="selectedYear && !selectedContest">Geen partijen gevonden voor dit jaar.</p>

          <div v-if="selectedContest">
            <BarChart :parties="parties" :contest="selectedContest" />
        </div>
          <p v-else>Geen gegevens beschikbaar.</p>
        </div>
      </div>
    </main>
  </div>
</template>
