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
          <li>Stembureau</li>
        </ul>
      </ul>
    </aside>

    <main class="main-content">
      <CandidateList />
    </main>
  </div>
</template>

<script setup>
import CandidateList from '@/components/CandidateList.vue';
import { useRoute } from 'vue-router';

const route = useRoute();
const partyName = route.params.name || "Naam onbekend";
</script>
