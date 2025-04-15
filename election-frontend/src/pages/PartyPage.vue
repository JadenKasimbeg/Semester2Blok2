<template>
  <div class="page-container">
    <Sidebar/>

    <main class="main-content">
      <h1>Partijen</h1>
      <PartyList />
    </main>
  </div>
</template>

<script setup>
import PartyList from "@/components/PartyList.vue";
import Sidebar from "@/components/Sidebar.vue";
</script>
