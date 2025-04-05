<template>
  <div class="party-page">
    <aside class="filter-bar">
      <h2>Filter</h2>
      <ul>
        <li>Provincie</li>
        <li>Kieskring</li>
        <li>Gemeente</li>
        <li>Woonplaats</li>
        <li>Stembureau</li>
      </ul>
    </aside>

    <main class="party-content">
      <h1>Partijen</h1>
      <PartyList />
    </main>
  </div>
</template>

<script setup>
import PartyList from "@/components/PartyList.vue";
</script>

<style scoped>
.party-page {
  display: flex;
  height: 100vh;
}

.filter-bar {
  width: 200px;
  background-color: #b6c7d1;
  padding: 20px;
  font-weight: bold;
}

.filter-bar ul {
  list-style: none;
  padding: 0;
}

.filter-bar li {
  margin: 12px 0;
  cursor: pointer;
  text-decoration: underline;
  color: #fff;
}

.party-content {
  flex-grow: 1;
  padding: 40px;
  background-color: #e2eaf0;
}
</style>
