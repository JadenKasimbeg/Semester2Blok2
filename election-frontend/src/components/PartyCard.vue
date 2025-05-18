<template>
  <div class="card" v-if="data">
    <h2>{{ title }}: {{ data.partyName }}</h2>
    <p>{{ data.candidates?.length ?? 0 }}</p>
    <p><strong>Totaal stemmen:</strong> {{ data.votes.toLocaleString() }}</p>

    <!-- Graph placeholder -->
    <div class="graph">[Grafiek komt hier]</div>

    <table>
      <thead>
      <tr><th>Naam</th><th>Stemmen</th></tr>
      </thead>
      <tbody>
      <tr v-for="(candidate, index) in data.candidates" :key="index">
        <td>{{ candidate.name }}</td>
        <td>{{ candidate.votes.toLocaleString() }}</td>
      </tr>
      </tbody>
    </table>

  </div>
</template>

<script setup>
defineProps({
  data: Object,
  title: String
})
</script>

<style scoped>
.card {
  border: 1px solid #ccc;
  background-color: #f5faff;
  padding: 1rem;
  width: 100%;
  max-width: 500px;
}
.graph {
  height: 150px;
  margin: 1rem 0;
  background: #e0e0e0;
  text-align: center;
  line-height: 150px;
  color: #666;
}
table {
  width: 100%;
  border-collapse: collapse;
}
th, td {
  border-bottom: 1px solid #ccc;
  padding: 0.5rem;
}
</style>
