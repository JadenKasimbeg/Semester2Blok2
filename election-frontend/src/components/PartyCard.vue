<template>
  <div class="card" v-if="data">
    <h2>{{ title }}: {{ data.partyName }}</h2>
    <p>Aantal PartijLeden: {{ data.candidates?.length ?? 0 }}</p>
    <p><strong>Totaal stemmen:</strong> {{ data.totalVotes?.toLocaleString?.() ?? 0 }}</p>

    <!-- Graph placeholder -->
    <div v-if="data.candidates?.length">
      <PieChartCompare :candidates="data.candidates" />
    </div>

    <table>
      <thead>
      <tr><th>Naam</th><th>Stemmen</th></tr>
      </thead>
      <tbody>
      <tr v-for="candidate in data.candidates" :key="candidate.name">
        <td>{{ candidate.name }}</td>
        <td>{{ candidate.votes.toLocaleString() }}</td>
      </tr>

      </tbody>
    </table>

  </div>
</template>

<script setup>
import PieChartCompare from "@/components/PieChartCompare.vue";

defineProps({
  data: Object,
  title: String
})

function formatName(fullName) {
  const parts = fullName.split(' ');
  if (parts.length === 1) return fullName;

  const lastName = parts[parts.length - 1];
  const initials = parts
      .slice(0, -1)
      .map(n => n[0].toUpperCase() + '.')
      .join(' ');
  return `${initials} ${lastName}`;
}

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
