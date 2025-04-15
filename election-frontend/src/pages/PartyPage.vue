<template>
  <div class="page-container">
    <aside class="sidebar">
      <h2>Filter</h2>
      <ul>
        <li>
          <router-link to="/constituency" style=" text-decoration: none; color: inherit;" > Kieskring </router-link>
        </li>
        <li>Gemeente</li>
        <li>Woonplaats</li>
        <li>Stembureau</li>
      </ul>
    </aside>

    <main class="main-content">
      <h1>Partijen</h1>
      <PartyList />
    </main>
  </div>
</template>

<script setup>
import PartyList from "@/components/PartyList.vue";
</script>
