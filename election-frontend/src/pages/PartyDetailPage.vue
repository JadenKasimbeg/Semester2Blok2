<template>
  <div class="page-container">
    <Sidebar></Sidebar>

    <main class="main-content">
      <CandidateList />
    </main>
  </div>
</template>

<script setup>
import CandidateList from '@/components/CandidateList.vue';
import { useRoute } from 'vue-router';
import Sidebar from "@/components/Sidebar.vue";

const route = useRoute();
const partyName = route.params.name || "Naam onbekend";
</script>
