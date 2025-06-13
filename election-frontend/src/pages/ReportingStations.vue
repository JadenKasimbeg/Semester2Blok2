<script setup>
import Sidebar from '@/components/Sidebar.vue'
import ReportingStationList from '@/components/ReportingStationList.vue'
</script>

<template>
  <div class="page-container">
      <Sidebar />

    <main class="main-content">
      <div class="container">
        <div class="section-title">Stemmen per stembureau</div>
        <p class="page-description">
          Kies eerst een jaar, selecteer een gemeente en zoek (optioneel) op naam van het stembureau.
        </p>

        <!-- Our refactored list component -->
        <ReportingStationList />
      </div>
    </main>
  </div>
</template>
