<!-- ResidenceSelect.vue -->
<script setup>
import { ref, onMounted, watch } from 'vue'
import axios from 'axios'

const residences = ref([])
const selected   = ref('')
const emit       = defineEmits(['update'])

const fetchResidences = async () => {
  try {
    const { data } = await axios.get('http://localhost:8080/national/residences')
    residences.value = Array.isArray(data) ? data.sort() : []
  } catch (e) {
    console.error('Error fetching residences', e)
  }
}

onMounted(fetchResidences)
watch(selected, (val) => val && emit('update', val))
</script>

<template>
  <select v-model="selected" class="select-filter">
    <option disabled value="">Woonplaats</option>
    <option v-for="place in residences" :key="place" :value="place">
      {{ place }}
    </option>
  </select>
</template>

<style scoped>
.select-filter {
  width: 100%;
  max-width: 300px;
  margin: 0 auto;
}
</style>
