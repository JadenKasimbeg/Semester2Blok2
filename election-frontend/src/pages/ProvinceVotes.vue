<script setup>
import { ref, onMounted, computed, watch } from 'vue';
import { getProvinceVotes } from '@/services/electionService';
import BarChart from "@/barcharts/BarChart.vue";
import YearSelector from "@/components/YearSelector.vue";
import {
  extractYearsFromList,
  normalizeName,
  groupPartyVotes
} from "@/Utils/electionUtils";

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
    <aside class="sidebar">
      <ul>
        <li><router-link to="/province/votes">Provincie</router-link></li>
        <li><router-link to="/constituency">Kieskring</router-link></li>
        <li><router-link to="/municipality-search">Gemeente</router-link></li>
        <li>Woonplaats</li>
        <li><router-link to="/stations">Stembureau</router-link></li>
      </ul>
    </aside>

    <div class="main-content">
      <h1>Stemmen per Provincie</h1>

      <YearSelector :years="availableYears" @update:year="selectedYear = $event" />

      <div v-if="selectedYear">
        <label for="province">Kies een Provincie:</label>
        <select v-model="selectedProvince">
          <option disabled value="">Kies provincie</option>
          <option v-for="province in availableProvinces" :key="province" :value="province">
            {{ province }}
          </option>
        </select>

        <button v-if="selectedProvince" @click="selectedProvince = ''" class="reset-button">
          ← Terug naar totaaloverzicht
        </button>

        <BarChart
            v-if="parties.length > 0"
            :parties="parties"
            :province="selectedProvince"
        />
        <p v-else>Geen gegevens beschikbaar.</p>
      </div>

      <p v-else>Selecteer eerst een verkiezingsjaar.</p>
    </div>
  </div>
</template>

