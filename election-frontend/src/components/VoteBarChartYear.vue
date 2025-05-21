<template>
  <div class="p-4 max-w-5xl mx-auto">
    <h2 class="text-xl font-semibold mb-4 text-center">Stemverdeling per partij per jaar</h2>
    <canvas ref="barChart" class="w-full"></canvas>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import Chart from 'chart.js/auto'

const barChart = ref(null)

onMounted(async () => {
  const res = await fetch('http://localhost:8080/national/parties/votes-per-year')
  const rawData = await res.json()

  const data = rawData.sort((a, b) =>
      (b.votes2021 + b.votes2023) - (a.votes2021 + a.votes2023)
  )

  const labels = data.map(p => p.partyName)
  const votes2021 = data.map(p => p.votes2021)
  const votes2023 = data.map(p => p.votes2023)

  new Chart(barChart.value, {
    type: 'bar',
    data: {
      labels,
      datasets: [
        {
          label: '2021',
          data: votes2021,
          backgroundColor: 'rgba(54, 162, 235, 0.7)',
        },
        {
          label: '2023',
          data: votes2023,
          backgroundColor: 'rgba(255, 99, 132, 0.7)',
        },
      ],
    },
    options: {
      responsive: true,
      plugins: {
        legend: { position: 'top' },
        tooltip: { mode: 'index', intersect: false },
      },
      scales: {
        y: {
          beginAtZero: true,
          title: { display: true, text: 'Aantal stemmen' },
        },
        x: {
          ticks: {
            autoSkip: false,
            maxRotation: 45,
            minRotation: 45,
          },
        },
      },
    },
  })
})
</script>
