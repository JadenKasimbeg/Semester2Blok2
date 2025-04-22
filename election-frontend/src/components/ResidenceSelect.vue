<script setup>
import { ref, onMounted, watch } from 'vue'
import axios from 'axios'

const residences = ref([])
const selected = ref('')

const emit = defineEmits(['update'])

const fetchResidences = async () => {
  const response = await axios.get('http://localhost:8080/national/residences')
  residences.value = Array.from(response.data).sort()
}

onMounted(fetchResidences)

watch(selected, (val) => {
  if (val) emit('update', val)
})
</script>

<template>
  <select v-model="selected" class="select-filter">
    <option disabled value="">Woonplaats</option>
    <option v-for="place in residences" :key="place" :value="place">
      {{ place }}
    </option>
  </select>
</template>


