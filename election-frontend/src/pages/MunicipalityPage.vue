<!-- src/pages/MunicipalityPage.vue -->
<script setup>
import Sidebar from '@/components/Sidebar.vue'
import MunicipalitySearch from '@/components/MunicipalitySearch.vue'
</script>

<template>
  <div class="page-container">
    <Sidebar />

    <main class="main-content">
      <div class="container">
        <div class="section-title">Stemmen per Gemeente</div>
        <p class="page-description">
          Zoek een gemeente om de stemverdeling per partij te bekijken.
          Laat leeg voor het totaaloverzicht van alle gemeentes.
        </p>

        <MunicipalitySearch />
      </div>
    </main>
  </div>
</template>
