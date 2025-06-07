<!-- MunicipalityPage.vue -->
<script setup>
import MunicipalitySearch from "@/components/MunicipalitySearch.vue";
</script>

<template>
  <div class="page-container">
    <aside class="sidebar">
      <ul>
        <li><router-link to="/province/votes" style="text-decoration: none; color: inherit;">Provincie</router-link></li>
        <li><router-link to="/constituency" style="text-decoration: none; color: inherit;">Kieskring</router-link></li>
        <li><router-link to="/municipality-search" style="text-decoration: none; color: inherit;">Gemeente</router-link></li>
        <li>Woonplaats</li>
        <li>Stembureau</li>
      </ul>
    </aside>

    <MunicipalitySearch />
  </div>
</template>
