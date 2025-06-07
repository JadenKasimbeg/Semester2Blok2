<template>
  <div class="page-container">
    <aside class="sidebar">
      <ul>
        <ul>
          <li>
            <router-link to="/province/votes" style="text-decoration: none; color: inherit;">Provincie</router-link>
          </li>
          <li>
            <router-link to="/constituency" style="text-decoration: none; color: inherit;">Kieskring</router-link>
          </li>
          <li>
            <router-link to="/municipality-search" style="text-decoration: none; color: inherit;">Gemeente</router-link>
          </li>
          <li>Woonplaats</li>
          <li>
            <router-link to="/stations" style="text-decoration: none; color: inherit;">Stembureau</router-link>
          </li>
        </ul>
      </ul>
    </aside>

    <main class="main-content">
      <StationList/>
    </main>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import StationList from '@/components/ReportingStationList.vue';

const station = ref({
  reportingStationName: '',
  registeredName: '',
  validVotes: ''
});
</script>
