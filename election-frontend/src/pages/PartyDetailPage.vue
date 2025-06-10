<template>
  <div class="page-container">
    <aside class="sidebar">
      <ul>
        <li>Provincie</li>
        <li>
          <router-link to="/constituency" style=" text-decoration: none; color: inherit;" > Kieskring </router-link>
        </li>
        <li>Gemeente</li>
        <li>Woonplaats</li>
        <router-link to="/stations" style="text-decoration: none; color: inherit;">Stembureau</router-link>
      </ul>
    </aside>

    <main class="main-content">
      <candidate-search-bar />
      <CandidateList />
    </main>
  </div>
</template>

<script setup>
import CandidateList from '@/components/CandidateList.vue';
import { useRoute } from 'vue-router';
import CandidateSearchBar from "@/components/CandidateSearchBar.vue";

const route = useRoute();
const partyName = route.params.name || "Naam onbekend";
</script>
