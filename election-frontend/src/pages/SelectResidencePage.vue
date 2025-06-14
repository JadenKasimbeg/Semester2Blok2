<script setup>
import Sidebar from '@/components/Sidebar.vue'
import ResidenceSelect from '@/components/ResidenceSelect.vue'
import { ref } from 'vue'

const selected = ref('')
const handleSelect = (val) => selected.value = val
</script>

<template>
  <div class="page-container">
    <Sidebar />
    <main class="main-content">
      <div class="container">
        <div class="section-title">Kies jouw woonplaats</div>
        <p class="page-description">
          Selecteer jouw woonplaats om stemgegevens per gemeente te bekijken.
        </p>
        <div class="form-row">
          <ResidenceSelect @update="handleSelect" />
        </div>
        <div v-if="selected" class="button-wrapper">
          <router-link
              :to="{ path: '/parties', query: { residence: selected } }"
              class="cta-button residence-btn"
          >
            Bevestig selectie
          </router-link>
        </div>
      </div>
    </main>
  </div>
</template>

<style scoped>
.button-wrapper {
  text-align: center;
  margin-top: 1.5rem;
}
</style>
