<script setup>
import { ref, onMounted, computed, watch } from 'vue';
import { getProvinceVotes } from '@/services/electionService';
import BarChart from "@/barcharts/BarChart.vue";
import YearSelector from "@/components/YearSelector.vue";
import {
  extractYearsFromList,
  normalizeName,
  groupPartyVotes
} from "@/Utils/electionUtils.ts";
import Sidebar from "@/components/Sidebar.vue";

const provinceVotes = ref({});
const selectedProvince = ref('');
const selectedYear = ref('');
const availableYears = ref([]);

// Fetch province votes
const fetchProvinceVotes = async () => {
  try {
    const response = await getProvinceVotes();
    provinceVotes.value = response.data;
    availableYears.value = extractYearsFromList(
        Object.values(response.data).flat()
    );
  } catch (error) {
    console.error("Error fetching province votes:", error);
  }
};

onMounted(fetchProvinceVotes);

const availableProvinces = computed(() => {
  if (!selectedYear.value) return [];
  return Object.keys(provinceVotes.value)
      .filter(key => key.includes(`::${selectedYear.value}`))
      .map(key => key.split('::')[0]);
});

const parties = computed(() => {
  if (!selectedYear.value) return [];

  const allVotes = selectedProvince.value
      ? provinceVotes.value[`${selectedProvince.value}::${selectedYear.value}`] || []
      : Object.entries(provinceVotes.value)
          .filter(([key]) => key.includes(`::${selectedYear.value}`))
          .flatMap(([_, votes]) => votes);

  return groupPartyVotes(allVotes);
});

watch(selectedYear, () => {
  selectedProvince.value = '';
});
</script>

<template>
  <div class="page-container">
    <Sidebar />

    <main class="main-content">
      <div class="container">
        <div class="section-title">Stemmen per Provincie</div>
        <p class="page-description">
          Kies hieronder een provincie om de stemverdeling per partij te zien.
          Laat leeg voor een totaaloverzicht over alle provincies.
        </p>

        <YearSelector :years="availableYears" @update:year="selectedYear = $event" class="form-row"/>

        <div v-if="selectedYear" class="form-row">
          <select
              id="province"
              v-model="selectedProvince"
              class="select-filter"
          >
            <option value="" disabled>Kies provincie…</option>
            <option v-for="province in availableProvinces" :key="province" :value="province">
              {{ province }}
            </option>
          </select>

          <button
              v-if="selectedProvince"
              @click="selectedProvince = ''"
              class="reset-button"
          >
            Totaaloverzicht
          </button>
        </div>

        <div class="chart-container">
          <BarChart
              v-if="parties.length > 0"
              :parties="parties"
              :province="selectedProvince"
          />
          <p v-else>Geen gegevens beschikbaar.</p>
        </div>
      </div>
    </main>
  </div>
</template>
