<template>
  <div class="search-bar">
    <input
        type="text"
        v-model="search"
        @input="onInput"
        @keydown.enter.prevent="selectStation(search)"
        placeholder="Zoek op stembureau..."
    />
    <ul v-if="filteredSuggestions.length > 0" class="suggestions">
      <li
          v-for="station in filteredSuggestions"
          :key="station"
          @click="selectStation(station)"
      >
        {{ station }}
      </li>
    </ul>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue';

const props = defineProps({
  allStations: Array,
  selectedMunicipality: String
});
const emits = defineEmits(['update:search']);

const search = ref('');
const showSuggestions = ref(true);

const stationNamesInMunicipality = computed(() => {
  return props.allStations
      .filter(s => s.municipality === props.selectedMunicipality)
      .map(s => s.stationName);
});

const filteredSuggestions = computed(() => {
  if (!search.value || !showSuggestions.value) return [];
  return [...new Set(stationNamesInMunicipality.value)].filter(name =>
      name.toLowerCase().includes(search.value.toLowerCase())
  );
});

const onInput = () => {
  showSuggestions.value = true;
  emits('update:search', search.value);
};

const selectStation = (name) => {
  search.value = name;
  emits('update:search', name);
  showSuggestions.value = false;
};

// Reset search if municipality changes
watch(() => props.selectedMunicipality, () => {
  search.value = '';
  showSuggestions.value = true;
});
</script>

<style scoped>
.search-bar {
  position: relative;
  width: 300px;
}

input {
  width: 100%;
  padding: 8px;
  font-size: 1rem;
}

.suggestions {
  position: absolute;
  width: 100%;
  background: white;
  border: 1px solid #ccc;
  z-index: 10;
  max-height: 200px;
  overflow-y: auto;
  margin: 0;
  padding: 0;
  list-style: none;
}

.suggestions li {
  padding: 8px;
  cursor: pointer;
}

.suggestions li:hover {
  background-color: #eee;
}
</style>
