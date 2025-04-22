<template>
  <div class="woonplaats-select">
    <label for="residence">Filter op woonplaats:</label>
    <select id="residence" v-model="selected" @change="handleChange">
      <option disabled value="">Selecteer een woonplaats</option>
      <option
          v-for="residence in residenceList"
          :key="residence"
          :value="residence"
      >
        {{ residence }}
      </option>
    </select>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAllResidences } from '@/services/electionService'

const residenceList = ref([])
const selected = ref('')

const emit = defineEmits(['update'])

const handleChange = () => {
  emit('update', selected.value)
}

onMounted(async () => {
  const response = await getAllResidences()
  residenceList.value = response.sort((a, b) => a.localeCompare(b))
})
</script>

<style scoped>
.woonplaats-select {
  margin-bottom: 1rem;
}

label {
  font-weight: bold;
  display: block;
  margin-bottom: 0.5rem;
}

select {
  width: 100%;
  padding: 0.5rem;
  font-size: 1rem;
  border-radius: 4px;
  border: 1px solid #ccc;
}
</style>
