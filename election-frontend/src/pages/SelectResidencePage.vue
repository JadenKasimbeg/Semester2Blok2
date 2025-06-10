<template>
  <div class="select-residence-page">
    <h1>Kies jouw woonplaats</h1>
    <ResidenceSelect @update="handleSelect" />

    <div v-if="selected" class="button-wrapper">
      <router-link :to="{ path: '/parties', query: { residence: selected } }" class="button">
        Bevestig selectie
      </router-link>
    </div>
  </div>
</template>

<script setup>
import ResidenceSelect from '@/components/ResidenceSelect.vue'
import { ref } from 'vue'

const selected = ref('')

const handleSelect = (val) => {
  selected.value = val
}
</script>

<style scoped>
.select-residence-page {
  max-width: 600px;
  margin: auto;
  padding: 2rem;
  text-align: center;
}

.button-wrapper {
  margin-top: 2rem;
}
</style>
